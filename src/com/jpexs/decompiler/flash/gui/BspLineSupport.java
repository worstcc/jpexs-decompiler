/*
 *  Copyright (C) 2026 JPEXS
 * 
 *  This program is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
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

import com.jpexs.decompiler.flash.SWF;
import com.jpexs.decompiler.flash.action.Action;
import com.jpexs.decompiler.flash.action.swf4.ActionPush;
import com.jpexs.decompiler.flash.action.swf4.ConstantIndex;
import com.jpexs.decompiler.flash.tags.DefineSpriteTag;
import com.jpexs.decompiler.flash.tags.DoActionTag;
import com.jpexs.decompiler.flash.tags.Tag;
import com.jpexs.decompiler.flash.tags.base.CharacterTag;
import com.jpexs.decompiler.flash.tags.base.PlaceObjectTypeTag;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Castle Crashers BSP line helpers. A BSP line is a DefineSprite with bsp1/bsp2
 * placement markers and a DoAction tag which assigns the collision type to
 * n_type.
 *
 * @author JPEXS
 */
final class BspLineSupport {

    private BspLineSupport() {
    }

    static boolean isBspLine(CharacterTag character) {
        if (!(character instanceof DefineSpriteTag)) {
            return false;
        }
        DefineSpriteTag sprite = (DefineSpriteTag) character;
        return getType(sprite) != null
                && hasNamedChild(sprite, "bsp1")
                && hasNamedChild(sprite, "bsp2");
    }

    static boolean isWaypoint(CharacterTag character) {
        if (!(character instanceof DefineSpriteTag)) {
            return false;
        }
        DefineSpriteTag sprite = (DefineSpriteTag) character;
        return getType(sprite) != null && hasNamedChild(sprite, "trailnode");
    }

    static Integer getType(DefineSpriteTag sprite) {
        for (Tag tag : sprite.getTags()) {
            if (!(tag instanceof DoActionTag)) {
                continue;
            }
            try {
                boolean afterName = false;
                for (Action action : ((DoActionTag) tag).getActions()) {
                    if (!(action instanceof ActionPush)) {
                        continue;
                    }
                    ActionPush push = (ActionPush) action;
                    for (Object value : push.values) {
                        if (!afterName) {
                            if ("n_type".equals(stringValue(value, push))) {
                                afterName = true;
                            }
                        } else {
                            Integer number = intValue(value);
                            if (number != null) {
                                return number;
                            }
                        }
                    }
                }
            } catch (InterruptedException ex) {
                // The type is only used for an optional editor feature.
            }
        }
        return null;
    }

    private static boolean hasNamedChild(DefineSpriteTag sprite, String name) {
        for (Tag tag : sprite.getTags()) {
            if (tag instanceof PlaceObjectTypeTag
                    && name.equals(((PlaceObjectTypeTag) tag).getInstanceName())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns the origin of a named placement in sprite-local twips.
     */
    static Point2D getEndpoint(DefineSpriteTag sprite, String name) {
        for (Tag tag : sprite.getTags()) {
            if (tag instanceof PlaceObjectTypeTag
                    && name.equals(((PlaceObjectTypeTag) tag).getInstanceName())) {
                PlaceObjectTypeTag place = (PlaceObjectTypeTag) tag;
                if (place.getMatrix() == null) {
                    return new Point2D.Double(0, 0);
                }
                return new Point2D.Double(place.getMatrix().translateX, place.getMatrix().translateY);
            }
        }
        return null;
    }

    static List<BspType> getTypes(SWF swf) {
        Map<Integer, BspType> types = new TreeMap<>();
        for (CharacterTag character : swf.getCharacters(true).values()) {
            if (!isBspLine(character)) {
                continue;
            }
            DefineSpriteTag sprite = (DefineSpriteTag) character;
            Integer type = getType(sprite);
            if (type != null) {
                types.putIfAbsent(type, new BspType(type, character.getCharacterId()));
            }
        }
        return new ArrayList<>(types.values());
    }

    static Point2D snapTo45Degrees(Point2D pointA, Point2D pointB) {
        double dx = pointB.getX() - pointA.getX();
        double dy = pointB.getY() - pointA.getY();
        double length = Math.hypot(dx, dy);
        if (length < 1e-9) {
            return pointB;
        }
        double step = Math.PI / 4;
        double angle = Math.round(Math.atan2(dy, dx) / step) * step;
        return new Point2D.Double(
                pointA.getX() + Math.cos(angle) * length,
                pointA.getY() + Math.sin(angle) * length
        );
    }

    static String typeName(int type) {
        switch (type) {
            case 1:
                return "plain";
            case 2:
                return "slide";
            case 3:
                return "slope";
            case 4:
                return "ledge";
            case 5:
                return "ledge slide";
            case 6:
                return "ledge slope";
            case 100:
                return "stairs";
            case 101:
                return "stairs entry";
            case 200:
                return "deathbox";
            case 300:
                return "water";
            case 400:
                return "exit";
            case 700:
                return "function";
            case 1000:
                return "table";
            default:
                return "custom";
        }
    }

    private static String stringValue(Object value, ActionPush push) {
        if (value instanceof String) {
            return (String) value;
        }
        if (value instanceof ConstantIndex) {
            int index = ((ConstantIndex) value).index;
            if (push.constantPool != null && index >= 0 && index < push.constantPool.size()) {
                return push.constantPool.get(index);
            }
        }
        return null;
    }

    private static Integer intValue(Object value) {
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value instanceof Boolean) {
            return (Boolean) value ? 1 : 0;
        }
        return null;
    }

    static final class BspType implements Comparable<BspType> {

        final int type;
        final int characterId;

        BspType(int type, int characterId) {
            this.type = type;
            this.characterId = characterId;
        }

        @Override
        public int compareTo(BspType other) {
            return Integer.compare(type, other.type);
        }

        @Override
        public String toString() {
            return typeName(type) + " (" + type + ")";
        }
    }
}
