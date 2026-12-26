package com.example.screenblocker;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

public class Prefs {
    private static final String FILE = "blocker_prefs";
    private static final String APPS = "apps";   // com.instagram.android
    private static final String SITES = "sites"; // youtube.com

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public static Set<String> apps(Context c) {
        return new HashSet<>(sp(c).getStringSet(APPS, new HashSet<>()));
    }

    public static Set<String> sites(Context c) {
        return new HashSet<>(sp(c).getStringSet(SITES, new HashSet<>()));
    }

    public static void addApp(Context c, String v) {
        Set<String> s = apps(c);
        s.add(v.trim().toLowerCase());
        sp(c).edit().putStringSet(APPS, s).apply();
    }

    public static void addSite(Context c, String v) {
        Set<String> s = sites(c);
        s.add(v.trim().toLowerCase());
        sp(c).edit().putStringSet(SITES, s).apply();
    }

    public static void remove(Context c, String v) {
        Set<String> a = apps(c);
        Set<String> s = sites(c);
        a.remove(v);
        s.remove(v);
        sp(c).edit().putStringSet(APPS, a).putStringSet(SITES, s).apply();
    }
}
