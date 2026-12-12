package com.example.mathrepo.ui;

/** Vertical proportions of the menu's 778 px design frame and its 600 px work area. */
public final class MenuDesignScale {
    public static final float FRAME_HEIGHT_PX = 778f;
    public static final float WORK_AREA_HEIGHT_PX = 600f;

    public static final int SHORT_TILE_PX = 70;
    public static final int GEOMETRY_TILE_PX = 214;
    public static final int ROW_GAP_PX = 30;
    public static final int HEADER_GAP_PX = 36;
    public static final float MIN_TOUCH_HEIGHT_DP = 48f;

    private MenuDesignScale() {}

    public static float workAreaHeightDp(float viewportHeightDp) {
        return viewportHeightDp * WORK_AREA_HEIGHT_PX / FRAME_HEIGHT_PX;
    }

    /** Converts design pixels into density-independent units for this work area. */
    public static float pxToDp(float designPx, float workAreaDp) {
        return designPx * workAreaDp / WORK_AREA_HEIGHT_PX;
    }
}
