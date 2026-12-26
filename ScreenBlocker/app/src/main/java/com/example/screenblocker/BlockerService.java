package com.example.screenblocker;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BlockerService extends AccessibilityService {

    // Browser package -> URL bar ka view id
    private static final Map<String, String> BROWSERS = new HashMap<>();
    static {
        BROWSERS.put("com.android.chrome", "com.android.chrome:id/url_bar");
        BROWSERS.put("com.brave.browser", "com.brave.browser:id/url_bar");
        BROWSERS.put("org.mozilla.firefox", "org.mozilla.firefox:id/url_bar_title");
        BROWSERS.put("com.microsoft.emmx", "com.microsoft.emmx:id/url_bar");
        BROWSERS.put("com.sec.android.app.sbrowser",
                "com.sec.android.app.sbrowser:id/location_bar_edit_text");
    }

    private long lastAction = 0;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null || event.getPackageName() == null) return;
        String pkg = event.getPackageName().toString();
        if (pkg.equals(getPackageName())) return; // apni app ko block nahi karna

        // Browser hai to URL padho
        String url = "";
        String viewId = BROWSERS.get(pkg);
        if (viewId != null) {
            AccessibilityNodeInfo root = getRootInActiveWindow();
            if (root != null) {
                String u = readUrl(root, viewId);
                if (u != null) url = u;
            }
        }

        Set<String> apps = Prefs.apps(this);
        Set<String> sites = Prefs.sites(this);

        // Asli decision C++ me hota hai
        boolean block = NativeBridge.shouldBlock(
                pkg, url,
                apps.toArray(new String[0]),
                sites.toArray(new String[0]));

        if (block) closeScreen();
    }

    private String readUrl(AccessibilityNodeInfo root, String viewId) {
        List<AccessibilityNodeInfo> nodes = root.findAccessibilityNodeInfosByViewId(viewId);
        if (nodes == null || nodes.isEmpty()) return null;
        CharSequence text = nodes.get(0).getText();
        return text == null ? null : text.toString();
    }

    private void closeScreen() {
        long now = System.currentTimeMillis();
        if (now - lastAction < 800) return; // baar-baar trigger na ho
        lastAction = now;
        performGlobalAction(GLOBAL_ACTION_HOME);
    }

    @Override
    public void onInterrupt() {}
}
