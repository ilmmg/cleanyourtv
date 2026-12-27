package com.gathin.tvhome;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * The dock is the first row of the grid. dock_apps decides what is in it, or the saved order once the owner
 * changed the dock on the TV: a slot left free stays empty instead of taking the first grid app (#162) when
 * fill_dock is false; by default they fill.
 */
final class DockSlots {
    private DockSlots() { }

    /**
     * Empty slots to put after the {@code docked} dock apps found. None when the dock is full, when no
     * dock app is installed (the first row fills so Home still has a dock) or when nothing follows.
     */
    static int empty(int docked, int dockSize, int tiles, boolean fill) {
        if (fill || docked <= 0 || docked >= dockSize || tiles <= docked) return 0;
        return dockSize - docked;
    }

    /**
     * The order a reorder session saves when fill_dock is false (#499). Reorder mode shows no empty slots, so a
     * grid app slides into a free dock slot without being put there. Only the keys in {@code dock} (in the dock
     * when the session started, or carried into it) that end inside the first {@code dockSize} places stay in the
     * dock: they come first, in their order, and every other key follows in its order. The dock size to save is
     * the number of keys in {@code dock} found there.
     */
    static List<String> dockFirst(List<String> keys, int dockSize, Set<String> dock) {
        List<String> head = new ArrayList<>(), tail = new ArrayList<>();
        for (int i = 0; i < keys.size(); i++) {
            String k = keys.get(i);
            (i < dockSize && dock.contains(k) ? head : tail).add(k);
        }
        head.addAll(tail);
        return head;
    }

    /** How many of the first {@code dockSize} keys are in {@code dock}: the dock size dockFirst puts first. */
    static int dockCount(List<String> keys, int dockSize, Set<String> dock) {
        int n = 0;
        for (int i = 0; i < Math.min(dockSize, keys.size()); i++) if (dock.contains(keys.get(i))) n++;
        return n;
    }

    /** Whether a tile sits in the dock row: every tile of a single row, else the first `dockSize` of the grid. */
    static boolean inDockRow(boolean dockRow, boolean singleRow, int position, int dockSize) {
        return dockRow && (singleRow || position < dockSize);
    }

    /** A position focus can land on: an empty slot sends it to the last dock app. */
    static int focusable(int position, int docked, int empty) {
        return empty > 0 && position >= docked && position < docked + empty ? docked - 1 : position;
    }

    /** Least common multiple of two positive column counts, so one GridLayoutManager spans D dock tiles and G grid columns. */
    static int lcm(int a, int b) {
        if (a <= 0) return Math.max(1, b);
        if (b <= 0) return a;
        int x = a, y = b;
        while (y != 0) {
            int t = x % y;
            x = y;
            y = t;
        }
        return (a / x) * b;
    }

    /** Column in a target row of {@code toCols} visually aligned with {@code index} in a row of {@code fromCols}. */
    static int mapColumn(int index, int fromCols, int toCols) {
        if (fromCols <= 0 || toCols <= 0) return 0;
        if (fromCols == 1) return (toCols - 1) / 2;
        int clamped = Math.max(0, Math.min(index, fromCols - 1));
        if (fromCols < toCols) return Math.min(toCols - 1, Math.round(clamped * (toCols - 1f) / (fromCols - 1f)));
        return Math.min(toCols - 1, (int) ((clamped + 0.5f) * toCols / fromCols));
    }

    /** The one proportion of the responsive dock: the gap between tiles, and the band's padding all round, as a share of a tile's width. */
    static final float GAP = 0.14f;

    static int gapPx(int tileWidthPx) {
        return Math.round(tileWidthPx * GAP);
    }

    /** DockDecoration's offset above a responsive dock tile: the item's own 8dp padding plus this room makes the band's top padding the gap. */
    static int topOffsetPx(int tileWidthPx, float density) {
        return Math.max(Math.round(6 * density), gapPx(tileWidthPx) - Math.round(8 * density));
    }

    /**
     * DockDecoration's offset below a responsive dock tile: keeps breathing room under the band even when large
     * dock tiles (1-3 apps) combine with {@code always_show_names}, where the band grows down over the labels.
     */
    static int bottomOffsetPx(int tileWidthPx, boolean showNames, float density) {
        int base = Math.round(12 * density);
        int extra = gapPx(tileWidthPx) + (showNames ? Math.round(22 * density) : 0) - Math.round(25 * density);
        return Math.max(base, extra);
    }

    /**
     * Horizontal margin shift inside a GridLayoutManager cell of width {@code innerWidthPx / dockCount} so that
     * {@code dockCount} responsive dock tiles of width {@code tileWidthPx} sit centred across {@code innerWidthPx}
     * with {@link #gapPx(int)} between every pair. FrameLayout adds {@code leftMargin - rightMargin} directly
     * when centring horizontally, so no factor of 2 is applied.
     */
    static int tileShiftPx(int visualIndex, int dockCount, int tileWidthPx, int innerWidthPx) {
        if (dockCount <= 1 || innerWidthPx <= 0) return 0;
        return Math.round((visualIndex - (dockCount - 1) / 2f)
                * (tileWidthPx + gapPx(tileWidthPx) - innerWidthPx / (float) dockCount));
    }

    /**
     * Responsive dock tile width for {@code dockCount} apps across {@code innerWidthPx}: the widest at which the tiles, the
     * gaps between them and the same gap at both ends fit the width, at most 250dp (2 apps are not stretched to half a
     * screen each), and within the vertical room the dock and the rows under it leave, never shrinking below
     * {@code gridTileWidthPx} when the width allows it.
     */
    static int responsiveTileWidthPx(int innerWidthPx, int gridHeightPx, int dockCount, int rowsBelowDock,
                                     int gridTileWidthPx, int gridItemHeightPx, boolean dockTitle, float density) {
        int maxW = Math.round(250f * density);
        int minW = Math.round(44f * density);
        if (innerWidthPx <= 0 || dockCount <= 0) return Math.round(AppAdapter.DESIGN_W_DP * density);
        int w = Math.max(minW, Math.min(maxW, (int) (innerWidthPx / (dockCount + (dockCount + 1) * GAP))));
        if (gridHeightPx <= 0) return w;
        float reserved = (AppAdapter.DOCK_EXTRA_DP + AppAdapter.BOTTOM_ROOM_DP
                + (dockTitle ? AppAdapter.TITLE_ROOM_DP : 12f)) * density + (long) rowsBelowDock * gridItemHeightPx;
        float maxTileH = (gridHeightPx - reserved) - AppAdapter.ITEM_EXTRA_DP * density;
        if (maxTileH <= 0) return Math.min(w, Math.max(Math.round(80f * density), gridTileWidthPx));
        int byHeight = Math.round(maxTileH * AppAdapter.DESIGN_W_DP / AppAdapter.DESIGN_H_DP);
        int floorW = Math.min(w, Math.max(Math.round(80f * density), gridTileWidthPx));
        return Math.max(minW, Math.min(w, Math.max(floorW, byHeight)));
    }
}
