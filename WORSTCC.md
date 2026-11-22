# worstcc branch changes

## Sort tags

The **worstcc** menu, placed between **Settings** and **Help**, contains **Sort tags**. The item is disabled when no SWF is selected.
**Sort tags** opens a confirmation dialog with one option and **OK** / **Cancel** buttons.

**Move root PlaceObject tags** (checked by default) sorts root `PlaceObject` tags by ascending depth inside each frame and places each tag after its character's `ExportAssets` tag, or directly after the character when no export exists. Every character and its dependencies are kept before the PlaceObject that uses them.

Unused tags are moved before the `ShowFrame` tag of the last main timeline frame, with their paired `ExportAssets` tags immediately after each tag. Character ids are assigned in final tag-list order, so ids are ascending in the list.

**Sort tags** orders character tags by their first placement. It starts at the main timeline and recursively follows `PlaceObject` tags, including the dependencies of every placed character.
Every tag placed inside a parent is listed before that parent. Dependencies of one parent keep their first-use order inside that parent.
Characters that are not reachable are kept after the reachable characters.
Each frame is ordered recursively, including sprite frames, as: `FileAttributes`, `SetBackgroundColor`, `RemoveObject` (ascending depth), exported `invisObject` tags and dependencies, exported `shadow` tags and dependencies, unused exported tags and their dependencies, `DoAction`, `FrameLabel`, remaining PlaceObject/dependency tags, then `ShowFrame`.
Tag ids are renumbered in the same order, including characters defined inside sprites. References from `ExportAssets`, `SymbolClass` and other tags are updated. Dependencies of exported characters are treated as used.
Each `ExportAssets` tag is moved immediately after the last character it exports. Dependencies of exported characters stay before the character in the same frame.
`DefineFontName` tags are moved directly after their font, and their `fontId` is updated during id renumbering.
Castle Crashers `PauseSound` tags keep their `characterId` references reserved during renumbering and move with their exported pair.
Running the command again does not change the SWF.

After sorting, an information dialog reports how many unused tags were moved to the end of the timeline. The dialog is not shown when no unused tags were found.
If the file is already sorted, the SWF stays unmodified and a "File is already sorted" dialog is shown.

## Merge duplicate tags

The **worstcc** menu contains **Merge duplicate tags** below **Sort tags**. The item is disabled when no SWF is selected.

**Merge duplicate tags** scans character definition tags for identical content. The first tag in the tag list is kept as the master. Every later tag with the same content is removed, and all references to its character id are changed to the master's character id.

Character ids referenced by `ExportAssets` tags are excluded from merging. Exported characters keep their own definition even when their content is identical to another character.

The scan repeats until no identical tags remain, because merging a character can make its parents identical. Running the command again does not change the SWF.

After processing, an information dialog reports how many duplicate tags were merged and how many bytes were freed, and lists each consolidated group as `<removed ids> -> <master tag type> <master id>`, or shows "No duplicate tags found".

## Cleanup tag list

The **worstcc** menu contains **Cleanup tag list** between **Merge duplicate tags** and **Set hasEndTag for sprites**. The item is disabled when no SWF is selected.

**Cleanup tag list** removes all `SoundStreamHead2` tags and duplicate `ExportAssets` tags. A duplicate `ExportAssets` tag has the same character ids and export names as an earlier tag; only the first tag is kept. Blank `ExportAssets` tags are duplicates of each other. The scan includes tags nested inside sprites.

After processing, an information dialog reports how many tags were removed, how many bytes were freed, and the counts by tag type, or shows "No tags to clean".

## Set hasEndTag for sprites

The **worstcc** menu contains **Set hasEndTag for sprites** below **Cleanup tag list**. The item is disabled when no SWF is selected.

**Set hasEndTag for sprites** sets `hasEndTag` to `true` on every `DefineSprite` tag, including sprites nested inside other sprites. It reports how many sprite tags were changed, or that all sprite tags already had the attribute set.

Advanced settings contain a **worstcc** tab with **Set hasEndTag to true for sprites by default** (`worstccSetHasEndTag`), enabled by default. New sprites get `hasEndTag` set to `true` when this setting is enabled.

## Clone with next highest depth

Right-click context menu on `PlaceObject` tags now offers **Clone with next highest depth**.
It performs the same action as **Clone**, then assigns the cloned `PlaceObject` tag the next highest depth of its parent sprite (`parentTimeline.getMaxDepth() + 1`).
When several `PlaceObject` tags are cloned at once, each clone receives the next free depth in sequence.
Depth is capped at 65535, the maximum unsigned 16-bit depth value.

## Re-order depths

Right-clicking a `DefineSprite` tag now offers **Re-order depths**. The dialog has **Starting depth** (default `1`), **Object depth increase** (default `3`) and **Layer depth increase** (default `500`), with **OK** and **Cancel** buttons.

The sprite's `PlaceObject` and `RemoveObject` tags are renumbered in tag order across all frames. The first depth found receives the starting depth, and each new depth receives the previous depth plus the object depth increase. A depth that appears again keeps its assigned value, including in later frames. Matching `RemoveObject` tags receive the same depth as the placement they remove.

When the scan reaches a `DoABC` or `DoABC2` tag, the current depth is increased by the layer depth increase. This separates depths of AS3 layer scripts. Running the command again with the same values does not change the SWF.

If the result would exceed depth `65535`, the SWF stays unchanged and an error dialog is shown.

## BSP tools (commit a99f8121)

Added Castle Crashers BSP line editing support. A BSP line is a `DefineSprite` with placements named `bsp1` and `bsp2`, plus a `DoAction` tag that assigns the collision type to `n_type`.

The transform panel shows a **BSP** card when the selected placement uses a BSP line sprite, or when the selected object is a waypoint sprite (`trailnode`).

- **Set line points** picks point A and point B in the preview. A green line previews the result, Shift snaps the second point to 45-degree increments, and Esc cancels.
- Point A is marked by a red dot and point B by a blue dot in free transform mode. Dragging a dot moves that endpoint and updates the line, with Shift snapping to 45-degree increments.
- **Set point A** and **Set point B** pick one endpoint independently.
- Four X/Y fields edit both endpoints numerically in pixels.
- Each point can be copied to or pasted from the clipboard as `x;y`.
- The line type combo lists the BSP types present in the SWF and switches the placement to the selected type.
- Waypoint sprites show their ID, ordered by X position and then depth.

Applying the points builds a matrix that maps the sprite-local `bsp1`/`bsp2` endpoints onto the picked world positions, preserving scale and rotation.

Launcher changes in the same commit harden Java version detection and add the `FFDEC_JVM_OPTS` environment variable, with defaults for RAM usage and G1 GC.

## Linux font antialiasing

FFDec now enables font antialiasing itself. `Main` sets `awt.useSystemAAFontSettings=on` and `swing.aatext=true` in a static initializer, before any AWT or Swing text painting.

Linux launchers no longer need `-Dawt.useSystemAAFontSettings=on`. The `FFDEC_JVM_OPTS` defaults only keep the RAM and G1 GC options.
An explicit `-Dawt.useSystemAAFontSettings=off` still disables antialiasing, because the code only sets the property when it is undefined.

## XDG Desktop Portal file dialogs

On Linux, the **Use native file dialogs** setting now opens the XDG Desktop Portal `org.freedesktop.portal.FileChooser` directly over D-Bus.

This makes portal backends such as termfilechooser work without `GTK_USE_PORTAL=1`, an `LD_PRELOAD` shim, or a custom `.desktop` file. The AWT `FileDialog` is still used as a fallback when the portal is unavailable.

Open, save, multiple selection and directory selection are supported. File filters are passed to the portal; backends that do not support filters ignore them.

## Create tag from file in classic interface

The **File / Import / Create tag from file...** items now work in the classic menu. They are leaf menu items, like in the ribbon interface, so selecting one opens the **Select tag position** dialog.

## Tag list font smoothing

The tag list cell renderer installs the desktop text rendering hints before painting. Tag list text is now antialiased in the ribbon interface, where the tree uses the basic tree UI instead of the Substance tree UI.

## Preview background color setting

The background color picked in the SWF preview or player is now stored in the advanced setting `worstccPreviewBackgroundColor` and restored on the next launch.

The setting appears in the **worstcc** tab of the advanced settings as **Preview background color**. When the setting has no value, the preview keeps using the interface default background color.

## Castle Crashers PauseSound tag

The `castle_crashers` SWF profile now decodes unknown tag 142 as `PauseSound`. The first four bytes of the tag data are the referenced sound tag ID in the tag list; the remaining bytes are kept as unknown data, so a save round-trip preserves the payload.

The tag list shows `PauseSound` with the `DefineSound` icon.
