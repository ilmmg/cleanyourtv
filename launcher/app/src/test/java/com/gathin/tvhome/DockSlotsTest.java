package com.gathin.tvhome;

import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class DockSlotsTest {
    @Test public void dockRowIsTheFirstColumnsTilesOrEveryTileOfASingleRow() {
        // #2428: the glass stays level with a dock tile, which advanced_effects no longer lifts.
        assertTrue(DockSlots.inDockRow(true, false, 0, 6));
        assertTrue(DockSlots.inDockRow(true, false, 5, 6));
        assertFalse(DockSlots.inDockRow(true, false, 6, 6));
        assertTrue(DockSlots.inDockRow(true, true, 40, 6));
        assertFalse(DockSlots.inDockRow(false, false, 0, 6));
        assertFalse(DockSlots.inDockRow(false, true, 0, 6));
    }

    private static Set<String> set(String... keys) {
        return new HashSet<>(Arrays.asList(keys));
    }

    @Test public void anAppCarriedIntoTheDockStaysThere() {
        // #499: Apple TV (not in dock_apps) carried into the 4th slot, YouTube carried out into the grid.
        List<String> keys = Arrays.asList("tivimate", "jellyfin", "iplayer", "appletv", "my5", "youtube");
        Set<String> dock = set("tivimate", "jellyfin", "iplayer", "appletv");
        assertEquals(keys, DockSlots.dockFirst(keys, 4, dock));
        assertEquals(4, DockSlots.dockCount(keys, 4, dock));
    }

    @Test public void aGridAppThatOnlySlidIntoAFreeSlotGoesBackToTheGrid() {
        // #162: three dock apps and a free slot. Reorder mode shows no empty slot, so "my5" sits in the 4th place
        // without the owner putting it there; only a grid tile moved.
        List<String> keys = Arrays.asList("tivimate", "jellyfin", "iplayer", "my5", "vlc", "appletv");
        Set<String> dock = set("tivimate", "jellyfin", "iplayer");
        assertEquals(keys, DockSlots.dockFirst(keys, 4, dock));
        assertEquals(3, DockSlots.dockCount(keys, 4, dock));
    }

    @Test public void aSlidInGridAppAheadOfADockAppMovesBehindTheDock() {
        // "tivimate" carried from the 1st place to the 4th: "my5" slid in at the 3rd and must not split the dock.
        List<String> keys = Arrays.asList("jellyfin", "iplayer", "my5", "tivimate", "vlc");
        Set<String> dock = set("tivimate", "jellyfin", "iplayer");
        assertEquals(Arrays.asList("jellyfin", "iplayer", "tivimate", "my5", "vlc"), DockSlots.dockFirst(keys, 4, dock));
        assertEquals(3, DockSlots.dockCount(keys, 4, dock));
    }

    @Test public void aDockAppPushedPastTheDockLeavesIt() {
        // An app carried into the 1st place pushes the 4th dock app into the grid.
        List<String> keys = Arrays.asList("appletv", "tivimate", "jellyfin", "iplayer", "youtube");
        Set<String> dock = set("appletv", "tivimate", "jellyfin", "iplayer", "youtube");
        assertEquals(keys, DockSlots.dockFirst(keys, 4, dock));
        assertEquals(4, DockSlots.dockCount(keys, 4, dock));
    }

    @Test public void anAppChosenForTheFreePlaceItAlreadySitsInJoinsTheDock() {
        // Reorder mode shows no empty slot, so "my5" sits in the free 4th place; Add to dock chose it for that place.
        List<String> keys = Arrays.asList("tivimate", "jellyfin", "iplayer", "my5", "vlc");
        assertEquals(4, DockSlots.dockCount(keys, 4, set("tivimate", "jellyfin", "iplayer", "my5")));
        assertEquals(0, DockSlots.empty(4, 4, 5, false));
    }

    @Test public void fewerTilesThanDockSlotsStillPutTheDockFirst() {
        List<String> keys = Arrays.asList("a", "b");
        assertEquals(Arrays.asList("b", "a"), DockSlots.dockFirst(keys, 4, set("b")));
        assertEquals(1, DockSlots.dockCount(keys, 4, set("b")));
    }

    @Test public void threeDockAppsInFourColumnsLeaveOneSlotEmpty() {
        assertEquals(1, DockSlots.empty(3, 4, 20, false));
    }

    @Test public void fillDockKeepsTheOldBehaviour() {
        assertEquals(0, DockSlots.empty(3, 4, 20, true));
    }

    @Test public void aFullDockNeedsNoEmptySlot() {
        assertEquals(0, DockSlots.empty(4, 4, 20, false));
        assertEquals(0, DockSlots.empty(6, 6, 20, false));
    }

    @Test public void noInstalledDockAppFillsTheFirstRow() {
        assertEquals(0, DockSlots.empty(0, 4, 20, false));
    }

    @Test public void nothingAfterTheDockNeedsNoEmptySlot() {
        assertEquals(0, DockSlots.empty(2, 4, 2, false));
    }

    @Test public void focusOnAnEmptySlotGoesToTheLastDockApp() {
        assertEquals(2, DockSlots.focusable(3, 3, 1));
        assertEquals(1, DockSlots.focusable(2, 2, 2));
        assertEquals(1, DockSlots.focusable(3, 2, 2));
    }

    @Test public void focusOnATileStaysPut() {
        assertEquals(0, DockSlots.focusable(0, 3, 1));
        assertEquals(2, DockSlots.focusable(2, 3, 1));
        assertEquals(4, DockSlots.focusable(4, 3, 1));
        assertEquals(3, DockSlots.focusable(3, 4, 0));
    }

    @Test public void lcmAlignsAnyDockCountWithGridColumns() {
        assertEquals(42, DockSlots.lcm(7, 6));
        assertEquals(30, DockSlots.lcm(5, 6));
        assertEquals(12, DockSlots.lcm(4, 6));
        assertEquals(6, DockSlots.lcm(3, 6));
        assertEquals(6, DockSlots.lcm(1, 6));
    }

    @Test public void mapColumnPreservesVisualAlignmentBetweenRows() {
        assertEquals(0, DockSlots.mapColumn(0, 3, 6));
        assertEquals(3, DockSlots.mapColumn(1, 3, 6));
        assertEquals(5, DockSlots.mapColumn(2, 3, 6));
        assertEquals(0, DockSlots.mapColumn(0, 6, 2));
        assertEquals(0, DockSlots.mapColumn(2, 6, 2));
        assertEquals(1, DockSlots.mapColumn(3, 6, 2));
        assertEquals(1, DockSlots.mapColumn(5, 6, 2));
    }

    @Test public void responsiveTilesGrowWhenAppsLeaveAndShrinkWhenAppsJoin() {
        int w7 = DockSlots.responsiveTileWidthPx(1100, 0, 7, 0, 145, 140, false, 1.33f);
        int w6 = DockSlots.responsiveTileWidthPx(1100, 0, 6, 0, 145, 140, false, 1.33f);
        int w5 = DockSlots.responsiveTileWidthPx(1100, 0, 5, 0, 145, 140, false, 1.33f);
        int w4 = DockSlots.responsiveTileWidthPx(1100, 0, 4, 0, 145, 140, false, 1.33f);
        int w3 = DockSlots.responsiveTileWidthPx(1100, 0, 3, 0, 145, 140, false, 1.33f);
        assertTrue(w7 < w6 && w6 < w5 && w5 < w4 && w4 < w3);
    }

    @Test public void tilesGapsAndBothEndsAlwaysFitTheWidthWithTheSameGap() {
        for (int n = 1; n <= 12; n++) {
            int w = DockSlots.responsiveTileWidthPx(1100, 0, n, 0, 145, 140, false, 1.33f);
            assertTrue("n=" + n, n * w + (n + 1) * DockSlots.gapPx(w) <= 1100 + n);
        }
        assertEquals(333, DockSlots.responsiveTileWidthPx(1100, 0, 1, 0, 145, 140, false, 1.33f), 1);
        assertEquals(333, DockSlots.responsiveTileWidthPx(1100, 0, 2, 0, 145, 140, false, 1.33f), 1);
    }

    @Test public void responsiveDockNeverShrinksBelowGridTilesWhenRowsBelowAreTight() {
        // 720p TV with rows_below_dock=3 leaves very little height, yet a 2-app dock must not turn smaller than grid tiles.
        int gridW = 145;
        int w2 = DockSlots.responsiveTileWidthPx(1104, 573, 2, 3, gridW, 140, false, 1.33f);
        assertTrue("2-app dock should stay at least as wide as grid tiles, got " + w2, w2 >= gridW);
        // Bottom offset grows when always_show_names is on for large tiles so the band clears the grid row below.
        assertTrue(DockSlots.bottomOffsetPx(333, true, 1.33f) > DockSlots.bottomOffsetPx(333, false, 1.33f));
    }

    @Test public void responsiveTileShiftCentersWithoutOverlapForAnyCount() {
        // Simulates Android's FrameLayout CENTER_HORIZONTAL layout:
        // childLeft = cellLeft + (cellW - w) / 2 + leftMargin - rightMargin.
        int[] heights = {0, 500};
        for (int gridH : heights) {
            int inner = 1160;
            for (int n = 1; n <= 12; n++) {
                int w = DockSlots.responsiveTileWidthPx(inner, gridH, n, gridH > 0 ? 2 : 0, 145, 120, false, 1.33f);
                int gap = DockSlots.gapPx(w);
                float cellW = inner / (float) n;
                float[] lefts = new float[n];
                float[] rights = new float[n];
                for (int i = 0; i < n; i++) {
                    int shift = DockSlots.tileShiftPx(i, n, w, inner);
                    int lm = shift > 0 ? shift : 0;
                    int rm = shift < 0 ? -shift : 0;
                    lefts[i] = i * cellW + (cellW - w) / 2f + lm - rm;
                    rights[i] = lefts[i] + w;
                }
                for (int i = 0; i + 1 < n; i++) {
                    assertTrue("overlap at n=" + n + " i=" + i, rights[i] < lefts[i + 1]);
                    assertEquals("gap at n=" + n + " i=" + i, gap, lefts[i + 1] - rights[i], 1.5f);
                }
                assertEquals("centred at n=" + n, lefts[0], inner - rights[n - 1], 1.5f);
            }
        }
    }
}
