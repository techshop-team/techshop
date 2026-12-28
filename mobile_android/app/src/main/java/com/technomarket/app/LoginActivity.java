package com.technomarket.app;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONObject;

public class LoginActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state); if (android.os.Build.VERSION.SDK_INT >= 37) requestPermissions(new String[]{"android.permission.ACCESS_LOCAL_NETWORK"}, 1);
        if (getSharedPreferences("auth", 0).contains("token")) { open(); return; }
        setContentView(R.layout.activity_login);
        findViewById(R.id.login).setOnClickListener(v -> send(false));
        findViewById(R.id.register).setOnClickListener(v -> send(true));
    }
    private void send(boolean register) {
        String user = ((EditText) findViewById(R.id.user)).getText().toString().trim();
        String pass = ((EditText) findViewById(R.id.pass)).getText().toString();
        if (user.isEmpty() || pass.length() < 8) { toast(getString(R.string.check_fields)); return; }
        new Thread(() -> {
            try {
                String body = new JSONObject().put("username", user).put("password", pass).toString();
                if (register) Api.call("POST", "register/", body, null);
                String token = new JSONObject(Api.call("POST", "token/", body, null)).getString("token");
                getSharedPreferences("auth", 0).edit().putString("token", token).apply();
                runOnUiThread(this::open);
            } catch (IllegalStateException e) {
                runOnUiThread(() -> toast(getString(R.string.auth_error)));
            } catch (Exception e) {
                runOnUiThread(() -> toast(getString(R.string.no_network)));
            }
        }).start();
    }
    private void open() { startActivity(new Intent(this, MainActivity.class)); finish(); }
    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }
}
