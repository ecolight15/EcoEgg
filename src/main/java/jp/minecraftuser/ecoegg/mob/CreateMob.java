package jp.minecraftuser.ecoegg.mob;

import jp.minecraftuser.ecoegg.EcoEggNames;
import jp.minecraftuser.ecoegg.EcoEggUtil;
import jp.minecraftuser.ecoegg.PaperMobs;
import jp.minecraftuser.ecoegg.SimpleTradeRecipe;
import jp.minecraftuser.ecoegg.SimpleEquipment;
import jp.minecraftuser.ecoegg.Version;
import jp.minecraftuser.ecoegg.config.LoaderMob;
import jp.minecraftuser.ecoframework.PluginFrame;
import jp.minecraftuser.ecoframework.Utl;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.*;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.MerchantRecipe;
import org.bukkit.potion.PotionEffect;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Level;

public class CreateMob {
    private static final double OLD_TAMED_WOLF_MAX_HEALTH = 20;
    private static final double TAMED_WOLF_MAX_HEALTH = 40;

    private LivingEntity entity;
    private EntityType entityType;
    private Player player;
    private Material material;
    private Location loc;
    private Location site_loc;
    private LoaderMob load;
    private PluginFrame plg;
    private boolean cancel = false;
    private boolean spawnRejected = false;

    public CreateMob(Player player, Material material, Location loc, Location site_loc, LoaderMob load, PluginFrame plg) {
        this.player = player;
        this.material = material;
        this.loc = loc;
        this.site_loc = site_loc;
        this.load = load;
        this.plg = plg;
    }

    public LivingEntity create() {
        //もしmob_typeが-1ならgen_typeからモンスターの種類を取ってくる
        if (load.getMobType() != -1) {
            entityType = EntityType.fromId(load.getMobType());
        } else {
            entityType = EntityType.valueOf(EcoEggNames.currentEntityTypeName(load.getGenType()));
        }

        if (isOldFormatEgg()) {
            Utl.sendPluginMessage(plg, player, "旧式のモンスターエッグです");
            if (entityType == EntityType.HORSE && Horse.Variant.valueOf(load.getHorseVariant().name()) != Horse.Variant.HORSE) {
                EntityType new_entity_type = EntityType.valueOf(load.getHorseVariant().name());
                Utl.sendPluginMessage(plg, player, "EntityTypeを変更" + entityType + "->" + new_entity_type);
                entityType = new_entity_type;
            }
        }

        entity = spawn();
        try {
            clearSpawnedItems();
            if (material == Material.SOUL_SAND) {
                Utl.sendPluginMessage(plg, player, "ノーマルのモンスターエッグとして使用しました");
                return entity;
            }


            entity.setMaxHealth(load.getMaxHealth());
            restoreHealth();


            String name = load.getCustomName();

            if (name != null) {
                entity.setCustomName(name);
                entity.setRemoveWhenFarAway(false);
            }


            if (entity instanceof Zombie) {
                createZombie();
            }
            if (entity instanceof Creeper) {
                createCreeper();
            }
            if (entity instanceof AbstractHorse) {
                createHorse();
            }
            if (entity instanceof Sheep) {
                createSheep();
            }
            if (entity instanceof Ocelot) {
                createOcelot();
            }
            if (entity instanceof Rabbit) {
                createRabbit();
            }
            if (entity instanceof Wolf) {
                createWolf();
            }
            if (entity instanceof Parrot) {
                createParrot();
            }
            if (entity instanceof TropicalFish) {
                createTropical_Fish();
            }
            if (entity instanceof Panda) {
                createPanda();
            }
            if (entity instanceof Cat) {
                createCat();
            }
            if (entity instanceof Fox) {
                createFox();
            }
            if (entity instanceof MushroomCow) {
                createMushroomCow();
            }
            //ウーパールーパー
            if (entity instanceof Axolotl) {
                createAxolotl();
            }
            if (entity instanceof Frog) {
                createFrog();
            }
            if (entity instanceof Cow) {
                createCow();
            }
            if (entity instanceof Pig) {
                createPig();
            }
            if (entity instanceof Chicken) {
                createChicken();
            }
            if (entity instanceof ZombieNautilus) {
                createZombieNautilus();
            }
            if (entity instanceof Salmon) {
                createSalmon();
            }

            if (entity instanceof Tameable) {
                setTame();
            }
            if (entity instanceof Animals) {
                createAnimal();
            }
            if (entity instanceof Villager) {
                createVillager();
            }
            if (entity instanceof Ageable && !(entity instanceof Zombie)) {
                createAge();
            }
            if (entity instanceof Tadpole) {
                createTadpole();
            }
            if (entity instanceof CopperGolem) {
                createCopperGolem();
            }
            // 記録が無い旧卵は刈っていないものとする
            if (entity instanceof Bogged) {
                ((Bogged) entity).setSheared(load.getSheared());
            }
            if (entity instanceof Snowman) {
                ((Snowman) entity).setDerp(load.getDerp());
            }
            // 子供・大人にすると角が変わるので、年齢を戻した後に行う
            if (entity instanceof Goat && load.hasGoat()) {
                createGoat();
            }
            if (load.getPersistent()) {
                entity.setRemoveWhenFarAway(false);
            }
            if (EcoEggUtil.savesEquipment(entity)) {
                createEntityEquipment();
            }

            createPotionEffect();

            // 飼い慣らしなどで最大HPが変わるため、保存された最大HPとHPに戻す（新形式の卵のみ）
            if (!isOldFormatEgg()) {
                if (isTamedWolfBefore1205()) {
                    entity.setMaxHealth(TAMED_WOLF_MAX_HEALTH);
                    entity.setHealth(Math.min(Math.max(load.getHealth(), 1) * 2, entity.getMaxHealth()));
                } else {
                    entity.setMaxHealth(load.getMaxHealth());
                    restoreHealth();
                }
            }
        } catch (Exception | LinkageError e) {
            //LinkageErrorはサーバー側のAPIが変わったとき。MOBだけ残って卵が減らないのを防ぐ
            if (!isOldFormatEgg() || e instanceof LinkageError) {
                //復元に失敗した場合はキャンセルする
                plg.getLogger().log(Level.SEVERE, "Mobの復元に失敗しました");
                e.printStackTrace();

                cancel = true;
            }
        }


        return entity;
    }

    /**
     * MOBを世界に出す。出現を止められたら、いっしょに出た乗り手や乗り物も残さない
     */
    private LivingEntity spawn() {
        // 確率で付く乗り手や乗り物。出現を止められたMOBからは外れて辿れなくなるので、出る前に控える
        List<Entity> companions = new ArrayList<>();
        Entity spawned = player.getWorld().spawn(loc, entityType.getEntityClass(), true, mob -> {
            addPassengers(mob, companions);
            // もとから近くにいた鶏に乗ることもあるので、いま出たものだけを控える
            Entity vehicle = mob.getVehicle();
            if (vehicle != null && vehicle.getTicksLived() <= 1) companions.add(vehicle);
        });
        // WorldGuard などのプラグインに出現を止められても、例外にはならない
        if (!spawned.isValid()) {
            spawnRejected = true;
            spawned.remove();
            companions.forEach(Entity::remove);
        }
        return (LivingEntity) spawned;
    }

    private static void addPassengers(Entity mob, List<Entity> found) {
        for (Entity passenger : mob.getPassengers()) {
            found.add(passenger);
            addPassengers(passenger, found);
        }
    }

    /**
     * HPを保存値に合わせる。最大HPを超えないように抑える
     * （サーバーの上限は 1.20.4 の 2048 から 26.4.1 で 1024 に下がった。超えると例外になり、
     * 旧形式の卵では名前などの残りの復元が飛ばされる）
     */
    private void restoreHealth() {
        double health = load.getHealth() <= 1 ? 1 : load.getHealth();
        entity.setHealth(Math.min(health, entity.getMaxHealth()));
    }

    /**
     * 卵に UUID があれば UUID で、無い旧卵は名前でプレイヤーを探す
     * @return どちらも無ければ null
     */
    private OfflinePlayer findPlayer(UUID uuid, String name) {
        if (uuid != null) return plg.getServer().getOfflinePlayer(uuid);
        if (name != null) return plg.getServer().getOfflinePlayer(name);
        return null;
    }

    /**
     * 飼い慣らした狼の最大HPが 20 だった版（1.20.4 以前）の卵か。
     * マイクラ本来のワールド更新では、最大HPがちょうど 20 の飼い慣らした狼だけ、最大HPとHPが2倍になる
     * （26.4.1 で確認）。卵から出した狼も同じ強さにする。1.14 以降で作った卵の 20 は、本当に 20 の狼なので変えない
     */
    private boolean isTamedWolfBefore1205() {
        return entity instanceof Wolf && load.getTamed() && load.getMaxHealth() == OLD_TAMED_WOLF_MAX_HEALTH
                && !Version.compare("1.14", load.getPluginVersion());
    }

    private void createZombie() {
        if (isOldFormatEgg()) {
            Utl.sendPluginMessage(plg, player, "チルド復元処理をスキップしました");
        }
        Zombie zombie = (Zombie) entity;
        zombie.setBaby(load.getChild());
    }

    private void createCreeper() {
        if (Version.compare("0.8", load.getPluginVersion())) {
            Creeper creeper = (Creeper) entity;
            creeper.setPowered(load.getPower());
        } else {
            Utl.sendPluginMessage(plg, player, "帯電復元処理をスキップしました");
        }
    }

    private void createSheep() {
        if (isOldFormatEgg()) {
            Utl.sendPluginMessage(plg, player, "色復元処理をスキップしました");
        }
        Sheep sheep = (Sheep) entity;
        sheep.setColor(load.getSheepColor());

    }

    private void createRabbit() {
        Rabbit rabbit = (Rabbit) entity;
        rabbit.setRabbitType(load.getRabbitType());
    }

    private void createWolf() {
        Wolf wolf = (Wolf) entity;
        // 首輪の色より先に種類を設定する（旧形式の卵は首輪の色が無く、そこで例外になるため）
        wolf.setVariant(load.getWolfVariant());
        wolf.setCollarColor(load.getDyeColor());
        wolf.setAngry(load.getAngry());
    }

    private void createCow() {
        Cow cow = (Cow) entity;
        cow.setVariant(load.getCowVariant());
    }

    private void createPig() {
        Pig pig = (Pig) entity;
        pig.setVariant(load.getPigVariant());
    }

    private void createChicken() {
        Chicken chicken = (Chicken) entity;
        chicken.setVariant(load.getChickenVariant());
    }

    private void createZombieNautilus() {
        ZombieNautilus zombieNautilus = (ZombieNautilus) entity;
        zombieNautilus.setVariant(load.getZombieNautilusVariant());
    }

    private void createSalmon() {
        Salmon salmon = (Salmon) entity;
        salmon.setVariant(load.getSalmonVariant());
    }

    private void createOcelot() {
        Ocelot ocelot = (Ocelot) entity;
        //ocelot.setCatType(load.getOcelotType());
        ocelot.setTrusting(load.getTrusting());
    }

    private void createParrot() {
        Parrot parrot = (Parrot) entity;
        parrot.setVariant(load.getParrotVariant());
    }

    private void createTropical_Fish() {
        TropicalFish tropicalFish = (TropicalFish) entity;
        tropicalFish.setPattern(load.getTropicalFishPattern());
        tropicalFish.setBodyColor(load.getTropicalFishBodyColor());
        tropicalFish.setPatternColor(load.getTropicalFishPatternColor());
    }

    private void createHorse() {
        AbstractHorse horse = (AbstractHorse) entity;
        if (horse instanceof Horse) {
            Horse normal_horse = (Horse) horse;
            normal_horse.setStyle(load.getStyle());
            normal_horse.setColor(load.getHorseColor());
        } else if (horse instanceof Llama) {
            if (Version.compare("0.6", load.getPluginVersion())) {
                Llama llama = (Llama) horse;
                llama.setColor(load.getLlamaColor());
                llama.setStrength(load.getLlamaStrength());
            } else {
                Utl.sendPluginMessage(plg, player, "色復元処理をスキップしました");
            }

        }

        horse.setMaxDomestication(load.getMaxDomestication());
        horse.setDomestication(load.getDomestication());
        horse.setAge(load.getAge());

        horse.setJumpStrength(load.getJumpStrength());
        horse.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(load.getSpeed());
        horse.setBreed(load.getBreed());
    }

    private void createEntityEquipment() {
        if (isOldFormatEgg()) {
            Utl.sendPluginMessage(plg, player, "インベントリ復元処理をスキップしました");
            return;
        }

        EntityEquipment entityEquipment = entity.getEquipment();
        List<Map<?, ?>> serialize_entityEquipment = load.getEntityEquipment();
        // ゾンビとスケルトン以外は 1.13 まで保存していなかった
        if (serialize_entityEquipment.isEmpty()) return;
        SimpleEquipment simpleEquipment = SimpleEquipment.deserialize((Map<String, Object>) serialize_entityEquipment.get(0));
        simpleEquipment.create_EntityEquipment(entityEquipment);//ここで設定

    }

    private void createVillager() {
        Villager villager = (Villager) entity;
        if (isOldFormatEgg()) {
            Utl.sendPluginMessage(plg, player, "トレード内容復元処理をスキップしました");
            return;
        }

        List<Map<?, ?>> serialize_tradeList = load.getTradeList();
        List<MerchantRecipe> trade_list = new ArrayList<>();

        serialize_tradeList.forEach(trade -> {
            SimpleTradeRecipe simpleTradeRecipe = SimpleTradeRecipe.deserialize((Map<String, Object>) trade);
            MerchantRecipe merchantRecipe = simpleTradeRecipe.create_MerchantRecipe();
            trade_list.add(merchantRecipe);
        });

        Villager.Profession villagerProfession = null;
        int villagerLevel = 0;
        int villagerExperience = 0;

        if (Version.compare("1.0", load.getPluginVersion())) {
            villagerProfession = load.getVillagerProfession();
            villagerLevel = load.getVillagerLevel();
            if (Version.compare("1.3", load.getPluginVersion())) {
                villagerExperience = load.getVillagerExperience();
            }
        } else {
            Utl.sendPluginMessage(plg, player, "1.15以前の村人です､変換処理を行います");
            String old_profession = load.getVillagerCareer();
            switch (old_profession) {
                case "WEAPON_SMITH":
                    villagerProfession = Villager.Profession.valueOf("WEAPONSMITH");
                    break;
                case "TOOL_SMITH":
                    villagerProfession = Villager.Profession.valueOf("TOOLSMITH");
                    break;
                default:
                    villagerProfession = Villager.Profession.valueOf(old_profession);
            }

            villagerLevel = load.getVillagerCareerLevel();
            Utl.sendPluginMessage(plg, player, "profession: " + old_profession + "->" + villagerProfession.getKey());

        }
        //1~5の範囲に収めないとエラーが発生するので設定
        if (villagerLevel <= 0 || villagerLevel >= 6) {
            int oldVillagerLevel = villagerLevel;
            villagerLevel = Math.max(Math.min(villagerLevel, 5), 1);
            Utl.sendPluginMessage(plg, player, "VillagerLevel: " + oldVillagerLevel + "->" + villagerLevel);
        }
        //villagerExperience復元用処理､Level1=0,2=10,3=70,4=150,5=250(マイクラの各レベルの下限)
        if (villagerExperience == 0) {
            int oldVillagerExperience = villagerExperience;
            int[] exp = {0, 0, 10, 70, 150, 250};
            villagerExperience = exp[villagerLevel];
            Utl.sendPluginMessage(plg, player, "VillagerExperience: " + oldVillagerExperience + "->" + villagerExperience);
        }
        // 見た目で、これから追加される取引が変わる（漁師の舟、26.x の地図製作者の地図と旗）
        Villager.Type villagerType = load.getVillagerType();
        if (villagerType != null) {
            villager.setVillagerType(villagerType);
        }
        villager.setProfession(villagerProfession);
        villager.setVillagerExperience(villagerExperience);
        villager.setVillagerLevel(villagerLevel);

        //カーソルを当てているブロックを職業ブロックに設定する
        //関係ないブロックの場合は反映されない模様
        //Villager#setMemory(JOB_SITE) はレベル2以上の村人だと紐づけが残らないので使わない(1.20.4, 26.4.1で確認)
        long mostSigBits = villager.getUniqueId().getMostSignificantBits();
        long leastSigBits = villager.getUniqueId().getLeastSignificantBits();
        String UUID_NBT = "[I;" + (int) (mostSigBits >> 32) + "," + (int) mostSigBits + "," + (int) (leastSigBits >> 32) + "," + (int) leastSigBits + "]";
        int site_loc_x = site_loc.getBlockX();
        int site_loc_Y = site_loc.getBlockY();
        int site_loc_z = site_loc.getBlockZ();
        String dimension_key = loc.getWorld().getKey().toString();

        String command = "data merge entity @e[nbt={UUID:" + UUID_NBT + "},limit=1] {Brain:{memories:{\"minecraft:job_site\":{value:{pos:[I;" + site_loc_x + "," + site_loc_Y + "," + site_loc_z + "],dimension:\"" + dimension_key + "\"}}}}}";
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);

        villager.setRecipes(trade_list);
    }

    private void createPanda() {
        Panda panda = (Panda) entity;
        panda.setMainGene(load.getPandaMainGene());
        panda.setHiddenGene(load.getPandaHiddenGene());
    }

    private void createCat() {
        Cat cat = (Cat) entity;
        cat.setCatType(load.getCatType());
        cat.setCollarColor(load.getDyeColor());
    }


    private void createFox() {
        Fox fox = (Fox) entity;
        boolean ownerreset = false;
        fox.setFoxType(load.getFoxType());

        if (material == Material.CARROTS) ownerreset = true;

        if (ownerreset) {
            fox.setFirstTrustedPlayer(player);
        } else {
            OfflinePlayer firstTrustedPlayer = findPlayer(load.getFoxFirstTrustedPlayerUuid(), load.getFoxFirstTrustedPlayer());
            OfflinePlayer secondTrustedPlayer = findPlayer(load.getFoxSecondTrustedPlayerUuid(), load.getFoxSecondTrustedPlayer());
            if (firstTrustedPlayer != null) {
                fox.setFirstTrustedPlayer(firstTrustedPlayer);
            }
            if (secondTrustedPlayer != null) {
                fox.setSecondTrustedPlayer(secondTrustedPlayer);
            }
        }
    }

    private void createMushroomCow() {
        if (Version.compare("1.0", load.getPluginVersion())) {
            MushroomCow mushroomCow = (MushroomCow) entity;
            mushroomCow.setVariant(load.getMushroomCowVariant());
        } else {
            Utl.sendPluginMessage(plg, player, "MushroomCowVariant 復元処理をスキップしました");
        }

    }

    private void createAxolotl() {
        if (Version.compare("1.7", load.getPluginVersion())) {
            Axolotl axolotl = (Axolotl) entity;
            axolotl.setVariant(load.getAxolotlVariant());
        } else {
            Utl.sendPluginMessage(plg, player, "MushroomCowVariant 復元処理をスキップしました");
        }
    }

    private void createFrog() {
        if (Version.compare("1.7", load.getPluginVersion())) {
            Frog frog = (Frog) entity;
            frog.setVariant(load.getFrogVariant());
        } else {
            Utl.sendPluginMessage(plg, player, "MushroomCowVariant 復元処理をスキップしました");
        }
    }

    private void setTame() {
        Tameable tame_entity = (Tameable) entity;
        boolean ownerreset = false;

        if (material == Material.CARROTS) ownerreset = true;
        if (ownerreset) {
            Utl.sendPluginMessage(plg, player, "オーナーをリセットしました");
            tame_entity.setOwner(player);
        } else {
            // 名前での検索は通信で待つことがあるので、使うときだけ行う
            OfflinePlayer owner = findPlayer(load.getOwnerUuid(), load.getOwner());
            if (owner != null) tame_entity.setOwner(owner);
        }

        if (!isOldFormatEgg()) {
            tame_entity.setTamed(load.getTamed());
        }
    }

    private void createAnimal() {
        Animals animals = (Animals) entity;
        if (load.getChild()) {
            animals.setBaby();
        } else {
            animals.setAdult();
        }
        animals.setBreed(load.getBreed());
    }

    /**
     * 出現したときに自然に持っている物を消す。
     * 狐の口の物とストライダーの鞍は卵化のときに地面へ落とすので、孵化したときは持たせない
     */
    private void clearSpawnedItems() {
        EntityEquipment equipment = entity.getEquipment();
        if (equipment == null) return;
        if (entity instanceof Fox) {
            equipment.setItemInMainHand(null);
        }
        if (entity instanceof Strider) {
            equipment.setItem(EquipmentSlot.SADDLE, null);
        }
    }

    /**
     * 子供かどうか、成長の残り時間、成長を止めた状態を戻す。記録が無い旧卵は出現したときのまま
     */
    private void createAge() {
        if (!load.hasChild()) return;
        Ageable ageable = (Ageable) entity;
        if (load.getChild()) {
            ageable.setBaby();
            if (load.getAge() < 0) {
                ageable.setAge(load.getAge());
            }
        } else if (!(entity instanceof Animals)) {
            ageable.setAdult();
        } else if (load.getAge() > 0) {
            // 繁殖の待ち時間。setBreed(false) は残りに関係なく 6000tick にするので、保存した残りに直す
            ageable.setAge(load.getAge());
        }
        if (load.getAgeLock()) {
            ageable.setAgeLock(true);
        }
    }

    private void createGoat() {
        Goat goat = (Goat) entity;
        goat.setScreaming(load.getGoatScreaming());
        goat.setLeftHorn(load.getGoatLeftHorn());
        goat.setRightHorn(load.getGoatRightHorn());
    }

    private void createTadpole() {
        // 記録が無い旧卵は 0（出現したとき）のまま
        ((Tadpole) entity).setAge(load.getAge());
        if (load.getAgeLock()) {
            PaperMobs.setAgeLock((Tadpole) entity, true);
        }
    }

    /**
     * 錆び具合と錆止めを戻す。記録が無い旧卵は出現したときのまま
     */
    private void createCopperGolem() {
        CopperGolem golem = (CopperGolem) entity;
        if (load.getGolemWeathering() != null) {
            PaperMobs.setWeathering(golem, load.getGolemWeathering());
        }
        if (load.getGolemWaxed()) {
            PaperMobs.setWaxed(golem);
        }
    }

    private void createPotionEffect() {
        if (isOldFormatEgg()) {
            Utl.sendPluginMessage(plg, player, "PotionEffect復元機能をスキップしました");
            return;
        }

        List<Map<?, ?>> serialize_PotionEffectList = load.getPotionEffectList();
        List<PotionEffect> potionEffectList = new ArrayList<>();

        serialize_PotionEffectList.forEach(potionEffect -> {
            potionEffectList.add(new PotionEffect((Map<String, Object>) potionEffect));
        });
        entity.addPotionEffects(potionEffectList);
    }


    private boolean isOldFormatEgg() {
        return load.getPluginVersion() == null;//雑い
    }


    public boolean isCancel() {
        return this.cancel;
    }

    /**
     * ほかのプラグインに出現を止められて、MOBが世界に出なかったか
     */
    public boolean isSpawnRejected() {
        return this.spawnRejected;
    }
}
