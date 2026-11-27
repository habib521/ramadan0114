package com.efar.autoreward;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Path;
import android.graphics.Rect;
import android.os.Build;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

public class RewardAccessibilityService extends AccessibilityService {

    private boolean isEnabled = true;
    private long lastActionTime = 0L;
    private static final long COOLDOWN_MS = 800L;

    private final BroadcastReceiver toggleReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (MainActivity.ACTION_TOGGLE_SERVICE.equals(intent.getAction())) {
                isEnabled = intent.getBooleanExtra(MainActivity.EXTRA_ENABLED, true);
            }
        }
    };

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        IntentFilter filter = new IntentFilter(MainActivity.ACTION_TOGGLE_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(toggleReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(toggleReceiver, filter);
        }
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (!isEnabled) return;

        long now = System.currentTimeMillis();
        if (now - lastActionTime < COOLDOWN_MS) return;

        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;

        if (RewardDetector.containsTargetReward(root)) {
            AccessibilityNodeInfo okButton = RewardDetector.findOkNode(root);
            if (okButton != null) {
                Rect bounds = new Rect();
                okButton.getBoundsInScreen(bounds);
                if (!bounds.isEmpty()) {
                    lastActionTime = now;
                    performTap(bounds.centerX(), bounds.centerY());
                }
            }
        }
    }

    private void performTap(float x, float y) {
        Path path = new Path();
        path.moveTo(x, y);

        GestureDescription.StrokeDescription stroke =
                new GestureDescription.StrokeDescription(path, 0L, 120L);
        GestureDescription.Builder builder = new GestureDescription.Builder();
        builder.addStroke(stroke);

        dispatchGesture(builder.build(), null, null);
    }

    @Override
    public void onInterrupt() {
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        try {
            unregisterReceiver(toggleReceiver);
        } catch (IllegalArgumentException ignored) {
        }
    }
}
