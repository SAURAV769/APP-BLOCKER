package com.example.screenblocker;

public class NativeBridge {
    static {
        System.loadLibrary("blocker");
    }

    public static native boolean shouldBlock(
            String pkg,
            String url,
            String[] blockedApps,
            String[] blockedSites);
}
