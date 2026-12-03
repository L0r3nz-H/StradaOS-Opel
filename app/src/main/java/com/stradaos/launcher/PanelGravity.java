package com.stradaos.launcher;

import android.annotation.SuppressLint;
import android.os.Build;
import android.view.Gravity;

/** Physical vehicle sides must not mirror with the language; text alignment may. */
final class PanelGravity {
    private PanelGravity() { }

    @SuppressLint("RtlHardcoded") // Physical driver/passenger side and pixel-based panel coordinates.
    static int physical(boolean left) { return left ? Gravity.LEFT : Gravity.RIGHT; }

    @SuppressLint("RtlHardcoded") // START/END require API 17; preserve the API 16 fallback.
    static int textEnd() { return Build.VERSION.SDK_INT >= 17 ? Gravity.END : Gravity.RIGHT; }
}
