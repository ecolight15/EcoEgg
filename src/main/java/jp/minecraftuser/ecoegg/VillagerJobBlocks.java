package jp.minecraftuser.ecoegg;

import java.util.Map;
import java.util.Set;
import org.bukkit.Material;

/**
 * 村人の職業と職業ブロックの対応
 *
 * @author ecolight
 */
public final class VillagerJobBlocks {

    private record JobBlock(String displayName, Set<Material> materials) {
    }

    private static final Map<String, JobBlock> JOB_BLOCKS = Map.ofEntries(
            Map.entry("armorer", new JobBlock("溶鉱炉", Set.of(Material.BLAST_FURNACE))),
            Map.entry("butcher", new JobBlock("燻製器", Set.of(Material.SMOKER))),
            Map.entry("cartographer", new JobBlock("製図台", Set.of(Material.CARTOGRAPHY_TABLE))),
            Map.entry("cleric", new JobBlock("醸造台", Set.of(Material.BREWING_STAND))),
            Map.entry("farmer", new JobBlock("コンポスター", Set.of(Material.COMPOSTER))),
            Map.entry("fisherman", new JobBlock("樽", Set.of(Material.BARREL))),
            Map.entry("fletcher", new JobBlock("矢細工台", Set.of(Material.FLETCHING_TABLE))),
            Map.entry("leatherworker", new JobBlock("大釜", Set.of(Material.CAULDRON, Material.WATER_CAULDRON,
                    Material.LAVA_CAULDRON, Material.POWDER_SNOW_CAULDRON))),
            Map.entry("librarian", new JobBlock("書見台", Set.of(Material.LECTERN))),
            Map.entry("mason", new JobBlock("石切台", Set.of(Material.STONECUTTER))),
            Map.entry("shepherd", new JobBlock("機織り機", Set.of(Material.LOOM))),
            Map.entry("toolsmith", new JobBlock("鍛冶台", Set.of(Material.SMITHING_TABLE))),
            Map.entry("weaponsmith", new JobBlock("砥石", Set.of(Material.GRINDSTONE)))
    );

    private VillagerJobBlocks() {
    }

    /**
     * 職業ブロックが必要なのに、違うブロックが選ばれているか調べる
     * @param profession 職業の名前（"librarian" の形）
     * @param clicked 選ばれたブロック
     * @return 必要な職業ブロックの日本語名。合っている場合と、職業ブロックが分からない職業（無職・ニートを含む）は null
     */
    public static String missingBlockName(String profession, Material clicked) {
        JobBlock block = JOB_BLOCKS.get(profession);
        if (block == null || block.materials().contains(clicked)) {
            return null;
        }
        return block.displayName();
    }
}
