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

import com.sun.jna.Callback;
import com.sun.jna.Library;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.PointerByReference;

/**
 * Minimal GIO/GDBus mapping used by the XDG Desktop Portal client.
 */
public interface Gio extends Library {

    int G_BUS_TYPE_SESSION = 2;

    int G_DBUS_CONNECTION_FLAGS_AUTHENTICATION_CLIENT = 1;

    int G_DBUS_CONNECTION_FLAGS_MESSAGE_BUS_CONNECTION = 8;

    int G_DBUS_CALL_FLAGS_NONE = 0;

    int G_DBUS_SIGNAL_FLAGS_NONE = 0;

    Gio INSTANCE = NativeLibraries.loadLinux("gio-2.0", Gio.class);

    Pointer g_dbus_address_get_for_bus_sync(int busType, Pointer cancellable, PointerByReference error);

    Pointer g_dbus_connection_new_for_address_sync(String address, int flags, Pointer observer,
            Pointer cancellable, PointerByReference error);

    Pointer g_dbus_connection_call_sync(Pointer connection, String busName, String objectPath,
            String interfaceName, String methodName, Pointer parameters, String replyType,
            int flags, int timeoutMsec, Pointer cancellable, PointerByReference error);

    int g_dbus_connection_signal_subscribe(Pointer connection, String sender,
            String interfaceName, String member, String objectPath, String arg0, int flags,
            SignalCallback callback, Pointer userData, Pointer userDataFreeFunc);

    void g_dbus_connection_signal_unsubscribe(Pointer connection, int subscriptionId);

    String g_dbus_connection_get_unique_name(Pointer connection);

    interface SignalCallback extends Callback {

        void callback(Pointer connection, String senderName, String objectPath,
                String interfaceName, String signalName, Pointer parameters, Pointer userData);
    }
}
