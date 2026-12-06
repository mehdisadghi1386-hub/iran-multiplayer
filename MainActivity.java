package com.iranmultiplayer.client;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private LinearLayout serverList;
    private SharedPreferences prefs;
    private JSONArray servers;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        prefs = getSharedPreferences("iran_mp", MODE_PRIVATE);
        loadServers();
        render();
    }

    private void loadServers() {
        try { servers = new JSONArray(prefs.getString("servers", "[]")); }
        catch (Exception e) { servers = new JSONArray(); }
    }

    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density); }

    private TextView label(String text, int size) {
        TextView t = new TextView(this);
        t.setText(text); t.setTextSize(size); t.setTextColor(Color.WHITE);
        return t;
    }

    private Button button(String text) {
        Button b = new Button(this); b.setText(text); return b;
    }

    private void render() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(44), dp(20), dp(24));
        page.setBackgroundColor(Color.rgb(13, 18, 28));
        scroll.addView(page);

        TextView title = label("IRAN MULTIPLAYER", 26);
        title.setGravity(Gravity.CENTER);
        title.setTextColor(Color.rgb(90, 210, 170));
        page.addView(title);
        TextView sub = label("GTA V ANDROID • CLIENT CONCEPT 0.1", 12);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, dp(6), 0, dp(24));
        page.addView(sub);

        Button add = button("+  ADD SERVER");
        page.addView(add);
        add.setOnClickListener(v -> showAddDialog());

        TextView heading = label("SERVER BROWSER", 18);
        heading.setPadding(0, dp(24), 0, dp(10));
        page.addView(heading);

        serverList = new LinearLayout(this);
        serverList.setOrientation(LinearLayout.VERTICAL);
        page.addView(serverList);
        refreshList();

        TextView note = label("Prototype: server entries are saved on this phone. Connect and in-game multiplayer are not active yet.", 12);
        note.setTextColor(Color.LTGRAY);
        note.setPadding(0, dp(24), 0, 0);
        page.addView(note);
        setContentView(scroll);
    }

    private void refreshList() {
        serverList.removeAllViews();
        if (servers.length() == 0) {
            TextView empty = label("No servers added yet.", 14);
            empty.setTextColor(Color.LTGRAY);
            serverList.addView(empty);
            return;
        }
        for (int i = 0; i < servers.length(); i++) {
            JSONObject s = servers.optJSONObject(i);
            if (s == null) continue;
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(14), dp(12), dp(14), dp(12));
            card.setBackgroundColor(Color.rgb(28, 37, 51));
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
            cp.setMargins(0, dp(5), 0, dp(5));
            serverList.addView(card, cp);
            card.addView(label(s.optString("name", "Server"), 17));
            TextView address = label(s.optString("host") + ":" + s.optString("port"), 13);
            address.setTextColor(Color.LTGRAY);
            card.addView(address);
            Button info = button("CONNECT");
            card.addView(info);
            info.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Connection not available")
                .setMessage("This starter build only saves server addresses. Real connection requires a compatible GTA V Android multiplayer client and server protocol.")
                .setPositiveButton("OK", null).show());
        }
    }

    private void showAddDialog() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(8), dp(20), 0);
        EditText name = new EditText(this); name.setHint("Server name");
        EditText host = new EditText(this); host.setHint("IP address or hostname");
        EditText port = new EditText(this); port.setHint("Port"); port.setInputType(2);
        box.addView(name); box.addView(host); box.addView(port);

        new AlertDialog.Builder(this).setTitle("Add server").setView(box)
            .setNegativeButton("CANCEL", null)
            .setPositiveButton("SAVE", (d, w) -> {
                String n = name.getText().toString().trim();
                String h = host.getText().toString().trim();
                String p = port.getText().toString().trim();
                if (n.isEmpty() || h.isEmpty() || p.isEmpty() || !p.matches("\\d{1,5}")) {
                    Toast.makeText(this, "Enter a name, host and valid port.", Toast.LENGTH_LONG).show();
                    return;
                }
                try {
                    int pn = Integer.parseInt(p);
                    if (pn < 1 || pn > 65535) throw new Exception();
                    JSONObject item = new JSONObject();
                    item.put("name", n); item.put("host", h); item.put("port", pn);
                    servers.put(item);
                    prefs.edit().putString("servers", servers.toString()).apply();
                    refreshList();
                } catch (Exception e) {
                    Toast.makeText(this, "Invalid port number.", Toast.LENGTH_LONG).show();
                }
            }).show();
    }
}
