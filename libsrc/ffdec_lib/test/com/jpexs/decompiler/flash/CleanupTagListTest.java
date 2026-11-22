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

import com.jpexs.decompiler.flash.tags.DefineSpriteTag;
import com.jpexs.decompiler.flash.tags.ExportAssetsTag;
import com.jpexs.decompiler.flash.tags.ShowFrameTag;
import com.jpexs.decompiler.flash.tags.SoundStreamHead2Tag;
import com.jpexs.decompiler.flash.tags.Tag;
import org.testng.Assert;
import org.testng.annotations.Test;

public class CleanupTagListTest {

    private static ExportAssetsTag export(SWF swf, int characterId, String name) {
        ExportAssetsTag tag = new ExportAssetsTag(swf);
        tag.tags.add(characterId);
        tag.names.add(name);
        swf.addTag(tag);
        return tag;
    }

    private static boolean containsTag(Iterable<Tag> tagList, Tag tag) {
        for (Tag current : tagList) {
            if (current == tag) {
                return true;
            }
        }
        return false;
    }

    @Test
    public void removesDuplicateExportAssetsTagsAndKeepsTheFirst() {
        SWF swf = new SWF();
        ExportAssetsTag firstA = export(swf, 1, "a");
        ExportAssetsTag secondA = export(swf, 1, "a");
        ExportAssetsTag firstB = export(swf, 2, "b");
        ExportAssetsTag secondB = export(swf, 2, "b");
        swf.addTag(new ShowFrameTag(swf));

        SWF.CleanupTagListResult result = swf.cleanupTagList();
        Assert.assertEquals(result.getRemovedCount(), 2);
        Assert.assertEquals(result.getRemovedDuplicateExportAssetsCount(), 2);
        Assert.assertEquals(result.getRemovedSoundStreamHead2Count(), 0);
        Assert.assertTrue(result.getRemovedBytes() > 0);
        Assert.assertTrue(containsTag(swf.getTags(), firstA));
        Assert.assertFalse(containsTag(swf.getTags(), secondA));
        Assert.assertTrue(containsTag(swf.getTags(), firstB));
        Assert.assertFalse(containsTag(swf.getTags(), secondB));
        Assert.assertEquals(swf.cleanupTagList().getRemovedCount(), 0);
    }

    @Test
    public void removesDuplicateAndBlankExportAssetsTagsInsideSprites() {
        SWF swf = new SWF();
        ExportAssetsTag firstBlank = new ExportAssetsTag(swf);
        swf.addTag(firstBlank);
        DefineSpriteTag sprite = new DefineSpriteTag(swf);
        sprite.spriteId = 1;
        sprite.frameCount = 1;
        ExportAssetsTag nestedDuplicate = new ExportAssetsTag(swf);
        sprite.addTag(nestedDuplicate);
        ExportAssetsTag nestedUnique = new ExportAssetsTag(swf);
        nestedUnique.tags.add(2);
        nestedUnique.names.add("nested");
        sprite.addTag(nestedUnique);
        sprite.addTag(new ShowFrameTag(swf));
        swf.addTag(sprite);
        swf.addTag(new ShowFrameTag(swf));

        SWF.CleanupTagListResult result = swf.cleanupTagList();
        Assert.assertEquals(result.getRemovedDuplicateExportAssetsCount(), 1);
        Assert.assertTrue(containsTag(swf.getTags(), firstBlank));
        Assert.assertFalse(containsTag(sprite.getTags(), nestedDuplicate));
        Assert.assertTrue(containsTag(sprite.getTags(), nestedUnique));
    }

    @Test
    public void removesAllSoundStreamHead2TagsIncludingNested() {
        SWF swf = new SWF();
        SoundStreamHead2Tag rootTag = new SoundStreamHead2Tag(swf);
        swf.addTag(rootTag);
        DefineSpriteTag sprite = new DefineSpriteTag(swf);
        sprite.spriteId = 1;
        sprite.frameCount = 1;
        SoundStreamHead2Tag nestedTag = new SoundStreamHead2Tag(swf);
        sprite.addTag(nestedTag);
        sprite.addTag(new ShowFrameTag(swf));
        swf.addTag(sprite);
        swf.addTag(new ShowFrameTag(swf));

        SWF.CleanupTagListResult result = swf.cleanupTagList();
        Assert.assertEquals(result.getRemovedSoundStreamHead2Count(), 2);
        Assert.assertFalse(containsTag(swf.getTags(), rootTag));
        Assert.assertFalse(containsTag(sprite.getTags(), nestedTag));
        Assert.assertEquals(swf.cleanupTagList().getRemovedCount(), 0);
    }
}
