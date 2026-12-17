package com.gamebooster.receiver;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.view.Gravity;
import android.widget.*;
import android.graphics.Color;

public class MainActivity extends Activity {

    private static final int SCREEN_CAPTURE_REQUEST = 100;

    EditText server, code;
    TextView status;
    Button pairButton, screenButton;

    MediaProjectionManager projectionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        projectionManager = (MediaProjectionManager)
                getSystemService(MEDIA_PROJECTION_SERVICE);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(25, 35, 25, 25);
        layout.setGravity(Gravity.CENTER);
        layout.setBackgroundColor(Color.rgb(15, 20, 35));

        TextView title = new TextView(this);
        title.setText("GameBooster Receiver");
        title.setTextSize(24);
        title.setTextColor(Color.WHITE);

        server = new EditText(this);
        server.setHint("Phone 1 Hotspot Gateway IP");
        server.setSingleLine(true);

        code = new EditText(this);
        code.setHint("6 Digit Pairing Code");
        code.setInputType(2);
        code.setSingleLine(true);

        pairButton = new Button(this);
        pairButton.setText("CONNECT");

        screenButton = new Button(this);
        screenButton.setText("START SCREEN SHARING");

        Button stopButton = new Button(this);
        stopButton.setText("STOP SCREEN SHARING");

        status = new TextView(this);
        status.setText("Not Connected");
        status.setTextColor(Color.GREEN);
        status.setTextSize(17);

        pairButton.setOnClickListener(v -> connect());

        screenButton.setOnClickListener(v -> {
            if (projectionManager != null) {
                Intent captureIntent =
                        projectionManager.createScreenCaptureIntent();

                startActivityForResult(
                        captureIntent,
                        SCREEN_CAPTURE_REQUEST
                );
            }
        });

        stopButton.setOnClickListener(v -> {
            stopService(new Intent(
                    MainActivity.this,
                    ScreenCaptureService.class
            ));
            status.setText("Screen Sharing Stopped");
        });

        layout.addView(title);
        layout.addView(server);
        layout.addView(code);
        layout.addView(pairButton);
        layout.addView(screenButton);
        layout.addView(stopButton);
        layout.addView(status);

        setContentView(layout);
    }

    private void connect() {
        String ip = server.getText().toString().trim();
        String pin = code.getText().toString().trim();

        if (ip.isEmpty() || pin.length() != 6) {
            status.setText("Enter valid IP and code");
            return;
        }

        pairButton.setEnabled(false);
        status.setText("Connecting...");

        new Thread(() -> {
            String message;

            try {
                java.net.URL url = new java.net.URL(
                        "http://" + ip + ":8080/api/pair"
                );

                java.net.HttpURLConnection c =
                        (java.net.HttpURLConnection)
                                url.openConnection();

                c.setRequestMethod("POST");
                c.setDoOutput(true);
                c.setConnectTimeout(5000);
                c.setReadTimeout(5000);
                c.setRequestProperty(
                        "Content-Type",
                        "application/json"
                );

                org.json.JSONObject data =
                        new org.json.JSONObject();

                data.put("code", pin);
                data.put("device", "Android Receiver");

                try (java.io.OutputStream out =
                             c.getOutputStream()) {
                    out.write(data.toString().getBytes("UTF-8"));
                }

                int result = c.getResponseCode();

                java.io.InputStream input =
                        result >= 200 && result < 400
                        ? c.getInputStream()
                        : c.getErrorStream();

                java.io.ByteArrayOutputStream buffer =
                        new java.io.ByteArrayOutputStream();

                if (input != null) {
                    byte[] bytes = new byte[1024];
                    int count;

                    while ((count = input.read(bytes)) != -1) {
                        buffer.write(bytes, 0, count);
                    }

                    input.close();
                }

                message = new String(
                        buffer.toByteArray(),
                        "UTF-8"
                );

                c.disconnect();

            } catch (Exception e) {
                message = "Connection Error: " + e.getMessage();
            }

            final String resultMessage = message;

            runOnUiThread(() -> {
                status.setText(resultMessage);
                pairButton.setEnabled(true);
            });

        }).start();
    }

    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            Intent data
    ) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == SCREEN_CAPTURE_REQUEST) {

            if (resultCode == RESULT_OK && data != null) {

                Intent serviceIntent = new Intent(
                        this,
                        ScreenCaptureService.class
                );

                serviceIntent.putExtra("resultCode", resultCode);
                serviceIntent.putExtra("permissionData", data);

                if (android.os.Build.VERSION.SDK_INT >= 26) {
                    startForegroundService(serviceIntent);
                } else {
                    startService(serviceIntent);
                }

                status.setText("Screen Capture Permission Granted");

            } else {
                status.setText("Screen Capture Permission Denied");
            }
        }
    }
}
