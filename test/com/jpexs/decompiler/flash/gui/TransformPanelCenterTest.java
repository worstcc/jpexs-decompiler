/*
 *  Copyright (C) 2026 JPEXS
 *
 *  This program is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 */
package com.jpexs.decompiler.flash.gui;

import static org.testng.Assert.assertEquals;

import com.jpexs.decompiler.flash.exporters.commonshape.Matrix;
import java.awt.geom.Rectangle2D;
import org.testng.annotations.Test;

public class TransformPanelCenterTest {

    @Test
    public void centerMatrixMovesSelectionCenterToOrigin() {
        Rectangle2D bounds = new Rectangle2D.Double(100, 200, 40, 60);

        Rectangle2D centered = TransformPanel.createCenterMatrix(bounds)
                .toTransform().createTransformedShape(bounds).getBounds2D();

        assertEquals(centered.getCenterX(), 0.0, 1e-9);
        assertEquals(centered.getCenterY(), 0.0, 1e-9);
        assertEquals(centered.getWidth(), bounds.getWidth(), 1e-9);
        assertEquals(centered.getHeight(), bounds.getHeight(), 1e-9);
    }
}
