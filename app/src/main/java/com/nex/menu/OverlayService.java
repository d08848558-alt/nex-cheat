package com.nex.menu;

import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.os.IBinder;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class OverlayService extends Service {
    private WindowManager windowManager;
    private TextView bubble;
    private LinearLayout panel;
    private LinearLayout content;
    private SharedPreferences prefs;
    private String currentTab = "ESP";

    private final int BG = Color.rgb(16, 16, 18);
    private final int RED = Color.rgb(205, 35, 45);
    private final int WHITE = Color.WHITE;
    private final int GREY = Color.rgb(155, 155, 160);

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        prefs = getSharedPreferences("nex_demo_settings", MODE_PRIVATE);
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);

        bubble = new TextView(this);
        bubble.setText("N");
        bubble.setTextColor(WHITE);
        bubble.setTextSize(22);
        bubble.setTypeface(Typeface.DEFAULT_BOLD);
        bubble.setGravity(Gravity.CENTER);
        bubble.setBackgroundColor(RED);

        WindowManager.LayoutParams bubbleParams = new WindowManager.LayoutParams(
                dp(54), dp(54),
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        bubbleParams.gravity = Gravity.TOP | Gravity.START;
        bubbleParams.x = dp(18);
        bubbleParams.y = dp(150);

        windowManager.addView(bubble, bubbleParams);
        bubble.setOnClickListener(v -> openPanel());
    }

    private void openPanel() {
        if (panel != null) return;

        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(16), dp(14), dp(16), dp(14));
        panel.setBackgroundColor(BG);

        TextView heading = new TextView(this);
        heading.setText("NEX MENU");
        heading.setTextColor(WHITE);
        heading.setTextSize(23);
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        panel.addView(heading);

        TextView caption = new TextView(this);
        caption.setText("DEMO INTERFACE  •  SETTINGS PREVIEW");
        caption.setTextColor(RED);
        caption.setTextSize(10);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
        cp.setMargins(0, dp(3), 0, dp(12));
        panel.addView(caption, cp);

        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        addTab(tabs, "ESP");
        addTab(tabs, "AIM");
        addTab(tabs, "MISC");
        panel.addView(tabs);

        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, dp(8), 0, dp(4));
        scroll.addView(content);
        panel.addView(scroll, new LinearLayout.LayoutParams(-1, dp(270)));

        Button close = new Button(this);
        close.setText("СВЕРНУТЬ");
        panel.addView(close);
        close.setOnClickListener(v -> closePanel());

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                dp(300), WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.CENTER;
        windowManager.addView(panel, params);
        showTab(currentTab);
    }

    private void addTab(LinearLayout tabs, String name) {
        Button tab = new Button(this);
        tab.setText(name);
        tab.setTextSize(12);
        tab.setAllCaps(false);
        tab.setTextColor(WHITE);
        tab.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                name.equals(currentTab) ? RED : Color.rgb(45, 45, 48)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(42), 1);
        lp.setMargins(dp(2), 0, dp(2), 0);
        tabs.addView(tab, lp);
        tab.setOnClickListener(v -> {
            currentTab = name;
            for (int i = 0; i < tabs.getChildCount(); i++) {
                Button b = (Button) tabs.getChildAt(i);
                b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                        b.getText().toString().equals(name) ? RED : Color.rgb(45, 45, 48)));
            }
            showTab(name);
        });
    }

    private void showTab(String name) {
        if (content == null) return;
        content.removeAllViews();
        if ("ESP".equals(name)) {
            addToggle("ESP preview", "esp_preview");
            addToggle("Skeleton preview", "skeleton_preview");
            addToggle("Box preview", "box_preview");
        } else if ("AIM".equals(name)) {
            addToggle("Aim circle preview", "aim_circle");
            addToggle("Crosshair preview", "crosshair");
            addToggle("Aim marker preview", "aim_marker");
        } else {
            addToggle("Show FPS counter", "fps_counter");
            addToggle("Compact mode", "compact_mode");
            addToggle("Show status label", "status_label");
        }
    }

    private void addToggle(String title, String key) {
        Switch toggle = new Switch(this);
        toggle.setText(title);
        toggle.setTextColor(WHITE);
        toggle.setTextSize(13);
        toggle.setPadding(dp(4), dp(7), dp(4), dp(7));
        toggle.setChecked(prefs.getBoolean(key, false));
        toggle.setOnCheckedChangeListener((button, checked) -> {
            prefs.edit().putBoolean(key, checked).apply();
            Toast.makeText(this, checked ? "Демо включено" : "Демо выключено",
                    Toast.LENGTH_SHORT).show();
        });
        content.addView(toggle, new LinearLayout.LayoutParams(-1, -2));
    }

    private void closePanel() {
        if (panel != null) {
            windowManager.removeView(panel);
            panel = null;
            content = null;
        }
    }

    @Override
    public void onDestroy() {
        closePanel();
        if (bubble != null) {
            windowManager.removeView(bubble);
            bubble = null;
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}