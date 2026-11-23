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

public class CastleToolsBspTest {

    @Test
    public void testCommandWithoutOptions() {
        List<String> command = CastleToolsBsp.buildCommand("/castle/tools", "/level.swf", "/out",
                new CastleToolsBsp.Options("level1", false, false, false, false));
        assertEquals(command.get(0), "ruby");
        assertEquals(command.get(1), new File("/castle/tools", "bsp.rb").getAbsolutePath());
        assertEquals(command.get(2), "--name");
        assertEquals(command.get(3), "level1");
        assertEquals(command.get(4), "/level.swf");
        assertEquals(command.get(5), "/out");
        assertFalse(command.contains("--auto"));
        assertFalse(command.contains("--vanilla"));
        assertFalse(command.contains("--unbalanced"));
        assertFalse(command.contains("--brec"));
    }

    @Test
    public void testCommandWithOptions() {
        List<String> command = CastleToolsBsp.buildCommand("/castle/tools", "/level.swf", "/out",
                new CastleToolsBsp.Options("level1", true, true, true, true));
        assertTrue(command.contains("--auto"));
        assertTrue(command.contains("--vanilla"));
        assertTrue(command.contains("--unbalanced"));
        assertTrue(command.contains("--brec"));
        assertEquals(command.get(command.size() - 2), "/level.swf");
        assertEquals(command.get(command.size() - 1), "/out");
    }
}
