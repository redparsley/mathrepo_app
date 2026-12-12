package com.example.mathrepo;

import static org.junit.Assert.assertEquals;

import com.example.mathrepo.ui.MenuDesignScale;

import org.junit.Test;

public final class MenuDesignScaleTest {
    @Test
    public void referenceSizePreservesDesignHeights() {
        float workArea = MenuDesignScale.workAreaHeightDp(778f);
        assertEquals(600f, workArea, 0.001f);
        assertEquals(70f, MenuDesignScale.pxToDp(70f, workArea), 0.001f);
        assertEquals(314f, MenuDesignScale.pxToDp(314f, workArea), 0.001f);
    }

    @Test
    public void shorterAndTallerWorkAreasScaleProportionally() {
        assertEquals(56f, MenuDesignScale.pxToDp(70f, 480f), 0.001f);
        assertEquals(84f, MenuDesignScale.pxToDp(70f, 720f), 0.001f);
        assertEquals(24f, MenuDesignScale.pxToDp(30f, 480f), 0.001f);
    }
}
