/*
 *  Copyright (C) 2010-2026 JPEXS, All rights reserved.
 *
 * This library is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 3.0 of the License, or (at your option) any later version.
 *
 * This library is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with this library.
 */
package com.jpexs.decompiler.flash.worstcc;

import java.io.File;
import java.util.List;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import org.testng.annotations.Test;

public class CastleToolsSaveTest {

    @Test
    public void testSyncCommand() {
        List<String> command = CastleToolsSave.buildSyncCommand("/castle/tools", "/level.swf", "/scripts", false);
        assertEquals(command.get(0), "ruby");
        assertEquals(command.get(1), new File("/castle/tools", "syncScripts.rb").getAbsolutePath());
        assertEquals(command.get(2), "/level.swf");
        assertEquals(command.get(3), "/scripts");
        assertFalse(command.contains("--skipStructure"));
    }

    @Test
    public void testSyncCommandSkipStructure() {
        List<String> command = CastleToolsSave.buildSyncCommand("/castle/tools", "/level.swf", "/scripts", true);
        assertTrue(command.contains("--skipStructure"));
        assertEquals(command.get(command.size() - 2), "/level.swf");
        assertEquals(command.get(command.size() - 1), "/scripts");
    }

    @Test
    public void testCompileCommand() {
        List<String> command = CastleToolsSave.buildCompileCommand("/castle/tools", "/level.swf", "/castle/data");
        assertEquals(command.get(0), "ruby");
        assertEquals(command.get(1), new File("/castle/tools", "compile.rb").getAbsolutePath());
        assertEquals(command.get(2), "/level.swf");
        assertEquals(command.get(3), "/castle/data");
    }

    @Test
    public void testPakFile() {
        assertEquals(CastleToolsSave.getPakFile("/swf/wfc3l99.SWF", "/castle/data"),
                new File("/castle/data/game/wfc3l99.pak"));
        assertEquals(CastleToolsSave.getPakFile("/swf/myLevel.swf", "/castle/data"),
                new File("/castle/data/levels/mylevel.pak"));
        assertEquals(CastleToolsSave.getPakFile("/swf/customBsp.swf", "/castle/data"),
                new File("/castle/data/bsps/custombsp.pak"));
    }
}
