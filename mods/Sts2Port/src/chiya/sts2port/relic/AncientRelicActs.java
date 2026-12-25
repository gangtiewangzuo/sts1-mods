package chiya.sts2port.relic;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 尖塔2 先古遗物的出现时机（按尖塔2 中提供该遗物的先古事件所属幕数）：
 * - START_ONLY：开局限定（只在开局捏奥事件选项中出现，不进入 Boss 宝箱池），对应尖塔2 第一幕先古事件 Neow；
 * - ACT_1_TO_2：一进二（第一幕 Boss 宝箱），对应尖塔2 第二幕 Hive 的先古事件 Orobas / Pael / Tezcatara；
 * - ACT_2_TO_3：二进三（第二幕 Boss 宝箱），对应尖塔2 第三幕 Glory 的先古事件 Nonupeipe / Tanx / Vakuu；
 * - ANY_ACT：都可以出现（共享先古事件 Darv 的 DustyTome）。
 * 同时通过反射兼容卡牌附魔 mod 的先古遗物。
 */
public final class AncientRelicActs {
    /** 开局限定：只在开局捏奥事件选项中出现（第一幕先古事件 Neow），不进入 Boss 宝箱池。 */
    public static final Set<String> START_ONLY = new HashSet<String>(Arrays.asList(
            "Sts2Port:ArcaneScroll", "Sts2Port:BoomingConch", "Sts2Port:CursedPearl", "Sts2Port:DowsingRod",
            "Sts2Port:FishingRod", "Sts2Port:GoldenPearl", "Sts2Port:HeftyTablet", "Sts2Port:Kaleidoscope",
            "Sts2Port:LargeCapsule", "Sts2Port:LavaRock", "Sts2Port:LeadPaperweight", "Sts2Port:LeafyPoultice",
            "Sts2Port:LostCoffer", "Sts2Port:NeowsBones", "Sts2Port:NeowsSacrifice", "Sts2Port:NeowsTalisman",
            "Sts2Port:NeowsTorment", "Sts2Port:NewLeaf", "Sts2Port:NutritiousOyster", "Sts2Port:PhialHolster",
            "Sts2Port:Pomander", "Sts2Port:PrecariousShears", "Sts2Port:PreciseScissors", "Sts2Port:ScrollBoxes",
            "Sts2Port:SilverCrucible", "Sts2Port:SmallCapsule", "Sts2Port:StoneHumidifier", "Sts2Port:WingedBoots"
    ));
    /** 一进二（actNum == 1）可出现：第二幕先古事件遗物。 */
    public static final Set<String> ACT_1_TO_2 = new HashSet<String>(Arrays.asList(
            // Orobas
            "Sts2Port:AlchemicalCoffer", "Sts2Port:GlassEye", "Sts2Port:PrismaticGem",
            "Sts2Port:RadiantPearl", "Sts2Port:SandCastle", "Sts2Port:TouchOfOrobas",
            // Pael
            "Sts2Port:PaelsBlood", "Sts2Port:PaelsEye", "Sts2Port:PaelsFlesh", "Sts2Port:PaelsHorn",
            "Sts2Port:PaelsLegion", "Sts2Port:PaelsTears", "Sts2Port:PaelsTooth", "Sts2Port:PaelsWing",
            // Tezcatara
            "Sts2Port:BiiigHug", "Sts2Port:GoldenCompass", "Sts2Port:PumpkinCandle", "Sts2Port:SealOfGold",
            "Sts2Port:Storybook", "Sts2Port:ToastyMittens", "Sts2Port:ToyBox", "Sts2Port:VeryHotCocoa",
            "Sts2Port:YummyCookie"
    ));
    /** 二进三（actNum == 2）可出现：第三幕先古事件遗物。 */
    public static final Set<String> ACT_2_TO_3 = new HashSet<String>(Arrays.asList(
            // Nonupeipe
            "Sts2Port:BlessedAntler", "Sts2Port:BrilliantScarf", "Sts2Port:DelicateFrond", "Sts2Port:DiamondDiadem",
            "Sts2Port:FurCoat", "Sts2Port:JewelryBox", "Sts2Port:LoomingFruit", "Sts2Port:SignetRing",
            // Tanx
            "Sts2Port:Crossbow", "Sts2Port:IronClub", "Sts2Port:MeatCleaver", "Sts2Port:Sai",
            "Sts2Port:SpikedGauntlets", "Sts2Port:TanxsWhistle", "Sts2Port:ThrowingAxe", "Sts2Port:WarHammer",
            // Vakuu
            "Sts2Port:BloodSoakedRose", "Sts2Port:ChoicesParadox", "Sts2Port:DistinguishedCape", "Sts2Port:Fiddle",
            "Sts2Port:JeweledMask", "Sts2Port:LordsParasol", "Sts2Port:MusicBox", "Sts2Port:PreservedFog",
            "Sts2Port:SereTalon", "Sts2Port:WhisperingEarring"
    ));
    /** 都可以出现（任意幕 Boss 宝箱）：共享先古事件 Darv 的遗物。 */
    public static final Set<String> ANY_ACT = new HashSet<String>(Arrays.asList(
            "Sts2Port:DustyTome"
    ));

    private static boolean otherLookupDone = false;
    private static Method otherIsAncient;
    private static Method otherIsAllowed;

    private AncientRelicActs() {
    }

    private static void ensureOtherLookup() {
        if (otherLookupDone) {
            return;
        }
        otherLookupDone = true;
        try {
            Class<?> cls = Class.forName("chiya.enchant.relic.AncientRelicActs");
            try {
                otherIsAncient = cls.getMethod("isAncient", String.class);
            } catch (Throwable ignored) {
            }
            try {
                otherIsAllowed = cls.getMethod("isAllowed", String.class, int.class);
            } catch (Throwable ignored) {
            }
        } catch (Throwable ignored) {
        }
    }

    /** 是否为本 mod 的先古遗物。 */
    public static boolean isAncient(String relicId) {
        if (relicId == null) {
            return false;
        }
        return START_ONLY.contains(relicId) || ACT_1_TO_2.contains(relicId)
                || ACT_2_TO_3.contains(relicId) || ANY_ACT.contains(relicId);
    }

    /** 是否为本 mod 的开局限定先古遗物（只在开局捏奥事件选项出现）。 */
    public static boolean isStartOnly(String relicId) {
        return relicId != null && START_ONLY.contains(relicId);
    }

    /** 本 mod 先古遗物在指定幕（actNum：1 = 一进二，2 = 二进三，3+ = 三进四及以后）的 Boss 宝箱是否允许出现；非本 mod 先古遗物返回 true。 */
    public static boolean isAllowed(String relicId, int actNum) {
        if (relicId == null) {
            return true;
        }
        if (START_ONLY.contains(relicId)) {
            return false;
        }
        if (ANY_ACT.contains(relicId)) {
            return true;
        }
        if (ACT_1_TO_2.contains(relicId)) {
            return actNum == 1;
        }
        if (ACT_2_TO_3.contains(relicId)) {
            return actNum == 2;
        }
        return true;
    }

    /** 是否任意已加载 mod 的先古遗物。 */
    public static boolean isAncientAny(String relicId) {
        if (isAncient(relicId)) {
            return true;
        }
        ensureOtherLookup();
        if (otherIsAncient != null) {
            try {
                return Boolean.TRUE.equals(otherIsAncient.invoke(null, relicId));
            } catch (Throwable ignored) {
            }
        }
        return false;
    }

    /** 任意已加载 mod 的先古遗物在指定幕是否允许出现；非先古遗物返回 true。 */
    public static boolean isAllowedAny(String relicId, int actNum) {
        if (isAncient(relicId)) {
            return isAllowed(relicId, actNum);
        }
        ensureOtherLookup();
        if (otherIsAllowed != null) {
            try {
                Object r = otherIsAllowed.invoke(null, relicId, actNum);
                if (r instanceof Boolean) {
                    return (Boolean) r;
                }
            } catch (Throwable ignored) {
            }
        }
        return true;
    }
}
