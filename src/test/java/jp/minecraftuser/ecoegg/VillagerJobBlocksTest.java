package jp.minecraftuser.ecoegg;

import org.bukkit.Material;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * 村人の職業ブロックの対応のテスト
 */
class VillagerJobBlocksTest {

    @Test
    void 職業に合うブロックなら足りないものは無い() {
        assertNull(VillagerJobBlocks.missingBlockName("librarian", Material.LECTERN));
        assertNull(VillagerJobBlocks.missingBlockName("leatherworker", Material.WATER_CAULDRON));
    }

    @Test
    void 合わないブロックなら必要なブロックの名前を返す() {
        assertEquals("書見台", VillagerJobBlocks.missingBlockName("librarian", Material.STONE));
        assertEquals("コンポスター", VillagerJobBlocks.missingBlockName("farmer", Material.LECTERN));
    }

    @Test
    void 職業ブロックが無い職業と知らない職業は止めない() {
        assertNull(VillagerJobBlocks.missingBlockName("none", Material.STONE));
        assertNull(VillagerJobBlocks.missingBlockName("nitwit", Material.STONE));
        assertNull(VillagerJobBlocks.missingBlockName("future_job", Material.STONE));
    }
}
