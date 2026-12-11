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
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(8, 12, 24);
    private final int panel = Color.rgb(22, 29, 48);
    private final int accent = Color.rgb(105, 120, 255);
    private LinearLayout root;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        buildScreen();
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private void buildScreen() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(42, 28, 42, 24);
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(17, 25, 52), bg, Color.rgb(7, 9, 17)}));
        setContentView(root);

        TextView brand = text("VISION  OS", 25, Color.WHITE, true);
        root.addView(brand, new LinearLayout.LayoutParams(-1, 48));

        TextView subtitle = text("مساحة ترفيهك، بتصميم أبسط", 17, 0xFFB9C3E2, false);
        root.addView(subtitle, new LinearLayout.LayoutParams(-1, 38));

        TextView featured = text("مرحباً بك في Vision OS TV", 27, Color.WHITE, true);
        featured.setPadding(24, 0, 24, 0);
        featured.setBackground(shape(0xFF28365F, 22));
        LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(-1, 112);
        fp.topMargin = 14;
        root.addView(featured, fp);

        TextView heading = text("تطبيقاتك", 20, Color.WHITE, true);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, 52);
        hp.topMargin = 14;
        root.addView(heading, hp);

        ScrollView scroll = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        List<ApplicationInfo> apps = new ArrayList<>();
        PackageManager pm = getPackageManager();
        for (ApplicationInfo app : pm.getInstalledApplications(PackageManager.GET_META_DATA)) {
            Intent launch = pm.getLaunchIntentForPackage(app.packageName);
            if (launch != null && !app.packageName.equals(getPackageName())) apps.add(app);
        }
        Collections.sort(apps, new Comparator<ApplicationInfo>() {
            @Override public int compare(ApplicationInfo a, ApplicationInfo b) {
                return pm.getApplicationLabel(a).toString().compareToIgnoreCase(pm.getApplicationLabel(b).toString());
            }
        });

        if (apps.isEmpty()) {
            TextView empty = text("لم يتم العثور على تطبيقات قابلة للتشغيل.", 17, 0xFFD5D9E8, false);
            list.addView(empty, new LinearLayout.LayoutParams(-1, 70));
        } else {
            for (final ApplicationInfo app : apps) {
                LinearLayout card = new LinearLayout(this);
                card.setGravity(Gravity.CENTER_VERTICAL);
                card.setPadding(18, 8, 18, 8);
                card.setBackground(shape(panel, 16));
                card.setFocusable(true);
                card.setFocusableInTouchMode(true);
                TextView icon = text("●", 22, accent, true);
                card.addView(icon, new LinearLayout.LayoutParams(48, 54));
                TextView name = text(pm.getApplicationLabel(app).toString(), 18, Color.WHITE, true);
                card.addView(name, new LinearLayout.LayoutParams(0, 54, 1));
                LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, 66);
                cp.bottomMargin = 10;
                list.addView(card, cp);
                card.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        Intent launch = getPackageManager().getLaunchIntentForPackage(app.packageName);
                        if (launch != null) startActivity(launch);
                    }
                });
                card.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                    @Override public void onFocusChange(View v, boolean focused) {
                        v.setBackground(shape(focused ? accent : panel, 16));
                    }
                });
            }
            list.getChildAt(0).requestFocus();
        }

        TextView footer = text("استخدم أزرار الاتجاهات للتنقل وزر OK للفتح", 13, 0xFF8994B4, false);
        root.addView(footer, new LinearLayout.LayoutParams(-1, 34));
    }

    @Override public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_MENU) {
            buildScreen();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }
}
