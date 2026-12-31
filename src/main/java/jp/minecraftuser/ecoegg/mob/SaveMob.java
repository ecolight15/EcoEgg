package jp.minecraftuser.ecoegg.mob;

import jp.minecraftuser.ecoegg.EcoEggUtil;
import jp.minecraftuser.ecoegg.PaperMobs;
import jp.minecraftuser.ecoegg.SimpleTradeRecipe;
import jp.minecraftuser.ecoegg.SimpleEquipment;
import jp.minecraftuser.ecoegg.config.LoaderMob;
import jp.minecraftuser.ecoframework.PluginFrame;
import jp.minecraftuser.ecoframework.Utl;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.*;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.*;
import java.util.logging.Level;

public class SaveMob {
    private static final double HEALTH_PER_BOOST_LEVEL = 4;

    private LivingEntity entity;
    private Player player;

    private Location loc;
    private LoaderMob save;
    private PluginFrame plg;
    private boolean cancel;
    /** 卵に保存しない持ち物。卵化が決まってから dropItems() で落とす */
    private final List<ItemStack> drops = new ArrayList<>();

    public SaveMob(LivingEntity entity, Player player, Location loc, LoaderMob save, PluginFrame plg) {
        this.entity = entity;
        this.player = player;
        this.loc = loc;
        this.save = save;
        this.plg = plg;
    }

    public void save() {
        save.setUsed(false);
        save.setMobType((byte) entity.getType().getTypeId());
        save.setCustomName(entity.getCustomName());
        save.setMaxHealth(maxHealthWithoutBoost());
        save.setPersistent(!entity.getRemoveWhenFarAway() || PaperMobs.isFromBucket(entity));
        save.setHealth(entity.getHealth());


        //ウマとかラバとかロバとかゾンビウマとかスケルトンウマとか
        if (entity instanceof Zombie) {
            saveZombie();
        }
        if (entity instanceof Creeper) {
            saveCreeper();
        }
        if (entity instanceof AbstractHorse) {
            saveHorse();
        }
        if (entity instanceof Sheep) {
            saveSheep();
        }
        if (entity instanceof Ocelot) {
            saveOcelot();
        }

        if (entity instanceof Rabbit) {
            saveRabbit();
        }
        if (entity instanceof Wolf) {
            saveWolf();
        }
        if (entity instanceof Parrot) {
            saveParrot();
        }
        if (entity instanceof TropicalFish) {
            saveTropicalFish();
        }
        if (entity instanceof Villager) {
            saveVillager();
        }
        if (entity instanceof  Panda) {
            savePanda();
        }
        if(entity instanceof Cat){
            saveCat();
        }
        if (entity instanceof Fox) {
            saveFox();
        }

        if (entity instanceof  MushroomCow){
            saveMushroomCow();
        }
        if (entity instanceof Axolotl) {
            saveAxolotl();
        }
        if (entity instanceof Frog){
            saveFrog();
        }

        if (entity instanceof Tameable) {
            saveTame();
        }
        //動物なら年齢を登録
        if (entity instanceof Animals) {
            saveAnimal();
        }
        if (entity instanceof Ageable && !(entity instanceof Zombie)) {
            saveAge();
        }
        // オタマジャクシは子供の MOB だが Ageable ではない
        if (entity instanceof Tadpole) {
            saveTadpole();
        }
        if (entity instanceof CopperGolem) {
            saveCopperGolem();
        }
        if (entity instanceof Bogged) {
            save.setSheared(((Bogged) entity).isSheared());
        }
        if (entity instanceof Snowman) {
            save.setDerp(((Snowman) entity).isDerp());
        }
        if (entity instanceof Goat) {
            Goat goat = (Goat) entity;
            save.setGoat(goat.isScreaming(), goat.hasLeftHorn(), goat.hasRightHorn());
        }
        if (EcoEggUtil.savesEquipment(entity)) {
            saveEntityEquipment();
        }
        if (entity instanceof Cow) {
            saveCow();
        }
        if (entity instanceof Pig) {
            savePig();
        }
        if (entity instanceof Chicken) {
            saveChicken();
        }
        if (entity instanceof ZombieNautilus) {
            saveZombieNautilus();
        }
        if (entity instanceof Salmon) {
            saveSalmon();
        }
        collectEquipmentDrops();
        savePotionEffect();


    }


    /**
     * 体力増強で増えた分を除いた最大HP。効果は別に保存して孵化のときに付け直すので、
     * 含めたまま保存すると、卵にするたびに最大HPが増える
     */
    private double maxHealthWithoutBoost() {
        double maxHealth = entity.getMaxHealth();
        PotionEffect boost = entity.getPotionEffect(PotionEffectType.HEALTH_BOOST);
        if (boost == null) return maxHealth;
        return Math.max(1, maxHealth - HEALTH_PER_BOOST_LEVEL * (boost.getAmplifier() + 1));
    }

    private void saveZombie() {
        Zombie zombie = (Zombie) entity;
        save.setChild(zombie.isBaby());
    }

    private void saveCreeper() {
        Creeper creeper = (Creeper) entity;
        save.setPower(creeper.isPowered());
    }

    private void saveSheep() {
        Sheep sheep = (Sheep) entity;
        save.setSheepColor(sheep.getColor());
    }

    private void saveRabbit() {
        Rabbit rabbit = (Rabbit) entity;
        save.setRabbitType(rabbit.getRabbitType());
    }

    private void saveWolf() {
        Wolf wolf = (Wolf) entity;
        save.setDyeColor(wolf.getCollarColor());
        save.setAngry(wolf.isAngry());
        save.setWolfVariant(wolf.getVariant());
    }

    private void saveCow() {
        Cow cow = (Cow) entity;
        save.setCowVariant(cow.getVariant());
    }

    private void savePig() {
        Pig pig = (Pig) entity;
        save.setPigVariant(pig.getVariant());
    }

    private void saveChicken() {
        Chicken chicken = (Chicken) entity;
        save.setChickenVariant(chicken.getVariant());
    }

    private void saveZombieNautilus() {
        ZombieNautilus zombieNautilus = (ZombieNautilus) entity;
        save.setZombieNautilusVariant(zombieNautilus.getVariant());
    }

    private void saveSalmon() {
        Salmon salmon = (Salmon) entity;
        save.setSalmonVariant(salmon.getVariant());
    }

    /**
     * 卵に保存しない持ち物を地面に落とす。卵の保存に成功し、MOBを消す直前に呼ぶ
     * （先に落とすと、卵化が中止されたときにMOBの持ち物と合わせて増えてしまう）
     */
    public void dropItems() {
        for (ItemStack item : drops) {
            entity.getWorld().dropItem(loc, item);
        }
        drops.clear();
    }

    private void addDrop(ItemStack item) {
        if (item == null || item.getType() == Material.AIR) return;
        drops.add(item.clone());
    }

    /**
     * 卵に保存しない持ち物を、地面に落とすものに加える。倒せば必ず手に入る物だけにする
     */
    private void collectEquipmentDrops() {
        if (entity instanceof Wolf || entity instanceof HappyGhast) {
            addEquipmentDrop(EquipmentSlot.BODY);
        }
        if (entity instanceof AbstractNautilus) {
            addEquipmentDrop(EquipmentSlot.BODY);
            addEquipmentDrop(EquipmentSlot.SADDLE);
        }
        if (entity instanceof Pig || entity instanceof Strider) {
            addEquipmentDrop(EquipmentSlot.SADDLE);
        }
        if (entity instanceof SulfurCube) {
            addEquipmentDrop(EquipmentSlot.BODY);
        }
        if (entity instanceof Fox || entity instanceof Allay || entity instanceof CopperGolem
                || entity instanceof Dolphin || entity instanceof Panda) {
            addEquipmentDrop(EquipmentSlot.HAND);
        }
        if (entity instanceof CopperGolem) {
            // アイアンゴーレムからもらって頭に付けたポピー（サーバー内部では鞍の枠）
            addEquipmentDrop(EquipmentSlot.SADDLE);
        }
        if (entity instanceof Allay) {
            for (ItemStack item : ((Allay) entity).getInventory().getContents()) {
                addDrop(item);
            }
        }
        if (entity instanceof ChestedHorse && ((ChestedHorse) entity).isCarryingChest()) {
            addDrop(new ItemStack(Material.CHEST));
        }
        if (entity.isLeashed()) {
            addDrop(new ItemStack(Material.LEAD));
        }
    }

    private void addEquipmentDrop(EquipmentSlot slot) {
        EntityEquipment equipment = entity.getEquipment();
        if (equipment == null) return;
        addDrop(equipment.getItem(slot));
    }

    private void saveOcelot() {
        Ocelot ocelot = (Ocelot) entity;
        save.setOcelotType(ocelot.getCatType());
        save.setTrusting(ocelot.isTrusting());
    }

    private void saveParrot() {
        Parrot parrot = (Parrot) entity;
        save.setParrotVariant(parrot.getVariant());
    }

    private void saveTropicalFish() {
        TropicalFish tropicalFish = (TropicalFish) entity;
        save.setTropicalFishPattern(tropicalFish.getPattern());
        save.setTropicalFishBodyColor(tropicalFish.getBodyColor());
        save.setTropicalFishPatternColor(tropicalFish.getPatternColor());
    }

    private void saveHorse() {
        AbstractHorse horse = (AbstractHorse) entity;
        // 装備とインベントリ内アイテムドロップ
        for (ItemStack item : horse.getEquipment().getArmorContents()) {
            addDrop(item);
        }
        for (ItemStack item : horse.getInventory().getContents()) {
            addDrop(item);
        }

        // 保存
        save.setMaxDomestication(horse.getMaxDomestication());
        save.setDomestication(horse.getDomestication());
        if (horse instanceof Horse) {
            Horse _horse = (Horse) horse;
            save.setStyle(_horse.getStyle());
            save.setHorseColor(_horse.getColor());
        } else if (horse instanceof Llama) {
            Llama _llama = (Llama) horse;
            save.setLlamaColor(_llama.getColor());
            save.setLlamaStrength(_llama.getStrength());
        }
        if (horse.getOwner() != null) save.setOwner(horse.getOwner().getName());
        save.setJumpStrength(horse.getJumpStrength());
        save.SetHorseVariant(horse.getVariant());
        save.setSpeed(horse.getAttribute(Attribute.MOVEMENT_SPEED).getBaseValue());
        save.setBreed(horse.canBreed());
    }

    private void saveEntityEquipment() {
        SimpleEquipment simpleEquipment = new SimpleEquipment(entity.getEquipment());
        List<Map> tmp = new LinkedList<>();
        tmp.add(simpleEquipment.serialize());
        save.setEntityEquipment(tmp);
    }

    private void saveVillager() {
        Villager villager = (Villager) entity;
        List<Map> simpleTradeRecipeList = new LinkedList<>();

        try {
            villager.getRecipes().forEach(recipe -> simpleTradeRecipeList.add(new SimpleTradeRecipe(recipe).serialize()));
        } catch (IllegalArgumentException e) {
            plg.getLogger().log(Level.SEVERE, "村人の取引を保存できないため卵化を中止しました uuid=" + villager.getUniqueId(), e);
            cancel = true;
            return;
        }

        // 保存
        save.setVillagerTradeList(simpleTradeRecipeList);
        try {
            save.setVillagerProfession(villager.getProfession());
        } catch (IllegalArgumentException e) {
            Utl.sendPluginMessage(plg, player, "旧タイプの村人な為､職業の取得に失敗しました｡");
            Utl.sendPluginMessage(plg, player, "取引を更新してください｡");
            cancel = true;
            return;
        }
        save.setVillagerType(villager.getVillagerType());
        save.setVillagerExperience(villager.getVillagerExperience());
        save.setVillagerLevel(villager.getVillagerLevel());

    }

    private void savePanda(){
        Panda panda = (Panda)entity;
        save.setPandaMainGene(panda.getMainGene());
        save.setPandaHiddenGene(panda.getHiddenGene());
    }

    private void saveCat(){
        Cat cat = (Cat)entity;
        save.setCatType(cat.getCatType());
        save.setDyeColor(cat.getCollarColor());
    }


    private void saveFox(){
        Fox fox = (Fox)entity;
        save.setFoxType(fox.getFoxType());
        if(fox.getFirstTrustedPlayer() != null){
            save.setFoxFirstTrustedPlayer(fox.getFirstTrustedPlayer().getName());
            save.setFoxFirstTrustedPlayerUuid(fox.getFirstTrustedPlayer().getUniqueId());
        }
        if(fox.getSecondTrustedPlayer() != null){
            save.setFoxSecondTrustedPlayer(fox.getSecondTrustedPlayer().getName());
            save.setFoxSecondTrustedPlayerUuid(fox.getSecondTrustedPlayer().getUniqueId());
        }
    }
    private void saveMushroomCow(){
        MushroomCow mushroomCow = (MushroomCow)entity;
        save.setMushroomCowVariant(mushroomCow.getVariant());
    }

    private void saveAxolotl(){
        Axolotl axolotl = (Axolotl) entity;
        save.setAxolotlVariant(axolotl.getVariant());
    }

    private void saveFrog(){
        Frog frog = (Frog)entity;
        save.setFrogVariant(frog.getVariant());
    }

    private void saveTame() {
        Tameable tame_entity = (Tameable) entity;

        // 保存
        if (tame_entity.getOwner() != null) {
            save.setOwner(tame_entity.getOwner().getName());
            save.setOwnerUuid(tame_entity.getOwner().getUniqueId());
        }
        save.setTamed(tame_entity.isTamed());
    }

    /**
     * 子供かどうか、成長の残り時間、金のタンポポで成長を止めたかを保存する
     */
    private void saveTadpole() {
        save.setAge(((Tadpole) entity).getAge());
        Boolean ageLock = PaperMobs.getAgeLock((Tadpole) entity);
        if (ageLock != null) save.setAgeLock(ageLock);
    }

    /**
     * 次に錆びる時刻はワールドの時刻なので、別のサーバーで意味が変わる。錆び具合と錆止めだけを保存する
     */
    private void saveCopperGolem() {
        CopperGolem golem = (CopperGolem) entity;
        String weathering = PaperMobs.getWeathering(golem);
        Boolean waxed = PaperMobs.isWaxed(golem);
        if (weathering == null || waxed == null) return;
        save.setGolemWeathering(weathering);
        save.setGolemWaxed(waxed);
    }

    private void saveAge() {
        Ageable ageable = (Ageable) entity;
        save.setChild(!ageable.isAdult());
        save.setAge(ageable.getAge());
        save.setAgeLock(ageable.getAgeLock());
    }

    private void saveAnimal() {
        Animals animals = (Animals) entity;

        // 保存
        save.setChild(!animals.isAdult());
        save.setAge(animals.getAge());
        save.setBreed(animals.canBreed());
    }

    private void savePotionEffect() {
        List<Map> potionList = new LinkedList<>();
        entity.getActivePotionEffects().forEach(effect -> potionList.add(effect.serialize()));
        save.savePotionEffectList(potionList);
    }

    public boolean isCancel() {
        return cancel;
    }
}
