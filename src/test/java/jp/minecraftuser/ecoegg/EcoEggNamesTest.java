package jp.minecraftuser.ecoegg;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.EntityType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 名前の読み取り（EcoEggNames）のテスト。サーバーは使わない。
 */
class EcoEggNamesTest {

    @Test
    void renamedEntityTypes_becomeNewNames() {
        assertEquals("MOOSHROOM", EcoEggNames.currentEntityTypeName("MUSHROOM_COW"));
        assertEquals("SNOW_GOLEM", EcoEggNames.currentEntityTypeName("SNOWMAN"));
        assertEquals(EntityType.MOOSHROOM, EntityType.valueOf(EcoEggNames.currentEntityTypeName("MUSHROOM_COW")));
        assertEquals(EntityType.SNOW_GOLEM, EntityType.valueOf(EcoEggNames.currentEntityTypeName("SNOWMAN")));
    }

    @Test
    void newAndOtherNames_areUnchanged() {
        assertEquals("MOOSHROOM", EcoEggNames.currentEntityTypeName("MOOSHROOM"));
        assertEquals("COW", EcoEggNames.currentEntityTypeName("COW"));
        // 大文字小文字は変換しない（今までの動きを変えないため）
        assertEquals("mushroom_cow", EcoEggNames.currentEntityTypeName("mushroom_cow"));
        assertNull(EcoEggNames.currentEntityTypeName(null));
    }

    @Test
    void toKey_readsOldAndNewNames() {
        assertEquals(NamespacedKey.minecraft("british_shorthair"), EcoEggNames.toKey("cattype", "BRITISH_SHORTHAIR"));
        assertEquals(NamespacedKey.minecraft("british_shorthair"), EcoEggNames.toKey("cattype", "minecraft:british_shorthair"));
        assertEquals(NamespacedKey.fromString("custom:cold"), EcoEggNames.toKey("cowvariant", "custom:cold"));
    }

    @Test
    void toKey_rejectsEmptyAndInvalidValues() {
        IllegalArgumentException empty = assertThrows(IllegalArgumentException.class, () -> EcoEggNames.toKey("cattype", null));
        assertTrue(empty.getMessage().contains("cattype"));

        IllegalArgumentException invalid = assertThrows(IllegalArgumentException.class, () -> EcoEggNames.toKey("cattype", "BAD NAME"));
        assertTrue(invalid.getMessage().contains("cattype"));
        assertTrue(invalid.getMessage().contains("BAD NAME"));
    }
}
