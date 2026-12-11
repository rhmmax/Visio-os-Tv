package tv.visionos.launcher;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int BG = Color.rgb(7, 10, 20);
    private static final int PANEL = Color.rgb(20, 28, 47);
    private static final int PANEL_FOCUS = Color.rgb(54, 76, 130);
    private static final int ACCENT = Color.rgb(111, 145, 255);
    private LinearLayout appGrid;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        buildScreen();
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView label(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setIncludeFontPadding(true);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private LinearLayout.Layout(int width, int height) {
        return new LinearLayout.LayoutParams(width < 0 ? width : dp(width),
            height < 0 ? height : dp(height));
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(42), dp(24), dp(42), dp(20));
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(20, 31, 61), BG, Color.rgb(5, 7, 13)}));
        setContentView(root);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView brand = label("VISION  OS", 25, Color.WHITE, true);
        top.addView(brand, new LinearLayout.LayoutParams(0, dp(48), 1));
        TextView clock = label(new SimpleDateFormat("EEE  •  h:mm a", Locale.getDefault()).format(new Date()),
            15, 0xFFB7C2E2, false);
        clock.setGravity(Gravity.CENTER);
        top.addView(clock, Layout(-2, 48));
        root.addView(top, Layout(-1, 48));

        TextView subtitle = label("كل ترفيهك في مكان واحد", 16, 0xFFB8C4E4, false);
        root.addView(subtitle, Layout(-1, 32));

        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setGravity(Gravity.CENTER_VERTICAL);
        hero.setPadding(dp(28), dp(16), dp(28), dp(16));
        hero.setBackground(new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
            new int[]{0xFF293F72, 0xFF172744, 0xFF172039}));
        TextView heroTitle = label("مرحباً بك في Vision OS TV", 27, Color.WHITE, true);
        hero.addView(heroTitle, Layout(-1, 44));
        TextView heroText = label("واجهة تلفزيونك الجديدة — اختر تطبيقاً وابدأ المشاهدة", 15, 0xFFD0D9F0, false);
        hero.addView(heroText, Layout(-1, 32));
        LinearLayout.LayoutParams heroParams = Layout(-1, 116);
        heroParams.topMargin = dp(12);
        root.addView(hero, heroParams);

        LinearLayout section = new LinearLayout(this);
        section.setGravity(Gravity.CENTER_VERTICAL);
        TextView heading = label("تطبيقاتك", 21, Color.WHITE, true);
        section.addView(heading, new LinearLayout.LayoutParams(0, dp(52), 1));
        TextView count = label("اضغط OK للفتح", 13, 0xFF9BA9CC, false);
        section.addView(count, Layout(-2, 52));
        LinearLayout.LayoutParams sectionParams = Layout(-1, 54);
        sectionParams.topMargin = dp(8);
        root.addView(section, sectionParams);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        appGrid = new LinearLayout(this);
        appGrid.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(appGrid);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        populateApps();

        TextView footer = label("VISION OS  •  TV LAUNCHER", 11, 0xFF657394, false);
        footer.setGravity(Gravity.CENTER);
        root.addView(footer, Layout(-1, 28));
    }

    private Intent getAppIntent(PackageManager pm, ApplicationInfo app) {
        Intent intent = pm.getLaunchIntentForPackage(app.packageName);
        if (intent == null) {
            intent = pm.getLeanbackLaunchIntentForPackage(app.packageName);
        }
        return intent;
    }

    private void populateApps() {
        appGrid.removeAllViews();
        final PackageManager pm = getPackageManager();
        List<ApplicationInfo> apps = new ArrayList<>();
        for (ApplicationInfo app : pm.getInstalledApplications(PackageManager.GET_META_DATA)) {
            if (!app.packageName.equals(getPackageName()) && getAppIntent(pm, app) != null) {
                apps.add(app);
            }
        }
        Collections.sort(apps, new Comparator<ApplicationInfo>() {
            @Override public int compare(ApplicationInfo a, ApplicationInfo b) {
                return pm.getApplicationLabel(a).toString().compareToIgnoreCase(
                    pm.getApplicationLabel(b).toString());
            }
        });

        if (apps.isEmpty()) {
            TextView empty = label("لا توجد تطبيقات قابلة للتشغيل حالياً.", 17, 0xFFD5DDF0, false);
            appGrid.addView(empty, Layout(-1, 80));
            return;
        }

        final int columns = 5;
        LinearLayout row = null;
        for (int i = 0; i < apps.size(); i++) {
            if (i % columns == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                LinearLayout.LayoutParams rp = Layout(-1, 142);
                rp.bottomMargin = dp(10);
                appGrid.addView(row, rp);
            }
            final ApplicationInfo app = apps.get(i);
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER);
            card.setPadding(dp(8), dp(10), dp(8), dp(8));
            card.setBackground(rounded(PANEL, 17));
            card.setFocusable(true);
            card.setFocusableInTouchMode(true);
            card.setClickable(true);

            ImageView icon = new ImageView(this);
            try { icon.setImageDrawable(pm.getApplicationIcon(app)); }
            catch (Exception ignored) { }
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            card.addView(icon, Layout(54, 54));

            TextView name = label(pm.getApplicationLabel(app).toString(), 14, Color.WHITE, true);
            name.setGravity(Gravity.CENTER);
            name.setMaxLines(2);
            name.setPadding(dp(2), dp(7), dp(2), 0);
            card.addView(name, Layout(-1, 42));

            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0, dp(130), 1);
            cp.setMargins(dp(5), dp(4), dp(5), dp(4));
            row.addView(card, cp);

            card.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Intent launch = getAppIntent(getPackageManager(), app);
                    if (launch != null) {
                        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(launch);
                    }
                }
            });
            card.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                @Override public void onFocusChange(View v, boolean focused) {
                    v.setBackground(rounded(focused ? PANEL_FOCUS : PANEL, 17));
                    v.animate().scaleX(focused ? 1.055f : 1f)
                        .scaleY(focused ? 1.055f : 1f).setDuration(120).start();
                }
            });
            if (i == 0) card.requestFocus();
        }

        int remainder = apps.size() % columns;
        if (remainder != 0 && row != null) {
            for (int i = remainder; i < columns; i++) {
                View spacer = new View(this);
                row.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1));
            }
        }
    }

    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_MENU) {
            buildScreen();
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_HOME) return true;
        return super.onKeyDown(keyCode, event);
    }

    @Override protected void onResume() {
        super.onResume();
        if (appGrid != null) populateApps();
    }
}
