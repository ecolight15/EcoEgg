package jp.minecraftuser.ecoegg;

import org.bukkit.Material;
import org.bukkit.entity.AbstractSkeleton;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Illager;
import org.bukkit.entity.PiglinAbstract;
import org.bukkit.entity.Vex;
import org.bukkit.entity.Zombie;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/**
 * EcoEggで使用するユーティリティ
 * @author ecolight
 */
public class EcoEggUtil {

    /**
     * モンスターエッグかどうかを判断する
     * @param itemStack 判定するアイテムを渡す
     * @return モンスターエッグかどうかの真偽値を返す
     */
    public static boolean isMonsterEgg(ItemStack itemStack) {
        if (itemStack == null) {
            return false;
        }
        if (!itemStack.getType().getKey().toString().matches(".*_spawn_egg")) {
            return false;
        }
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null) {
            return false;
        }
        String item_name = itemMeta.getDisplayName();
        if (item_name.isEmpty()) return false;

        return item_name.startsWith("[EcoEgg]");
    }

    /**
     * モンスターエッグのあるMOBか判定する
     * @param e エンティティを渡す
     * @return モンスターエッグかどうかの真偽値を返す
     */
    public static boolean existMonsterEgg(Entity e){
        return Material.matchMaterial("minecraft:" + e.getType().getName() + "_spawn_egg") != null;
    }

    /**
     * 防具と手に持った物を卵に保存するMOBか判定する
     * （馬・狼・豚などの装備は卵化のときに地面へ落とすので含めない。
     * ウィッチと行商人は、飲んでいる途中のポーションなどを一時的に持つだけなので含めない。
     * 狐とアレイは、ドロップ率を0にしても倒すと必ず持ち物を落とすので含めない。
     * 銅ゴーレムが持つのはプレイヤーの荷物なので、引き継がずに地面へ落とす）
     * @param e エンティティを渡す
     * @return 保存するMOBなら true
     */
    public static boolean savesEquipment(Entity e) {
        return e instanceof Zombie || e instanceof AbstractSkeleton || e instanceof PiglinAbstract
                || e instanceof Illager || e instanceof Vex;
    }

}
