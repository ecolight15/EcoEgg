package jp.minecraftuser.ecoegg.mob;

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
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.logging.Level;

public class SaveMob {

    private LivingEntity entity;
    private Player player;

    private Location loc;
    private LoaderMob save;
    private PluginFrame plg;
    private boolean cancel;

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
        save.setMaxHealth(entity.getMaxHealth());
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
        if (entity instanceof Zombie || entity instanceof Skeleton) {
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
        dropEquipmentSlots();
        savePotionEffect();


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
     * 鎧・ハーネス・鞍は卵化の際に消えてしまうので、地面に落とす
     * 落とした後にMOBのスロットを空にする（後の処理で卵化が中止されても、アイテムが増えないようにするため）
     */
    private void dropEquipmentSlots() {
        if (entity instanceof Wolf || entity instanceof HappyGhast) {
            dropEquipmentSlot(EquipmentSlot.BODY);
        }
        if (entity instanceof AbstractNautilus) {
            dropEquipmentSlot(EquipmentSlot.BODY);
            dropEquipmentSlot(EquipmentSlot.SADDLE);
        }
        if (entity instanceof Pig || entity instanceof Strider) {
            dropEquipmentSlot(EquipmentSlot.SADDLE);
        }
        if (entity instanceof SulfurCube) {
            dropEquipmentSlot(EquipmentSlot.BODY);
        }
        if (entity instanceof CopperGolem) {
            dropEquipmentSlot(EquipmentSlot.HAND);
            // アイアンゴーレムからもらって頭に付けたポピー（サーバー内部では鞍の枠）
            dropEquipmentSlot(EquipmentSlot.SADDLE);
        }
    }

    private void dropEquipmentSlot(EquipmentSlot slot) {
        EntityEquipment equipment = entity.getEquipment();
        if (equipment == null) return;
        ItemStack item = equipment.getItem(slot);
        if (item == null || item.getType() == Material.AIR) return;
        entity.getWorld().dropItem(loc, item.clone());
        equipment.setItem(slot, new ItemStack(Material.AIR));
    }

    private void saveOcelot() {
        Ocelot ocelot = (Ocelot) entity;
        save.setOcelotType(ocelot.getCatType());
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

    /**
     * 馬の仲間の装備と荷物を地面に落とす。
     * 落とした後にMOBが残るとアイテムが増えるので、保存の途中では呼ばず、MOBを消す直前に1回だけ呼ぶ。
     * 鞍と馬鎧もインベントリに入っているので、装備欄からは落とさない（馬鎧が2個になる）
     */
    public void dropItems() {
        if (!(entity instanceof AbstractHorse)) return;
        Inventory inventory = ((AbstractHorse) entity).getInventory();
        List<ItemStack> items = new LinkedList<>();
        for (ItemStack item : inventory.getContents()) {
            if (item == null || item.getType() == Material.AIR) continue;
            items.add(item.clone());
        }
        inventory.clear();
        for (ItemStack item : items) {
            entity.getWorld().dropItem(loc, item);
        }
    }

    private void saveHorse() {
        AbstractHorse horse = (AbstractHorse) entity;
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
        }
        if(fox.getSecondTrustedPlayer() != null){
            save.setFoxSecondTrustedPlayer(fox.getSecondTrustedPlayer().getName());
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
        if (tame_entity.getOwner() != null) save.setOwner(tame_entity.getOwner().getName());
        save.setTamed(tame_entity.isTamed());
    }

    /**
     * 子供かどうか、成長の残り時間、金のタンポポで成長を止めたかを保存する
     */
    private void saveTadpole() {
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
