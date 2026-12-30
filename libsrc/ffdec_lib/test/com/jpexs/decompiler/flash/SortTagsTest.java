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

import com.jpexs.decompiler.flash.tags.DefineShape4Tag;
import com.jpexs.decompiler.flash.tags.DefineSpriteTag;
import com.jpexs.decompiler.flash.tags.ExportAssetsTag;
import com.jpexs.decompiler.flash.tags.PlaceObject2Tag;
import com.jpexs.decompiler.flash.tags.ShowFrameTag;
import com.jpexs.decompiler.flash.tags.Tag;
import com.jpexs.decompiler.flash.types.RECT;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SortTagsTest {

    private static PlaceObject2Tag place(SWF swf, int characterId) {
        PlaceObject2Tag place = new PlaceObject2Tag(swf);
        place.depth = 1;
        place.placeFlagHasCharacter = true;
        place.characterId = characterId;
        return place;
    }

    private static DefineShape4Tag shape(SWF swf, int shapeId) {
        DefineShape4Tag shape = new DefineShape4Tag(swf);
        shape.shapeId = shapeId;
        shape.shapeBounds = new RECT(0, 20, 0, 20);
        shape.edgeBounds = new RECT(shape.shapeBounds);
        return shape;
    }

    private static int frameOf(SWF swf, Tag tag) {
        int frame = 0;
        for (Tag current : swf.getTags()) {
            if (current == tag) {
                return frame;
            }
            if (current instanceof ShowFrameTag) {
                frame++;
            }
        }
        throw new AssertionError("Tag not found");
    }

    private static int indexOf(SWF swf, Tag tag) {
        for (int i = 0; i < swf.getTags().size(); i++) {
            if (swf.getTags().get(i) == tag) {
                return i;
            }
        }
        throw new AssertionError("Tag not found");
    }

    @Test
    public void characterMovesToFirstPlacementFrame() {
        SWF swf = new SWF();
        DefineShape4Tag shape = new DefineShape4Tag(swf);
        shape.shapeId = 1;
        shape.shapeBounds = new RECT(0, 20, 0, 20);
        shape.edgeBounds = new RECT(shape.shapeBounds);
        swf.addTag(shape);

        DefineSpriteTag sprite = new DefineSpriteTag(swf);
        sprite.spriteId = 2;
        sprite.frameCount = 1;
        sprite.addTag(place(swf, 1));
        sprite.addTag(new ShowFrameTag(swf));
        swf.addTag(sprite);

        swf.addTag(new ShowFrameTag(swf));
        swf.addTag(place(swf, 2));
        swf.addTag(new ShowFrameTag(swf));

        Assert.assertTrue(swf.sortTagsByMainTimeline(true));
        Assert.assertEquals(frameOf(swf, sprite), 1);
        Assert.assertEquals(frameOf(swf, shape), 1);
        Assert.assertTrue(indexOf(swf, shape) < indexOf(swf, sprite));
        Assert.assertFalse(swf.sortTagsByMainTimeline(true));
    }

    @Test
    public void dependencyUsedEarlierStaysInEarlierFrame() {
        SWF swf = new SWF();
        DefineShape4Tag shape = shape(swf, 1);
        swf.addTag(shape);
        swf.addTag(place(swf, 1));
        swf.addTag(new ShowFrameTag(swf));

        DefineSpriteTag sprite = new DefineSpriteTag(swf);
        sprite.spriteId = 2;
        sprite.frameCount = 1;
        sprite.addTag(place(swf, 1));
        sprite.addTag(new ShowFrameTag(swf));
        swf.addTag(sprite);
        swf.addTag(place(swf, 2));
        swf.addTag(new ShowFrameTag(swf));

        swf.sortTagsByMainTimeline(true);
        Assert.assertEquals(frameOf(swf, shape), 0);
        Assert.assertEquals(frameOf(swf, sprite), 1);
        Assert.assertFalse(swf.sortTagsByMainTimeline(true));
    }

    @Test
    public void unusedParentFollowsReferencedChild() {
        SWF swf = new SWF();
        DefineShape4Tag child = shape(swf, 2);
        DefineSpriteTag sprite = new DefineSpriteTag(swf);
        sprite.spriteId = 1;
        sprite.frameCount = 1;
        sprite.addTag(place(swf, 2));
        sprite.addTag(new ShowFrameTag(swf));
        swf.addTag(sprite);
        swf.addTag(child);
        swf.addTag(new ShowFrameTag(swf));

        Assert.assertTrue(swf.sortTagsByMainTimeline(true));
        Assert.assertTrue(indexOf(swf, child) < indexOf(swf, sprite));
        Assert.assertTrue(child.shapeId < sprite.spriteId);
        Assert.assertFalse(swf.sortTagsByMainTimeline(true));
    }

    @Test
    public void dependenciesOfExportedCharacterAreDependencyOrdered() {
        SWF swf = new SWF();
        DefineShape4Tag child = shape(swf, 3);
        DefineSpriteTag parent = new DefineSpriteTag(swf);
        parent.spriteId = 2;
        parent.frameCount = 1;
        parent.addTag(place(swf, 3));
        parent.addTag(new ShowFrameTag(swf));
        DefineSpriteTag exported = new DefineSpriteTag(swf);
        exported.spriteId = 1;
        exported.frameCount = 1;
        exported.addTag(place(swf, 2));
        exported.addTag(new ShowFrameTag(swf));
        ExportAssetsTag exports = new ExportAssetsTag(swf);
        exports.tags.add(1);
        exports.names.add("root");

        swf.addTag(parent);
        swf.addTag(child);
        swf.addTag(exported);
        swf.addTag(exports);
        swf.addTag(new ShowFrameTag(swf));

        Assert.assertTrue(swf.sortTagsByMainTimeline(true));
        Assert.assertTrue(indexOf(swf, child) < indexOf(swf, parent));
        Assert.assertTrue(indexOf(swf, parent) < indexOf(swf, exported));
        Assert.assertTrue(child.shapeId < parent.spriteId);
        Assert.assertFalse(swf.sortTagsByMainTimeline(true));
    }
}
