package jp.minecraftuser.ecoegg;

import org.bukkit.entity.CopperGolem;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.SulfurCube;
import org.bukkit.entity.Tadpole;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Spigot API に無いか、名前が違う Paper の命令を呼ぶ。
 * コンパイルは Spigot API で行うので実行時に探す。Paper 以外では何もしない（取得は null）
 */
public final class PaperMobs {

    private PaperMobs() {
    }

    /** オタマジャクシの成長を止めているか */
    public static Boolean getAgeLock(Tadpole tadpole) {
        return (Boolean) call(find(Tadpole.class, "getAgeLock"), tadpole);
    }

    public static void setAgeLock(Tadpole tadpole, boolean ageLock) {
        call(find(Tadpole.class, "setAgeLock", boolean.class), tadpole, ageLock);
    }

    /** 銅ゴーレムの錆び具合（UNAFFECTED・EXPOSED・WEATHERED・OXIDIZED） */
    public static String getWeathering(CopperGolem golem) {
        Enum<?> state = (Enum<?>) call(find(CopperGolem.class, "getWeatheringState"), golem);
        return state == null ? null : state.name();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void setWeathering(CopperGolem golem, String name) {
        Method getter = find(CopperGolem.class, "getWeatheringState");
        if (getter == null) return;
        Class type = getter.getReturnType();
        call(find(CopperGolem.class, "setWeatheringState", type), golem, Enum.valueOf(type, name));
    }

    /** 銅ゴーレムに錆止めをしてあるか */
    public static Boolean isWaxed(CopperGolem golem) {
        Object oxidizing = call(find(CopperGolem.class, "getOxidizing"), golem);
        return oxidizing == null ? null : oxidizing.equals(waxed());
    }

    public static void setWaxed(CopperGolem golem) {
        Method getter = find(CopperGolem.class, "getOxidizing");
        if (getter == null) return;
        call(find(CopperGolem.class, "setOxidizing", getter.getReturnType()), golem, waxed());
    }

    /** スルファーキューブの導火線の残り。点火していなければ -1 */
    public static Integer getFuseTicks(SulfurCube cube) {
        return (Integer) call(find(SulfurCube.class, "getFuseTicks"), cube);
    }

    /** バケツから出した MOB か（離れても自然に消えない）。Spigot API には無い */
    public static boolean isFromBucket(LivingEntity entity) {
        Boolean fromBucket = (Boolean) call(findOn(entity, "io.papermc.paper.entity.Bucketable", "isFromBucket"), entity);
        return fromBucket != null && fromBucket;
    }

    private static Method findOn(LivingEntity entity, String typeName, String name) {
        try {
            Class<?> type = Class.forName(typeName, false, entity.getClass().getClassLoader());
            return type.isInstance(entity) ? find(type, name) : null;
        } catch (ClassNotFoundException e) {
            return null;
        }
    }

    private static Object waxed() {
        return call(find(find(CopperGolem.class, "getOxidizing").getReturnType(), "waxed"), null);
    }

    private static Method find(Class<?> type, String name, Class<?>... parameters) {
        try {
            return type.getMethod(name, parameters);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    private static Object call(Method method, Object target, Object... arguments) {
        if (method == null) return null;
        try {
            return method.invoke(target, arguments);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(method + " を呼び出せません", e);
        } catch (InvocationTargetException e) {
            throw new IllegalStateException(method + " に失敗しました", e.getCause());
        }
    }
}
