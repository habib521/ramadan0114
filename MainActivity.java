package com.efar.autoreward;

import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    public static final String ACTION_TOGGLE_SERVICE = "com.efar.autoreward.ACTION_TOGGLE_SERVICE";
    public static final String EXTRA_ENABLED = "extra_enabled";

    private boolean isServiceActive = true;
    private TextView statusText;
    private Button toggleButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        statusText = findViewById(R.id.statusText);
        toggleButton = findViewById(R.id.toggleButton);
        Button settingsButton = findViewById(R.id.settingsButton);

        updateUi();

        toggleButton.setOnClickListener(v -> {
            isServiceActive = !isServiceActive;
            Intent intent = new Intent(ACTION_TOGGLE_SERVICE);
            intent.putExtra(EXTRA_ENABLED, isServiceActive);
            sendBroadcast(intent);
            updateUi();
        });

        settingsButton.setOnClickListener(v -> {
            Intent intent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
            startActivity(intent);
        });
    }

    private void updateUi() {
        if (isServiceActive) {
            statusText.setText("الحالة: مفعّل (يبحث عن 3,000 أو 5,000)");
            toggleButton.setText("إيقاف الخدمة");
        } else {
            statusText.setText("الحالة: متوقف");
            toggleButton.setText("تشغيل الخدمة");
        }
    }
}
