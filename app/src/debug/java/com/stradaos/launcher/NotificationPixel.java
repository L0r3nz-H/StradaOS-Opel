package com.stradaos.launcher;

/** White coverage mask, allowing only one 8-bit premultiplied rendering-rounding step. */
final class NotificationPixel {
    private NotificationPixel() { }

    static boolean isWhite(int color) {
        int alpha = color >>> 24;
        if (alpha == 0) return true;
        int red = (color >>> 16) & 255, green = (color >>> 8) & 255, blue = color & 255;
        if (red != green || green != blue) return false;
        if (alpha == 255) return red == 255;
        // Canvas stores premultiplied channels. Unpremultiplication magnifies a one-step
        // edge-rounding error (e.g. alpha27/channel26 becomes RGB246 on API34).
        int premultiplied = (red * alpha + 127) / 255;
        return alpha - premultiplied <= 1;
    }
}
