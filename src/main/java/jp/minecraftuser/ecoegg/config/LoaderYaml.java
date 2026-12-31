package jp.minecraftuser.ecoegg.config;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import jp.minecraftuser.ecoframework.PluginFrame;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

/**
 * YAML読み込みクラス
 * @author ecolight
 */
public class LoaderYaml {
    private PluginFrame plg = null;
    private String filename = null;
    protected Logger log = null;

    private FileConfiguration cnf = null;
    private File cnfFile = null;
    private boolean lastSaveFailed = false;

    /**
     * コンストラクタ
     * @param plg_
     * @param filename_
     */
    public LoaderYaml(PluginFrame plg_, String filename_) {
        plg = plg_;
        filename = filename_;
        log = plg.getLogger();
    }

    /**
     * コンフィグ再読み込み
     */
    public void reloadCnf() {
        // 無ければ新規作成する
        if (cnfFile == null) {
            cnfFile = new File(plg.getDataFolder(), this.filename);
        }
        // 現在の内容を読み込み
        cnf = YamlConfiguration.loadConfiguration(cnfFile);

        // JARファイル内の初期値ファイルに書かれている値を取得してデフォルト値にする
        InputStream defCnfStream = plg.getResource(this.filename);
        if (defCnfStream != null) {
            YamlConfiguration defConfig = YamlConfiguration.loadConfiguration(new InputStreamReader(defCnfStream, StandardCharsets.UTF_8));
            cnf.setDefaults(defConfig);
        }
    }

    /**
     * 例外を投げる読み込み（読めない場合は現在の内容を変更しない、ファイルも書き換えない）
     * @param allowNew 無いファイルを空の設定として扱うなら true、例外にするなら false
     * @throws IOException 読み込みに失敗した場合（allowNew が false でファイルが無い場合を含む）
     * @throws InvalidConfigurationException 書式が壊れている場合
     */
    protected void reloadCnfStrict(boolean allowNew) throws IOException, InvalidConfigurationException {
        if (cnfFile == null) {
            cnfFile = new File(plg.getDataFolder(), this.filename);
        }
        YamlConfiguration loaded = load(cnfFile, allowNew);

        // JARファイル内の初期値ファイルに書かれている値を取得してデフォルト値にする
        InputStream defCnfStream = plg.getResource(this.filename);
        if (defCnfStream != null) {
            YamlConfiguration defConfig = YamlConfiguration.loadConfiguration(new InputStreamReader(defCnfStream, StandardCharsets.UTF_8));
            loaded.setDefaults(defConfig);
        }
        cnf = loaded;
    }

    /**
     * YAMLファイルを読み込む（読み込みだけを行い、ファイルを作成・変更しない）
     * @param file 読み込むファイル
     * @param allowNew ファイルが無いときに空の設定を返すなら true、例外にするなら false
     * @return 読み込んだ設定
     * @throws IOException 読み込みに失敗した場合（allowNew が false でファイルが無い場合を含む）
     * @throws InvalidConfigurationException 書式が壊れている場合
     */
    public static YamlConfiguration load(File file, boolean allowNew) throws IOException, InvalidConfigurationException {
        if (!file.exists()) {
            if (allowNew) {
                return new YamlConfiguration();
            }
            throw new FileNotFoundException("設定ファイルが存在しません file=" + file);
        }
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.load(file);
        // 中身が空のファイル（旧版が読めない卵を空で書き直した場合など）は卵として使えないので読めないものとする
        if (yaml.getKeys(false).isEmpty()) {
            throw new InvalidConfigurationException("設定が空です file=" + file);
        }
        // ItemMeta の復元に失敗すると meta が null になっても読み込みは成功してしまう。
        // そのまま保存すると中身が消えるので、ここで読み込みを失敗させる
        for (Map.Entry<String, Object> entry : yaml.getValues(true).entrySet()) {
            checkItemMeta(entry.getValue(), entry.getKey());
        }
        return yaml;
    }

    /**
     * 値の中のアイテムに meta キーがあるのに値が null なら、メタ情報の復元に失敗しているので例外にする
     * @param value 検査する値（Map・List を再帰的にたどる）
     * @param path 例外メッセージに出す位置
     * @throws InvalidConfigurationException メタ情報が復元できていない場合
     */
    private static void checkItemMeta(Object value, String path) throws InvalidConfigurationException {
        if (value instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) value;
            if (map.containsKey("meta") && map.get("meta") == null) {
                throw new InvalidConfigurationException("アイテムのメタ情報を読み込めません path=" + path);
            }
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                checkItemMeta(entry.getValue(), path + "." + entry.getKey());
            }
        } else if (value instanceof List) {
            List<?> list = (List<?>) value;
            for (int i = 0; i < list.size(); i++) {
                checkItemMeta(list.get(i), path + "[" + i + "]");
            }
        }
    }

    /**
     * 直接操作用にコンフィグインスタンスを取得する
     * @return コンフィグファイルインスタンス
     */
    public FileConfiguration getCnf() {
        /**
         * まだ未ロードであれば読み込んでから返す
         */
        if (cnf == null) {
            this.reloadCnf();
        }
        return cnf;
    }

    /**
     * 最後のセーブが失敗したか（毎回全体を書くので、最後が成功していればファイルは揃っている）
     * @return 失敗していれば true
     */
    public boolean isLastSaveFailed() {
        return lastSaveFailed;
    }

    /**
     * 別ファイルに全部書いてから置き換える（書き込みの途中で失敗・停止しても、元のファイルを壊さない）
     * @param yaml 書き出す内容
     * @param file 保存先
     * @throws IOException 保存に失敗したとき。元のファイルは変わらない
     */
    static void save(FileConfiguration yaml, File file) throws IOException {
        Path target = file.toPath().toAbsolutePath();
        save(yaml, target, temporaryFile(target));
    }

    /**
     * 一時ファイルの名前。卵のフォルダは複数のサーバーで共有するので、同じ卵を同時に保存しても重ならない名前にする
     */
    static Path temporaryFile(Path target) {
        return target.resolveSibling(target.getFileName() + "." + UUID.randomUUID() + ".tmp");
    }

    static void save(FileConfiguration yaml, Path target, Path tmp) throws IOException {
        Files.createDirectories(target.getParent());
        try {
            Files.write(tmp, yaml.saveToString().getBytes(StandardCharsets.UTF_8));
            try {
                Files.move(tmp, target, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            // 成功していれば無い。失敗したときに一時ファイルを残さない
            Files.deleteIfExists(tmp);
        }
    }

    /**
     * セーブする
     */
    public void saveCnf() {
        // まだ読み込みされていない場合には何もしない
        // R->Wが前提のため読み込みされていない状態はまだ保存すべき状態でないと断定する
        if (cnf == null || cnfFile == null) return;
        try {
            save(cnf, cnfFile);
            lastSaveFailed = false;
        } catch (IOException ex) {
            lastSaveFailed = true;
            plg.getLogger().log(Level.SEVERE, "failed save configuration file. file=" + cnfFile, ex);
        }
    }
}