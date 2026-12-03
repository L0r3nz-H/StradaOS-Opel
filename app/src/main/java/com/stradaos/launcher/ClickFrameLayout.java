package com.stradaos.launcher;

import android.content.Context;
import android.widget.FrameLayout;

/** A gesture surface whose tap action remains available to keyboard/accessibility services. */
final class ClickFrameLayout extends FrameLayout {
    ClickFrameLayout(Context context) { super(context); }

    @Override public boolean performClick() { return super.performClick(); }
}
