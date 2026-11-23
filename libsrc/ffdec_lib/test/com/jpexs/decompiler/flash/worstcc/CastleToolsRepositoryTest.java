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

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import org.testng.annotations.Test;

public class CastleToolsRepositoryTest {

    private Path createRepository(boolean withReadmeMarker) throws Exception {
        Path directory = Files.createTempDirectory("castle-tools-test");
        directory.toFile().deleteOnExit();
        for (String file : new String[]{"bsp.rb", "pixl.rb", "Gemfile"}) {
            Path entry = directory.resolve(file);
            Files.write(entry, new byte[0]);
            entry.toFile().deleteOnExit();
        }
        Path readme = directory.resolve("readme.md");
        Files.write(readme, (withReadmeMarker ? "# castle-tools\n" : "# something else\n").getBytes(StandardCharsets.UTF_8));
        readme.toFile().deleteOnExit();
        return directory;
    }

    @Test
    public void testValidRepository() throws Exception {
        Path directory = createRepository(true);
        assertTrue(CastleToolsRepository.isValidRepository(directory.toString()));
    }

    @Test
    public void testMissingReadmeMarker() throws Exception {
        Path directory = createRepository(false);
        assertFalse(CastleToolsRepository.isValidRepository(directory.toString()));
    }

    @Test
    public void testMissingRequiredFile() throws Exception {
        Path directory = createRepository(true);
        Files.delete(directory.resolve("bsp.rb"));
        assertFalse(CastleToolsRepository.isValidRepository(directory.toString()));
    }

    @Test
    public void testBlankAndMissingPath() {
        assertFalse(CastleToolsRepository.isValidRepository(""));
        assertFalse(CastleToolsRepository.isValidRepository(null));
        assertFalse(CastleToolsRepository.isValidRepository("/directory/that/does/not/exist"));
    }
}
