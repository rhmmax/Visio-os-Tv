package tv.visionos.launcher;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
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
    private static final int BG = Color.rgb(8, 11, 21);
    private static final int PANEL = Color.rgb(24, 31, 49);
    private static final int PANEL_FOCUS = Color.rgb(55, 72, 120);
    private static final int ACCENT = Color.rgb(125, 145, 255);
    private static final int MUTED = Color.rgb(166, 178, 207);
    private LinearLayout root;
    private boolean english = false;
    private TextView languageButton;

    private static class TvApp {
        final ApplicationInfo info;
        final String label;
        final Intent launch;
        TvApp(ApplicationInfo info, String label, Intent launch) {
            this.info = info;
            this.label = label;
            this.launch = launch;
        }
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN |
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        buildScreen();
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView text(String value, int size, int color, boolean bold) {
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
        return null;
    }

    private void addGap(LinearLayout parent, int height) {
        parent.addView(new View(this), new LinearLayout.LayoutParams(1, dp(height)));
    }

    private List<TvApp> loadApps() {
        List<TvApp> apps = new ArrayList<>();
        PackageManager pm = getPackageManager();
        List<ApplicationInfo> installed = pm.getInstalledApplications(PackageManager.GET_META_DATA);
        for (ApplicationInfo info : installed) {
            if (info.packageName.equals(getPackageName())) continue;
            Intent launch = pm.getLeanbackLaunchIntentForPackage(info.packageName);
            if (launch == null) launch = pm.getLaunchIntentForPackage(info.packageName);
            if (launch != null) {
                String label = pm.getApplicationLabel(info).toString();
                apps.add(new TvApp(info, label, launch));
            }
        }
        Collections.sort(apps, new Comparator<TvApp>() {
            @Override public int compare(TvApp a, TvApp b) {
                return a.label.compareToIgnoreCase(b.label);
            }
        });
        return apps;
    }

    private void buildScreen() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(38), dp(22), dp(38), dp(20));
        root.setBackground(new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(20, 29, 57), BG, Color.rgb(6, 8, 15)}));

        ScrollView page = new ScrollView(this);
        page.setFillViewport(true);
        page.setClipToPadding(false);
        page.addView(root);
        setContentView(page);

        buildHeader();
        addGap(root, 20);
        buildHero();
        addGap(root, 18);
        buildAppsSection();
        addGap(root, 12);

        TextView footer = text(
            english ? "Use the directional pad to move • OK to open • MENU to refresh" :
            "استخدم الأسهم للتنقل • OK للفتح • MENU للتحديث",
            12, 0xFF8794B5, false);
        footer.setGravity(Gravity.CENTER);
        root.addView(footer, new LinearLayout.LayoutParams(-1, dp(34)));
    }

    private void buildHeader() {
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setOrientation(LinearLayout.HORIZONTAL);

        TextView brand = text("VISION  OS", 24, Color.WHITE, true);
        brand.setLetterSpacing(0.08f);
        header.addView(brand, new LinearLayout.LayoutParams(0, dp(46), 1));

        TextView time = text(new SimpleDateFormat("h:mm a", Locale.getDefault()).format(new Date()),
            17, MUTED, true);
        time.setGravity(Gravity.CENTER);
        header.addView(time, new LinearLayout.LayoutParams(dp(110), dp(46)));

        languageButton = text(english ? "العربية" : "ENGLISH", 13, Color.WHITE, true);
        languageButton.setGravity(Gravity.CENTER);
        languageButton.setPadding(dp(14), 0, dp(14), 0);
        languageButton.setBackground(shape(PANEL, 14));
        languageButton.setFocusable(true);
        languageButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                english = !english;
                buildScreen();
            }
        });
        focusStyle(languageButton, PANEL, PANEL_FOCUS);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(116), dp(42));
        lp.leftMargin = dp(10);
        header.addView(languageButton, lp);
        root.addView(header, new LinearLayout.LayoutParams(-1, dp(48)));
    }

    private void buildHero() {
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setGravity(Gravity.CENTER_VERTICAL);
        hero.setPadding(dp(28), dp(18), dp(28), dp(18));
        hero.setBackground(new GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            new int[]{Color.rgb(49, 65, 117), Color.rgb(28, 38, 70), Color.rgb(21, 28, 48)}));
        hero.setFocusable(true);
        hero.setFocusableInTouchMode(true);

        TextView eyebrow = text("VISION OS TV", 12, 0xFFB9C8FF, true);
        hero.addView(eyebrow, new LinearLayout.LayoutParams(-1, dp(24)));

        TextView title = text(
            english ? "Your entertainment, beautifully simple" : "ترفيهك.. بتجربة أبسط وأجمل",
            25, Color.WHITE, true);
        hero.addView(title, new LinearLayout.LayoutParams(-1, dp(42)));

        TextView description = text(
            english ? "All your installed TV apps in one place." : "كل تطبيقات التلفزيون المثبتة في مكان واحد.",
            15, 0xFFD1D9EF, false);
        hero.addView(description, new LinearLayout.LayoutParams(-1, dp(30)));

        focusStyle(hero, Color.rgb(35, 47, 82), Color.rgb(65, 82, 137));
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, dp(126));
        root.addView(hero, hp);
    }

    private void buildAppsSection() {
        LinearLayout sectionHeader = new LinearLayout(this);
        sectionHeader.setGravity(Gravity.CENTER_VERTICAL);
        TextView heading = text(english ? "YOUR APPS" : "تطبيقاتك", 20, Color.WHITE, true);
        sectionHeader.addView(heading, new LinearLayout.LayoutParams(0, dp(42), 1));

        TextView hint = text(english ? "Select an app to launch" : "اختر تطبيقاً لفتحه", 12, MUTED, false);
        hint.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
        sectionHeader.addView(hint, new LinearLayout.LayoutParams(-2, dp(42)));
        root.addView(sectionHeader);

        List<TvApp> apps = loadApps();
        if (apps.isEmpty()) {
            TextView empty = text(
                english ? "No launchable apps were found." : "لم يتم العثور على تطبيقات قابلة للتشغيل.",
                16, MUTED, false);
            empty.setPadding(dp(8), 0, dp(8), 0);
            root.addView(empty, new LinearLayout.LayoutParams(-1, dp(72)));
            return;
        }

        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        float density = getResources().getDisplayMetrics().density;
        int widthDp = (int) (screenWidth / density);
        int columns = widthDp >= 1000 ? 5 : (widthDp >= 650 ? 4 : 3);

        LinearLayout row = null;
        for (int i = 0; i < apps.size(); i++) {
            if (i % columns == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                root.addView(row, new LinearLayout.LayoutParams(-1, dp(116)));
            }
            final TvApp app = apps.get(i);
            LinearLayout card = createAppCard(app);
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(0, dp(102), 1);
            cp.setMargins(dp(5), dp(5), dp(5), dp(7));
            row.addView(card, cp);
        }
    }

    private LinearLayout createAppCard(final TvApp app) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding(dp(8), dp(8), dp(8), dp(7));
        card.setBackground(shape(PANEL, 16));
        card.setFocusable(true);
        card.setFocusableInTouchMode(true);
        card.setContentDescription(app.label);

        ImageView icon = new ImageView(this);
        try {
            Drawable drawable = getPackageManager().getApplicationIcon(app.info);
            icon.setImageDrawable(drawable);
        } catch (PackageManager.NameNotFoundException ignored) {
            icon.setImageDrawable(shape(ACCENT, 12));
        }
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        card.addView(icon, new LinearLayout.LayoutParams(dp(42), dp(42)));

        TextView name = text(app.label, 13, Color.WHITE, true);
        name.setGravity(Gravity.CENTER);
        name.setMaxLines(1);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(-1, dp(28));
        np.topMargin = dp(5);
        card.addView(name, np);

        card.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    startActivity(app.launch);
                } catch (Exception ignored) {
                }
            }
        });
        focusStyle(card, PANEL, PANEL_FOCUS);
        return card;
    }

    private void focusStyle(final View view, final int normal, final int focused) {
        view.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override public void onFocusChange(View v, boolean hasFocus) {
                v.setBackground(shape(hasFocus ? focused : normal, 16));
                if (hasFocus) {
                    v.setScaleX(1.025f);
                    v.setScaleY(1.025f);
                } else {
                    v.setScaleX(1.0f);
                    v.setScaleY(1.0f);
                }
            }
        });
    }

    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_MENU) {
            buildScreen();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }
}
