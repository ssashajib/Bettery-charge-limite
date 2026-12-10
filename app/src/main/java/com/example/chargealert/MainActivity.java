package com.example.chargealert;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        SharedPreferences sp = getSharedPreferences("p", MODE_PRIVATE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(48, 96, 48, 48);

        TextView title = new TextView(this);
        title.setText("Charge limit alert");
        title.setTextSize(24);

        RadioGroup rg = new RadioGroup(this);
        RadioButton r60 = new RadioButton(this);
        r60.setText("60%"); r60.setId(60);
        RadioButton r80 = new RadioButton(this);
        r80.setText("80%"); r80.setId(80);
        rg.addView(r60); rg.addView(r80);
        rg.check(sp.getInt("limit", 80));

        Button start = new Button(this);
        start.setText("Start");
        Button stop = new Button(this);
        stop.setText("Stop");

        start.setOnClickListener(v -> {
            sp.edit().putInt("limit", rg.getCheckedRadioButtonId()).apply();
            startForegroundService(new Intent(this, ChargeService.class));
            Toast.makeText(this, "Alert chalu", Toast.LENGTH_SHORT).show();
        });
        stop.setOnClickListener(v -> {
            stopService(new Intent(this, ChargeService.class));
            Toast.makeText(this, "Alert bondho", Toast.LENGTH_SHORT).show();
        });

        root.addView(title); root.addView(rg); root.addView(start); root.addView(stop);
        setContentView(root);
    }
}
