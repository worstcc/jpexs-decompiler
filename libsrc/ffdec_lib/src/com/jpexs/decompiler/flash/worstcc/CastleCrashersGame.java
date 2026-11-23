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

/**
 * Castle Crashers game directory helpers.
 *
 * @author JPEXS
 */
public final class CastleCrashersGame {

    private static final String BSP_DIRECTORY = "data" + File.separator + "bsps";

    private CastleCrashersGame() {
    }

    /**
     * Gets the BSP directory of a Castle Crashers game directory.
     *
     * @param castleCrashersPath Castle Crashers game directory path
     * @return BSP directory
     */
    public static File getBspDirectory(String castleCrashersPath) {
        return new File(new File(castleCrashersPath.trim()), BSP_DIRECTORY);
    }

    /**
     * Gets the data directory of a Castle Crashers game directory. The
     * castle-tools compile.rb script expects this directory.
     *
     * @param castleCrashersPath Castle Crashers game directory path
     * @return Data directory
     */
    public static File getDataDirectory(String castleCrashersPath) {
        return new File(new File(castleCrashersPath.trim()), "data");
    }

    /**
     * Checks whether a path is an empty value or a Castle Crashers game
     * directory with the BSP directory.
     *
     * @param path Castle Crashers game directory path
     * @return true when the path is empty or valid
     */
    public static boolean isValidPath(String path) {
        if (path == null || path.trim().isEmpty()) {
            return true;
        }
        return getBspDirectory(path).isDirectory();
    }

    /**
     * Checks whether a path is a Castle Crashers game directory whose data
     * directory contains the game and levels directories required by
     * castle-tools compile.rb.
     *
     * @param path Castle Crashers game directory path
     * @return true when the data directory is valid
     */
    public static boolean isValidDataDirectory(String path) {
        if (path == null || path.trim().isEmpty()) {
            return false;
        }
        File dataDirectory = getDataDirectory(path);
        return new File(dataDirectory, "game").isDirectory()
                && new File(dataDirectory, "levels").isDirectory();
    }
}
