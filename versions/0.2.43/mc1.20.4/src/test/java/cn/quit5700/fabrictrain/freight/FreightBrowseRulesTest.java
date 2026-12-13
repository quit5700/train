package cn.quit5700.fabrictrain.freight;

import org.junit.jupiter.api.Test;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class FreightBrowseRulesTest {
    @Test void tabsAndItemsResolveWithoutAnyRenderState() {
        assertEquals(1, FreightBrowseRules.cell(61 + 12, 61, 59, 4));
        assertEquals(3, FreightBrowseRules.cell(3 * 61 + 58.99, 61, 59, 4));
        assertEquals(-1, FreightBrowseRules.cell(59, 61, 59, 4));
        assertEquals(2, FreightBrowseRules.cell(2 * 18 + 8, 18, 17, 9));
        assertEquals(-1, FreightBrowseRules.cell(17, 18, 17, 9));
        assertEquals(-1, FreightBrowseRules.cell(9 * 18, 18, 17, 9));
    }

    @Test void categoryAndExistingSelectionAreIndependentOfPhysicalStock() {
        Set<String> selected = Set.of("minecraft:iron_ingot", "minecraft:iron_pickaxe");
        assertTrue(FreightBrowseRules.visible("minecraft:iron_ingot", false, "ore", true, selected));
        assertFalse(FreightBrowseRules.visible("minecraft:iron_pickaxe", false, "ore", true, selected));
        assertFalse(FreightBrowseRules.visible("minecraft:diamond", false, "ore", true, selected));
        assertTrue(FreightBrowseRules.visible("minecraft:diamond", false, "ore", false, selected));
        assertEquals("ore", FreightBrowseRules.category("minecraft:deepslate_redstone_ore", true));
        assertEquals("transport", FreightBrowseRules.category("fabric_train_simulator:signal_rail", true));
        assertEquals("build", FreightBrowseRules.category("minecraft:oak_planks", true));
    }

    @Test void bulkSelectionAddsWithoutTogglingOrClearing() {
        var selected = new java.util.HashSet<>(Set.of("minecraft:oak_planks", "minecraft:diamond"));
        var catalog = java.util.Map.of("minecraft:diamond", false, "minecraft:gold_ingot", false,
                "minecraft:oak_planks", true, "minecraft:iron_pickaxe", false, "minecraft:air", false);
        assertTrue(FreightBrowseRules.addCategory(selected, "ore", catalog));
        assertEquals(Set.of("minecraft:oak_planks", "minecraft:diamond", "minecraft:gold_ingot"), selected);
        assertFalse(FreightBrowseRules.addCategory(selected, "ore", catalog));
        assertFalse(FreightBrowseRules.addCategory(selected, "invalid", catalog));
        assertTrue(FreightBrowseRules.addCategory(selected, "all", catalog));
        assertEquals(4, selected.size());
        assertFalse(selected.contains("minecraft:air"));
    }

    @Test void fullFormationFiltersFitInOneSnapshotAndKeepTheirCarOrder() {
        Set<String> all = new java.util.LinkedHashSet<>();
        for (int i = 0; i < 2000; i++) all.add("test:catalog_item_" + i);
        var rows = new java.util.ArrayList<>(java.util.Collections.nCopies(100, all));
        rows.set(0, Set.of());
        rows.set(1, Set.of("test:catalog_item_1999"));
        var packet = new com.google.gson.JsonObject();
        FreightFilterSnapshot.write(packet, rows);
        assertTrue(packet.toString().length() < 262144);
        assertEquals(rows, FreightFilterSnapshot.read(packet));
    }

    @Test void removingOneCategoryPreservesOtherSelectionsAndCanBeRepeated() {
        var catalog = java.util.Map.of("minecraft:gold_ingot", false, "minecraft:iron_ore", true,
                "minecraft:oak_planks", true, "minecraft:diamond", false);
        var first = new java.util.HashSet<>(Set.of("minecraft:diamond", "minecraft:oak_planks",
                "minecraft:iron_ore", "absent_mod:old_item"));
        var second = new java.util.HashSet<>(Set.of("minecraft:diamond"));
        assertTrue(FreightBrowseRules.removeCategory(first, "ore", catalog));
        assertEquals(Set.of("minecraft:oak_planks", "absent_mod:old_item"), first);
        assertEquals(Set.of("minecraft:diamond"), second);
        assertFalse(FreightBrowseRules.removeCategory(first, "ore", catalog));
        assertFalse(FreightBrowseRules.removeCategory(first, "invalid", catalog));
        assertTrue(FreightBrowseRules.removeCategory(first, "all", catalog));
        assertTrue(first.isEmpty());
    }
}
