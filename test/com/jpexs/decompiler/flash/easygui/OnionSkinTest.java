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
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Timer;
import java.util.UUID;
import javax.swing.SwingUtilities;
import org.testng.SkipException;
import org.testng.annotations.Test;

public class OnionSkinTest {

    private static DefineSpriteTag movingSprite() {
        SWF swf = new SWF();
        swf.setFileTitle("onion-skin-" + UUID.randomUUID() + ".swf");
        swf.version = 15;
        swf.frameRate = 24;
        swf.frameCount = 2;
        swf.displayRect = new RECT(0, 12000, 0, 6000);

        DefineShape4Tag shape = rectangleShape(swf, Color.red);

        DefineSpriteTag sprite = new DefineSpriteTag(swf);
        sprite.frameCount = 2;
        place(sprite, 1, shape.shapeId, 0, false);
        sprite.addTag(new ShowFrameTag(swf));
        place(sprite, 1, shape.shapeId, 8000, true);
        sprite.addTag(new ShowFrameTag(swf));
        swf.addTag(sprite);
        return sprite;
    }

    private static DefineShape4Tag rectangleShape(SWF swf, Color color) {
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

    private static DefineSpriteTag overlappingSprite() {
        SWF swf = new SWF();
        swf.setFileTitle("onion-skin-overlap-" + UUID.randomUUID() + ".swf");
        swf.version = 15;
        swf.frameRate = 24;
        swf.frameCount = 2;
        swf.displayRect = new RECT(0, 12000, 0, 6000);

        DefineShape4Tag front = rectangleShape(swf, Color.red);
        DefineShape4Tag back = rectangleShape(swf, Color.blue);

        DefineSpriteTag sprite = new DefineSpriteTag(swf);
        sprite.frameCount = 2;
        place(sprite, 2, front.shapeId, 0, false);
        place(sprite, 1, back.shapeId, 0, false);
        sprite.addTag(new ShowFrameTag(swf));
        place(sprite, 2, front.shapeId, 8000, true);
        sprite.addTag(new ShowFrameTag(swf));
        swf.addTag(sprite);
        return sprite;
    }

    private static void place(Timelined timeline, int depth, int character, int x, boolean move) {
        MATRIX matrix = new MATRIX();
        matrix.translateX = x;
        PlaceObject2Tag placement = new PlaceObject2Tag(timeline.getSwf(), move, depth, character, matrix, null, -1, null, -1, null);
        placement.setTimelined(timeline);
        timeline.addTag(placement);
    }

    private static void draw(ImagePanel panel) throws Exception {
        Method drawFrame = ImagePanel.class.getDeclaredMethod("drawFrame", Timer.class, boolean.class);
        drawFrame.setAccessible(true);
        Field timerField = ImagePanel.class.getDeclaredField("timer");
        timerField.setAccessible(true);
        drawFrame.invoke(panel, timerField.get(panel), true);
    }

    @Test
    public void previousFrameIsDrawnAsATranslucentBitmap() throws Exception {
        if (GraphicsEnvironment.isHeadless()) {
            throw new SkipException("ImagePanel requires a desktop graphics environment");
        }
        SwingUtilities.invokeAndWait(() -> {
            AppStrings.setResourceClass(MainFrame.class);
            boolean ribbon = Configuration.useRibbonInterface.get();
            boolean onionSkinSetting = Configuration.worstccOnionSkin.get();
            Configuration.useRibbonInterface.set(false);
            Configuration.worstccOnionSkin.set(true);
            ImagePanel panel = new ImagePanel();
            try {
                DefineSpriteTag sprite = movingSprite();
                SWF swf = sprite.getSwf();
                panel.setSize(800, 600);
                panel.doLayout();
                panel.setTimelined(sprite, swf, 1, true, true, true, true, true, false, true, true, false);
                panel.pause();
                draw(panel);
                BufferedImage withoutOnion = panel.printScreen();
                assertNotNull(withoutOnion);

                panel.setOnionSkin(true);
                draw(panel);
                BufferedImage withOnion = panel.printScreen();
                assertNotNull(withOnion);

                int changed = 0;
                int maxAlpha = 0;
                for (int y = 0; y < withoutOnion.getHeight(); y++) {
                    for (int x = 0; x < withoutOnion.getWidth(); x++) {
                        int oldAlpha = (withoutOnion.getRGB(x, y) >>> 24) & 0xff;
                        int newAlpha = (withOnion.getRGB(x, y) >>> 24) & 0xff;
                        if (oldAlpha == 0 && newAlpha > 0) {
                            changed++;
                            maxAlpha = Math.max(maxAlpha, newAlpha);
                        }
                    }
                }

                assertTrue(changed > 1000, "The previous frame should add visible pixels, but only " + changed + " changed");
                assertTrue(maxAlpha < 200, "The previous frame should stay translucent, but reached alpha " + maxAlpha);

                Configuration.worstccOnionSkin.set(false);
                draw(panel);
                BufferedImage disabled = panel.printScreen();
                assertNotNull(disabled);
                assertTrue(sameImage(withoutOnion, disabled), "The setting must suppress the onion skin");
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            } finally {
                panel.clearAll();
                Configuration.worstccOnionSkin.set(onionSkinSetting);
                Configuration.useRibbonInterface.set(ribbon);
            }
        });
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
    public void previousFrameIsVisibleAboveCurrentLayers() throws Exception {
        if (GraphicsEnvironment.isHeadless()) {
            throw new SkipException("ImagePanel requires a desktop graphics environment");
        }
        SwingUtilities.invokeAndWait(() -> {
            AppStrings.setResourceClass(MainFrame.class);
            boolean onionSkinSetting = Configuration.worstccOnionSkin.get();
            Configuration.worstccOnionSkin.set(true);
            ImagePanel panel = new ImagePanel();
            try {
                DefineSpriteTag sprite = overlappingSprite();
                SWF swf = sprite.getSwf();
                panel.setSize(800, 600);
                panel.doLayout();
                panel.setTimelined(sprite, swf, 1, true, true, true, true, true, false, true, true, false);
                panel.pause();
                draw(panel);
                BufferedImage withoutOnion = panel.printScreen();
                assertNotNull(withoutOnion);

                panel.setOnionSkin(true);
                draw(panel);
                BufferedImage withOnion = panel.printScreen();
                assertNotNull(withOnion);

                int visibleGhostPixels = 0;
                for (int y = 0; y < withoutOnion.getHeight(); y++) {
                    for (int x = 0; x < withoutOnion.getWidth(); x++) {
                        int off = withoutOnion.getRGB(x, y);
                        int offAlpha = (off >>> 24) & 0xff;
                        int offRed = (off >> 16) & 0xff;
                        int offGreen = (off >> 8) & 0xff;
                        int offBlue = off & 0xff;
                        if (offAlpha == 255 && offRed == 0 && offGreen == 0 && offBlue == 255) {
                            int on = withOnion.getRGB(x, y);
                            int onRed = (on >> 16) & 0xff;
                            if (onRed > 40) {
                                visibleGhostPixels++;
                            }
                        }
                    }
                }

                assertTrue(visibleGhostPixels > 1000,
                        "The previous frame should remain visible over the current back object, but only "
                        + visibleGhostPixels + " pixels showed the ghost");
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            } finally {
                panel.clearAll();
                Configuration.worstccOnionSkin.set(onionSkinSetting);
            }
        });
    }

    @Test
    public void previousFrameDoesNotParticipateInHitTesting() throws Exception {
        if (GraphicsEnvironment.isHeadless()) {
            throw new SkipException("ImagePanel requires a desktop graphics environment");
        }
        SwingUtilities.invokeAndWait(() -> {
            AppStrings.setResourceClass(MainFrame.class);
            boolean onionSkinSetting = Configuration.worstccOnionSkin.get();
            Configuration.worstccOnionSkin.set(true);
            ImagePanel panel = new ImagePanel();
            try {
                DefineSpriteTag sprite = movingSprite();
                SWF swf = sprite.getSwf();
                panel.setSize(800, 600);
                panel.doLayout();
                panel.setTimelined(sprite, swf, 1, true, true, true, true, true, false, true, true, false);
                panel.pause();
                panel.setOnionSkin(true);

                setCursor(panel, 2000, 1200);
                draw(panel);
                assertTrue(panel.getPlaceTagUnderCursor() == null,
                        "The previous frame must not be hit-testable");

                setCursor(panel, 10000, 1200);
                draw(panel);
                assertNotNull(panel.getPlaceTagUnderCursor(),
                        "The current frame must remain hit-testable");
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            } finally {
                panel.clearAll();
                Configuration.worstccOnionSkin.set(onionSkinSetting);
            }
        });
    }

    private static void setCursor(ImagePanel panel, double x, double y) throws Exception {
        Point2D panelPoint = panel.getTimelinedToPanelTransform()
                .transform(new Point2D.Double(x, y), null);
        Point point = new Point((int) Math.round(panelPoint.getX()), (int) Math.round(panelPoint.getY()));
        Field cursor = ImagePanel.class.getDeclaredField("cursorPosition");
        cursor.setAccessible(true);
        cursor.set(panel, point);
        Field mouse = ImagePanel.class.getDeclaredField("lastMouseEvent");
        mouse.setAccessible(true);
        mouse.set(panel, new MouseEvent(panel, MouseEvent.MOUSE_MOVED, 0, 0,
                point.x, point.y, 1, false, MouseEvent.NOBUTTON));
    }

    @Test
    public void onionSkinIsOffByDefaultAndCanBeDisabled() throws Exception {
        if (GraphicsEnvironment.isHeadless()) {
            throw new SkipException("ImagePanel requires a desktop graphics environment");
        }
        SwingUtilities.invokeAndWait(() -> {
            AppStrings.setResourceClass(MainFrame.class);
            ImagePanel panel = new ImagePanel();
            try {
                assertFalse(panel.isOnionSkin(), "Onion skin must not be enabled by default");
                panel.setOnionSkin(true);
                assertTrue(panel.isOnionSkin());
                panel.setOnionSkin(false);
                assertFalse(panel.isOnionSkin());
            } finally {
                panel.clearAll();
            }
        });
    }
}
