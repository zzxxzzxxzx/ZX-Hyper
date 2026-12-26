package com.custom.game120hz;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Tells users when a newer ZX Hyper release is out on GitHub.
 *
 * Source: https://api.github.com/repos/zzxxzzxxzx/ZX-Hyper/releases/latest
 * Checked at most every 6 h; the result is cached so the banner works offline.
 */
final class UpdateChecker {
    static final String GITHUB_URL = "https://api.github.com/repos/zzxxzzxxzx/ZX-Hyper/releases/latest";
    static final String DEFAULT_DOWNLOAD = "https://github.com/zzxxzzxxzx/ZX-Hyper/releases/latest";
    private static final String PREFS = "game_120hz_prefs";
    private static final String K_LAST = "upd_zx_last_check_ms";
    private static final String K_LATEST = "upd_zx_latest";
    private static final String K_URL = "upd_zx_url";
    private static final String K_NOTES = "upd_zx_notes";
    private static final String K_PROMPTED = "upd_zx_prompted";
    private static final String K_SNOOZE = "upd_zx_snooze_until";
    private static final long INTERVAL_MS = 6L * 60L * 60L * 1000L;
    private static final long SNOOZE_MS = 3L * 24L * 60L * 60L * 1000L;

    private UpdateChecker() {}

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Newer version than the installed one, or null. */
    static String available(Context c) {
        String latest = sp(c).getString(K_LATEST, null);
        return latest != null && compare(latest, FpsApplier.appVersion(c)) > 0 ? latest : null;
    }

    static String downloadUrl(Context c) {
        return sp(c).getString(K_URL, DEFAULT_DOWNLOAD);
    }

    /** Release notes lines (may be empty). */
    static String[] notes(Context c) {
        String n = sp(c).getString(K_NOTES, "");
        return n.isEmpty() ? new String[0] : n.split("\n");
    }

    /** True the first time it's called for a given version (the one-time sheet). */
    static boolean shouldPrompt(Context c, String version) {
        return !version.equals(sp(c).getString(K_PROMPTED, null));
    }

    static void markPrompted(Context c, String version) {
        sp(c).edit().putString(K_PROMPTED, version).apply();
    }

    static boolean isSnoozed(Context c) {
        return System.currentTimeMillis() < sp(c).getLong(K_SNOOZE, 0L);
    }

    static void snooze(Context c) {
        sp(c).edit().putLong(K_SNOOZE, System.currentTimeMillis() + SNOOZE_MS).apply();
    }

    /** Checks if due (else uses the cache) and runs {@code done} on the UI thread either way. */
    static void checkAsync(Context ctx, Runnable done) {
        Context app = ctx.getApplicationContext();
        Handler main = new Handler(Looper.getMainLooper());
        if (System.currentTimeMillis() - sp(app).getLong(K_LAST, 0L) < INTERVAL_MS) {
            main.post(done);
            return;
        }
        new Thread(() -> {
            boolean ok = fetchGithub(app);
            if (ok) sp(app).edit().putLong(K_LAST, System.currentTimeMillis()).apply();
            main.post(done);
        }).start();
    }

    private static boolean fetchGithub(Context c) {
        try {
            JSONObject j = new JSONObject(get(GITHUB_URL, c));
            String v = j.getString("tag_name").replaceFirst("^v", "");
            String url = j.optString("html_url", DEFAULT_DOWNLOAD);
            JSONArray assets = j.optJSONArray("assets");
            if (assets != null) {
                String fallbackApk = null;
                for (int i = 0; i < assets.length(); i++) {
                    JSONObject a = assets.getJSONObject(i);
                    String name = a.optString("name", "");
                    String dl = a.optString("browser_download_url", "");
                    if ("ZX-Hyper.apk".equals(name) && dl.startsWith("https://")) {
                        url = dl;
                        break;
                    }
                    if (fallbackApk == null && name.endsWith(".apk") && dl.startsWith("https://")) {
                        fallbackApk = dl;
                    }
                }
                if (url.equals(j.optString("html_url", DEFAULT_DOWNLOAD)) && fallbackApk != null) {
                    url = fallbackApk;
                }
            }
            save(c, v, url, parseNotes(j.optString("body", "")));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static String parseNotes(String body) {
        if (body == null || body.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        boolean inCode = false;
        int count = 0;
        for (String raw : body.split("\\r?\\n")) {
            String line = raw.trim();
            if (line.startsWith("```")) { inCode = !inCode; continue; }
            if (inCode || line.isEmpty()) continue;
            if (line.startsWith("### SHA-256") || line.startsWith("### Credits")) break;
            if (line.startsWith("- ") || line.startsWith("* ")) {
                String item = line.substring(2).replace("**", "").trim();
                if (!item.isEmpty()) {
                    if (sb.length() > 0) sb.append('\n');
                    sb.append(item);
                    if (++count >= 6) break;
                }
            }
        }
        return sb.toString();
    }

    private static void save(Context c, String v, String url, String notes) {
        if (!url.startsWith("https://")) url = DEFAULT_DOWNLOAD;
        sp(c).edit().putString(K_LATEST, v).putString(K_URL, url).putString(K_NOTES, notes).apply();
    }

    private static String get(String u, Context c) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(u).openConnection();
        try {
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            conn.setRequestProperty("User-Agent", "ZX-Hyper/" + FpsApplier.appVersion(c));
            conn.setRequestProperty("Accept", "application/vnd.github+json");
            if (conn.getResponseCode() != 200) throw new RuntimeException("HTTP " + conn.getResponseCode());
            try (InputStream in = conn.getInputStream()) {
                ByteArrayOutputStream bo = new ByteArrayOutputStream();
                byte[] buf = new byte[4096];
                int n;
                while ((n = in.read(buf)) > 0) bo.write(buf, 0, n);
                return bo.toString("UTF-8");
            }
        } finally {
            conn.disconnect();
        }
    }

    static int compare(String a, String b) {
        String[] pa = a.split("\\.");
        String[] pb = b.split("\\.");
        for (int i = 0; i < Math.max(pa.length, pb.length); i++) {
            int va = i < pa.length ? num(pa[i]) : 0;
            int vb = i < pb.length ? num(pb[i]) : 0;
            if (va != vb) return Integer.compare(va, vb);
        }
        return 0;
    }

    private static int num(String s) {
        // First run of digits only ("v5" -> 5, "0-rc1" -> 0); empty or oversized -> 0.
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\d+").matcher(s);
        if (!m.find()) return 0;
        try {
            return Integer.parseInt(m.group());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
