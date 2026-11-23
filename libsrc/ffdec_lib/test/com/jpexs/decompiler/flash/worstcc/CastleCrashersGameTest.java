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

import java.nio.file.Files;
import java.nio.file.Path;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import org.testng.annotations.Test;

public class CastleCrashersGameTest {

    @Test
    public void testPathWithBspDirectory() throws Exception {
        Path directory = Files.createTempDirectory("castle-crashers-test");
        directory.toFile().deleteOnExit();
        Files.createDirectories(directory.resolve("data").resolve("bsps"));
        assertTrue(CastleCrashersGame.isValidPath(directory.toString()));
    }

    @Test
    public void testPathWithoutBspDirectory() throws Exception {
        Path directory = Files.createTempDirectory("castle-crashers-test");
        directory.toFile().deleteOnExit();
        assertFalse(CastleCrashersGame.isValidPath(directory.toString()));
    }

    @Test
    public void testBlankPath() {
        assertTrue(CastleCrashersGame.isValidPath(""));
        assertTrue(CastleCrashersGame.isValidPath(null));
    }

    @Test
    public void testDataDirectory() throws Exception {
        Path directory = Files.createTempDirectory("castle-crashers-test");
        directory.toFile().deleteOnExit();
        Path data = directory.resolve("data");
        Files.createDirectories(data.resolve("game"));
        Files.createDirectories(data.resolve("levels"));
        assertTrue(CastleCrashersGame.isValidDataDirectory(directory.toString()));

        Files.delete(data.resolve("levels"));
        assertFalse(CastleCrashersGame.isValidDataDirectory(directory.toString()));
        assertFalse(CastleCrashersGame.isValidDataDirectory(""));
    }
}
