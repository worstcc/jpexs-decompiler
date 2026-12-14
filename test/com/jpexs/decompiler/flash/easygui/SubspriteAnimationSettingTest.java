/*
 *  Copyright (C) 2026 JPEXS
 *
 *  This program is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 */
package com.jpexs.decompiler.flash.easygui;

import static com.jpexs.decompiler.flash.easygui.ShapeSelectionTest.fill;
import static com.jpexs.decompiler.flash.easygui.ShapeSelectionTest.rectangle;
import static com.jpexs.decompiler.flash.easygui.ShapeSelectionTest.selection;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

import com.jpexs.decompiler.flash.SWF;
import com.jpexs.decompiler.flash.configuration.Configuration;
import com.jpexs.decompiler.flash.gui.AppStrings;
import com.jpexs.decompiler.flash.gui.ImagePanel;
import com.jpexs.decompiler.flash.gui.MainFrame;
import com.jpexs.decompiler.flash.tags.DefineShape4Tag;
import com.jpexs.decompiler.flash.tags.DefineSpriteTag;
import com.jpexs.decompiler.flash.tags.PlaceObject2Tag;
import com.jpexs.decompiler.flash.tags.ShowFrameTag;
import com.jpexs.decompiler.flash.timeline.Timelined;
import com.jpexs.decompiler.flash.types.FILLSTYLE;
import com.jpexs.decompiler.flash.types.LINESTYLE2;
import com.jpexs.decompiler.flash.types.MATRIX;
import com.jpexs.decompiler.flash.types.RECT;
import java.awt.Color;
import java.awt.GraphicsEnvironment;
import java.awt.image.BufferedImage;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Timer;
import java.util.UUID;
import javax.swing.SwingUtilities;
import org.testng.SkipException;
import org.testng.annotations.Test;

public class SubspriteAnimationSettingTest {

    private static DefineSpriteTag animatedSubspriteParent() {
        SWF swf = new SWF();
        swf.setFileTitle("subsprite-animation-" + UUID.randomUUID() + ".swf");
        swf.version = 15;
        swf.frameRate = 24;
        swf.frameCount = 2;
        swf.displayRect = new RECT(0, 6000, 0, 4000);

        DefineShape4Tag first = shape(swf, Color.red);
        DefineShape4Tag second = shape(swf, Color.blue);

        DefineSpriteTag nested = new DefineSpriteTag(swf);
        nested.frameCount = 2;
        place(nested, 1, first.shapeId, 0, false);
        nested.addTag(new ShowFrameTag(swf));
        place(nested, 1, second.shapeId, 0, true);
        nested.addTag(new ShowFrameTag(swf));
        swf.addTag(nested);

        DefineSpriteTag parent = new DefineSpriteTag(swf);
        parent.frameCount = 2;
        place(parent, 1, nested.spriteId, 0, false);
        parent.addTag(new ShowFrameTag(swf));
        parent.addTag(new ShowFrameTag(swf));
        swf.addTag(parent);
        return parent;
    }

    private static DefineShape4Tag shape(SWF swf, Color color) {
        DefineShape4Tag shape = new DefineShape4Tag(swf);
        shape.shapes.fillStyles.fillStyles = new FILLSTYLE[]{fill(color)};
        shape.shapes.lineStyles.lineStyles2 = new LINESTYLE2[]{};
        shape.shapes.shapeRecords = new ArrayList<>();
        rectangle(shape, 0, 0, 4000, 2400, 1, 0);
        selection(shape);
        shape.updateBounds();
        swf.addTag(shape);
        return shape;
    }

    private static void place(Timelined timeline, int depth, int character, int x, boolean move) {
        MATRIX matrix = new MATRIX();
        matrix.translateX = x;
        PlaceObject2Tag placement = new PlaceObject2Tag(timeline.getSwf(), move, depth, character, matrix, null, -1, null, -1, null);
        placement.setTimelined(timeline);
        timeline.addTag(placement);
    }

    private static BufferedImage render(DefineSpriteTag parent, int frame, int time) throws Exception {
        ImagePanel panel = new ImagePanel();
        try {
            panel.setSize(800, 600);
            panel.doLayout();
            panel.setTimelined(parent, parent.getSwf(), frame, true, true, false, true, true, false, true, true, false);
            panel.pause();
            Field timerField = ImagePanel.class.getDeclaredField("timer");
            timerField.setAccessible(true);
            timerField.set(panel, null);
            Field timeField = ImagePanel.class.getDeclaredField("time");
            timeField.setAccessible(true);
            timeField.set(panel, time);
            Method drawFrame = ImagePanel.class.getDeclaredMethod("drawFrame", Timer.class, boolean.class);
            drawFrame.setAccessible(true);
            drawFrame.invoke(panel, null, true);
            BufferedImage image = panel.printScreen();
            assertNotNull(image);
            return copy(image);
        } finally {
            panel.clearAll();
        }
    }

    private static BufferedImage copy(BufferedImage image) {
        BufferedImage copy = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
        copy.getGraphics().drawImage(image, 0, 0, null);
        return copy;
    }

    private static boolean sameImage(BufferedImage a, BufferedImage b) {
        if (a.getWidth() != b.getWidth() || a.getHeight() != b.getHeight()) {
            return false;
        }
        for (int y = 0; y < a.getHeight(); y++) {
            for (int x = 0; x < a.getWidth(); x++) {
                if (a.getRGB(x, y) != b.getRGB(x, y)) {
                    return false;
                }
            }
        }
        return true;
    }

    @Test
    public void settingFreezesSubspriteAnimations() throws Exception {
        if (GraphicsEnvironment.isHeadless()) {
            throw new SkipException("ImagePanel requires a desktop graphics environment");
        }
        SwingUtilities.invokeAndWait(() -> {
            AppStrings.setResourceClass(MainFrame.class);
            boolean wasDisabled = Configuration.worstccDisableSubspriteAnimations.get();
            try {
                DefineSpriteTag parent = animatedSubspriteParent();
                Configuration.worstccDisableSubspriteAnimations.set(false);
                BufferedImage firstFrame = render(parent, 0, 0);
                BufferedImage secondFrame = render(parent, 1, 0);
                assertFalse(sameImage(firstFrame, secondFrame), "Subsprites should animate when the setting is off");

                Configuration.worstccDisableSubspriteAnimations.set(true);
                BufferedImage frozen = render(parent, 1, 0);
                assertTrue(sameImage(firstFrame, frozen), "Subsprites should stay on their first frame when the setting is on");
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            } finally {
                Configuration.worstccDisableSubspriteAnimations.set(wasDisabled);
            }
        });
    }
}
