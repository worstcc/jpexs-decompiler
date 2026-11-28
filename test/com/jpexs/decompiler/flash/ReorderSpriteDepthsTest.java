/*
 *  Copyright (C) 2026 JPEXS
 *
 *  This program is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  any later version.
 */
package com.jpexs.decompiler.flash;

import static org.testng.Assert.assertEquals;

import com.jpexs.decompiler.flash.tags.DefineSpriteTag;
import com.jpexs.decompiler.flash.tags.PlaceObject2Tag;
import com.jpexs.decompiler.flash.tags.RemoveObject2Tag;
import com.jpexs.decompiler.flash.types.MATRIX;
import org.testng.annotations.Test;

public class ReorderSpriteDepthsTest {

    @Test
    public void duplicateDepthsReceiveUniqueDepths() {
        SWF swf = new SWF();
        DefineSpriteTag sprite = new DefineSpriteTag(swf);
        swf.addTag(sprite);
        PlaceObject2Tag[] tags = {
            place(sprite, 1),
            place(sprite, 2),
            place(sprite, 3),
            place(sprite, 2),
            place(sprite, 4),
            place(sprite, 5)
        };

        assertEquals(swf.reorderSpriteDepths(sprite, 1, 3, 500), 5);
        int[] expectedDepths = {1, 4, 7, 10, 13, 16};
        for (int i = 0; i < tags.length; i++) {
            assertEquals(tags[i].getDepth(), expectedDepths[i], "Tag " + i);
        }

        assertEquals(swf.reorderSpriteDepths(sprite, 1, 3, 500), 0,
                "Running the operation again does not change the sprite");
    }

    @Test
    public void removeTagsFollowTheMostRecentPlacement() {
        SWF swf = new SWF();
        DefineSpriteTag sprite = new DefineSpriteTag(swf);
        swf.addTag(sprite);
        PlaceObject2Tag first = place(sprite, 2);
        PlaceObject2Tag second = place(sprite, 2);
        RemoveObject2Tag remove = remove(sprite, 2);
        PlaceObject2Tag afterRemove = place(sprite, 2);

        assertEquals(swf.reorderSpriteDepths(sprite, 1, 3, 500), 4);
        assertEquals(first.getDepth(), 1);
        assertEquals(second.getDepth(), 4);
        assertEquals(remove.getDepth(), 4);
        assertEquals(afterRemove.getDepth(), 7);
    }

    private static PlaceObject2Tag place(DefineSpriteTag sprite, int depth) {
        PlaceObject2Tag tag = new PlaceObject2Tag(sprite.getSwf(), false, depth, -1,
                new MATRIX(), null, -1, null, -1, null);
        sprite.addTag(tag);
        return tag;
    }

    private static RemoveObject2Tag remove(DefineSpriteTag sprite, int depth) {
        RemoveObject2Tag tag = new RemoveObject2Tag(sprite.getSwf());
        tag.setDepth(depth);
        sprite.addTag(tag);
        return tag;
    }
}
