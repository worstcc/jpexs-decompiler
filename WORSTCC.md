# worstcc branch changes

## Clone with next highest depth

Right-click context menu on `PlaceObject` tags now offers **Clone with next highest depth**.
It performs the same action as **Clone**, then assigns the cloned `PlaceObject` tag the next highest depth of its parent sprite (`parentTimeline.getMaxDepth() + 1`).
When several `PlaceObject` tags are cloned at once, each clone receives the next free depth in sequence.
Depth is capped at 65535, the maximum unsigned 16-bit depth value.

## BSP tools (commit a99f8121)

Added Castle Crashers BSP line editing support. A BSP line is a `DefineSprite` with placements named `bsp1` and `bsp2`, plus a `DoAction` tag that assigns the collision type to `n_type`.

The transform panel shows a **BSP** card when the selected placement uses a BSP line sprite, or when the selected object is a waypoint sprite (`trailnode`).

- **Set line points** picks point A and point B in the preview. A green line previews the result, Shift snaps the second point to 45-degree increments, and Esc cancels.
- **Set point A** and **Set point B** pick one endpoint independently.
- Four X/Y fields edit both endpoints numerically in pixels.
- Each point can be copied to or pasted from the clipboard as `x;y`.
- The line type combo lists the BSP types present in the SWF and switches the placement to the selected type.
- Waypoint sprites show their ID, ordered by X position and then depth.

Applying the points builds a matrix that maps the sprite-local `bsp1`/`bsp2` endpoints onto the picked world positions, preserving scale and rotation.

Launcher changes in the same commit harden Java version detection and add the `FFDEC_JVM_OPTS` environment variable, with defaults for RAM usage, G1 GC, and font antialiasing.
