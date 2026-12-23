package com.supra.dive;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(60, 60, 60, 60);
        layout.setBackgroundColor(0xFF0B0B12);

        TextView title = new TextView(this);
        title.setText("SupraDive");
        title.setTextSize(42);
        title.setTextColor(0xFFFFFFFF);
        title.setGravity(Gravity.CENTER);

        TextView subtitle = new TextView(this);
        subtitle.setText("Talk. It clicks.");
        subtitle.setTextSize(18);
        subtitle.setTextColor(0xFF9A9AB0);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 20, 0, 80);

        Button button = new Button(this);
        button.setText("START");
        button.setTextSize(22);
        button.setOnClickListener(v ->
            Toast.makeText(this, "SupraDive is alive", Toast.LENGTH_LONG).show()
        );

        layout.addView(title);
        layout.addView(subtitle);
        layout.addView(button);

        setContentView(layout);
    }
}
