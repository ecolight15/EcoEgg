package jp.minecraftuser.ecoegg;

import org.bukkit.Keyed;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;

import java.util.Locale;
import java.util.Map;

/**
 * 名前の読み取りの共通処理
 * 旧版の名前(1.20.4以前)と新版の名前の両方を読めるようにする
 *
 * @author ecolight
 */
public final class EcoEggNames {

    /**
     * 改名されたEntityType（旧名→新名）
     * 1.20.5 で MUSHROOM_COW→MOOSHROOM、SNOWMAN→SNOW_GOLEM に改名された
     */
    private static final Map<String, String> RENAMED_ENTITY_TYPE = Map.of(
            "MUSHROOM_COW", "MOOSHROOM",
            "SNOWMAN", "SNOW_GOLEM"
    );

    private EcoEggNames() {
    }

    /**
     * 旧名のEntityType名を新名に直す（旧名でなければそのまま返す）
     * 大文字小文字は変換しない（呼び出し側の今の扱いを変えないため）
     * @param name EntityType名（旧名・新名どちらでも可）
     * @return 新名。旧名でなければ引数と同じ文字列
     */
    public static String currentEntityTypeName(String name) {
        if (name == null) {
            return null;
        }
        return RENAMED_ENTITY_TYPE.getOrDefault(name, name);
    }

    /**
     * 保存された値をNamespacedKeyに変換する
     * "minecraft:british_shorthair" の形式はそのまま、"BRITISH_SHORTHAIR" の形式は minecraft 名前空間の小文字にする
     * @param item 項目名（例外のメッセージに使う）
     * @param value 保存された値
     * @return 変換したキー
     * @throws IllegalArgumentException 値が無い、または不正な場合（項目名と値を含む）
     */
    public static NamespacedKey toKey(String item, String value) {
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException(item + " の値がありません");
        }
        NamespacedKey key;
        try {
            key = value.indexOf(':') >= 0
                    ? NamespacedKey.fromString(value)
                    : NamespacedKey.minecraft(value.toLowerCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(item + " の値が不正です value=" + value, e);
        }
        if (key == null) {
            throw new IllegalArgumentException(item + " の値が不正です value=" + value);
        }
        return key;
    }

    /**
     * 保存された値をRegistryから引く
     * @param item 項目名（例外のメッセージに使う）
     * @param value 保存された値
     * @param registry 引く先のRegistry
     * @param <T> 値の型
     * @return 見つかった値
     * @throws IllegalArgumentException 値が不正、またはRegistryに無い場合（項目名と値を含む）
     */
    public static <T extends Keyed> T lookup(String item, String value, Registry<T> registry) {
        NamespacedKey key = toKey(item, value);
        if (registry == null) {
            throw new IllegalArgumentException(item + " の一覧をサーバーから取得できません value=" + value);
        }
        T result = registry.get(key);
        if (result == null) {
            throw new IllegalArgumentException(item + " に未登録の値です value=" + value);
        }
        return result;
    }
}
