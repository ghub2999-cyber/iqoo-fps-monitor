package com.iqoo.fpsmonitor;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.view.Gravity;
import android.view.WindowManager;
import android.view.View;
import android.view.MotionEvent;
import android.widget.TextView;

public class FpsOverlayService extends Service {

    private WindowManager windowManager;
    private TextView indicator;
    private Handler handler;
    private Runnable updater;

    @Override
    public void onCreate() {
        super.onCreate();

        windowManager = (WindowManager)
            getSystemService(WINDOW_SERVICE);

        handler = new Handler();

        indicator = new TextView(this);
        indicator.setTextColor(Color.GREEN);
        indicator.setTextSize(16);
        indicator.setPadding(18, 12, 18, 12);
        indicator.setBackgroundColor(Color.BLACK);
        indicator.setText("iQOO | Reading...");

        int type = Build.VERSION.SDK_INT >= 26
            ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            : WindowManager.LayoutParams.TYPE_PHONE;

        WindowManager.LayoutParams params =
            new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
            );

        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 30;
        params.y = 150;

        indicator.setOnTouchListener(new View.OnTouchListener() {
            private int startX, startY;
            private float touchX, touchY;

            @Override
            public boolean onTouch(View view, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        startX = params.x;
                        startY = params.y;
                        touchX = event.getRawX();
                        touchY = event.getRawY();
                        return true;

                    case MotionEvent.ACTION_MOVE:
                        params.x = startX +
                            (int)(event.getRawX() - touchX);
                        params.y = startY +
                            (int)(event.getRawY() - touchY);
                        windowManager.updateViewLayout(indicator, params);
                        return true;
                }
                return true;
            }
        });

        windowManager.addView(indicator, params);

        updater = new Runnable() {
            @Override
            public void run() {
                float hz = windowManager.getDefaultDisplay()
                    .getRefreshRate();

                indicator.setText(
                    String.format("iQOO | %.0f Hz", hz)
                );

                handler.postDelayed(this, 1000);
            }
        };

        handler.post(updater);
    }

    @Override
    public void onDestroy() {
        if (handler != null) {
            handler.removeCallbacks(updater);
        }

        if (indicator != null && windowManager != null) {
            windowManager.removeView(indicator);
        }

        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
