/*
 *  Copyright (C) 2010-2026 JPEXS
 *
 *  This program is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  This program is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package com.jpexs.decompiler.flash.gui;

import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.tree.DefaultTreeCellRenderer;
import org.pushingpixels.flamingo.internal.utils.RenderingUtils;

/**
 * Tree cell renderer that installs the desktop text rendering hints before
 * painting. The ribbon interface uses the basic tree and label UIs, which do
 * not install those hints by themselves, so their text would be painted
 * without antialiasing.
 *
 * @author JPEXS
 */
public class SmoothTreeCellRenderer extends DefaultTreeCellRenderer {

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D textGraphics = (Graphics2D) g.create();
        try {
            RenderingUtils.installDesktopHints(textGraphics);
            super.paintComponent(textGraphics);
        } finally {
            textGraphics.dispose();
        }
    }
}
