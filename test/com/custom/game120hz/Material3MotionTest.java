package com.custom.game120hz;

import static org.junit.Assert.*;

import android.animation.TimeInterpolator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.ComponentName;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.util.ReflectionHelpers;

/** Verifies the ZX Hyper rebrand and the Material 3 motion helpers. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, qualifiers = "w400dp-h890dp-xxhdpi")
public class Material3MotionTest {
    private static void setScale(float s) {
        ReflectionHelpers.callStaticMethod(ValueAnimator.class, "setDurationScale",
            ReflectionHelpers.ClassParameter.from(float.class, s));
    }

    @After public void restoreScale() {
        setScale(1f);
    }

    @Test public void appNameAndTileLabelAreZxHyper() throws Exception {
        Activity a = Robolectric.buildActivity(Activity.class).create().get();
        assertEquals("ZX Hyper", a.getString(R.string.app_name));
        ServiceInfo tile = a.getPackageManager().getServiceInfo(
            new ComponentName(a, Hyper120TileService.class), PackageManager.GET_META_DATA);
        assertEquals("ZX Hyper", tile.loadLabel(a.getPackageManager()).toString());
    }

    @Test public void m3InterpolatorsSpanZeroToOne() {
        TimeInterpolator[] curves = {
            Motion.M3_EMPHASIZED,
            Motion.M3_EMPHASIZED_DECEL,
            Motion.M3_EMPHASIZED_ACCEL,
            Motion.M3_STANDARD,
            Motion.M3_STANDARD_DECEL,
            Motion.M3_STANDARD_ACCEL,
            Motion.SPRING_FAST_SPATIAL,
            Motion.SPRING_DEFAULT_SPATIAL,
            Motion.SPRING_EXPRESSIVE_FAST,
            Motion.SPRING_EXPRESSIVE_DEFAULT
        };
        for (TimeInterpolator c : curves) {
            assertEquals(0f, c.getInterpolation(0f), 0.001f);
            assertEquals(1f, c.getInterpolation(1f), 0.001f);
            float mid = c.getInterpolation(0.5f);
            assertFalse(Float.isNaN(mid));
        }
    }

    @Test public void motionHelpersSettleImmediatelyWhenAnimationsOff() {
        setScale(0f);
        Activity a = Robolectric.buildActivity(Activity.class).create().get();
        LinearLayout parent = new LinearLayout(a);
        parent.setOrientation(LinearLayout.VERTICAL);
        TextView v = new TextView(a);
        v.setText("Hello");
        parent.addView(v, new LinearLayout.LayoutParams(-1, -2));

        Motion.enter(v, 50L);
        assertEquals(1f, v.getAlpha(), 0.001f);
        assertEquals(0f, v.getTranslationY(), 0.001f);
        assertEquals(1f, v.getScaleX(), 0.001f);

        Motion.expand(v, false);
        assertEquals(View.GONE, v.getVisibility());
        Motion.expand(v, true);
        assertEquals(View.VISIBLE, v.getVisibility());
        assertEquals(1f, v.getAlpha(), 0.001f);

        Motion.morphVisibility(v, false, View.INVISIBLE);
        assertEquals(View.INVISIBLE, v.getVisibility());
        Motion.morphVisibility(v, true);
        assertEquals(View.VISIBLE, v.getVisibility());
        assertEquals(1f, v.getScaleX(), 0.001f);

        View other = new View(a);
        parent.addView(other, new LinearLayout.LayoutParams(-1, -2));
        Motion.sharedAxisX(other, v, 1f, null);
        assertEquals(View.GONE, other.getVisibility());
        assertEquals(View.VISIBLE, v.getVisibility());
        assertEquals(0f, v.getTranslationX(), 0.001f);
    }

    @Test public void faqItemTogglesExpandedAndCollapsed() {
        setScale(0f);
        Activity a = Robolectric.buildActivity(Activity.class).create().get();
        FaqData.Item item = new FaqData.Item("id", "Question?", "Answer line");
        LinearLayout view = (LinearLayout) UiHelper.faqItem(a, item);
        View answer = view.getChildAt(1);
        assertEquals(View.GONE, answer.getVisibility());
        view.performClick();
        assertEquals(View.VISIBLE, answer.getVisibility());
        view.performClick();
        assertEquals(View.GONE, answer.getVisibility());
    }

    @Test public void endpointsPointToZxHyperAndDonateDisabled() {
        Activity a = Robolectric.buildActivity(Activity.class).create().get();
        assertTrue(UpdateChecker.GITHUB_URL.contains("zzxxzzxxzx/ZX-Hyper"));
        assertTrue(UpdateChecker.DEFAULT_DOWNLOAD.contains("zzxxzzxxzx/ZX-Hyper"));
        assertFalse(UpdateChecker.DEFAULT_DOWNLOAD.contains("aten-systems"));
        assertFalse(UpdateChecker.GITHUB_URL.contains("Rohan-Reyes"));
        assertTrue(UiHelper.GITHUB_REPO_URL.contains("zzxxzzxxzx/ZX-Hyper"));
        assertFalse(FpsApplier.shouldShowCoffeePrompt(a));
    }
}
