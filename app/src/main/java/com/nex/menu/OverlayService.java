package com.nex.menu;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class OverlayService extends Service {
    private WindowManager windowManager;
    private TextView bubble;
    private LinearLayout panel;

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);

        bubble = new TextView(this);
        bubble.setText("N");
        bubble.setTextColor(Color.WHITE);
        bubble.setTextSize(22);
        bubble.setGravity(Gravity.CENTER);
        bubble.setBackgroundColor(Color.rgb(190, 25, 35));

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
        panel.setPadding(dp(18), dp(16), dp(18), dp(16));
        panel.setBackgroundColor(Color.rgb(18, 18, 18));

        TextView heading = new TextView(this);
        heading.setText("NEX MENU");
        heading.setTextColor(Color.WHITE);
        heading.setTextSize(23);
        panel.addView(heading);

        TextView caption = new TextView(this);
        caption.setText("DEMO INTERFACE");
        caption.setTextColor(Color.rgb(220, 65, 65));
        caption.setTextSize(11);
        panel.addView(caption);

        addSection("ESP");
        addToggle("ESP preview");
        addToggle("Skeleton preview");
        addToggle("Box preview");

        addSection("AIM");
        addToggle("Aim circle preview");
        addToggle("Crosshair preview");

        addSection("MISC");
        addToggle("Show FPS counter");
        addToggle("Compact mode");

        Button close = new Button(this);
        close.setText("ЗАКРЫТЬ");
        panel.addView(close);
        close.setOnClickListener(v -> closePanel());

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                dp(290), WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.CENTER;
        windowManager.addView(panel, params);
    }

    private void addSection(String name) {
        TextView label = new TextView(this);
        label.setText(name);
        label.setTextColor(Color.rgb(230, 65, 65));
        label.setTextSize(14);
        label.setPadding(0, dp(12), 0, dp(3));
        panel.addView(label);
    }

    private void addToggle(String name) {
        android.widget.Switch toggle = new android.widget.Switch(this);
        toggle.setText(name);
        toggle.setTextColor(Color.WHITE);
        toggle.setTextSize(13);
        toggle.setPadding(0, dp(3), 0, dp(3));
        toggle.setOnCheckedChangeListener((button, checked) ->
                Toast.makeText(this, checked ? "Демо включено" : "Демо выключено",
                        Toast.LENGTH_SHORT).show());
        panel.addView(toggle);
    }

    private void closePanel() {
        if (panel != null) {
            windowManager.removeView(panel);
            panel = null;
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