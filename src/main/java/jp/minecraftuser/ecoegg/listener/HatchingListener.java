
package jp.minecraftuser.ecoegg.listener;

import com.sk89q.worldguard.LocalPlayer;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.regions.RegionContainer;
import com.sk89q.worldguard.protection.regions.RegionQuery;
import jp.minecraftuser.ecoegg.EcoEgg;
import jp.minecraftuser.ecoegg.EcoEggNames;
import jp.minecraftuser.ecoegg.EcoEggUtil;
import jp.minecraftuser.ecoegg.PaperMobs;
import jp.minecraftuser.ecoegg.config.EcoEggConfig;
import jp.minecraftuser.ecoegg.VillagerJobBlocks;
import jp.minecraftuser.ecoegg.config.LoaderMob;
import jp.minecraftuser.ecoegg.mob.CreateMob;
import jp.minecraftuser.ecoegg.mob.SaveMob;
import jp.minecraftuser.ecoframework.ListenerFrame;
import jp.minecraftuser.ecoframework.PluginFrame;
import jp.minecraftuser.ecoframework.Utl;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;
import java.util.regex.Pattern;

/**
 * 孵化イベントリスナクラス
 *
 * @author ecolight
 */
public class HatchingListener extends ListenerFrame {
    private static EcoEggConfig eceConf = null;
    /** MOBのデータの、村人の取引の経験値が1以上の部分 */
    private static final Pattern TRADED = Pattern.compile("[{,]Xp:[1-9]");

    /**
     * コンストラクタ
     *
     * @param plg_  プラグインインスタンス
     * @param name_ 名前
     */
    public HatchingListener(PluginFrame plg_, String name_) {
        super(plg_, name_);
        eceConf = (EcoEggConfig) conf;
    }

    /**
     * プレイヤーエンティティ作用イベント
     *
     * @param event
     */
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void PlayerInteractEntity(PlayerInteractEntityEvent event) {

        //----------------------------------------------------------------------
        // たまごのあるMOBの場合
        //----------------------------------------------------------------------
        Player player = event.getPlayer();
        Entity entity = event.getRightClicked();

        //LivienEntity以外はキャンセル
        if (!(entity instanceof LivingEntity)) {
            return;
        }
        LivingEntity le = (LivingEntity) entity;

        //モンスターエッグに変換できない場合は何もしない
        if (!EcoEggUtil.existMonsterEgg(entity)) {
            return;
        }

        //----------------------------------------------------------------------
        // プレイヤーの持っている物が魔道書か
        //----------------------------------------------------------------------
        boolean bookcheck = true;
        if (((EcoEgg) plg).getGetter() != null) {
            if (((EcoEgg) plg).getGetter().equals(player)) {
                // 魔道書判定スキップ、初期化
                bookcheck = false;
                ((EcoEgg) plg).setGetter(null);
            }
        }
        if (bookcheck) {
            if(!((EcoEgg) plg).isBook(player.getInventory().getItemInMainHand())){
                return;
            }
        }
        // 倒した直後の、消える前のMOBは卵にしない（死亡の処理と重なるため）。魔道書は減らさない
        if (le.isDead() || !le.isValid()) {
            event.setCancelled(true);
            Utl.sendPluginMessage(plg, player, "倒れているMOBはたまごにできません");
            return;
        }
        //----------------------------------------------------------------------
        // WorldGuardで保護されていないかチェック
        //----------------------------------------------------------------------
        if (conf.getBoolean("WorldGuard.Enabled")) {
            log.info("Check world guard plugin...");
            WorldGuardPlugin wgp = ((EcoEgg) plg).getWorldGuard();
            if (wgp != null) {
                LocalPlayer localPlayer = wgp.wrapPlayer(player);

                RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
                RegionQuery query = container.createQuery();

                com.sk89q.worldedit.util.Location player_loc = localPlayer.getLocation();
                com.sk89q.worldedit.util.Location entity_loc = new com.sk89q.worldedit.util.Location(player_loc.getExtent(), entity.getLocation().getX(), entity.getLocation().getY(), entity.getLocation().getZ());

                if (!query.testState(player_loc, localPlayer, (StateFlag) EcoEgg.USE_ECO_EGG_FLAG) || !query.testState(entity_loc, localPlayer, (StateFlag) EcoEgg.USE_ECO_EGG_FLAG)) {
                    Utl.sendPluginMessage(plg, player, ("この場所ではえこたまごを使用できません"));
                    return;
                }
            }
        }

        //----------------------------------------------------------------------
        // 他者のMOBの場合は魔道書のみ消滅
        //----------------------------------------------------------------------

        Location loc = le.getLocation();
        boolean reject = false;
        String rejectMsg = "";

        // Ignore 設定のMOBの場合はリジェクトし魔道書のみ消滅
        log.info("EcoEgg interact entyti: " + le.getType().toString());
        // 旧名(MUSHROOM_COW等)で書かれた設定も新名として比べる
        List<String> list = conf.getArrayList("IgnoreEntity");
        if (list.stream().anyMatch(name -> le.getType().toString().equals(EcoEggNames.currentEntityTypeName(name)))) {
            reject = true;
            rejectMsg = "プラグインで該当のMOBに対するえこたまごの使用が禁止されています";
        }

        // テイム可能なMOBかつ別オーナーの場合はリジェクトし魔道書のみ消滅
        if (!reject) {
            if (le instanceof Tameable) {
                Tameable tame_entity = (Tameable) le;
                AnimalTamer owner = tame_entity.getOwner();
                if (owner != null && isKnownPlayer(owner) && !isSamePlayer(owner, player)) {
                    reject = true;
                    rejectMsg = "他のプレイヤーの動物には力が及びませんでした";
                }
            }
            if (le instanceof Fox) {
                Fox fox = (Fox) le;
                //信頼できるプレイヤーが存在していてかつ他人のMOBだった場合はリジェクト
                if(fox.getFirstTrustedPlayer() != null || fox.getSecondTrustedPlayer() != null) {
                    reject = true;
                    if (fox.getFirstTrustedPlayer() != null) {
                        if (isSamePlayer(fox.getFirstTrustedPlayer(), player)) {
                            reject = false;
                        }
                    }
                    if (fox.getSecondTrustedPlayer() != null) {
                        if (isSamePlayer(fox.getSecondTrustedPlayer(), player)) {
                            reject = false;
                        }
                    }
                }
            }
        }

        PlayerInventory playerInventory = player.getInventory();
        ItemStack itemStack = playerInventory.getItemInMainHand();
        if ((reject) && (!player.isOp())) {
            Utl.sendPluginMessage(plg, event.getPlayer(), rejectMsg);
            if (player.getGameMode() != GameMode.CREATIVE && bookcheck) {
                if (itemStack.getAmount() == 1) {
                    playerInventory.setItemInMainHand(new ItemStack(Material.AIR));
                } else {
                    itemStack.setAmount(itemStack.getAmount() - 1);
                    playerInventory.setItemInMainHand(itemStack);
                }
            }
            loc.getWorld().strikeLightningEffect(loc);
            return;
        }

        //----------------------------------------------------------------------
        // MOBたまご生成
        //----------------------------------------------------------------------
        event.setCancelled(true);
        String refusal = refusalMessage(le);
        if (refusal != null) {
            Utl.sendPluginMessage(plg, player, refusal);
            return;
        }
        // 装備を落としたりファイルを書いたりする前に、卵の入る空きを確かめる
        // getContents() は防具欄とオフハンドも含むので、通常の欄だけを見る firstEmpty() を使う
        int emptySlot = playerInventory.firstEmpty();
        // /ece get では魔道書を使わないので、手に持っている物を空いた欄へ移してから、卵を手に持たせる
        boolean useBook = bookcheck;
        boolean emptyHand = itemStack.getType() == Material.AIR;
        boolean needsSlot = useBook ? itemStack.getAmount() != 1 : !emptyHand;
        if (needsSlot && emptySlot == -1) {
            Utl.sendPluginMessage(plg, player, ChatColor.AQUA + "インベントリに空きが無いので使用できません");
            return;
        }

        ItemStack egg;

        egg = new ItemStack(Material.matchMaterial("minecraft:" + entity.getType().getName() + "_spawn_egg"));//雑い

        LoaderMob save;
        try {
            // 新規の卵は作成できるが、既存のファイルが読めないときは中止する（MOB も本も減らさない）
            save = new LoaderMob((EcoEgg) plg, le.getUniqueId(), true);
        } catch (Exception e) {
            log.log(Level.SEVERE, "えこたまごファイルの読み込みに失敗したため卵化を中止しました uuid=" + le.getUniqueId(), e);
            Utl.sendPluginMessage(plg, player, "既存のえこたまごのデータが読めないため卵化を中止しました｡MOBと魔道書は減っていません｡");
            return;
        }
        SaveMob saveMob = new SaveMob(le, player, loc, save, plg);
        saveMob.save();
        if (saveMob.isCancel()) {
            Utl.sendPluginMessage(plg, player, "モンスター保存処理に失敗しました｡");
            return;
        }

        ItemMeta itemMeta = egg.getItemMeta();
        itemMeta.setDisplayName("[EcoEgg]," + le.getUniqueId().getMostSignificantBits() + "," + le.getUniqueId().getLeastSignificantBits());
        egg.setItemMeta(itemMeta);

        Date date = new Date();
        SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");

        save.saveGen(player.getName(), entity.getType().name(), sdf1.format(date), plg.getDescription().getVersion());
        save.setDate(date.getTime());
        // 保存できていない卵を渡してMOBを消すと中身が失われるので中止する
        if (save.isLastSaveFailed()) {
            Utl.sendPluginMessage(plg, player, "えこたまごのデータを保存できないため卵化を中止しました｡");
            return;
        }

        if (!useBook) {
            if (!emptyHand) {
                playerInventory.setItem(emptySlot, itemStack.clone());
            }
            playerInventory.setItemInMainHand(egg);
        } else if (itemStack.getAmount() == 1) {
            playerInventory.setItemInMainHand(egg);
        } else {
            itemStack.setAmount(itemStack.getAmount() - 1);
            player.getInventory().setItemInMainHand(itemStack);
            playerInventory.setItem(emptySlot, egg);
            player.getInventory().getItem(emptySlot).setAmount(1);
        }

        saveMob.dropItems();
        le.remove();
        player.getWorld().strikeLightningEffect(loc);

        Utl.sendPluginMessage(plg, player, ChatColor.AQUA + "MOBをたまごに変換しました");
        log.info("ChangeMobEgg[" + player.getName() + "]" + player.getLocation().toString() + ",MOB:" + (byte) entity.getType().getTypeId());

    }

    /**
     * 飼い主が誰か分かるか。名前だけを記録した古い卵で、今は無い名前だったときは、孵化したMOBに仮の UUID（版3）が付く。
     * これを他人とみなすと、本人も卵にできなくなる。別のサーバーの人は、名前が分からなくても本物の UUID なので分かる
     */
    private static boolean isKnownPlayer(AnimalTamer owner) {
        return owner.getName() != null || !isProvisionalId(owner);
    }

    /**
     * 飼い主が本人か。改名しても、別の人が同じ名前になっても分かるように、本物の UUID なら UUID だけで比べる
     */
    private static boolean isSamePlayer(AnimalTamer owner, Player player) {
        if (player.getUniqueId().equals(owner.getUniqueId())) return true;
        return isProvisionalId(owner) && player.getName().equals(owner.getName());
    }

    /**
     * 名前から作った仮の UUID（版3）か。本物は Java 版の人が版4、統合版（Floodgate）の人が版0
     */
    private static boolean isProvisionalId(AnimalTamer owner) {
        return owner.getUniqueId().version() == 3;
    }

    /**
     * 卵にすると元に戻せない状態のMOBなら、断る理由を返す。魔道書は減らさない
     * @return 卵にしてよければ null
     */
    private static String refusalMessage(LivingEntity entity) {
        if (entity instanceof SulfurCube) {
            Integer fuseTicks = PaperMobs.getFuseTicks((SulfurCube) entity);
            if (fuseTicks != null && fuseTicks >= 0) return "点火しているスルファーキューブはたまごにできません";
        }
        if (entity instanceof Creaking && ((Creaking) entity).getHome() != null) {
            return "クリーキングの心臓につながっているクリーキングはたまごにできません";
        }
        if (entity instanceof ZombieVillager && ((ZombieVillager) entity).isConverting()) {
            return "治療中のゾンビ村人はたまごにできません";
        }
        if (entity instanceof ZombieVillager && hasTraded((ZombieVillager) entity)) {
            return "取引したことのあるゾンビ村人はたまごにできません";
        }
        return null;
    }

    /**
     * 取引したことのある村人が感染したゾンビ村人か。治療すると職業と取引が戻るが、卵には保存できない。
     * 取引の経験値を取る命令は無いので、MOBのデータの文字列から読む
     */
    private static boolean hasTraded(ZombieVillager zombieVillager) {
        EntitySnapshot snapshot = zombieVillager.createSnapshot();
        return snapshot != null && TRADED.matcher(snapshot.getAsString()).find();
    }

    /**
     * プレイヤー作用イベントハンドラ
     *
     * @param event
     */
    @EventHandler(priority = EventPriority.LOW)
    public void PlayerInteract(PlayerInteractEvent event) {

        //右クリック(ブロック)以外は無視
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }


        //----------------------------------------------------------------------
        // 卵の孵化処理
        //----------------------------------------------------------------------
        Player player = event.getPlayer();
        Block block = event.getClickedBlock();
        ItemStack itemStack = event.getItem();


        if (itemStack == null) return;

        // モンスターエッグ以外は処理しない
        if (!EcoEggUtil.isMonsterEgg(itemStack)) {
            return;
        }

        // メタ取得
        String item_name = itemStack.getItemMeta().getDisplayName();

        // エコエッグの表記で始まるか
        if (!item_name.startsWith("[EcoEgg]")) return;

        // 断るときも、本来のスポーンエッグとして使われて卵が減らないように、先に取り消す
        event.setCancelled(true);

        //----------------------------------------------------------------------
        // WorldGuardで保護されていないかチェック
        //----------------------------------------------------------------------
        if (conf.getBoolean("WorldGuard.Enabled")) {
            log.info("Check world guard plugin...");
            WorldGuardPlugin wgp = ((EcoEgg) plg).getWorldGuard();
            if (wgp != null) {
                LocalPlayer localPlayer = wgp.wrapPlayer(player);
                RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
                RegionQuery query = container.createQuery();

                com.sk89q.worldedit.util.Location player_loc = localPlayer.getLocation();
                com.sk89q.worldedit.util.Location block_loc = new com.sk89q.worldedit.util.Location(player_loc.getExtent(), block.getX(), block.getY(), block.getZ());

                if (!query.testState(player_loc, localPlayer, (StateFlag) EcoEgg.USE_ECO_EGG_FLAG) || !query.testState(block_loc, localPlayer, (StateFlag) EcoEgg.USE_ECO_EGG_FLAG)) {
                    Utl.sendPluginMessage(plg, player, ("この場所ではえこたまごを使用できません"));
                    return;
                }
            }
        }

        String[] token = item_name.split(",");
        String most = token[token.length - 2];
        String least = token[token.length - 1];

        // MOBのyaml情報を取得（無い・読めない場合は孵化を中止する。卵は減らさない）
        LoaderMob load;
        try {
            load = new LoaderMob((EcoEgg) plg, new UUID(Long.parseLong(most), Long.parseLong(least)), false);
        } catch (Exception e) {
            log.log(Level.SEVERE, "えこたまごファイルの読み込みに失敗したため孵化を中止しました item=" + item_name, e);
            Utl.sendPluginMessage(plg, event.getPlayer(), "えこたまごのデータが読めないため孵化できませんでした｡たまごは減っていません｡");
            return;
        }

        // 使用済みなら不正アイテム、ただしOPは問題なし
        if (load.getUsed()) {
            if(!event.getPlayer().isOp()) {
                log.info("使用済みたまご利用:" + most + "," + least + "[" + event.getPlayer().getName() + "]");
                Utl.sendPluginMessage(plg, event.getPlayer(), "管理者に通報されました：使用済みたまご利用:" + most + "," + least + "[" + event.getPlayer().getName() + "]");
                return;
            }else{
                Utl.sendPluginMessage(plg, event.getPlayer(), "使用済みたまご利用:" + most + "," + least + "[" + event.getPlayer().getName() + "]");
            }
        }

        // インターバルの監視
        Date date = new Date();
        int wait_time = 3;
        if (date.getTime() < load.getDate() + 1000 * wait_time) {
            Utl.sendPluginMessage(plg, event.getPlayer(), "再使用まであと " + (wait_time - (date.getTime() - load.getDate()) / 1000) + " 秒必要です");

            return;
        }


        // 一度も取引していない村人は、職業ブロックに出さないと職業と取引を失うので中止する（ソウルサンドは通常の卵として使うので対象外）
        String profession = block.getType() == Material.SOUL_SAND ? null : load.getUntradedVillagerProfession();
        if (profession != null) {
            String jobBlock = VillagerJobBlocks.missingBlockName(profession, block.getType());
            if (jobBlock != null) {
                Utl.sendPluginMessage(plg, player, "この村人は一度も取引していないため､ここに出すと職業と取引が消えます｡職業ブロック(" + jobBlock + ")を右クリックして孵化させてください｡たまごは減っていません｡");
                return;
            }
        }

        // MOBスポーン処理
        Location loc = block.getLocation();
        Location site_loc = block.getLocation();
        BlockFace blockface = event.getBlockFace();

        loc.add(blockface.getModX(), blockface.getModY(), blockface.getModZ());
        loc.setX(loc.getX() + 0.5);
        loc.setZ(loc.getZ() + 0.5);

        CreateMob createMob = new CreateMob(player, block.getType(), loc, site_loc, load, plg);
        LivingEntity livingEntity = createMob.create();
        if (createMob.isSpawnRejected()) {
            log.info("出現を止められたため孵化を中止しました:" + most + "," + least + "[" + player.getName() + "]" + loc);
            Utl.sendPluginMessage(plg, player, "ここではMOBを出せないため孵化を中止しました｡たまごは減っていません｡");
            return;
        }
        if (createMob.isCancel()) {
            Utl.sendPluginMessage(plg, event.getPlayer(), "モンスター復元処理に失敗しました");
            livingEntity.remove();
            return;
        }


        // MOBスポーン後の処理
        // 保存yamlに使用済みをマークする
        SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
        load.saveUse(player.getName(), livingEntity.getType().name(), sdf1.format(date));
        load.setUsed(true);
        // 使用済みを記録できないと同じ卵を何度も使えるので、出したMOBを消して中止する
        if (load.isLastSaveFailed()) {
            Utl.sendPluginMessage(plg, event.getPlayer(), "えこたまごのデータを保存できないため孵化を中止しました｡たまごは減っていません｡");
            livingEntity.remove();
            return;
        }

        if (player.getGameMode() != GameMode.CREATIVE) {
            if (event.getHand() == EquipmentSlot.HAND) {
                player.getInventory().setItemInMainHand(new ItemStack(Material.AIR));
            } else {
                player.getInventory().setItemInOffHand(new ItemStack(Material.AIR));
            }
        }
        Utl.sendPluginMessage(plg, event.getPlayer(), livingEntity.getType().name() + "を出現させました");
    }
}
