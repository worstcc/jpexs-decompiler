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
package com.jpexs.decompiler.flash;

import com.jpexs.decompiler.flash.profiles.CastleCrashersSwfProfile;
import com.jpexs.decompiler.flash.tags.UnknownTag;
import com.jpexs.decompiler.flash.tags.profiles.castlecrashers.PauseSound;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import org.testng.annotations.Test;

public class PauseSoundTest {

    private byte[] payload() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        SWFOutputStream sos = new SWFOutputStream(out, 6, "UTF-8");
        sos.writeUI32(1);
        sos.write(new byte[]{(byte) 0xcd, (byte) 0xcd, (byte) 0xcd, (byte) 0xcd});
        return out.toByteArray();
    }

    private SWF readSwf(byte[] payload, boolean profile) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(new byte[]{70, 87, 83, 6, 0, 0, 0, 0, 8, 0, 0, 12, 1, 0});
        SWFOutputStream sos = new SWFOutputStream(out, 6, "UTF-8");
        sos.writeUI16((PauseSound.ID << 6) | 63);
        sos.writeUI32(payload.length);
        sos.write(payload);
        sos.writeUI16(0);
        byte[] bytes = out.toByteArray();
        for (int i = 0; i < 4; i++) {
            bytes[4 + i] = (byte) (bytes.length >> (8 * i));
        }
        return new SWF(new ByteArrayInputStream(bytes), false, "UTF-8",
                profile ? new CastleCrashersSwfProfile() : null);
    }

    @Test
    public void testDecodeAndRoundTrip() throws Exception {
        byte[] payload = payload();
        SWF swf = readSwf(payload, true);
        assertTrue(swf.getTags().get(0) instanceof PauseSound);
        PauseSound pauseSound = (PauseSound) swf.getTags().get(0);
        assertEquals(pauseSound.characterId, 1L);
        assertEquals(pauseSound.unknownData.getLength(), 4);
        assertEquals(pauseSound.getName(), "PauseSound (id: 1)");

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        pauseSound.getData(new SWFOutputStream(out, 6, "UTF-8"));
        assertEquals(out.toByteArray(), payload);
    }

    @Test
    public void testProfileRegistration() throws Exception {
        CastleCrashersSwfProfile profile = new CastleCrashersSwfProfile();
        assertTrue(profile.supportsTagId(PauseSound.ID));
        assertEquals(profile.getTagIdClass(PauseSound.ID), PauseSound.class);
        assertEquals(profile.getSupportedTags().get(PauseSound.ID), PauseSound.class);
        assertFalse(profile.supportsTagId(PauseSound.ID + 1));
    }

    @Test
    public void testWithoutProfileAndEmptyPayload() throws Exception {
        assertTrue(readSwf(payload(), false).getTags().get(0) instanceof UnknownTag);
        assertTrue(readSwf(new byte[0], true).getTags().get(0) instanceof UnknownTag);
    }
}
