
package jp.minecraftuser.ecoegg.config;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import jp.minecraftuser.ecoegg.EcoEgg;
import jp.minecraftuser.ecoegg.EcoEggNames;
import jp.minecraftuser.ecoegg.Version;
import org.bukkit.Bukkit;
import org.bukkit.DyeColor;
import org.bukkit.Registry;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.*;


/**
 * MOB卵ファイルR/Wクラス
 *
 * @author ecolight
 */
public class LoaderMob extends LoaderYaml {
    private EcoEgg plg = null;
    private FileConfiguration list = null;

    /**
     * コンストラクタ（読み込みだけを行い、ファイルは作成・変更しない）
     * @param plg プラグインインスタンス
     * @param id 卵のUUID
     * @param allowNew ファイルが無いときに新規の卵として扱うなら true（卵化のみ）、無ければ例外にするなら false（孵化・情報表示）
     * @throws IOException 読み込みに失敗した場合（allowNew が false でファイルが無い場合を含む）
     * @throws InvalidConfigurationException 書式が壊れている場合
     */
    public LoaderMob(EcoEgg plg, UUID id, boolean allowNew) throws IOException, InvalidConfigurationException {
        super(plg, "" + id.getMostSignificantBits() + "_" + id.getLeastSignificantBits() + ".yml");
        this.plg = plg;
        reloadCnfStrict(allowNew);
        list = getCnf();
        list.options().copyDefaults(true);
    }

    public void saveGen(String name, String type, String date, String version) {
        list.set("gen_user", name);
        list.set("gen_type", type);
        list.set("gen_date", date);
        list.set("gen_plugin_version", version);
        saveCnf();
    }

    public boolean getUsed() {
        return list.getBoolean("used");
    }

    public String getGenType() {
        return list.getString("gen_type");
    }

    public void saveUse(String name, String type, String date) {
        list.set("use_user", name);
        list.set("use_type", type);
        list.set("use_date", date);
        saveCnf();
    }


    public long getDate() {
        return list.getLong("date");
    }

    public void setDate(long date) {
        list.set("date", date);
        saveCnf();
    }

    public void setUsed(boolean b) {
        list.set("used", b);
        saveCnf();
    }

    public short getMobType() {
        return (short) list.getInt("mobid");
    }

    public void setMobType(short typeid) {
        list.set("mobid", typeid);
        saveCnf();
    }

    public String getCustomName() {
        return list.getString("name");
    }

    public void setCustomName(String str) {
        list.set("name", str);
        saveCnf();
    }

    public double getMaxHealth() {
        return list.getDouble("maxhealth");
    }

    public void setMaxHealth(double num) {
        list.set("maxhealth", num);
        saveCnf();
    }

    public double getHealth() {
        return list.getDouble("health");
    }

    public void setHealth(double num) {
        list.set("health", num);
        saveCnf();
    }

    public String getOwner() {
        return list.getString("owner");
    }

    public void setOwner(String str) {
        list.set("owner", str);
        saveCnf();
    }

    /**
     * 飼い主の UUID。項目が無い旧卵は null（名前で探す）
     */
    public UUID getOwnerUuid() {
        return getUuid("owneruuid");
    }

    public void setOwnerUuid(UUID uuid) {
        setUuid("owneruuid", uuid);
    }

    private UUID getUuid(String item) {
        String value = list.getString(item);
        if (value == null) {
            return null;
        }
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(item + " の値が不正です value=" + value, e);
        }
    }

    private void setUuid(String item, UUID uuid) {
        list.set(item, uuid == null ? null : uuid.toString());
        saveCnf();
    }

    public int getMaxDomestication() {
        return list.getInt("maxdomestication");
    }

    public void setMaxDomestication(int num) {
        list.set("maxdomestication", num);
        saveCnf();
    }

    public int getDomestication() {
        return list.getInt("domestication");
    }

    public void setDomestication(int num) {
        list.set("domestication", num);
        saveCnf();
    }

    public int getAge() {
        return list.getInt("age");
    }

    public void setAge(int num) {
        list.set("age", num);
        saveCnf();
    }

    public DyeColor getSheepColor() {
        return DyeColor.valueOf(list.getString("sheepcolor"));
    }

    public void setSheepColor(DyeColor color) {
        list.set("sheepcolor", color.name());
        saveCnf();
    }

    public Llama.Color getLlamaColor() {
        return Llama.Color.valueOf(list.getString("color"));
    }

    public void setLlamaColor(Llama.Color color) {
        list.set("color", color.name());
        saveCnf();
    }

    public int getLlamaStrength() {
        return list.getInt("strength");
    }

    public void setLlamaStrength(int strength) {
        list.set("strength", strength);
        saveCnf();
    }

    public Horse.Style getStyle() {
        return Horse.Style.valueOf(list.getString("style"));
    }

    public void setStyle(Horse.Style style) {
        list.set("style", style.name());
        saveCnf();
    }

    public Horse.Color getHorseColor() {
        return Horse.Color.valueOf(list.getString("color"));
    }

    public void setHorseColor(Horse.Color color) {
        list.set("color", color.name());
        saveCnf();
    }

    public Horse.Variant getHorseVariant() {
        return Horse.Variant.valueOf(list.getString("variant"));
    }

    public void SetHorseVariant(Horse.Variant var) {
        list.set("variant", var.name());
        saveCnf();
    }

    public double getJumpStrength() {
        return list.getDouble("jumpstrength");
    }

    public void setJumpStrength(double num) {
        list.set("jumpstrength", num);
        saveCnf();
    }

    public double getSpeed() {
        return list.getDouble("speed");
    }

    public void setSpeed(double num) {
        list.set("speed", num);
        saveCnf();
    }

    public DyeColor getDyeColor() {
        return DyeColor.valueOf(list.getString("collar"));
    }

    public void setDyeColor(DyeColor color) {
        list.set("collar", color.name());
        saveCnf();
    }

    public Ocelot.Type getOcelotType() {
        return Ocelot.Type.valueOf(list.getString("cattype"));
    }

    public void setOcelotType(Ocelot.Type cattype) {
        list.set("cattype", cattype.name());
        saveCnf();
    }

    /** プレイヤーを信頼しているヤマネコか。記録が無い旧卵は false */
    public boolean getTrusting() {
        return list.getBoolean("trusting");
    }

    public void setTrusting(boolean trusting) {
        list.set("trusting", trusting);
        saveCnf();
    }

    public boolean getPower() {
        return list.getBoolean("power");
    }

    public void setPower(boolean power) {
        list.set("power", power);
        saveCnf();
    }

    public Rabbit.Type getRabbitType() {
        return Rabbit.Type.valueOf(list.getString("rabbittype"));
    }

    public void setRabbitType(Rabbit.Type rabbittype) {
        list.set("rabbittype", rabbittype.name());
        saveCnf();
    }

    //typoしてる
    public boolean getBreed() {
        return list.getBoolean("bleed");
    }

    //typoしてる
    public void setBreed(boolean breed) {
        list.set("bleed", breed);
        saveCnf();
    }

    public Parrot.Variant getParrotVariant() {
        return Parrot.Variant.valueOf(list.getString("parrotvariant"));
    }


    public void setParrotVariant(Parrot.Variant variant) {
        list.set("parrotvariant", variant.name());
        saveCnf();
    }

    public TropicalFish.Pattern getTropicalFishPattern() {
        return TropicalFish.Pattern.valueOf(list.getString("tropicalfishpattern"));
    }


    public void setTropicalFishPattern(TropicalFish.Pattern pattern) {
        list.set("tropicalfishpattern", pattern.name());
        saveCnf();
    }

    public DyeColor getTropicalFishBodyColor() {
        return DyeColor.valueOf(list.getString("tropicalfishbodycolor"));
    }

    public void setTropicalFishBodyColor(DyeColor color) {
        list.set("tropicalfishbodycolor", color.name());
        saveCnf();
    }

    public DyeColor getTropicalFishPatternColor() {
        return DyeColor.valueOf(list.getString("tropicalfishpatterncolor"));
    }

    public void setTropicalFishPatternColor(DyeColor color) {
        list.set("tropicalfishpatterncolor", color.name());
        saveCnf();
    }

    public List<Map<?, ?>> getEntityEquipment() {
        return list.getMapList("entityequipment");
    }


    public void setEntityEquipment(List<Map> entityEquipment) {
        list.set("entityequipment", entityEquipment);
        saveCnf();
    }

    public List<Map<?, ?>> getPotionEffectList() {
        return list.getMapList("potioneffectlist");
    }


    public void savePotionEffectList(List<Map> potionEffectList) {
        list.set("potioneffectlist", potionEffectList);
        saveCnf();

    }

    public List<Map<?, ?>> getTradeList() {
        return list.getMapList("villagersimpletradelist");
    }

    public void setVillagerTradeList(List<Map> recipes) {
        list.set("villagersimpletradelist", recipes);
        saveCnf();
    }

    /**
     * @deprecated 1.13以前の村人復元用メソッド 1.14以降は{@link LoaderMob#getVillagerProfession()}を使うこと｡
     */
    @Deprecated
    public String getVillagerCareer() {
        return (list.getString("villagercareer"));
    }

    /**
     * @deprecated 1.13以前の村人復元用メソッド 1.14以降は{@link LoaderMob#getVillagerLevel()}を使うこと｡
     */
    @Deprecated
    public int getVillagerCareerLevel() {
        return list.getInt("villagercareerlevel");
    }

    public Villager.Profession getVillagerProfession() {
        return EcoEggNames.lookup("villagerprofession", list.getString("villagerprofession"), Registry.VILLAGER_PROFESSION);
    }

    /**
     * 職業はあるが、一度も取引していない（レベル1・経験値0）村人か。
     * この村人は、職業ブロックと結び付いていないと、孵化した直後に職業と取引を失う
     * @return 当てはまるときは職業の名前（"librarian" の形）。それ以外は null
     */
    public String getUntradedVillagerProfession() {
        // 村人以外と、旧形式の卵は対象外（旧形式は孵化のときに職業を復元しない）
        if (!"VILLAGER".equals(getGenType()) || getPluginVersion() == null) return null;
        String profession;
        int level;
        if (Version.compare("1.0", getPluginVersion())) {
            profession = list.getString("villagerprofession");
            level = getVillagerLevel();
        } else {
            // 0.x の版は 1.13 以前の名前で持つ（WEAPON_SMITH → weaponsmith）
            profession = getVillagerCareer();
            level = getVillagerCareerLevel();
            if (profession != null) profession = profession.replace("_", "");
        }
        if (profession == null || level > 1 || getVillagerExperience() > 0) return null;
        return EcoEggNames.toKey("villagerprofession", profession).getKey();
    }

    public void setVillagerProfession(Villager.Profession profession) {
        list.set("villagerprofession", profession.name());
        saveCnf();
    }

    /**
     * 村人の見た目。項目が無い旧卵は null（孵化した場所の見た目のままにする）
     */
    public Villager.Type getVillagerType() {
        String value = list.getString("villagertype");
        if (value == null) {
            return null;
        }
        return EcoEggNames.lookup("villagertype", value, Registry.VILLAGER_TYPE);
    }

    public void setVillagerType(Villager.Type type) {
        list.set("villagertype", type.getKey().toString());
        saveCnf();
    }

    public int getVillagerLevel() {
        return list.getInt("villagerlevel");
    }

    public void setVillagerLevel(int villagerlevel) {
        list.set("villagerlevel", villagerlevel);
        saveCnf();
    }
    public int getVillagerExperience() { return list.getInt("villagerexperience"); }

    public void setVillagerExperience(int villagerexperience) {
        list.set("villagerexperience",villagerexperience);
        saveCnf();
    }

    public boolean getChild() {
        return list.getBoolean("child");
    }

    public void setChild(boolean child) {
        list.set("child", child);
        saveCnf();
    }

    /**
     * 子供かどうかの記録があるか（動物とゾンビ以外は 1.13 まで記録していなかった）
     */
    public boolean hasChild() {
        return list.contains("child");
    }

    /** 離れても自然に消えない MOB か。記録が無い旧卵は false */
    public boolean getPersistent() {
        return list.getBoolean("persistent");
    }

    public void setPersistent(boolean persistent) {
        list.set("persistent", persistent);
        saveCnf();
    }

    public boolean getDerp() {
        return list.getBoolean("derp");
    }

    public void setDerp(boolean derp) {
        list.set("derp", derp);
        saveCnf();
    }

    /** ヤギの種類と角の記録があるか */
    public boolean hasGoat() {
        return list.contains("goatscreaming");
    }

    public boolean getGoatScreaming() {
        return list.getBoolean("goatscreaming");
    }

    public boolean getGoatLeftHorn() {
        return list.getBoolean("goatlefthorn");
    }

    public boolean getGoatRightHorn() {
        return list.getBoolean("goatrighthorn");
    }

    public void setGoat(boolean screaming, boolean leftHorn, boolean rightHorn) {
        list.set("goatscreaming", screaming);
        list.set("goatlefthorn", leftHorn);
        list.set("goatrighthorn", rightHorn);
        saveCnf();
    }

    public boolean getSheared() {
        return list.getBoolean("sheared");
    }

    public void setSheared(boolean sheared) {
        list.set("sheared", sheared);
        saveCnf();
    }

    /** 銅ゴーレムの錆び具合。記録が無ければ null */
    public String getGolemWeathering() {
        return list.getString("golemweathering");
    }

    public void setGolemWeathering(String weathering) {
        list.set("golemweathering", weathering);
        saveCnf();
    }

    public boolean getGolemWaxed() {
        return list.getBoolean("golemwaxed");
    }

    public void setGolemWaxed(boolean waxed) {
        list.set("golemwaxed", waxed);
        saveCnf();
    }

    /**
     * 金のタンポポ（26.x）で成長を止めたか。項目が無い卵は「止めていない」
     */
    public boolean getAgeLock() {
        return list.getBoolean("agelock");
    }

    public void setAgeLock(boolean ageLock) {
        list.set("agelock", ageLock);
        saveCnf();
    }

    public boolean getAngry() {
        return list.getBoolean("angry");
    }


    public void setAngry(boolean angry) {
        list.set("angry", angry);
        saveCnf();
    }

    public boolean getTamed() {
        return list.getBoolean("tamed");
    }

    public void setTamed(boolean tamed) {
        list.set("tamed", tamed);
        saveCnf();
    }

    public Panda.Gene getPandaMainGene() {
        return Panda.Gene.valueOf(list.getString("pandamaingene"));
    }

    public void setPandaMainGene(Panda.Gene gene) {
        list.set("pandamaingene", gene.name());
        saveCnf();
    }

    public Panda.Gene getPandaHiddenGene() {
        return Panda.Gene.valueOf(list.getString("pandahiddengene"));
    }

    public void setPandaHiddenGene(Panda.Gene gene) {
        list.set("pandahiddengene", gene.name());
        saveCnf();
    }

    public Cat.Type getCatType() {
        return EcoEggNames.lookup("cattype", list.getString("cattype"), Registry.CAT_VARIANT);
    }

    public void setCatType(Cat.Type type) {
        list.set("cattype", type.name());
        saveCnf();
    }

    public Fox.Type getFoxType() {
        return Fox.Type.valueOf(list.getString("foxtype"));
    }

    public void setFoxType(Fox.Type type) {
        list.set("foxtype", type.name());
        saveCnf();
    }

    public String getFoxFirstTrustedPlayer() {
        return list.getString("foxfirsttrustedplayer");
    }

    public void setFoxFirstTrustedPlayer(String name) {
        list.set("foxfirsttrustedplayer", name);
        saveCnf();
    }

    public UUID getFoxFirstTrustedPlayerUuid() {
        return getUuid("foxfirsttrustedplayeruuid");
    }

    public void setFoxFirstTrustedPlayerUuid(UUID uuid) {
        setUuid("foxfirsttrustedplayeruuid", uuid);
    }

    public UUID getFoxSecondTrustedPlayerUuid() {
        return getUuid("foxsecondtrustedplayeruuid");
    }

    public void setFoxSecondTrustedPlayerUuid(UUID uuid) {
        setUuid("foxsecondtrustedplayeruuid", uuid);
    }

    public String getFoxSecondTrustedPlayer() {
        return list.getString("foxsecondtrustedplayer");
    }

    public void setFoxSecondTrustedPlayer(String name) {
        list.set("foxsecondtrustedplayer", name);
        saveCnf();
    }

    public MushroomCow.Variant getMushroomCowVariant() {
        return MushroomCow.Variant.valueOf(list.getString("mushroomcowvariant"));
    }

    public void setMushroomCowVariant(MushroomCow.Variant variant) {
        list.set("mushroomcowvariant", variant.name());
        saveCnf();
    }

    public Axolotl.Variant getAxolotlVariant() {
        return Axolotl.Variant.valueOf(list.getString("axolotlvariant"));
    }
    public void setAxolotlVariant(Axolotl.Variant variant) {
        list.set("axolotlvariant", variant.name());
        saveCnf();
    }

    public Frog.Variant getFrogVariant() {
        return EcoEggNames.lookup("frogvariant", list.getString("frogvariant"), Registry.FROG_VARIANT);
    }
    public void setFrogVariant(Frog.Variant variant) {
        list.set("frogvariant", variant.name());
        saveCnf();
    }

    /**
     * 狼の種類。項目が無い旧卵は既定値 pale とする
     */
    public Wolf.Variant getWolfVariant() {
        String value = list.getString("wolfvariant");
        if (value == null) {
            return Wolf.Variant.PALE;
        }
        return EcoEggNames.lookup("wolfvariant", value, Registry.WOLF_VARIANT);
    }
    public void setWolfVariant(Wolf.Variant variant) {
        list.set("wolfvariant", variant.getKey().toString());
        saveCnf();
    }

    /**
     * 牛の種類。項目が無い旧卵は既定値 temperate とする
     */
    public Cow.Variant getCowVariant() {
        String value = list.getString("cowvariant");
        if (value == null) {
            return Cow.Variant.TEMPERATE;
        }
        return EcoEggNames.lookup("cowvariant", value, Bukkit.getRegistry(Cow.Variant.class));
    }
    public void setCowVariant(Cow.Variant variant) {
        list.set("cowvariant", variant.getKey().toString());
        saveCnf();
    }

    /**
     * 豚の種類。項目が無い旧卵は既定値 temperate とする
     */
    public Pig.Variant getPigVariant() {
        String value = list.getString("pigvariant");
        if (value == null) {
            return Pig.Variant.TEMPERATE;
        }
        return EcoEggNames.lookup("pigvariant", value, Bukkit.getRegistry(Pig.Variant.class));
    }
    public void setPigVariant(Pig.Variant variant) {
        list.set("pigvariant", variant.getKey().toString());
        saveCnf();
    }

    /**
     * 鶏の種類。項目が無い旧卵は既定値 temperate とする
     */
    public Chicken.Variant getChickenVariant() {
        String value = list.getString("chickenvariant");
        if (value == null) {
            return Chicken.Variant.TEMPERATE;
        }
        return EcoEggNames.lookup("chickenvariant", value, Bukkit.getRegistry(Chicken.Variant.class));
    }
    public void setChickenVariant(Chicken.Variant variant) {
        list.set("chickenvariant", variant.getKey().toString());
        saveCnf();
    }

    /**
     * ゾンビオウムガイの種類。項目が無い旧卵は既定値 temperate とする
     */
    public ZombieNautilus.Variant getZombieNautilusVariant() {
        String value = list.getString("zombienautilusvariant");
        if (value == null) {
            return ZombieNautilus.Variant.TEMPERATE;
        }
        return EcoEggNames.lookup("zombienautilusvariant", value, Bukkit.getRegistry(ZombieNautilus.Variant.class));
    }
    public void setZombieNautilusVariant(ZombieNautilus.Variant variant) {
        list.set("zombienautilusvariant", variant.getKey().toString());
        saveCnf();
    }

    /**
     * 鮭の大きさ。項目が無い旧卵は既定値 medium とする
     */
    public Salmon.Variant getSalmonVariant() {
        String value = list.getString("salmonvariant");
        if (value == null) {
            return Salmon.Variant.MEDIUM;
        }
        try {
            return Salmon.Variant.valueOf(value);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("salmonvariant に未登録の値です value=" + value, e);
        }
    }
    public void setSalmonVariant(Salmon.Variant variant) {
        list.set("salmonvariant", variant.name());
        saveCnf();
    }

    public String getPluginVersion() {
        return list.getString("gen_plugin_version");
    }
}
