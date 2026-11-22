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
import com.sun.jna.NativeLong;
import com.sun.jna.Pointer;

/**
 * Minimal GLib/GVariant mapping used by the XDG Desktop Portal client.
 */
public interface Glib extends Library {

    Glib INSTANCE = NativeLibraries.loadLinux("glib-2.0", Glib.class);

    Pointer g_variant_new_string(String value);

    Pointer g_variant_new_boolean(int value);

    Pointer g_variant_new_uint32(int value);

    Pointer g_variant_new_bytestring(String value);

    Pointer g_variant_new_variant(Pointer value);

    Pointer g_variant_new_strv(Pointer strv, NativeLong length);

    Pointer g_variant_new_array(String childType, Pointer[] children, NativeLong length);

    Pointer g_variant_new_tuple(Pointer[] children, NativeLong length);

    Pointer g_variant_new_dict_entry(Pointer key, Pointer value);

    Pointer g_variant_get_child_value(Pointer value, NativeLong index);

    Pointer g_variant_get_string(Pointer value, Pointer length);

    Pointer g_variant_get_strv(Pointer value, Pointer length);

    int g_variant_get_boolean(Pointer value);

    int g_variant_get_uint32(Pointer value);

    int g_variant_lookup(Pointer dictionary, String key, String format, Object... args);

    void g_variant_unref(Pointer value);

    void g_free(Pointer value);

    void g_error_free(Pointer error);

    Pointer g_main_context_new();

    void g_main_context_push_thread_default(Pointer context);

    void g_main_context_pop_thread_default(Pointer context);

    int g_main_context_iteration(Pointer context, int mayBlock);

    void g_main_context_unref(Pointer context);
}
