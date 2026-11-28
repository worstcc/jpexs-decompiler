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
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with this library.
 */
package com.jpexs.decompiler.flash;

import com.jpexs.decompiler.flash.tags.DefineBinaryDataTag;
import com.jpexs.decompiler.flash.tags.DefineSpriteTag;
import com.jpexs.decompiler.flash.tags.ExportAssetsTag;
import com.jpexs.decompiler.flash.tags.PlaceObject2Tag;
import com.jpexs.decompiler.flash.tags.ShowFrameTag;
import com.jpexs.helpers.ByteArrayRange;
import java.util.Arrays;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;

public class MergeDuplicateTagsTest {

    private static DefineBinaryDataTag binaryData(SWF swf, int characterId, byte... data) {
        DefineBinaryDataTag tag = new DefineBinaryDataTag(swf);
        tag.tag = characterId;
        tag.binaryData = new ByteArrayRange(data);
        swf.addTag(tag);
        return tag;
    }

    private static PlaceObject2Tag place(SWF swf, int characterId) {
        PlaceObject2Tag tag = new PlaceObject2Tag(swf);
        tag.placeFlagHasCharacter = true;
        tag.depth = 1;
        tag.characterId = characterId;
        swf.addTag(tag);
        return tag;
    }

    private static DefineSpriteTag sprite(SWF swf, int characterId, int childCharacterId) {
        DefineSpriteTag sprite = new DefineSpriteTag(swf);
        sprite.spriteId = characterId;
        sprite.frameCount = 1;
        PlaceObject2Tag child = new PlaceObject2Tag(swf);
        child.placeFlagHasCharacter = true;
        child.depth = 1;
        child.characterId = childCharacterId;
        sprite.addTag(child);
        sprite.addTag(new ShowFrameTag(swf));
        swf.addTag(sprite);
        return sprite;
    }

    @Test
    public void removesDuplicateCharacterTagAndUpdatesReferences() {
        SWF swf = new SWF();
        binaryData(swf, 1, (byte) 1, (byte) 2);
        binaryData(swf, 2, (byte) 1, (byte) 2);
        PlaceObject2Tag placement = place(swf, 2);
        swf.addTag(new ShowFrameTag(swf));

        List<SWF.MergedDuplicateTagGroup> groups = swf.mergeDuplicateTags();
        Assert.assertEquals(groups.size(), 1);
        Assert.assertEquals(groups.get(0).getTagType(), "DefineBinaryData");
        Assert.assertEquals(groups.get(0).getMasterId(), 1);
        Assert.assertEquals(groups.get(0).getDuplicateIds(), Arrays.asList(2));
        Assert.assertEquals(groups.get(0).getRemovedBytes(), 10);
        Assert.assertNotNull(swf.getCharacter(1));
        Assert.assertNull(swf.getCharacter(2));
        Assert.assertEquals(placement.getCharacterId(), 1);
        Assert.assertTrue(swf.mergeDuplicateTags().isEmpty());
    }

    @Test
    public void doesNotMergeExportedCharacterTags() {
        SWF swf = new SWF();
        binaryData(swf, 1, (byte) 1);
        binaryData(swf, 2, (byte) 1);
        ExportAssetsTag exports = new ExportAssetsTag(swf);
        exports.tags.add(2);
        exports.names.add("exported");
        swf.addTag(exports);
        swf.addTag(new ShowFrameTag(swf));

        Assert.assertTrue(swf.mergeDuplicateTags().isEmpty());
        Assert.assertNotNull(swf.getCharacter(1));
        Assert.assertNotNull(swf.getCharacter(2));
    }

    @Test
    public void mergesDuplicateIntoExportedCharacterTag() {
        SWF swf = new SWF();
        binaryData(swf, 1, (byte) 1);
        binaryData(swf, 2, (byte) 1);
        ExportAssetsTag exports = new ExportAssetsTag(swf);
        exports.tags.add(1);
        exports.names.add("exported");
        swf.addTag(exports);
        PlaceObject2Tag placement = place(swf, 2);
        swf.addTag(new ShowFrameTag(swf));

        List<SWF.MergedDuplicateTagGroup> groups = swf.mergeDuplicateTags();
        Assert.assertEquals(groups.size(), 1);
        Assert.assertEquals(groups.get(0).getMasterId(), 1);
        Assert.assertEquals(groups.get(0).getDuplicateIds(), Arrays.asList(2));
        Assert.assertNotNull(swf.getCharacter(1));
        Assert.assertNull(swf.getCharacter(2));
        Assert.assertEquals(placement.getCharacterId(), 1);
    }

    @Test
    public void mergesNonExportedDuplicatesAndKeepsExportedTags() {
        SWF swf = new SWF();
        binaryData(swf, 1, (byte) 1);
        binaryData(swf, 2, (byte) 1);
        binaryData(swf, 3, (byte) 1);
        ExportAssetsTag exports = new ExportAssetsTag(swf);
        exports.tags.add(3);
        exports.names.add("exported");
        swf.addTag(exports);
        swf.addTag(new ShowFrameTag(swf));

        List<SWF.MergedDuplicateTagGroup> groups = swf.mergeDuplicateTags();
        Assert.assertEquals(groups.size(), 1);
        Assert.assertEquals(groups.get(0).getMasterId(), 1);
        Assert.assertEquals(groups.get(0).getDuplicateIds(), Arrays.asList(2));
        Assert.assertNotNull(swf.getCharacter(1));
        Assert.assertNull(swf.getCharacter(2));
        Assert.assertNotNull(swf.getCharacter(3));
        Assert.assertTrue(swf.mergeDuplicateTags().isEmpty());
    }

    @Test
    public void mergesTagsThatBecomeIdenticalAfterEarlierMerge() {
        SWF swf = new SWF();
        binaryData(swf, 1, (byte) 1);
        binaryData(swf, 2, (byte) 1);
        sprite(swf, 10, 1);
        sprite(swf, 11, 2);
        PlaceObject2Tag placement = place(swf, 11);
        swf.addTag(new ShowFrameTag(swf));

        List<SWF.MergedDuplicateTagGroup> groups = swf.mergeDuplicateTags();
        Assert.assertEquals(groups.size(), 2);
        Assert.assertEquals(groups.get(0).getTagType(), "DefineBinaryData");
        Assert.assertEquals(groups.get(0).getMasterId(), 1);
        Assert.assertEquals(groups.get(0).getDuplicateIds(), Arrays.asList(2));
        Assert.assertEquals(groups.get(1).getTagType(), "DefineSprite");
        Assert.assertEquals(groups.get(1).getMasterId(), 10);
        Assert.assertEquals(groups.get(1).getDuplicateIds(), Arrays.asList(11));
        Assert.assertTrue(groups.get(0).getRemovedBytes() > 0);
        Assert.assertTrue(groups.get(1).getRemovedBytes() > 0);
        Assert.assertNotNull(swf.getCharacter(1));
        Assert.assertNull(swf.getCharacter(2));
        Assert.assertNotNull(swf.getCharacter(10));
        Assert.assertNull(swf.getCharacter(11));
        Assert.assertEquals(placement.getCharacterId(), 10);
        Assert.assertTrue(swf.mergeDuplicateTags().isEmpty());
    }

    @Test
    public void doesNotMergeTagsWithDifferentHeaderAttribute() {
        SWF swf = new SWF();
        binaryData(swf, 1, (byte) 1);
        binaryData(swf, 2, (byte) 1).forceWriteAsLong = true;
        swf.addTag(new ShowFrameTag(swf));

        Assert.assertTrue(swf.mergeDuplicateTags().isEmpty());
        Assert.assertNotNull(swf.getCharacter(1));
        Assert.assertNotNull(swf.getCharacter(2));
    }

    @Test
    public void mergesSpritesWithDifferentHeaderAttribute() {
        SWF swf = new SWF();
        binaryData(swf, 1, (byte) 1);
        sprite(swf, 10, 1);
        sprite(swf, 11, 1).forceWriteAsLong = true;
        PlaceObject2Tag placement = place(swf, 11);
        swf.addTag(new ShowFrameTag(swf));

        List<SWF.MergedDuplicateTagGroup> groups = swf.mergeDuplicateTags();
        Assert.assertEquals(groups.size(), 1);
        Assert.assertEquals(groups.get(0).getTagType(), "DefineSprite");
        Assert.assertEquals(groups.get(0).getMasterId(), 10);
        Assert.assertEquals(groups.get(0).getDuplicateIds(), Arrays.asList(11));
        Assert.assertNull(swf.getCharacter(11));
        Assert.assertEquals(placement.getCharacterId(), 10);
    }
}
