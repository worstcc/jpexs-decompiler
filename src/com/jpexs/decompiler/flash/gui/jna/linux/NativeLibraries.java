/*
 *  Copyright (C) 2010-2026 JPEXS
 * 
 *  This program is free software; you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation; either version 3 of the License, or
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
package com.jpexs.decompiler.flash.gui.jna.linux;

import com.sun.jna.Library;
import com.sun.jna.Native;

/**
 * Loader for Linux libraries. Runtime-only installations usually ship the
 * versioned <code>.so.0</code> file without the development <code>.so</code>
 * symlink, so try the versioned name first.
 */
final class NativeLibraries {

    private NativeLibraries() {
    }

    @SuppressWarnings("unchecked")
    static <T extends Library> T loadLinux(String name, Class<T> type) {
        try {
            return (T) Native.loadLibrary("lib" + name + ".so.0", type);
        } catch (UnsatisfiedLinkError ex) {
            return (T) Native.loadLibrary(name, type);
        }
    }
}
