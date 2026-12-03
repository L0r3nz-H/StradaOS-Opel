package com.stradaos.launcher;

import org.junit.Test;
import static org.junit.Assert.*;

public class NotificationPixelTest {
    @Test public void acceptsWhiteAndTransparentCoverage() {
        assertTrue(NotificationPixel.isWhite(0xFFFFFFFF));
        assertTrue(NotificationPixel.isWhite(0x80FFFFFF));
        assertTrue(NotificationPixel.isWhite(0x00000000));
    }

    @Test public void acceptsObservedApi34PremultiplicationRounding() {
        assertTrue(NotificationPixel.isWhite(0x1BF6F6F6));
    }

    @Test public void rejectsTintedAndOpaqueGrayPixels() {
        assertFalse(NotificationPixel.isWhite(0x1BF6F5F6));
        assertFalse(NotificationPixel.isWhite(0xFFFF0000));
        assertFalse(NotificationPixel.isWhite(0xFFFEFEFE));
        assertFalse(NotificationPixel.isWhite(0xFF808080));
    }

    @Test public void rejectsMoreThanOnePremultipliedStep() {
        assertFalse(NotificationPixel.isWhite(0x1BECECEC)); // alpha27/channel25: two steps.
        assertFalse(NotificationPixel.isWhite(0x80808080));
        assertFalse(NotificationPixel.isWhite(0x80000000));
    }
}
