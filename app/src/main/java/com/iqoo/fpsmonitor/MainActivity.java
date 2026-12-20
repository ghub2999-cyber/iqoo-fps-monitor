package com.iqoo.fpsmonitor;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;

public class MainActivity extends Activity {

    private TextView refreshText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(35, 55, 35, 35);
        layout.setBackgroundColor(Color.rgb(12, 18, 27));

        TextView title = new TextView(this);
        title.setText("iQOO FPS MONITOR");
        title.setTextSize(25);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        refreshText = new TextView(this);
        refreshText.setTextSize(42);
        refreshText.setTextColor(Color.rgb(80, 255, 150));
        refreshText.setGravity(Gravity.CENTER);
        refreshText.setPadding(0, 50, 0, 30);
        layout.addView(refreshText);

        TextView description = new TextView(this);
        description.setText("DISPLAY REFRESH RATE (Hz)\nNot actual game FPS");
        description.setTextColor(Color.LTGRAY);
        description.setTextSize(15);
        description.setGravity(Gravity.CENTER);
        layout.addView(description);

        Button permissionButton = new Button(this);
        permissionButton.setText("ALLOW FLOATING OVERLAY");
        layout.addView(permissionButton);

        permissionButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName())
            );
            startActivity(intent);
        });

        Button startButton = new Button(this);
        startButton.setText("START FLOATING INDICATOR");
        layout.addView(startButton);

        startButton.setOnClickListener(v -> {
            if (Settings.canDrawOverlays(this)) {
                startService(new Intent(this, FpsOverlayService.class));
            } else {
                permissionButton.performClick();
            }
        });

        Button stopButton = new Button(this);
        stopButton.setText("STOP INDICATOR");
        layout.addView(stopButton);

        stopButton.setOnClickListener(v -> {
            stopService(new Intent(this, FpsOverlayService.class));
        });

        setContentView(layout);
        updateRefreshRate();
    }

    private void updateRefreshRate() {
        float hz = getWindowManager()
            .getDefaultDisplay()
            .getRefreshRate();

        refreshText.setText(String.format("%.0f Hz", hz));
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (refreshText != null) {
            updateRefreshRate();
        }
    }
}
