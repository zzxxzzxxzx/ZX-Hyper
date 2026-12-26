package com.custom.game120hz;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Our own drawing of a phone's back, from the numbers in the catalog (100 units wide, 208 tall).
 * The view shows as much of the phone as fits, from the top. Without an entry it draws a plain phone.
 */
final class PhoneArt extends View {
    private final JSONObject phone;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private final int body, accent;
    private final Shader bodyGrad, sheenGrad;
    private final RectF[] islandRects;
    private final float[] islandRadii;
    private final Shader[] islandGrads;
    private final float[] lensX, lensY, lensR;
    private final Shader[] lensRimGrads, lensGlassGrads;
    private final boolean hasFlash;
    private final RectF flashRect = new RectF();
    private final float flashRad;

    PhoneArt(Context c, JSONObject phone) {
        super(c);
        this.phone = phone;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        body = phone == null ? 0xFF334155 : color(phone.optString("body"), 0xFF334155);
        accent = phone == null ? 0xFF1E293B : color(phone.optString("accent"), mix(body, Color.BLACK, 0.4f));
        bodyGrad = new LinearGradient(0, 0, 100, 208, mix(body, Color.WHITE, 0.16f), mix(body, Color.BLACK, 0.28f), Shader.TileMode.CLAMP);
        sheenGrad = new LinearGradient(20, 0, 95, 75, new int[]{0x00FFFFFF, 0x24FFFFFF, 0x00FFFFFF}, new float[]{0.35f, 0.5f, 0.65f}, Shader.TileMode.CLAMP);

        JSONArray islands = phone == null ? null : phone.optJSONArray("islands");
        int ni = islands == null ? 0 : islands.length();
        islandRects = new RectF[ni];
        islandRadii = new float[ni];
        islandGrads = new Shader[ni];
        for (int i = 0; i < ni; i++) {
            JSONObject o = islands.optJSONObject(i);
            if (o == null) continue;
            RectF ir = new RectF(f(o, "x"), f(o, "y"), f(o, "x") + f(o, "w"), f(o, "y") + f(o, "h"));
            islandRects[i] = ir;
            islandRadii[i] = Math.min(f(o, "r"), Math.min(ir.width(), ir.height()) / 2);
            islandGrads[i] = new LinearGradient(ir.left, ir.top, ir.right, ir.bottom,
                mix(accent, Color.WHITE, 0.14f), mix(accent, Color.BLACK, 0.18f), Shader.TileMode.CLAMP);
        }

        JSONArray lenses = phone == null ? null : phone.optJSONArray("lenses");
        int nl = phone == null ? 2 : (lenses == null ? 0 : lenses.length());
        lensX = new float[nl];
        lensY = new float[nl];
        lensR = new float[nl];
        lensRimGrads = new Shader[nl];
        lensGlassGrads = new Shader[nl];
        if (phone == null) {
            initLens(0, 24, 26, 11);
            initLens(1, 24, 54, 11);
        } else {
            for (int i = 0; i < nl; i++) {
                JSONObject o = lenses.optJSONObject(i);
                if (o != null) initLens(i, f(o, "x"), f(o, "y"), f(o, "d") / 2);
            }
        }

        JSONObject flash = phone == null ? null : phone.optJSONObject("flash");
        if (flash != null) {
            float fw = Math.max(3, f(flash, "w")) / 2, fh = Math.max(3, f(flash, "h")) / 2;
            flashRect.set(f(flash, "x") - fw, f(flash, "y") - fh, f(flash, "x") + fw, f(flash, "y") + fh);
            flashRad = Math.min(fw, fh);
            hasFlash = true;
        } else {
            flashRad = 0;
            hasFlash = false;
        }
    }

    private void initLens(int i, float x, float y, float d) {
        lensX[i] = x;
        lensY[i] = y;
        lensR[i] = d;
        if (d <= 0) return;
        lensRimGrads[i] = new LinearGradient(x - d, y - d, x + d, y + d, 0xFFAEB9C9, 0xFF3B4556, Shader.TileMode.CLAMP);
        lensGlassGrads[i] = new RadialGradient(x, y, d * 0.88f, new int[]{0xFF1E3A5F, 0xFF0B1220, 0xFF05070C}, new float[]{0, 0.55f, 1}, Shader.TileMode.CLAMP);
    }

    private static int color(String s, int fallback) {
        try { return Color.parseColor(s); } catch (IllegalArgumentException e) { return fallback; }
    }

    private static int mix(int a, int b, float t) {
        return Color.rgb(Math.round(Color.red(a) + (Color.red(b) - Color.red(a)) * t),
            Math.round(Color.green(a) + (Color.green(b) - Color.green(a)) * t),
            Math.round(Color.blue(a) + (Color.blue(b) - Color.blue(a)) * t));
    }

    private void fill(Shader s, int c) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(c);
        p.setShader(s);
    }

    private void line(int c, float w) {
        p.setShader(null);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(w);
        p.setColor(c);
    }

    private static float f(JSONObject o, String k) { return (float) o.optDouble(k, 0); }

    @Override protected void onDraw(Canvas c) {
        float u = getWidth() / 100f;
        c.save();
        c.scale(u, u);
        r.set(1, 1, 99, 207);
        fill(bodyGrad, body);
        c.drawRoundRect(r, 14, 14, p);
        // one soft band of light, like the app's glass
        c.save();
        c.clipRect(r);
        fill(sheenGrad, Color.WHITE);
        c.drawRoundRect(r, 14, 14, p);
        c.restore();
        line(0x66FFFFFF, 1.2f);
        c.drawRoundRect(r, 14, 14, p);

        for (int i = 0; i < islandRects.length; i++) {
            RectF ir = islandRects[i];
            if (ir == null) continue;
            fill(islandGrads[i], accent);
            c.drawRoundRect(ir, islandRadii[i], islandRadii[i], p);
            line(0x59FFFFFF, 0.9f);
            c.drawRoundRect(ir, islandRadii[i], islandRadii[i], p);
        }
        for (int i = 0; i < lensR.length; i++) {
            if (lensR[i] > 0) lens(c, i);
        }
        if (hasFlash) {
            fill(null, 0xFFFDF3D0);
            c.drawRoundRect(flashRect, flashRad, flashRad, p);
        }
        c.restore();
    }

    private void lens(Canvas c, int i) {
        float x = lensX[i], y = lensY[i], d = lensR[i];
        fill(lensRimGrads[i], 0xFF64748B);
        c.drawCircle(x, y, d, p);
        fill(lensGlassGrads[i], 0xFF05070C);
        c.drawCircle(x, y, d * 0.86f, p);
        line(0x4038BDF8, d * 0.07f);
        c.drawCircle(x, y, d * 0.5f, p);
        fill(null, 0xB3FFFFFF);
        c.drawCircle(x - d * 0.3f, y - d * 0.32f, d * 0.11f, p);
    }
}
