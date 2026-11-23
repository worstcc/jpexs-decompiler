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
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Castle Crashers castle-tools repository helpers.
 *
 * @author JPEXS
 */
public final class CastleToolsRepository {

    private static final String[] REQUIRED_FILES = {"bsp.rb", "pixl.rb", "Gemfile"};

    private static final String README_FILE_NAME = "readme.md";

    private static final String README_MARKER = "castle-tools";

    private CastleToolsRepository() {
    }

    /**
     * Checks whether a directory contains the castle-tools repository.
     *
     * @param path Directory path
     * @return true when the directory is the castle-tools repository
     */
    public static boolean isValidRepository(String path) {
        if (path == null || path.trim().isEmpty()) {
            return false;
        }
        File directory = new File(path.trim());
        if (!directory.isDirectory()) {
            return false;
        }
        for (String requiredFile : REQUIRED_FILES) {
            if (!new File(directory, requiredFile).isFile()) {
                return false;
            }
        }
        File readme = findReadme(directory);
        if (readme == null) {
            return false;
        }
        try {
            String content = new String(Files.readAllBytes(readme.toPath()), StandardCharsets.UTF_8);
            return content.toLowerCase().contains(README_MARKER);
        } catch (IOException ex) {
            return false;
        }
    }

    private static File findReadme(File directory) {
        File[] files = directory.listFiles();
        if (files == null) {
            return null;
        }
        for (File file : files) {
            if (file.isFile() && file.getName().equalsIgnoreCase(README_FILE_NAME)) {
                return file;
            }
        }
        return null;
    }
}
