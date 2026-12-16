package com.gamebooster.receiver;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    TextView status;
    Button allow, reject;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(25, 25, 25, 25);
        layout.setBackgroundColor(Color.rgb(15, 20, 35));

        TextView title = new TextView(this);
        title.setText("WiFi Remote Receiver");
        title.setTextSize(25);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);

        status = new TextView(this);
        status.setText("Receiver Ready\nNo device connected");
        status.setTextSize(18);
        status.setTextColor(Color.GREEN);
        status.setGravity(Gravity.CENTER);

        allow = new Button(this);
        allow.setText("ALLOW CONNECTION");

        reject = new Button(this);
        reject.setText("REJECT / DISCONNECT");

        allow.setOnClickListener(v ->
            status.setText("Connection approved locally.\nNetwork pairing not implemented yet.")
        );

        reject.setOnClickListener(v ->
            status.setText("Connection rejected.\nNo device connected.")
        );

        layout.addView(title);
        layout.addView(status);
        layout.addView(allow);
        layout.addView(reject);

        setContentView(layout);
    }
}
