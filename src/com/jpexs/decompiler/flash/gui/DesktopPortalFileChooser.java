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
package com.jpexs.decompiler.flash.gui;

import com.jpexs.decompiler.flash.gui.jna.linux.Gio;
import com.jpexs.decompiler.flash.gui.jna.linux.Glib;
import com.sun.jna.Native;
import com.sun.jna.NativeLong;
import com.sun.jna.Pointer;
import com.sun.jna.Structure;
import com.sun.jna.ptr.PointerByReference;
import java.awt.Component;
import java.awt.FileDialog;
import java.io.File;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.filechooser.FileFilter;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * File chooser backed by the XDG Desktop Portal FileChooser interface.
 *
 * Using the portal directly makes portal backends such as termfilechooser work
 * without GTK_USE_PORTAL, an LD_PRELOAD shim, or a custom desktop file. The
 * AWT FileDialog on Linux uses the classic GTK3 dialog and never reaches the
 * portal, so the only clean application-side interface is D-Bus.
 */
public final class DesktopPortalFileChooser {

    private static final Logger logger = Logger.getLogger(DesktopPortalFileChooser.class.getName());

    private static final String PORTAL_BUS_NAME = "org.freedesktop.portal.Desktop";
    private static final String PORTAL_OBJECT_PATH = "/org/freedesktop/portal/desktop";
    private static final String PORTAL_INTERFACE = "org.freedesktop.portal.FileChooser";
    private static final String REQUEST_INTERFACE = "org.freedesktop.portal.Request";

    private static final int DETECT_TIMEOUT_MSEC = 5000;

    private static final Object LOCK = new Object();

    private static Pointer connection = null;

    private static Pointer connectionContext = null;

    private static Boolean available = null;

    private DesktopPortalFileChooser() {
    }

    /**
     * Returns true when a session bus and the portal FileChooser frontend are
     * reachable. The result is cached because the session bus does not change
     * during the lifetime of the process.
     */
    public static boolean isAvailable() {
        if (!com.sun.jna.Platform.isLinux()) {
            return false;
        }
        synchronized (LOCK) {
            if (available == null) {
                try {
                    available = detect();
                } catch (Throwable ex) {
                    logger.log(Level.FINE, "XDG desktop portal is not available", ex);
                    available = Boolean.FALSE;
                }
            }
            return available;
        }
    }

    private static boolean detect() throws PortalException {
        Pointer conn = getConnection();
        if (conn == null) {
            return false;
        }
        if (nameHasOwner(conn, PORTAL_BUS_NAME)) {
            return true;
        }
        return activatableNamesContain(conn, PORTAL_BUS_NAME);
    }

    /**
     * Shows a portal file chooser.
     *
     * @param parent parent component (the portal manages its own window)
     * @param mode {@link FileDialog#LOAD} or {@link FileDialog#SAVE}
     * @param title dialog title
     * @param currentDirectory initial directory, may be null
     * @param currentFile initial file name, may be null
     * @param multiple allow multiple selection
     * @param directory select directories instead of files
     * @param filters choosable filters, may be null
     * @return selected files, or null when cancelled
     */
    public static List<File> showFileDialog(Component parent, int mode, String title,
            File currentDirectory, File currentFile, boolean multiple, boolean directory,
            List<FileFilter> filters) throws PortalException {
        if (!isAvailable()) {
            throw new PortalException("XDG desktop portal is not available");
        }

        synchronized (LOCK) {
            Pointer conn = getConnection();
            Pointer context = getContext();
            int subscriptionId = 0;
            ResponseWaiter waiter = new ResponseWaiter();
            try {
                Glib.INSTANCE.g_main_context_push_thread_default(context);

                String token = "ffdec" + System.nanoTime();
                String requestPath = requestPath(conn, token);
                subscriptionId = Gio.INSTANCE.g_dbus_connection_signal_subscribe(conn,
                        PORTAL_BUS_NAME, REQUEST_INTERFACE, "Response", requestPath, null,
                        Gio.G_DBUS_SIGNAL_FLAGS_NONE, waiter, null, null);
                if (subscriptionId == 0) {
                    throw new PortalException("Cannot subscribe to the portal response signal");
                }

                boolean save = mode == FileDialog.SAVE;
                Pointer options = buildOptions(token, currentDirectory, currentFile,
                        multiple, directory, filters, save);
                Pointer parameters = Glib.INSTANCE.g_variant_new_tuple(new Pointer[]{
                    Glib.INSTANCE.g_variant_new_string(""),
                    Glib.INSTANCE.g_variant_new_string(title == null ? "" : title),
                    options
                }, new NativeLong(3));

                PointerByReference error = new PointerByReference();
                Pointer reply = Gio.INSTANCE.g_dbus_connection_call_sync(conn, PORTAL_BUS_NAME,
                        PORTAL_OBJECT_PATH, PORTAL_INTERFACE, save ? "SaveFile" : "OpenFile",
                        parameters, null, Gio.G_DBUS_CALL_FLAGS_NONE, -1, null, error);
                if (reply == null) {
                    throw new PortalException("Portal file chooser call failed: " + takeError(error));
                }
                Glib.INSTANCE.g_variant_unref(reply);

                while (!waiter.done) {
                    Glib.INSTANCE.g_main_context_iteration(context, 1);
                }

                if (waiter.error != null) {
                    throw new PortalException(waiter.error);
                }
                if (waiter.response != 0) {
                    return null;
                }
                return waiter.files;
            } finally {
                if (subscriptionId != 0) {
                    Gio.INSTANCE.g_dbus_connection_signal_unsubscribe(conn, subscriptionId);
                }
                Glib.INSTANCE.g_main_context_pop_thread_default(context);
            }
        }
    }

    private static Pointer getContext() {
        if (connectionContext == null) {
            connectionContext = Glib.INSTANCE.g_main_context_new();
        }
        return connectionContext;
    }

    private static Pointer getConnection() throws PortalException {
        if (connection == null) {
            Pointer context = getContext();
            Glib.INSTANCE.g_main_context_push_thread_default(context);
            try {
                PointerByReference error = new PointerByReference();
                Pointer addressValue = Gio.INSTANCE.g_dbus_address_get_for_bus_sync(
                        Gio.G_BUS_TYPE_SESSION, null, error);
                if (addressValue == null) {
                    throw new PortalException("Cannot get the session bus address: " + takeError(error));
                }
                String address = addressValue.getString(0);
                Glib.INSTANCE.g_free(addressValue);
                if (address == null || address.isEmpty()) {
                    throw new PortalException("The session bus address is empty");
                }

                error = new PointerByReference();
                Pointer conn = Gio.INSTANCE.g_dbus_connection_new_for_address_sync(address,
                        Gio.G_DBUS_CONNECTION_FLAGS_AUTHENTICATION_CLIENT
                        | Gio.G_DBUS_CONNECTION_FLAGS_MESSAGE_BUS_CONNECTION,
                        null, null, error);
                if (conn == null) {
                    throw new PortalException("Cannot connect to the session bus: " + takeError(error));
                }
                connection = conn;
            } finally {
                Glib.INSTANCE.g_main_context_pop_thread_default(context);
            }
        }
        return connection;
    }

    private static String requestPath(Pointer conn, String token) {
        String uniqueName = Gio.INSTANCE.g_dbus_connection_get_unique_name(conn);
        if (uniqueName == null) {
            uniqueName = "";
        }
        if (uniqueName.startsWith(":")) {
            uniqueName = uniqueName.substring(1);
        }
        return "/org/freedesktop/portal/desktop/request/"
                + uniqueName.replace('.', '_') + "/" + token;
    }

    private static Pointer buildOptions(String token, File currentDirectory, File currentFile,
            boolean multiple, boolean directory, List<FileFilter> filters, boolean save) {
        List<Pointer> entries = new ArrayList<>();
        addOption(entries, "handle_token", Glib.INSTANCE.g_variant_new_string(token));
        addOption(entries, "modal", Glib.INSTANCE.g_variant_new_boolean(1));
        if (multiple && !save) {
            addOption(entries, "multiple", Glib.INSTANCE.g_variant_new_boolean(1));
        }
        if (directory) {
            addOption(entries, "directory", Glib.INSTANCE.g_variant_new_boolean(1));
        }
        if (currentDirectory != null) {
            addOption(entries, "current_folder",
                    Glib.INSTANCE.g_variant_new_bytestring(currentDirectory.getAbsolutePath()));
        }
        if (save && currentFile != null && currentFile.getName() != null
                && !currentFile.getName().isEmpty()) {
            addOption(entries, "current_name", Glib.INSTANCE.g_variant_new_string(currentFile.getName()));
        }
        Pointer filtersVariant = directory ? null : buildFilters(filters);
        if (filtersVariant != null) {
            addOption(entries, "filters", filtersVariant);
        }
        return Glib.INSTANCE.g_variant_new_array("{sv}",
                entries.toArray(new Pointer[0]), new NativeLong(entries.size()));
    }

    private static void addOption(List<Pointer> entries, String key, Pointer value) {
        entries.add(Glib.INSTANCE.g_variant_new_dict_entry(
                Glib.INSTANCE.g_variant_new_string(key),
                Glib.INSTANCE.g_variant_new_variant(value)));
    }

    private static Pointer buildFilters(List<FileFilter> filters) {
        if (filters == null || filters.isEmpty()) {
            return null;
        }
        List<Pointer> filterEntries = new ArrayList<>();
        for (FileFilter filter : filters) {
            if (filter == null) {
                continue;
            }
            String name = filter.getDescription();
            if (name == null || name.isEmpty()) {
                name = "Files";
            }
            List<String> patterns = new ArrayList<>();
            if (filter instanceof FileNameExtensionFilter) {
                for (String extension : ((FileNameExtensionFilter) filter).getExtensions()) {
                    if (extension != null && !extension.isEmpty()) {
                        patterns.add("*." + extension);
                    }
                }
            }
            if (patterns.isEmpty()) {
                patterns.add("*");
            }
            Pointer[] patternEntries = new Pointer[patterns.size()];
            for (int i = 0; i < patterns.size(); i++) {
                patternEntries[i] = Glib.INSTANCE.g_variant_new_tuple(new Pointer[]{
                    Glib.INSTANCE.g_variant_new_uint32(0),
                    Glib.INSTANCE.g_variant_new_string(patterns.get(i))
                }, new NativeLong(2));
            }
            Pointer patternArray = Glib.INSTANCE.g_variant_new_array("(us)", patternEntries,
                    new NativeLong(patternEntries.length));
            filterEntries.add(Glib.INSTANCE.g_variant_new_tuple(new Pointer[]{
                Glib.INSTANCE.g_variant_new_string(name),
                patternArray
            }, new NativeLong(2)));
        }
        if (filterEntries.isEmpty()) {
            return null;
        }
        return Glib.INSTANCE.g_variant_new_array("(sa(us))",
                filterEntries.toArray(new Pointer[0]), new NativeLong(filterEntries.size()));
    }

    private static boolean nameHasOwner(Pointer conn, String busName) {
        Pointer parameters = Glib.INSTANCE.g_variant_new_tuple(new Pointer[]{
            Glib.INSTANCE.g_variant_new_string(busName)
        }, new NativeLong(1));
        PointerByReference error = new PointerByReference();
        Pointer reply = Gio.INSTANCE.g_dbus_connection_call_sync(conn, "org.freedesktop.DBus",
                "/org/freedesktop/DBus", "org.freedesktop.DBus", "NameHasOwner", parameters,
                null, Gio.G_DBUS_CALL_FLAGS_NONE, DETECT_TIMEOUT_MSEC, null, error);
        if (reply == null) {
            logger.log(Level.FINE, "NameHasOwner failed: {0}", takeError(error));
            return false;
        }
        Pointer value = Glib.INSTANCE.g_variant_get_child_value(reply, new NativeLong(0));
        boolean result = Glib.INSTANCE.g_variant_get_boolean(value) != 0;
        Glib.INSTANCE.g_variant_unref(value);
        Glib.INSTANCE.g_variant_unref(reply);
        return result;
    }

    private static boolean activatableNamesContain(Pointer conn, String busName) {
        PointerByReference error = new PointerByReference();
        Pointer reply = Gio.INSTANCE.g_dbus_connection_call_sync(conn, "org.freedesktop.DBus",
                "/org/freedesktop/DBus", "org.freedesktop.DBus", "ListActivatableNames", null,
                null, Gio.G_DBUS_CALL_FLAGS_NONE, DETECT_TIMEOUT_MSEC, null, error);
        if (reply == null) {
            logger.log(Level.FINE, "ListActivatableNames failed: {0}", takeError(error));
            return false;
        }
        Pointer value = Glib.INSTANCE.g_variant_get_child_value(reply, new NativeLong(0));
        Pointer array = Glib.INSTANCE.g_variant_get_strv(value, null);
        boolean result = false;
        if (array != null) {
            for (long offset = 0;; offset += Native.POINTER_SIZE) {
                Pointer item = array.getPointer(offset);
                if (item == null) {
                    break;
                }
                if (busName.equals(item.getString(0))) {
                    result = true;
                    break;
                }
            }
            Glib.INSTANCE.g_free(array);
        }
        Glib.INSTANCE.g_variant_unref(value);
        Glib.INSTANCE.g_variant_unref(reply);
        return result;
    }

    private static String takeError(PointerByReference errorReference) {
        Pointer error = errorReference == null ? null : errorReference.getValue();
        if (error == null) {
            return "unknown error";
        }
        String message = "unknown error";
        try {
            GError gerror = new GError(error);
            gerror.read();
            if (gerror.message != null) {
                message = gerror.message.getString(0);
            }
        } catch (Throwable ex) {
            message = ex.toString();
        } finally {
            Glib.INSTANCE.g_error_free(error);
        }
        return message;
    }

    private static File uriToFile(String uriString) {
        if (uriString == null) {
            return null;
        }
        try {
            return new File(new URI(uriString));
        } catch (Exception ex) {
            return null;
        }
    }

    public static class PortalException extends Exception {

        public PortalException(String message) {
            super(message);
        }
    }

    public static class GError extends Structure {

        public int domain;

        public int code;

        public Pointer message;

        GError(Pointer pointer) {
            super(pointer);
        }

        @Override
        protected List<String> getFieldOrder() {
            return Arrays.asList("domain", "code", "message");
        }
    }

    private static class ResponseWaiter implements Gio.SignalCallback {

        volatile boolean done = false;

        volatile int response = -1;

        volatile String error = null;

        volatile List<File> files = Collections.emptyList();

        @Override
        public void callback(Pointer connection, String senderName, String objectPath,
                String interfaceName, String signalName, Pointer parameters, Pointer userData) {
            if (done) {
                return;
            }
            if (parameters == null) {
                error = "Portal response has no parameters";
                done = true;
                return;
            }
            try {
                List<File> result = new ArrayList<>();
                Pointer responseValue = Glib.INSTANCE.g_variant_get_child_value(parameters, new NativeLong(0));
                int responseCode = Glib.INSTANCE.g_variant_get_uint32(responseValue);
                Glib.INSTANCE.g_variant_unref(responseValue);

                if (responseCode == 0) {
                    Pointer results = Glib.INSTANCE.g_variant_get_child_value(parameters, new NativeLong(1));
                    PointerByReference uris = new PointerByReference();
                    int hasUris = Glib.INSTANCE.g_variant_lookup(results, "uris", "^as", uris);
                    if (hasUris != 0 && uris.getValue() != null) {
                        for (long offset = 0;; offset += Native.POINTER_SIZE) {
                            Pointer item = uris.getValue().getPointer(offset);
                            if (item == null) {
                                break;
                            }
                            File file = uriToFile(item.getString(0));
                            if (file != null) {
                                result.add(file);
                            }
                        }
                    }
                    Glib.INSTANCE.g_variant_unref(results);
                }
                files = result;
                response = responseCode;
            } catch (Throwable ex) {
                error = ex.toString();
            } finally {
                done = true;
            }
        }
    }
}
