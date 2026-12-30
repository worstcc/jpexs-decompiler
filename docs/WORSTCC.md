# worstcc branch changes

## Sort tags

The **worstcc** menu, placed between **Settings** and **Help**, contains **Sort tags**. The item is disabled when no SWF is selected.
**Sort tags** opens a confirmation dialog with one option and **OK** / **Cancel** buttons.

**Move root PlaceObject tags** (checked by default) sorts root `PlaceObject` tags by ascending depth inside each frame and places each tag after its character's `ExportAssets` tag, or directly after the character when no export exists. Every character and its dependencies are kept before the PlaceObject that uses them.

Unused tags are moved before the `ShowFrame` tag of the last main timeline frame, with their paired `ExportAssets` tags immediately after each tag. Character ids are assigned in final tag-list order, so ids are ascending in the list.

**Sort tags** orders character tags by their first placement. It starts at the main timeline and recursively follows `PlaceObject` tags, including the dependencies of every placed character.
Every tag placed inside a parent is listed before that parent. Dependencies of one parent keep their first-use order inside that parent.
Dependencies of exported and unused characters are ordered before their parents too, so a sprite never references a character with a higher ID.
Each character is defined in the earliest main timeline frame where it is needed: the frame of its first placement, or the frame of the first parent that depends on it. A dependency is never defined in a later frame than its parent.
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

Tags whose `forceWriteAsLong` header attribute differs are not merged, because their tag headers would change. `DefineSprite` tags are the exception: sprites merge even when this attribute differs.

Shape tags are compared by outline and styles instead of serialized records. Shapes that describe the same outline but start at a different vertex merge.

A sprite with one frame and one simple placement merges with another such sprite when both show the same shape at the same size and styles. The placement matrix may differ, so a scaled small shape merges with a larger identical shape. Small translation differences are ignored.

An exported character is never removed. It can serve as the master, so unexported duplicates merge into it, but it never merges into another tag.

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

## Insert frame on sprite creation

New `DefineSprite` tags created from the tag list menus get one `ShowFrame` tag inside, so the sprite starts with a single empty frame and a frame count of 1. This applies to **Add tag**, **Add multiple tags**, and the class creation actions.

Advanced settings contain **Automatically insert frame on sprite creation** (`worstccInsertFrameOnSpriteCreation`) in the **worstcc** tab, below **Set hasEndTag to true for sprites by default**, enabled by default. Sprites created by import, symbol conversion, and BSP tools are unchanged because those actions create their own frames.

## Clone with increased depth

Right-click context menu on `PlaceObject` tags now offers **Clone with increased depth**.
It performs the same action as **Clone**, then assigns the cloned `PlaceObject` tag the next free depth above the selected tag in its current frame. Depths already used in that frame are skipped, so the clone sits adjacent to the selection in stacking order.
Press `Ctrl+D` with `PlaceObject` tags selected to run the same action. The hotkey works from any pane of the main window, including the tag list, and is ignored while typing in a text field.
When several `PlaceObject` tags are cloned at once, each clone receives the next free depth above its own source tag. Clone depths never collide with each other.
When only one object is cloned, the new clone automatically enters transform mode, the same as pressing **Transform** in the preview. Transform mode is skipped when several objects are cloned at once.
Depth is capped at 65535, the maximum unsigned 16-bit depth value. If no free depth above a selected tag is available, nothing is cloned and an error is shown.

## Clone with decreased depth

Right-click context menu on `PlaceObject` tags now offers **Clone with decreased depth** below **Clone with increased depth**.
It performs the same action as **Clone**, then assigns the cloned `PlaceObject` tag the next free depth below the selected tag in its current frame. Depths already used in that frame are skipped, so the clone sits adjacent to the selection in stacking order.
Press `Ctrl+Shift+D` with `PlaceObject` tags selected to run the same action. The hotkey works from any pane of the main window, including the tag list, and is ignored while typing in a text field. Without a `PlaceObject` selection, `Ctrl+Shift+D` still clears the error log.
When several `PlaceObject` tags are cloned at once, each clone receives the next free depth below its own source tag. Clone depths never collide with each other.
A single clone enters transform mode automatically under the same conditions as **Clone with increased depth**.
Depth is capped at 1, the minimum usable depth value. If no free depth below a selected tag is available, nothing is cloned and an error is shown.

Cloning selects the new tags in the tag list. Cloning several tags at once selects every clone.
With reduced depth, clones are inserted before the original selection as one batch: `A`, `B`, `C` becomes clone of `A`, clone of `B`, clone of `C`, `A`, `B`, `C`.
The other clone actions place all clones after the original selection as one batch: `A`, `B`, `C` becomes `A`, `B`, `C`, clone of `A`, clone of `B`, clone of `C`.
Cloned frames are appended after the last selected frame in the same way.

## Re-order depths

Right-clicking a `DefineSprite` tag now offers **Re-order depths**. The dialog has **Starting depth** (default `1`), **Object depth increase** (default `3`) and **Layer depth increase** (default `500`), with **OK** and **Cancel** buttons.

The sprite's `PlaceObject` and `RemoveObject` tags are renumbered in tag order across all frames. Every `PlaceObject` tag receives its own new depth, even when an earlier tag already used the same depth. The first tag receives the starting depth, and each following `PlaceObject` receives the previous new depth plus the object depth increase. A `RemoveObject` tag receives the new depth of the most recent placement at its original depth.

When the scan reaches a `DoABC` or `DoABC2` tag, the current depth is increased by the layer depth increase. This separates depths of AS3 layer scripts. Running the command again with the same values does not change the SWF.

If the result would exceed depth `65535`, the SWF stays unchanged and an error dialog is shown.

## BSP tools

Added Castle Crashers BSP line editing support. A BSP line is a `DefineSprite` with placements named `bsp1` and `bsp2`, plus a `DoAction` tag that assigns the collision type to `n_type`.

The transform panel shows a **BSP** card when the selected placement uses a BSP line sprite, or when the selected object is a waypoint sprite (`trailnode`).

- **Set line points** picks point A and point B in the preview. A green line previews the result, Shift snaps the second point to 45-degree increments, and Esc cancels.
- Point A is marked by a red dot and point B by a blue dot in free transform mode. Dragging a dot moves that endpoint and updates the line. Shift snaps the dragged endpoint to 45-degree increments.
- BSP endpoint snapping uses an 8-pixel radius when Shift is not held. A dragged or picked point snaps to the `bsp1`/`bsp2` endpoints of other BSP lines on the same frame. The first point of **Set line points** uses a 16-pixel radius. The green preview line shows the snapped position.
- **Set point A** and **Set point B** pick one endpoint independently. Shift snaps the picked point to 45-degree increments from the other endpoint.
- Four X/Y fields edit both endpoints numerically in pixels.
- Each point can be copied to or pasted from the clipboard as `x;y`.
- The line type combo lists the BSP types present in the SWF and switches the placement to the selected type.
- Waypoint sprites show their ID, ordered by X position and then depth. The ID updates while the waypoint is transformed.

Applying the points builds a matrix that maps the sprite-local `bsp1`/`bsp2` endpoints onto the picked world positions, preserving scale and rotation.

Launcher changes harden Java version detection and add the `FFDEC_JVM_OPTS` environment variable, with defaults for RAM usage and G1 GC.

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

## Tree view font smoothing

Tree cell renderers install the desktop text rendering hints before painting. The tag list cell renderer does this directly, and the other tree renderers extend `SmoothTreeCellRenderer`, which does the same for the **Attributes** pane, tag tree, dump tree, ABC explorer, position dialogs, depth state panel and AddScript dialogs. Their text is now antialiased in the ribbon interface, where the trees use the basic tree UI instead of the Substance tree UI.

## Preview ruler font smoothing

The preview ruler numbers are drawn with the desktop text rendering hints, so they are smoothed like the rest of the interface.

## Resource grid font smoothing

The item labels in the **Resources** view grid are drawn with the desktop text rendering hints, so the grid is smoothed in both the ribbon and classic interfaces.

## Preview background color setting

The background color picked in the SWF preview or player is now stored in the advanced setting `worstccPreviewBackgroundColor` and restored on the next launch.

The setting appears in the **worstcc** tab of the advanced settings as **Preview background color**. When the setting has no value, the preview keeps using the interface default background color.

## Castle Crashers PauseSound tag

The `castle_crashers` SWF profile now decodes unknown tag 142 as `PauseSound`. The first four bytes of the tag data are the referenced sound tag ID in the tag list; the remaining bytes are kept as unknown data, so a save round-trip preserves the payload.

The tag list shows `PauseSound` with the `DefineSound` icon.

## Castle tools repository path setting

The **worstcc** tab of the advanced settings contains **castle-tools repository path** (`worstccCastleToolsPath`). The setting stores the directory of the `castle-tools` repository and is empty by default.

Like the other path settings, the value is a plain path. The advanced settings accept an empty value or any directory. The castle-tools repository check runs when the tools use the path: the directory must contain `bsp.rb`, `pixl.rb`, `Gemfile` and a `readme.md` that mentions `castle-tools`.

## Castle Crashers path setting

The **worstcc** tab of the advanced settings contains **Castle Crashers path** (`worstccCastleCrashersPath`). The setting stores the Castle Crashers game directory and is empty by default.

Files created by castle-tools scripts are moved here. For example, `.pak` files generated by `bsp.rb` are moved to `(Castle Crashers path)/data/bsps`, overwriting a destination file that already exists.

The setting is validated when the Create BSP dialog is confirmed with **Save BSP to game directory** checked. The path must already have a `data/bsps` directory, otherwise the dialog shows an error and stays open.

## Save file to game

The **worstcc** menu contains **Save file to game** above **Create BSP**, below the separator. The item is disabled when no SWF is selected.
Press `Ctrl+Shift+Alt+S` to run **Save file to game** from anywhere in the main window. The hotkey is ignored while no SWF is selected or a background task is running.

The dialog has these options:

- **Skip scripts structure sync** passes `--skipStructure` to `syncScripts.rb`. It is off by default and not remembered.
- **Scripts path:** selects the scripts directory with a text field and folder button like the path settings in the advanced settings. The choice is remembered in `worstccLastSyncScriptsPath`.

On OK the current SWF file is saved if it has unsaved changes. Then `syncScripts.rb` runs with the SWF and the scripts path. After it succeeds, `compile.rb` runs with the SWF and the `data` subdirectory of the Castle Crashers path. `compile.rb` expects the game data directory, which contains the `game` and `levels` folders.

The castle-tools repository path must pass the repository check. The Castle Crashers path must contain `data/game` and `data/levels`.

An information dialog reports that the file was imported to the game, with the destination pak path. A failed run shows the exit code and the last output lines.

## Create BSP

The **worstcc** menu contains **Create BSP** below a separator under the tag tools. The item is disabled when no SWF is selected.
Press `Ctrl+Shift+Alt+B` to run **Create BSP** from anywhere in the main window. The hotkey is ignored while no SWF is selected or a background task is running.

The dialog has these options, all off or blank by default:

- **BSP name** is required and passes `--name`. Only letters, digits, underscores and hyphens are accepted.
- **Save BSP to game directory** sends the output to `(Castle Crashers path)/data/bsps` instead of the SWF directory. OK is rejected when the path is empty or has no `data/bsps` directory.
- **Save level SWF to game directory** opens the **Save file to game** dialog after the BSP file is created.
- **Close viewer automatically** passes `--auto`.
- **Use vanilla BSP creation functions** passes `--vanilla`.
- **Create an unbalanced BSP** passes `--unbalanced`.
- **Create for non-remastered game versions** passes `--brec`.

The save-to-game option, the save-level-SWF option, the close-viewer option and the BSP name are stored in `worstccLastBspSaveToGame`, `worstccLastBspSaveLevelSwf`, `worstccLastBspAuto` and `worstccLastBspName`, and restored the next time the dialog opens.

The current SWF file is the input. Unsaved changes are saved first. The script runs in the background, and an information dialog reports the created `.pak` file. A failed run shows the exit code and the last output lines.

The `castle-tools` repository path must be configured and must pass the repository check. The destination `.pak` file is overwritten when it already exists.

## Transform invisible objects

Objects with empty bounds, such as empty sprites, now get a transform frame in the preview.
The frame is a 1 by 1 pixel box centered on the placement origin at 100% preview zoom.
Move, resize, rotate, skew and the transform panel fields work on this frame, so an invisible object can be transformed like a regular object.

## Attribute editing in Editor Mode

In **Editor Mode**, the **Save** and **Cancel** buttons of the Attributes pane become enabled as soon as a value editor opens.
The extra click into empty pane space is no longer needed to commit the value and enable the buttons.
Pressing **Save** commits the open value editor before saving the tag.

## Preview panning

Dragging the SWF preview now pans axes that fit the viewport. A zoomed-out scene is no longer recentered during the drag, so vertical and horizontal movement are not restricted on a fitting axis.

In transform mode, dragging the preview moves the preview together with the transformation point. The transformation point no longer moves on its own.

## Center selection on cursor

Press `Ctrl+E` in transform mode to move the selected objects so the center of their transform frame sits on the mouse pointer.
The hotkey only works while the SWF preview has focus and the pointer is inside it.
The move updates the in-progress transform, so **Save** and **Cancel** keep their normal behavior.

## Undo hotkey

`Ctrl+Z` triggers undo when the main window is active and focus is not in a text input. Text inputs keep their own undo.
In interfaces that do not use the system application menu, the **File / History / Undo** menu item shows the `Ctrl+Z` shortcut.

## Tag list refresh after Simple editor edits

Editing frames in the Simple editor now refreshes the tag tree and the tag list after the change. Deleted objects and their placement tags disappear from the tag list immediately instead of staying visible until the SWF is saved. Undo and redo refresh the lists in the same way.

## Large selection transform frame

The transform frame of a selection with more than 100 objects now uses the character bounds instead of the full outline geometry.
The same applies when a single large sprite has more than 100 placed objects, such as the level sprite of a Castle Crashers level.
Selections of this size no longer spend seconds building outlines on every preview update. The frame can be slightly larger than the exact object outline when shapes are rotated.

## Sprite transform with inherited matrices

Transforming a sprite from the preview now moves every object inside the sprite. An object whose `PlaceObject` tag has no matrix inherits the matrix of the previous placement at the same depth, or starts with the identity matrix when it is a new placement. The transformed matrix is stored on the tag and `placeFlagHasMatrix` is set, so the object moves with the rest of the sprite. A `RemoveObject` tag clears the inherited matrix for its depth.

## Center selection at origin

The **Basic** card of the transform panel now contains a **Center** button. It moves the selection so the center of its bounding box sits at the origin `(0, 0)`.

This is equivalent to entering `0, 0` in the **Move** fields with **Relative** unchecked and then moving by `-(width / 2), -(height / 2)` with **Relative** checked. The button applies to the current in-progress transform like the other transform panel buttons.

## Onion skin in preview

The **worstcc** settings tab contains **Show previous frame (onion skin)**, off by default. When enabled, previews that show a selected frame also draw the previous frame of the same timeline as a flat, translucent overlay over the current frame. The overlay is drawn at 35% opacity.

The overlay appears when a `Frame` node (frame 1, frame 2, and so on) is selected directly, and when a `PlaceObject` inside a `DefineSprite` is selected.

The overlay is part of the rendered preview image, so it cannot be hovered, selected, or transformed. It is composited above the current frame, so current-frame objects do not hide the ghost of an object that moved out from behind them. Selection outlines and transform handles stay on top of both. Frame 0 has no overlay because there is no previous frame. Stepping through frames in the preview moves the overlay to the frame before the displayed one.

The overlay is not shown when a sprite or the SWF is viewed directly with the playback bar, nor for shapes, buttons, or sprites opened from within the preview.

## Disable subsprite animations

The **worstcc** settings tab contains **Disable subsprite animations**, off by default. When enabled, placed sprites in every preview stay frozen instead of cycling through their own timelines, even while the preview plays or the **Freeze** toggle is off. The containing timeline still advances normally, so each base frame can be authored without the helmet, emblem, shield, weapon, or other subsprite variants changing underneath.

## Transform hotkeys

Press `Ctrl+T` to enter transform mode when the **Transform** button is available. The hotkey works from any pane of the main window and is ignored while typing in a text field.
In transform mode, press `Esc` to cancel the in-progress transform. This is equivalent to pressing the **Cancel** button.
Press `Ctrl+S` to save the transform. This is equivalent to pressing the **Save** button.
Both transform-mode hotkeys work for object transforms and character image transforms, including while focus is in the transform panel fields.
