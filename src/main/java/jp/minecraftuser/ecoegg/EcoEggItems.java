package jp.minecraftuser.ecoegg;

import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;

import java.util.Map;

/**
 * 卵ファイルに保存されたアイテムを復元する
 */
public final class EcoEggItems {

    private EcoEggItems() {
    }

    /**
     * ItemStack.deserialize で復元し、革防具の色が消えていれば付け直す。
     * 26.4.1 の Paper では、旧形式（meta に ItemMeta を持つ形）の革防具の色が、
     * ItemMeta には入っているのに ItemStack には反映されない（実機で確認）。
     * @param map 卵ファイルのアイテム
     * @return 復元したアイテム
     */
    public static ItemStack deserialize(Map<String, Object> map) {
        ItemStack item = ItemStack.deserialize(map);
        if (map.get("meta") instanceof LeatherArmorMeta saved && item.getItemMeta() instanceof LeatherArmorMeta restored) {
            Color color = saved.getColor();
            // 染めていない防具に色を付けると、別のアイテムとして扱われるので付けない
            if (!color.equals(restored.getColor()) && !color.equals(Bukkit.getItemFactory().getDefaultLeatherColor())) {
                restored.setColor(color);
                item.setItemMeta(restored);
            }
        }
        return item;
    }
}
