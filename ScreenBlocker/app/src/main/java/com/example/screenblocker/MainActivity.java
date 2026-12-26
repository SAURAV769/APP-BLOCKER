package com.example.screenblocker;

import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.HashSet;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private LinearLayout list;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(40, 60, 40, 40);

        final EditText input = new EditText(this);
        input.setHint("App package (com.instagram.android) ya site (youtube.com)");

        Button addApp = new Button(this);
        addApp.setText("App block karo");

        Button addSite = new Button(this);
        addSite.setText("Website block karo");

        Button enable = new Button(this);
        enable.setText("Accessibility ON karo (zaroori)");

        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);

        addApp.setOnClickListener(v -> {
            String t = input.getText().toString();
            if (!t.trim().isEmpty()) {
                Prefs.addApp(this, t);
                input.setText("");
                refresh();
            }
        });

        addSite.setOnClickListener(v -> {
            String t = input.getText().toString();
            if (!t.trim().isEmpty()) {
                Prefs.addSite(this, t);
                input.setText("");
                refresh();
            }
        });

        enable.setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));

        root.addView(enable);
        root.addView(input);
        root.addView(addApp);
        root.addView(addSite);
        root.addView(list);

        ScrollView sv = new ScrollView(this);
        sv.addView(root);
        setContentView(sv);
        refresh();
    }

    private void refresh() {
        list.removeAllViews();
        Set<String> all = new HashSet<>(Prefs.apps(this));
        all.addAll(Prefs.sites(this));
        for (String item : all) {
            Button b = new Button(this);
            b.setText("❌ " + item + "  (hatane ke liye tap)");
            b.setOnClickListener(v -> {
                Prefs.remove(this, item);
                refresh();
            });
            list.addView(b);
        }
    }
}
