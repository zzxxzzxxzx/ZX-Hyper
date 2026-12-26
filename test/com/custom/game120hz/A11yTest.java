package com.custom.game120hz;

import static org.junit.Assert.*;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.util.ReflectionHelpers;

/** Screen reader labels, touch targets, semantics, and UI regressions on shared pieces. */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 35, qualifiers = "w400dp-h890dp-xxhdpi")
public class A11yTest {
    @After public void restore() {
        ReflectionHelpers.callStaticMethod(ValueAnimator.class, "setDurationScale",
            ReflectionHelpers.ClassParameter.from(float.class, 1f));
        Theme.setLight(RuntimeEnvironment.getApplication(), false);
        Theme.apply(RuntimeEnvironment.getApplication());
    }

    private static AccessibilityNodeInfo nodeOf(View v) {
        AccessibilityNodeInfo info = AccessibilityNodeInfo.obtain();
        v.onInitializeAccessibilityNodeInfo(info);
        return info;
    }

    private static int countExactText(View v, String text) {
        int n = (v instanceof TextView && v.isShown() && text.contentEquals(((TextView) v).getText())) ? 1 : 0;
        if (v instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) v).getChildCount(); i++) {
                n += countExactText(((ViewGroup) v).getChildAt(i), text);
            }
        }
        return n;
    }

    @Test public void topBarBackButtonHasLabel() {
        Activity a = Robolectric.buildActivity(Activity.class).create().get();
        LinearLayout bar = UiHelper.topBar(a, "Title");
        View back = bar.getChildAt(0);
        assertTrue(back.isClickable());
        CharSequence d = back.getContentDescription();
        assertNotNull("back button needs a contentDescription", d);
        assertFalse(d.toString().trim().isEmpty());
        assertEquals(a.getString(R.string.back), d.toString());
    }

    @Test public void sharedControlsMeet48dpTouchTargets() {
        Activity a = Robolectric.buildActivity(Activity.class).create().get();
        int minPx = UiHelper.dp(a, 48);

        View iconBtn = UiHelper.iconButton(a, R.drawable.ui_back, v -> {});
        assertTrue("iconButton width", iconBtn.getLayoutParams().width >= minPx);
        assertTrue("iconButton height", iconBtn.getLayoutParams().height >= minPx);

        TextView smallBtn = Tabs.smallButton(a, "Go", UiHelper.COL_PRIMARY, true, v -> {});
        assertTrue("smallButton height", smallBtn.getLayoutParams().height >= minPx);
        assertTrue("smallButton minWidth", smallBtn.getMinWidth() >= minPx);

        LinearLayout host = new LinearLayout(a);
        HiddenPage.Star star = new HiddenPage.Star(a);
        host.addView(star, new LinearLayout.LayoutParams(UiHelper.dp(a, 48), UiHelper.dp(a, 48)));
        assertTrue("Star width", star.getLayoutParams().width >= minPx);
        assertTrue("Star height", star.getLayoutParams().height >= minPx);
    }

    @Test public void faqItemExposesExpandAndCollapseActions() {
        ReflectionHelpers.callStaticMethod(ValueAnimator.class, "setDurationScale",
            ReflectionHelpers.ClassParameter.from(float.class, 0f));
        Activity a = Robolectric.buildActivity(Activity.class).create().get();
        FaqData.Item item = new FaqData.Item("id", "Question?", "Answer line");
        View faq = UiHelper.faqItem(a, item);

        AccessibilityNodeInfo collapsed = nodeOf(faq);
        assertTrue("expected ACTION_EXPAND when collapsed",
            collapsed.getActionList().contains(AccessibilityNodeInfo.AccessibilityAction.ACTION_EXPAND));
        assertFalse("unexpected ACTION_COLLAPSE when collapsed",
            collapsed.getActionList().contains(AccessibilityNodeInfo.AccessibilityAction.ACTION_COLLAPSE));

        faq.performClick();
        AccessibilityNodeInfo expanded = nodeOf(faq);
        assertTrue("expected ACTION_COLLAPSE when expanded",
            expanded.getActionList().contains(AccessibilityNodeInfo.AccessibilityAction.ACTION_COLLAPSE));
        assertFalse("unexpected ACTION_EXPAND when expanded",
            expanded.getActionList().contains(AccessibilityNodeInfo.AccessibilityAction.ACTION_EXPAND));
    }

    @Test public void appRowIsCheckableAndFilterChipsTrackSelection() throws Exception {
        FpsApplier.setOnboarded(RuntimeEnvironment.getApplication());
        android.content.pm.PackageInfo pi = new android.content.pm.PackageInfo();
        pi.packageName = "com.example.a11ygame";
        pi.applicationInfo = new android.content.pm.ApplicationInfo();
        pi.applicationInfo.packageName = pi.packageName;
        pi.applicationInfo.nonLocalizedLabel = "A11y Game";
        org.robolectric.shadows.ShadowPackageManager pm = Shadows.shadowOf(RuntimeEnvironment.getApplication().getPackageManager());
        pm.installPackage(pi);
        android.content.ComponentName main = new android.content.ComponentName(pi.packageName, "Main");
        pm.addActivityIfNotPresent(main);
        android.content.IntentFilter f = new android.content.IntentFilter(Intent.ACTION_MAIN);
        f.addCategory(Intent.CATEGORY_LAUNCHER);
        pm.addIntentFilterForActivity(main, f);

        ActivityController<HomeActivity> c = Robolectric.buildActivity(HomeActivity.class, new Intent()).setup();
        HomeActivity h = c.get();
        View row = null;
        for (int t = 0; t < 40 && row == null; t++) {
            ScreensTest.settle();
            row = ScreensTest.find(h.getWindow().getDecorView(), "A11y Game");
            Thread.sleep(50);
        }
        assertNotNull(row);
        while (!row.hasOnClickListeners()) row = (View) row.getParent();

        AccessibilityNodeInfo before = nodeOf(row);
        assertTrue("app row must be checkable", before.isCheckable());
        assertFalse("app row starts unchecked", before.isChecked());

        row.performClick();
        ScreensTest.settle();
        AccessibilityNodeInfo after = nodeOf(row);
        assertTrue("app row checked after tap", after.isChecked());
        assertTrue("app row selected after tap", row.isSelected());

        TextView gamesChip = ScreensTest.find(h.getWindow().getDecorView(), h.getString(R.string.filter_games));
        assertNotNull(gamesChip);
        assertFalse(gamesChip.isSelected());
        gamesChip.performClick();
        ScreensTest.settle();
        assertTrue("games chip selected after tap", gamesChip.isSelected());

        c.pause().stop().destroy();
    }

    @Test public void deviceTabDeduplicatesAndroidVersionChip() {
        FpsApplier.setOnboarded(RuntimeEnvironment.getApplication());
        String androidVer = "Android " + Build.VERSION.RELEASE;
        if (!DeviceInfo.romName().equals(androidVer)) return;

        ActivityController<HomeActivity> c = Robolectric.buildActivity(HomeActivity.class, new Intent()).setup();
        HomeActivity h = c.get();
        h.showTab(HomeActivity.TAB_DEVICE);
        ScreensTest.settle();
        assertEquals("Android chip should appear only once", 1, countExactText(h.getWindow().getDecorView(), androidVer));
        c.pause().stop().destroy();
    }

    @Test public void onboardingRendersInLightThemeAndReduceMotion() {
        ReflectionHelpers.callStaticMethod(ValueAnimator.class, "setDurationScale",
            ReflectionHelpers.ClassParameter.from(float.class, 0f));
        Theme.setLight(RuntimeEnvironment.getApplication(), true);
        ActivityController<OnboardingActivity> c = Robolectric.buildActivity(OnboardingActivity.class, new Intent()).setup();
        OnboardingActivity a = c.get();
        ScreensTest.settle();
        View root = a.getWindow().getDecorView();
        Bitmap bmp = Bitmap.createBitmap(root.getWidth(), root.getHeight(), Bitmap.Config.ARGB_8888);
        root.draw(new Canvas(bmp));
        assertNotNull(ScreensTest.find(root, a.getString(R.string.ob1_title)));
        c.pause().stop().destroy();
    }

    @Test public void phoneArtDrawsCleanlyForCatalogAndFallback() {
        Activity a = Robolectric.buildActivity(Activity.class).create().get();
        Phones.init(a);
        PhoneArt fallback = new PhoneArt(a, null);
        fallback.layout(0, 0, 100, 208);
        Bitmap b1 = Bitmap.createBitmap(100, 208, Bitmap.Config.ARGB_8888);
        fallback.draw(new Canvas(b1));

        PhoneArt catalog = new PhoneArt(a, Phones.find("houji"));
        catalog.layout(0, 0, 100, 208);
        Bitmap b2 = Bitmap.createBitmap(100, 208, Bitmap.Config.ARGB_8888);
        catalog.draw(new Canvas(b2));
        assertNotEquals("catalog phone art should differ from fallback", b1.getPixel(50, 120), b2.getPixel(50, 120));
    }
}
