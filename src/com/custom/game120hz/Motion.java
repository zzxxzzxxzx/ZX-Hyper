package com.custom.game120hz;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ArgbEvaluator;
import android.animation.LayoutTransition;
import android.animation.TimeInterpolator;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.graphics.Path;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.SystemClock;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.PathInterpolator;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import java.util.Locale;

/**
 * Material 3 & M3 Expressive motion system: official easing curves, spring physics, duration
 * tokens, Shared-Axis X/Y/Z transitions, height-animated accordions, container morphs, color
 * crossfades and press feedback. Runs on RenderThread-friendly ViewPropertyAnimator /
 * ValueAnimator so it stays at full panel rate (120/144 Hz) and respects Remove animations.
 */
final class Motion {
    // ---- Official Material 3 easing curves ----
    private static Path emphasizedPath() {
        Path p = new Path();
        p.moveTo(0f, 0f);
        p.cubicTo(0.05f, 0f, 0.133333f, 0.06f, 0.166666f, 0.4f);
        p.cubicTo(0.208333f, 0.82f, 0.25f, 1f, 1f, 1f);
        return p;
    }

    /** Official Material 3 Emphasized two-segment curve. */
    static final TimeInterpolator M3_EMPHASIZED = new PathInterpolator(emphasizedPath());
    /** Material 3 Emphasized Decelerate — entrances and settles. */
    static final TimeInterpolator M3_EMPHASIZED_DECEL = new PathInterpolator(0.05f, 0.7f, 0.1f, 1f);
    /** Material 3 Emphasized Accelerate — exits and collapses. */
    static final TimeInterpolator M3_EMPHASIZED_ACCEL = new PathInterpolator(0.3f, 0f, 0.8f, 0.15f);
    /** Material 3 Standard — on-screen state transforms. */
    static final TimeInterpolator M3_STANDARD = new PathInterpolator(0.2f, 0f, 0f, 1f);
    /** Material 3 Standard Decelerate — quick press/fade entrances. */
    static final TimeInterpolator M3_STANDARD_DECEL = new PathInterpolator(0f, 0f, 0f, 1f);
    /** Material 3 Standard Accelerate — quick fade exits. */
    static final TimeInterpolator M3_STANDARD_ACCEL = new PathInterpolator(0.3f, 0f, 1f, 1f);

    /** Aliases preserved for existing callers. */
    static final TimeInterpolator EASE_OUT = M3_EMPHASIZED_DECEL;
    static final TimeInterpolator EASE_IN_OUT = M3_STANDARD;

    // ---- Material 3 duration tokens (ms) ----
    static final long DUR_SHORT_2 = 100L;
    static final long DUR_SHORT_3 = 150L;
    static final long DUR_SHORT_4 = 200L;
    static final long DUR_MEDIUM_1 = 250L;
    static final long DUR_MEDIUM_2 = 300L;
    static final long DUR_MEDIUM_3 = 350L;
    static final long DUR_MEDIUM_4 = 400L;
    static final long DUR_LONG_1 = 450L;
    static final long DUR_LONG_2 = 500L;

    private static final float MAX_TILT = 7f;
    private static final long ORIGIN_MS = 700;
    private static WeakReference<View> pressed;
    private static long pressedAt;

    private Motion() {}

    /**
     * Critically damped / under-damped spring as an interpolator (unit step response).
     * damping < 1 overshoots slightly for the M3 Expressive settle.
     */
    static final class Spring implements TimeInterpolator {
        private final float z, w, wd;

        /** @param damping 0..1 (1 = no overshoot). The spring settles (within 1%) by the end of the animation. */
        Spring(float damping) {
            z = Math.min(0.999f, damping);
            w = 4.6f / z;
            wd = (float) (w * Math.sqrt(1 - z * z));
        }

        @Override public float getInterpolation(float t) {
            if (t <= 0f) return 0f;
            if (t >= 1f) return 1f;
            double env = Math.exp(-z * w * t);
            return (float) (1 - env * (Math.cos(wd * t) + (z * w / wd) * Math.sin(wd * t)));
        }
    }

    // ---- M3 Expressive spring physics ----
    static final Spring SPRING_FAST_SPATIAL = new Spring(0.90f);
    static final Spring SPRING_DEFAULT_SPATIAL = new Spring(0.80f);
    static final Spring SPRING_EXPRESSIVE_FAST = new Spring(0.65f);
    static final Spring SPRING_EXPRESSIVE_DEFAULT = new Spring(0.72f);

    /** Aliases preserved for existing callers. */
    static final Spring SPRING_SOFT = SPRING_EXPRESSIVE_DEFAULT;
    static final Spring SPRING_SNAPPY = SPRING_FAST_SPATIAL;
    static final Spring SPRING_BOUNCY = SPRING_EXPRESSIVE_FAST;

    static boolean enabled() {
        return ValueAnimator.areAnimatorsEnabled();
    }

    private static float density(View v) {
        return v.getResources().getDisplayMetrics().density;
    }

    /**
     * Flexes a view toward the finger while pressed (scale, optional corner morph on filled
     * GradientDrawable buttons, slight 3D tilt on large tiles) and springs back on release.
     * Click and scroll handling remain untouched (always returns false).
     */
    static void pressable(View v) {
        pressable(v, 0.96f);
    }

    @SuppressLint("ClickableViewAccessibility")
    static void pressable(View v, float scale) {
        v.setOnTouchListener((view, e) -> {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    pressed = new WeakReference<>(view);
                    pressedAt = SystemClock.uptimeMillis();
                    flex(view, e.getX(), e.getY(), scale);
                    break;
                case MotionEvent.ACTION_UP:
                    pressedAt = SystemClock.uptimeMillis();
                    release(view);
                    break;
                case MotionEvent.ACTION_CANCEL:   // a scroll took over: nothing was opened from here
                    pressed = null;
                    release(view);
                    break;
            }
            return false;
        });
    }

    private static GradientDrawable morphTarget(View v) {
        Drawable bg = v.getBackground();
        if (bg instanceof RippleDrawable) {
            RippleDrawable r = (RippleDrawable) bg;
            if (r.getNumberOfLayers() > 0 && r.getDrawable(0) instanceof GradientDrawable) {
                GradientDrawable gd = (GradientDrawable) r.getDrawable(0);
                // Only morph rounded-rect buttons with explicit corner radius >= 14dp
                float min = 14f * density(v);
                if (gd.getShape() == GradientDrawable.RECTANGLE && gd.getCornerRadius() >= min && gd.getCornerRadius() < 60f * density(v)) {
                    return gd;
                }
            }
        }
        return null;
    }

    private static void morphCorner(View v, boolean down) {
        if (!enabled()) return;
        GradientDrawable gd = morphTarget(v);
        if (gd == null) return;
        float d = density(v);
        float base = v.getTag(R.id.motion_corner) instanceof float[]
            ? ((float[]) v.getTag(R.id.motion_corner))[0]
            : gd.getCornerRadius();
        Object prevAnim = v.getTag(R.id.motion_morph);
        if (prevAnim instanceof ValueAnimator) ((ValueAnimator) prevAnim).cancel();
        float target = down ? Math.max(10f * d, base * 0.67f) : base;
        float from = gd.getCornerRadius();
        if (Math.abs(from - target) < 0.5f) return;
        v.setTag(R.id.motion_corner, new float[]{base});
        ValueAnimator a = ValueAnimator.ofFloat(from, target);
        a.setDuration(down ? DUR_SHORT_2 : DUR_MEDIUM_3);
        a.setInterpolator(down ? M3_STANDARD_DECEL : SPRING_EXPRESSIVE_DEFAULT);
        a.addUpdateListener(an -> gd.setCornerRadius((Float) an.getAnimatedValue()));
        v.setTag(R.id.motion_morph, a);
        a.start();
    }

    private static void flex(View v, float x, float y, float scale) {
        float rx = 0f, ry = 0f;
        float d = density(v);
        int w = v.getWidth(), h = v.getHeight();
        if (w > 0 && h > 0 && enabled()) {
            // small buttons don't tilt; wide cards tilt less, so their edges don't swing
            float size = Math.max(0f, Math.min(1f, (Math.min(w, h) / d - 52f) / 40f));
            float amount = MAX_TILT * size * Math.min(1f, 220f * d / Math.max(w, h));
            float nx = Math.max(-1f, Math.min(1f, x / w * 2f - 1f));
            float ny = Math.max(-1f, Math.min(1f, y / h * 2f - 1f));
            rx = -ny * amount;
            ry = nx * amount;
            v.setCameraDistance(6000f * d);
        }
        v.animate().scaleX(scale).scaleY(scale).rotationX(rx).rotationY(ry)
            .setStartDelay(0).setDuration(enabled() ? DUR_SHORT_2 : 0)
            .setInterpolator(M3_STANDARD_DECEL).start();
        morphCorner(v, true);
    }

    private static void release(View v) {
        v.animate().scaleX(1f).scaleY(1f).rotationX(0f).rotationY(0f)
            .setStartDelay(0).setDuration(enabled() ? DUR_MEDIUM_3 : 0)
            .setInterpolator(SPRING_EXPRESSIVE_DEFAULT).start();
        morphCorner(v, false);
    }

    /** The view pressed just now, once; null when there is none that a page could grow out of. */
    static View takeOrigin() {
        View v = pressed == null ? null : pressed.get();
        pressed = null;
        if (v == null || SystemClock.uptimeMillis() - pressedAt > ORIGIN_MS || !v.isAttachedToWindow()) return null;
        return v;
    }

    static void tick(View v) { v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK); }

    /** Animated integer counter; keeps prefix/suffix. Cancels a running count on the same view. */
    static void countTo(TextView tv, int from, int to, String suffix, long ms) {
        Object old = tv.getTag(R.id.motion_counter);
        if (old instanceof ValueAnimator) ((ValueAnimator) old).cancel();
        if (from == to || !enabled() || ms <= 0) {
            tv.setText(to + suffix);
            return;
        }
        ValueAnimator a = ValueAnimator.ofInt(from, to);
        a.setDuration(ms);
        a.setInterpolator(M3_EMPHASIZED_DECEL);
        a.addUpdateListener(an -> tv.setText(an.getAnimatedValue() + suffix));
        tv.setTag(R.id.motion_counter, a);
        a.start();
    }

    /** Animated decimal counter ("36.4°C"). */
    static void countTo(TextView tv, float from, float to, String fmt, long ms) {
        Object old = tv.getTag(R.id.motion_counter);
        if (old instanceof ValueAnimator) ((ValueAnimator) old).cancel();
        if (!enabled() || ms <= 0) {
            tv.setText(String.format(Locale.US, fmt, to));
            return;
        }
        ValueAnimator a = ValueAnimator.ofFloat(from, to);
        a.setDuration(ms);
        a.setInterpolator(M3_EMPHASIZED_DECEL);
        a.addUpdateListener(an -> tv.setText(String.format(Locale.US, fmt, (Float) an.getAnimatedValue())));
        tv.setTag(R.id.motion_counter, a);
        a.start();
    }

    /** Material 3 Shared-Axis Y + subtle scale entrance. */
    static void enter(View v, long delay) {
        v.animate().cancel();
        if (!enabled()) {
            v.setAlpha(1f);
            v.setTranslationY(0f);
            v.setScaleX(1f);
            v.setScaleY(1f);
            return;
        }
        v.setAlpha(0f);
        v.setTranslationY(density(v) * 16f);
        v.setScaleX(0.965f);
        v.setScaleY(0.965f);
        v.animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f)
            .setStartDelay(delay).setDuration(DUR_MEDIUM_4)
            .setInterpolator(M3_EMPHASIZED_DECEL).start();
    }

    /** Staggered M3 entrance for direct visible children of a container. */
    static void stagger(ViewGroup g, int max) {
        int shown = 0;
        for (int i = 0; i < g.getChildCount() && shown < max; i++) {
            View child = g.getChildAt(i);
            if (child.getVisibility() == View.GONE) continue;
            enter(child, 32L * shown);
            shown++;
        }
    }

    /** Official Material 3 Shared-Axis X transition between outgoing and incoming pages. */
    static void sharedAxisX(View out, View in, float dir, Runnable onUpdate) {
        float d = density(in);
        if (!enabled()) {
            if (out != null) {
                out.animate().cancel();
                out.setVisibility(View.GONE);
                out.setAlpha(1f);
                out.setTranslationX(0f);
                out.setScaleX(1f);
                out.setScaleY(1f);
            }
            in.animate().cancel();
            in.setVisibility(View.VISIBLE);
            in.setAlpha(1f);
            in.setTranslationX(0f);
            in.setScaleX(1f);
            in.setScaleY(1f);
            if (onUpdate != null) onUpdate.run();
            return;
        }
        if (out != null) {
            out.animate().cancel();
            out.animate().alpha(0f).translationX(-dir * 28f * d).scaleX(0.97f).scaleY(0.97f)
                .setStartDelay(0).setDuration(DUR_SHORT_3).setInterpolator(M3_EMPHASIZED_ACCEL)
                .withEndAction(() -> {
                    out.setVisibility(View.GONE);
                    out.setTranslationX(0f);
                    out.setAlpha(1f);
                    out.setScaleX(1f);
                    out.setScaleY(1f);
                }).start();
        }
        in.animate().cancel();
        in.setVisibility(View.VISIBLE);
        in.setAlpha(0f);
        in.setTranslationX(dir * 32f * d);
        in.setScaleX(0.97f);
        in.setScaleY(0.97f);
        in.animate().alpha(1f).translationX(0f).scaleX(1f).scaleY(1f)
            .setStartDelay(out != null ? 50L : 0L)
            .setDuration(DUR_MEDIUM_3)
            .setInterpolator(M3_EMPHASIZED_DECEL)
            .setUpdateListener(onUpdate == null ? null : an -> onUpdate.run())
            .start();
    }

    /** Material 3 Shared-Axis Z depth fade/scale for in-place content transitions. */
    static void sharedAxisZ(View v, boolean entering) {
        v.animate().cancel();
        if (!enabled()) {
            v.setAlpha(entering ? 1f : 0f);
            v.setScaleX(1f);
            v.setScaleY(1f);
            return;
        }
        if (entering) {
            v.setAlpha(0f);
            v.setScaleX(0.92f);
            v.setScaleY(0.92f);
            v.animate().alpha(1f).scaleX(1f).scaleY(1f)
                .setStartDelay(0).setDuration(DUR_MEDIUM_2)
                .setInterpolator(M3_EMPHASIZED_DECEL).start();
        } else {
            v.animate().alpha(0f).scaleX(0.94f).scaleY(0.94f)
                .setStartDelay(0).setDuration(DUR_SHORT_4)
                .setInterpolator(M3_EMPHASIZED_ACCEL).start();
        }
    }

    /** Material 3 bottom sheet rise entrance with gentle child stagger. */
    static void sheetEnter(View sheetRoot) {
        if (!enabled()) {
            sheetRoot.setAlpha(1f);
            sheetRoot.setTranslationY(0f);
            sheetRoot.setScaleX(1f);
            sheetRoot.setScaleY(1f);
            return;
        }
        sheetRoot.animate().cancel();
        sheetRoot.setAlpha(0f);
        sheetRoot.setTranslationY(40f * density(sheetRoot));
        sheetRoot.setScaleX(0.96f);
        sheetRoot.setScaleY(0.96f);
        sheetRoot.animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f)
            .setStartDelay(0).setDuration(DUR_MEDIUM_3)
            .setInterpolator(M3_EMPHASIZED_DECEL).start();
        if (sheetRoot instanceof ViewGroup && ((ViewGroup) sheetRoot).getChildCount() > 0) {
            View first = ((ViewGroup) sheetRoot).getChildAt(0);
            if (first instanceof ViewGroup) stagger((ViewGroup) first, 5);
        }
    }

    /** Material 3 accordion height + alpha + slight translate expand/collapse. */
    static void expand(View v, boolean show) {
        Object prev = v.getTag(R.id.motion_expand);
        if (prev instanceof ValueAnimator) ((ValueAnimator) prev).cancel();
        v.animate().cancel();
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (!enabled() || lp == null) {
            if (lp != null) { lp.height = ViewGroup.LayoutParams.WRAP_CONTENT; v.setLayoutParams(lp); }
            v.setVisibility(show ? View.VISIBLE : View.GONE);
            v.setAlpha(1f);
            v.setTranslationY(0f);
            return;
        }
        float d = density(v);
        if (show) {
            v.setVisibility(View.VISIBLE);
            int width = v.getWidth();
            if (width <= 0 && v.getParent() instanceof View) {
                View p = (View) v.getParent();
                width = Math.max(0, p.getWidth() - p.getPaddingLeft() - p.getPaddingRight());
            }
            if (width <= 0) width = v.getResources().getDisplayMetrics().widthPixels;
            v.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            int targetH = v.getMeasuredHeight();
            if (targetH <= 0) {
                lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                v.setLayoutParams(lp);
                v.setAlpha(0f);
                v.setTranslationY(-6f * d);
                v.animate().alpha(1f).translationY(0f).setDuration(DUR_MEDIUM_2)
                    .setInterpolator(M3_EMPHASIZED).start();
                return;
            }
            lp.height = 0;
            v.setLayoutParams(lp);
            v.setAlpha(0f);
            v.setTranslationY(-6f * d);
            ValueAnimator a = ValueAnimator.ofInt(0, targetH);
            a.setDuration(DUR_MEDIUM_2);
            a.setInterpolator(M3_EMPHASIZED);
            a.addUpdateListener(an -> {
                lp.height = (Integer) an.getAnimatedValue();
                v.setLayoutParams(lp);
            });
            a.addListener(new AnimatorListenerAdapter() {
                @Override public void onAnimationEnd(Animator an) {
                    lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                    v.setLayoutParams(lp);
                    v.setTag(R.id.motion_expand, null);
                }
                @Override public void onAnimationCancel(Animator an) {
                    lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                    v.setLayoutParams(lp);
                }
            });
            v.setTag(R.id.motion_expand, a);
            a.start();
            v.animate().alpha(1f).translationY(0f).setStartDelay(0).setDuration(DUR_MEDIUM_2)
                .setInterpolator(M3_EMPHASIZED_DECEL).start();
        } else {
            if (v.getVisibility() == View.GONE) return;
            int startH = v.getHeight();
            if (startH <= 0) {
                v.setVisibility(View.GONE);
                v.setAlpha(1f);
                v.setTranslationY(0f);
                return;
            }
            ValueAnimator a = ValueAnimator.ofInt(startH, 0);
            a.setDuration(DUR_SHORT_4);
            a.setInterpolator(M3_EMPHASIZED_ACCEL);
            a.addUpdateListener(an -> {
                lp.height = (Integer) an.getAnimatedValue();
                v.setLayoutParams(lp);
            });
            a.addListener(new AnimatorListenerAdapter() {
                private boolean cancelled;
                @Override public void onAnimationCancel(Animator an) { cancelled = true; }
                @Override public void onAnimationEnd(Animator an) {
                    if (!cancelled) v.setVisibility(View.GONE);
                    lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                    v.setLayoutParams(lp);
                    v.setAlpha(1f);
                    v.setTranslationY(0f);
                    v.setTag(R.id.motion_expand, null);
                }
            });
            v.setTag(R.id.motion_expand, a);
            a.start();
            v.animate().alpha(0f).setStartDelay(0).setDuration(DUR_SHORT_3)
                .setInterpolator(M3_EMPHASIZED_ACCEL).start();
        }
    }

    /** M3 scale + alpha visibility morph for chips, buttons and badges. */
    static void morphVisibility(View v, boolean show) {
        morphVisibility(v, show, View.GONE);
    }

    /** M3 scale + alpha visibility morph with caller-chosen hidden state (GONE or INVISIBLE). */
    static void morphVisibility(View v, boolean show, int hiddenState) {
        v.animate().cancel();
        if (!enabled()) {
            v.setVisibility(show ? View.VISIBLE : hiddenState);
            v.setAlpha(show ? 1f : (hiddenState == View.INVISIBLE ? 0f : 1f));
            v.setScaleX(1f);
            v.setScaleY(1f);
            return;
        }
        if (show) {
            if (v.getVisibility() == View.VISIBLE && v.getAlpha() > 0.99f && v.getScaleX() > 0.99f) return;
            if (v.getVisibility() != View.VISIBLE) {
                v.setAlpha(0f);
                v.setScaleX(0.84f);
                v.setScaleY(0.84f);
                v.setVisibility(View.VISIBLE);
            }
            v.animate().alpha(1f).scaleX(1f).scaleY(1f)
                .setStartDelay(0).setDuration(DUR_SHORT_4)
                .setInterpolator(SPRING_FAST_SPATIAL).start();
        } else {
            if (v.getVisibility() == hiddenState) return;
            v.animate().alpha(0f).scaleX(0.84f).scaleY(0.84f)
                .setStartDelay(0).setDuration(DUR_SHORT_3)
                .setInterpolator(M3_EMPHASIZED_ACCEL)
                .withEndAction(() -> {
                    v.setVisibility(hiddenState);
                    v.setAlpha(hiddenState == View.INVISIBLE ? 0f : 1f);
                    v.setScaleX(1f);
                    v.setScaleY(1f);
                }).start();
        }
    }

    /** M3 Expressive micro-bounce when a value, chip, star or badge updates. */
    static void popBadge(View v) {
        if (!enabled()) return;
        v.animate().cancel();
        v.setScaleX(0.86f);
        v.setScaleY(0.86f);
        v.animate().scaleX(1f).scaleY(1f)
            .setStartDelay(0).setDuration(DUR_MEDIUM_1)
            .setInterpolator(SPRING_EXPRESSIVE_FAST).start();
    }

    /** Smoothly crossfades a TextView's text color. */
    static void animateTextColor(TextView tv, int from, int to) {
        Object old = tv.getTag(R.id.motion_color);
        if (old instanceof ValueAnimator) ((ValueAnimator) old).cancel();
        if (from == to || !enabled()) {
            tv.setTextColor(to);
            return;
        }
        ValueAnimator a = ValueAnimator.ofArgb(from, to);
        a.setDuration(DUR_SHORT_4);
        a.setInterpolator(M3_STANDARD);
        a.addUpdateListener(an -> tv.setTextColor((Integer) an.getAnimatedValue()));
        tv.setTag(R.id.motion_color, a);
        a.start();
    }

    /** Smoothly crossfades a two-stop GradientDrawable wrapped inside a RippleDrawable. */
    static void animateGradient(View v, int radiusDp, int fromA, int fromB, int toA, int toB) {
        Object old = v.getTag(R.id.motion_color);
        if (old instanceof ValueAnimator) ((ValueAnimator) old).cancel();
        if (!enabled() || (fromA == toA && fromB == toB)) {
            GradientDrawable gd = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{toA, toB});
            gd.setCornerRadius(radiusDp * density(v));
            v.setBackground(UiHelper.ripple((android.app.Activity) v.getContext(), gd, radiusDp));
            return;
        }
        GradientDrawable gd = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{fromA, fromB});
        gd.setCornerRadius(radiusDp * density(v));
        if (v.getContext() instanceof android.app.Activity) {
            v.setBackground(UiHelper.ripple((android.app.Activity) v.getContext(), gd, radiusDp));
        } else {
            v.setBackground(gd);
        }
        ArgbEvaluator ev = new ArgbEvaluator();
        ValueAnimator a = ValueAnimator.ofFloat(0f, 1f);
        a.setDuration(DUR_MEDIUM_1);
        a.setInterpolator(M3_STANDARD);
        a.addUpdateListener(an -> {
            float t = (Float) an.getAnimatedValue();
            int c1 = (Integer) ev.evaluate(t, fromA, toA);
            int c2 = (Integer) ev.evaluate(t, fromB, toB);
            gd.setColors(new int[]{c1, c2});
        });
        v.setTag(R.id.motion_color, a);
        a.start();
    }

    /** Enables a Material 3 LayoutTransition for dynamic banner/card slots when animations are on. */
    static void enableLayoutTransition(ViewGroup g) {
        if (!enabled()) return;
        LayoutTransition lt = new LayoutTransition();
        lt.setDuration(LayoutTransition.CHANGE_APPEARING, DUR_MEDIUM_2);
        lt.setDuration(LayoutTransition.CHANGE_DISAPPEARING, DUR_MEDIUM_1);
        lt.setDuration(LayoutTransition.APPEARING, DUR_MEDIUM_1);
        lt.setDuration(LayoutTransition.DISAPPEARING, DUR_SHORT_4);
        lt.setInterpolator(LayoutTransition.CHANGE_APPEARING, M3_EMPHASIZED);
        lt.setInterpolator(LayoutTransition.CHANGE_DISAPPEARING, M3_EMPHASIZED);
        lt.setInterpolator(LayoutTransition.APPEARING, M3_EMPHASIZED_DECEL);
        lt.setInterpolator(LayoutTransition.DISAPPEARING, M3_EMPHASIZED_ACCEL);
        g.setLayoutTransition(lt);
    }
}
