package com.stradaos.launcher;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import org.json.JSONObject;
import java.io.File;
import java.io.FileOutputStream;

/** Real-framework regression checks, run only in the disposable hosted debug install. */
public final class LintChecks {
    private LintChecks() { }

    private static void require(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    private static void touch(View view, int action, float x) {
        MotionEvent event = MotionEvent.obtain(0, 0, action, x, 20, 0);
        try { view.dispatchTouchEvent(event); } finally { event.recycle(); }
    }

    private static void handle(View view, int[] calls, boolean left) {
        view.layout(0, 0, 40, 120);
        int before = calls[0];
        require(view.isClickable(), "Handle must expose a native click action");
        require(view.performClick() && calls[0] == before + 1, "Accessible click opens exactly once");
        touch(view, MotionEvent.ACTION_DOWN, 20);
        touch(view, MotionEvent.ACTION_UP, 20);
        require(calls[0] == before + 2, "Tap opens exactly once");
        touch(view, MotionEvent.ACTION_DOWN, 20);
        touch(view, MotionEvent.ACTION_MOVE, left ? 60 : -20);
        touch(view, MotionEvent.ACTION_UP, left ? 60 : -20);
        require(calls[0] == before + 3, "Swipe opens once, release must not open again");
        touch(view, MotionEvent.ACTION_DOWN, 20);
        touch(view, MotionEvent.ACTION_CANCEL, 20);
        require(calls[0] == before + 3, "Cancelled tap must not open");
    }

    public static void run(Activity activity) throws Exception {
        File result = new File(activity.getFilesDir(), "lint-checks.json");
        if (result.exists() && !result.delete()) throw new IllegalStateException("Cannot clear old report");
        JSONObject report = new JSONObject();
        report.put("success", false);
        report.put("api", Build.VERSION.SDK_INT);
        try {
            check(activity, report);
            report.put("success", true);
        } catch (Throwable failure) {
            // Preserve the actual assertion instead of letting reflection hide its cause.
            report.put("failure", android.util.Log.getStackTraceString(failure));
        }
        File temporary = new File(activity.getFilesDir(), "lint-checks.tmp");
        FileOutputStream output = new FileOutputStream(temporary);
        try { output.write(report.toString(2).getBytes("UTF-8")); } finally { output.close(); }
        if (!temporary.renameTo(result)) throw new IllegalStateException("Cannot publish lint result");
    }

    @SuppressWarnings("deprecation")
    private static void check(Activity activity, JSONObject report) throws Exception {
        for (boolean left : new boolean[]{true, false}) {
            final int[] phone = {0}, vehicle = {0};
            handle(new PhonePanel.Handle(activity, 1, left, new Runnable() {
                public void run() { phone[0]++; }
            }), phone, left);
            handle(new VehiclePanel.Handle(activity, 1, left, new Runnable() {
                public void run() { vehicle[0]++; }
            }), vehicle, left);
        }
        report.put("handle_click_tap_swipe_cancel", true);
        final int[] clicks = {0};
        ClickFrameLayout frame = new ClickFrameLayout(activity);
        frame.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { clicks[0]++; } });
        require(frame.performClick() && clicks[0] == 1, "Carbono surface native click");
        report.put("card_native_click", true);
        final int[] obdClicks = {0};
        ObdBar bar = new ObdBar(activity, 1).setActions(new Runnable() {
            public void run() { obdClicks[0]++; }
        }, null);
        bar.layout(0, 0, 400, 60);
        require(bar.summary().contentEquals(bar.getContentDescription()), "Initial OBD description");
        require(bar.performClick() && obdClicks[0] == 1, "OBD bar accessible click");
        touch(bar, MotionEvent.ACTION_DOWN, 20);
        touch(bar, MotionEvent.ACTION_UP, 20);
        require(obdClicks[0] == 2, "OBD bar tap opens once");
        touch(bar, MotionEvent.ACTION_DOWN, 20);
        touch(bar, MotionEvent.ACTION_CANCEL, 20);
        require(obdClicks[0] == 2, "Cancelled OBD tap must not open");
        touch(bar, MotionEvent.ACTION_DOWN, 20);
        touch(bar, MotionEvent.ACTION_MOVE, 80);
        touch(bar, MotionEvent.ACTION_UP, 80);
        require(obdClicks[0] == 2, "OBD bar drag must not open on release");
        report.put("obd_bar_native_click_tap_cancel", true);
        android.content.SharedPreferences unitPrefs = activity.getSharedPreferences("opel-unit-check", 0);
        android.view.ViewGroup content = (android.view.ViewGroup) activity.findViewById(android.R.id.content);
        // Legacy accessibility initialization needs the window's real AttachInfo.
        content.addView(bar, new android.view.ViewGroup.LayoutParams(400, 60));
        try {
            require(bar.getWindowToken() != null, "OBD accessibility test view must be attached");
            unitPrefs.edit().clear().putString("obd_units", "us").apply();
            Units.load(unitPrefs);
            require(Math.abs(Units.to("°C", 100) - 212) < 0.01f, "Celsius to Fahrenheit");
            require(Math.abs(Units.to("km/h", 100) - 62.1371f) < 0.01f, "km/h to mph");
            require(Math.abs(Units.to("kPa", 100) - 14.5038f) < 0.01f, "kPa to psi");
            require(Math.abs(Units.to("L/100 km", 10) - 23.5215f) < 0.01f, "US mpg");
            bar.onObd();
            android.view.accessibility.AccessibilityNodeInfo node = bar.createAccessibilityNodeInfo();
            require(node != null, "Framework must provide an attached OBD accessibility node");
            try {
                require(android.text.TextUtils.equals(bar.summary(), node.getContentDescription()), "Framework OBD accessibility description");
                require(node.getContentDescription().toString().contains("°F"), "OBD accessibility units refreshed");
            } finally { node.recycle(); }
            require(Math.abs(Units.from("°C", Units.to("°C", 37)) - 37) < 0.01f, "Temperature round trip");
            unitPrefs.edit().putString("obd_units", "uk").apply();
            Units.load(unitPrefs);
            require(Units.to("°C", 100) == 100, "UK retains Celsius");
            require(Math.abs(Units.to("L/100 km", 10) - 28.2481f) < 0.01f, "Imperial mpg");
            unitPrefs.edit().putString("obd_units", "metric").apply();
            Units.load(unitPrefs);
            require(Units.to("km/h", 100) == 100 && "kPa".equals(Units.unit("kPa")), "Metric restored");
            bar.reload();
            require(bar.summary().contentEquals(bar.getContentDescription())
                && !bar.getContentDescription().toString().contains("°F"), "Reload refreshes OBD accessibility units");
        } finally {
            content.removeView(bar);
            Units.load(activity);
            unitPrefs.edit().clear().apply();
        }
        report.put("obd_unit_conversions", true);
        report.put("obd_bar_accessibility_description", true);
        require(PanelGravity.physical(true) == 3 && PanelGravity.physical(false) == 5, "Physical sides");
        if (Build.VERSION.SDK_INT >= 17) {
            require(Gravity.getAbsoluteGravity(PanelGravity.physical(true), View.LAYOUT_DIRECTION_RTL) == 3,
                "Driver side must not mirror in RTL");
            require(Gravity.getAbsoluteGravity(PanelGravity.textEnd(), View.LAYOUT_DIRECTION_RTL) == 3,
                "Text end must follow RTL");
        } else require(PanelGravity.textEnd() == 5, "API16 text alignment fallback");
        report.put("physical_sides_and_rtl", true);
        Store.init(activity);
        android.content.Intent document = Store.openDocument("application/json");
        require((Build.VERSION.SDK_INT < 19 ? android.content.Intent.ACTION_GET_CONTENT
            : "android.intent.action.OPEN_DOCUMENT").equals(document.getAction()), "Version-appropriate file picker");
        if (Build.VERSION.SDK_INT < 21) {
            require(Store.openTree() == null && DocFile.root(android.net.Uri.EMPTY) == null,
                "Tree APIs must not run before API21");
            require(Store.trees().isEmpty() && !Store.hasTrees() && Store.treeOf("/saf/test") == null,
                "No persisted document-tree calls on old Android");
        }
        if (Build.VERSION.SDK_INT < 19) {
            require(!Store.keep(android.net.Uri.EMPTY), "No persisted URI permission API before19");
            Store.release(android.net.Uri.EMPTY);
        }
        report.put("legacy_document_guards", true);
        if (Build.VERSION.SDK_INT < 28) {
            require(!MapWin.possible(), "Free-form map windows unavailable before API28");
            require(MapWin.mark(activity) == -1, "No task marker on unsupported Android");
            android.graphics.Rect bounds = new android.graphics.Rect(0, 0, 200, 200);
            require(MapWin.options(MapWin.FREE, bounds).isEmpty(), "No newer ActivityOptions on old Android");
            require("no compatible".equals(MapWin.open(activity, "com.android.settings", bounds, MapWin.FREE)),
                "Legacy window request must not launch another app");
            require("no compatible".equals(MapWin.full(activity, "com.android.settings", true))
                && "no compatible".equals(MapWin.corner(activity, "com.android.settings", MapWin.FREE)),
                "No legacy window repositioning");
            if (Build.VERSION.SDK_INT < 17)
                require(MapWin.global(activity, "enable_freeform_support") == -1, "No Settings.Global on API16");
        }
        report.put("legacy_map_window_guards", true);

        byte[] first = new byte[16], second = new byte[16];
        KernelEntropy.fill(first); KernelEntropy.fill(second);
        require(KernelEntropy.nextLong() != KernelEntropy.nextLong(), "Kernel-generated Link identifiers must not repeat");
        require(!java.util.Arrays.equals(first, second), "Kernel entropy must not repeat");
        String identity = Lic.id(activity);
        require(identity.equals(Lic.id(activity)), "Existing license identity stays stable");
        report.put("kernel_entropy_and_stable_license_id", true);
        Drawable icon = activity.getResources().getDrawable(R.drawable.ic_obd_notification);
        Bitmap bitmap = Bitmap.createBitmap(48, 48, Bitmap.Config.ARGB_8888);
        icon.setBounds(0, 0, 48, 48); icon.draw(new Canvas(bitmap));
        int visible = 0;
        for (int y = 0; y < 48; y++) for (int x = 0; x < 48; x++) {
            int color = bitmap.getPixel(x, y);
            if ((color >>> 24) != 0) {
                visible++;
                require(NotificationPixel.isWhite(color), "Notification pixel at " + x + "," + y + " must be white; actual=" + Integer.toHexString(color));
            }
        }
        bitmap.recycle();
        require(visible > 0, "Notification icon must be visible");
        report.put("monochrome_notification", true);
        report.put("api", Build.VERSION.SDK_INT);
    }
}
