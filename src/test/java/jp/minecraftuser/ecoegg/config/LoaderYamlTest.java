package jp.minecraftuser.ecoegg.config;

import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.configuration.serialization.ConfigurationSerialization;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 卵ファイルの読み込み（LoaderYaml.load）のテスト
 * サーバーは使わない。ファイルが変わらないことを、中身のバイト列で確かめる。
 */
class LoaderYamlTest {

    @TempDir
    File dir;

    @Test
    void missingFile_notAllowNew_throwsAndCreatesNothing() {
        File file = new File(dir, "missing.yml");

        assertThrows(FileNotFoundException.class, () -> LoaderYaml.load(file, false));
        assertFalse(file.exists(), "読み込みだけでファイルを作ってはいけない");
    }

    @Test
    void missingFile_allowNew_returnsEmptyAndCreatesNothing() throws Exception {
        File file = new File(dir, "missing.yml");

        YamlConfiguration yaml = LoaderYaml.load(file, true);

        assertTrue(yaml.getKeys(false).isEmpty());
        assertFalse(file.exists(), "読み込みだけでファイルを作ってはいけない");
    }

    @Test
    void corruptFile_throwsInvalidConfiguration_andFileIsUnchanged() throws IOException {
        File file = new File(dir, "corrupt.yml");
        // 閉じていない配列は構文エラーになる
        byte[] original = "used: true\nmobid: [1, 2\n".getBytes(StandardCharsets.UTF_8);
        Files.write(file.toPath(), original);

        assertThrows(InvalidConfigurationException.class, () -> LoaderYaml.load(file, false));
        assertThrows(InvalidConfigurationException.class, () -> LoaderYaml.load(file, true));

        assertArrayEquals(original, Files.readAllBytes(file.toPath()), "壊れたファイルを書き換えてはいけない");
    }

    /** 復元で例外を投げるメタ情報（ItemMeta の復元失敗の代わり） */
    public static class BrokenMeta implements ConfigurationSerializable {
        @Override
        public Map<String, Object> serialize() {
            return Map.of("v", 1);
        }

        public static BrokenMeta deserialize(Map<String, Object> map) {
            throw new IllegalStateException("restore failed");
        }
    }

    /** 復元で null を返すメタ情報 */
    public static class NullMeta implements ConfigurationSerializable {
        @Override
        public Map<String, Object> serialize() {
            return Map.of("v", 1);
        }

        public static NullMeta deserialize(Map<String, Object> map) {
            return null;
        }
    }

    /** 正常に復元できるメタ情報 */
    public static class GoodMeta implements ConfigurationSerializable {
        @Override
        public Map<String, Object> serialize() {
            return Map.of("v", 1);
        }

        public static GoodMeta deserialize(Map<String, Object> map) {
            return new GoodMeta();
        }
    }

    @BeforeAll
    static void registerTestMeta() {
        ConfigurationSerialization.registerClass(BrokenMeta.class);
        ConfigurationSerialization.registerClass(NullMeta.class);
        ConfigurationSerialization.registerClass(GoodMeta.class);
    }

    /** 取引の素材（item）の中に meta を入れたYAMLを作る */
    private static String tradeYaml(String metaClass) {
        return "villagersimpletradelist:\n"
                + "- input_item_0:\n"
                + "    type: EMERALD\n"
                + "    amount: 1\n"
                + "    meta:\n"
                + "      ==: " + metaClass + "\n"
                + "      v: 1\n"
                + "  output_item:\n"
                + "    type: DIAMOND\n"
                + "  uses: 1\n";
    }

    @Test
    void brokenItemMeta_throwsAndFileIsUnchanged() throws IOException {
        File file = new File(dir, "broken-meta.yml");
        byte[] original = tradeYaml(BrokenMeta.class.getName()).getBytes(StandardCharsets.UTF_8);
        Files.write(file.toPath(), original);

        assertThrows(InvalidConfigurationException.class, () -> LoaderYaml.load(file, false));
        assertArrayEquals(original, Files.readAllBytes(file.toPath()), "メタ情報を復元できない卵を書き換えてはいけない");
    }

    @Test
    void nullItemMeta_throwsAndFileIsUnchanged() throws IOException {
        File file = new File(dir, "null-meta.yml");
        byte[] original = tradeYaml(NullMeta.class.getName()).getBytes(StandardCharsets.UTF_8);
        Files.write(file.toPath(), original);

        assertThrows(InvalidConfigurationException.class, () -> LoaderYaml.load(file, false));
        assertArrayEquals(original, Files.readAllBytes(file.toPath()), "メタ情報が null の卵を書き換えてはいけない");
    }

    @Test
    void goodItemMeta_loads() throws Exception {
        File file = new File(dir, "good-meta.yml");
        Files.write(file.toPath(), tradeYaml(GoodMeta.class.getName()).getBytes(StandardCharsets.UTF_8));

        YamlConfiguration yaml = LoaderYaml.load(file, false);

        assertEquals(1, yaml.getMapList("villagersimpletradelist").size());
    }

    @Test
    void itemWithoutMeta_loads() throws Exception {
        File file = new File(dir, "no-meta.yml");
        Files.write(file.toPath(), ("villagersimpletradelist:\n- input_item_0:\n    type: EMERALD\n    amount: 1\n").getBytes(StandardCharsets.UTF_8));

        YamlConfiguration yaml = LoaderYaml.load(file, false);

        assertEquals(1, yaml.getMapList("villagersimpletradelist").size());
    }

    @Test
    void emptyFile_throwsAndFileIsUnchanged() throws IOException {
        File file = new File(dir, "empty.yml");
        byte[] original = "{}\n".getBytes(StandardCharsets.UTF_8);
        Files.write(file.toPath(), original);

        assertThrows(InvalidConfigurationException.class, () -> LoaderYaml.load(file, false));
        assertArrayEquals(original, Files.readAllBytes(file.toPath()), "空のファイルを書き換えてはいけない");
    }

    @Test
    void save_replacesFileAndLeavesNoTemporaryFile() throws Exception {
        File file = new File(dir, "save.yml");
        Files.write(file.toPath(), "name: old\n".getBytes(StandardCharsets.UTF_8));
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("name", "えこたまご");

        LoaderYaml.save(yaml, file);

        assertEquals("えこたまご", LoaderYaml.load(file, false).getString("name"));
        assertArrayEquals(new String[]{"save.yml"}, dir.list());
    }

    @Test
    void save_failureWhileWriting_keepsOriginalFile() throws IOException {
        File file = new File(dir, "save.yml");
        byte[] original = "name: old\n".getBytes(StandardCharsets.UTF_8);
        Files.write(file.toPath(), original);
        // 一時ファイルと同じ名前のフォルダを置いて、書き込みを失敗させる
        Path tmp = new File(dir, "save.yml.tmp").toPath();
        Files.createDirectory(tmp);
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("name", "new");

        assertThrows(IOException.class, () -> LoaderYaml.save(yaml, file.toPath(), tmp));
        assertArrayEquals(original, Files.readAllBytes(file.toPath()), "保存に失敗したら元のファイルを残す");
    }

    @Test
    void temporaryFile_differsEveryTimeInSameFolder() {
        Path target = new File(dir, "save.yml").toPath();

        Path first = LoaderYaml.temporaryFile(target);
        Path second = LoaderYaml.temporaryFile(target);

        assertNotEquals(first, second, "複数のサーバーが同じ卵を同時に保存しても重ならないこと");
        assertEquals(target.getParent(), first.getParent());
    }

    @Test
    void normalFile_readsValues() throws Exception {
        File file = new File(dir, "normal.yml");
        Files.write(file.toPath(), "used: true\nmobid: 92\ngen_plugin_version: '1.13'\n".getBytes(StandardCharsets.UTF_8));

        YamlConfiguration yaml = LoaderYaml.load(file, false);

        assertTrue(yaml.getBoolean("used"));
        assertEquals(92, yaml.getInt("mobid"));
        assertEquals("1.13", yaml.getString("gen_plugin_version"));
    }
}
