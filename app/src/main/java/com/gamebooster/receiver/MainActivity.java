package com.gamebooster.receiver;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import org.json.JSONObject;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.OutputStream;

public class MainActivity extends Activity {

    EditText server, code;
    TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(1);
        layout.setPadding(25, 40, 25, 25);
        layout.setGravity(Gravity.CENTER);
        layout.setBackgroundColor(Color.rgb(15,20,35));

        TextView title = new TextView(this);
        title.setText("WiFi Remote Receiver");
        title.setTextSize(25);
        title.setTextColor(Color.WHITE);

        server = new EditText(this);
        server.setHint("Phone 1 IP e.g. 192.168.43.1");
        server.setSingleLine(true);

        code = new EditText(this);
        code.setHint("6 Digit Pairing Code");
        code.setInputType(2);
        code.setSingleLine(true);

        Button pair = new Button(this);
        pair.setText("REQUEST CONNECTION");

        status = new TextView(this);
        status.setText("Not Connected");
        status.setTextColor(Color.GREEN);
        status.setTextSize(18);

        pair.setOnClickListener(v -> connect());

        layout.addView(title);
        layout.addView(server);
        layout.addView(code);
        layout.addView(pair);
        layout.addView(status);

        setContentView(layout);
    }

    void connect() {
        String ip = server.getText().toString().trim();
        String pin = code.getText().toString().trim();

        if (ip.isEmpty() || pin.length() != 6) {
            status.setText("Enter valid IP and 6 digit code");
            return;
        }

        status.setText("Connecting...");

        new Thread(() -> {
            try {
                URL url = new URL("http://" + ip + ":8080/api/pair");
                HttpURLConnection c =
                    (HttpURLConnection) url.openConnection();

                c.setRequestMethod("POST");
                c.setDoOutput(true);
                c.setConnectTimeout(5000);
                c.setReadTimeout(5000);
                c.setRequestProperty(
                    "Content-Type", "application/json"
                );

                JSONObject data = new JSONObject();
                data.put("code", pin);
                data.put("device", "Android Receiver");

                OutputStream out = c.getOutputStream();
                out.write(data.toString().getBytes("UTF-8"));
                out.close();

                int result = c.getResponseCode();

                runOnUiThread(() -> {
                    if (result == 200) {
                        status.setText(
                            "Pairing request sent. Check result."
                        );
                    } else {
                        status.setText("Connection failed");
                    }
                });

                c.disconnect();

            } catch (Exception e) {
                runOnUiThread(() ->
                    status.setText("Error: " + e.getMessage())
                );
            }
        }).start();
    }
}
