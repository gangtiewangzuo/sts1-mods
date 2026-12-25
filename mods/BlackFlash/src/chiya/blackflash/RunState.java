package chiya.blackflash;

import com.evacipated.cardcrawl.modthespire.lib.SpireConfig;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Properties;

/** 单局成长（本局黑闪次数、累计力量/敏捷）与战斗序号，对应原作 RunBook / Growth。 */
public final class RunState {
    /** 已加载的对局种子。 */
    private static String loadedSeed = null;
    /** 新开局标记（用于清空同种子的旧数据）。 */
    private static boolean freshRun = false;

    /** 跨战斗累计值。 */
    public static int totalCount = 0;
    public static int totalStrength = 0;
    public static int totalDexterity = 0;
    /** 已完成战斗数（也作为当前战斗序号）。 */
    public static int battles = 0;

    /** 本场战斗开始时的快照。 */
    public static int baseCount = 0;
    public static int baseStrength = 0;
    public static int baseDexterity = 0;
    public static int battleIndex = 0;

    private RunState() {
    }

    public static String seed() {
        return Settings.seed == null ? "" : String.valueOf(Settings.seed);
    }

    public static void onPreStartGame() {
        // 继续游戏（读档）时 createCharacter 同样会触发 PreStartGame，这里不能清空本局已有进度，
        // 否则随后的 StartGame 会把清零后的数据写回配置，导致退出重进后全局黑闪次数与力量/敏捷成长丢失。
        if (CardCrawlGame.loadingSave) {
            freshRun = false;
            loadedSeed = null;
            return;
        }
        freshRun = true;
        loadedSeed = null;
        totalCount = 0;
        totalStrength = 0;
        totalDexterity = 0;
        battles = 0;
    }

    public static void onStartGame() {
        String s = seed();
        if (freshRun) {
            if (!s.isEmpty()) {
                freshRun = false;
                loadedSeed = s;
                totalCount = 0;
                totalStrength = 0;
                totalDexterity = 0;
                battles = 0;
                save(s);
            } else {
                loadedSeed = null;
            }
        } else {
            load(s);
        }
    }

    public static void ensureLoaded() {
        String s = seed();
        if (freshRun) {
            if (!s.isEmpty()) {
                freshRun = false;
                loadedSeed = s;
                totalCount = 0;
                totalStrength = 0;
                totalDexterity = 0;
                battles = 0;
                save(s);
            }
            return;
        }
        if (loadedSeed == null || !loadedSeed.equals(s)) {
            load(s);
        }
    }

    private static String hash16(String s) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 8; i++) {
                sb.append(String.format("%02x", d[i] & 0xFF));
            }
            return sb.toString();
        } catch (Exception e) {
            return "default";
        }
    }

    private static SpireConfig config(String s) throws Exception {
        Properties defaults = new Properties();
        defaults.setProperty("count", "0");
        defaults.setProperty("strength", "0");
        defaults.setProperty("dexterity", "0");
        defaults.setProperty("battles", "0");
        return new SpireConfig(Config.MOD_ID, "run_" + hash16(s), defaults);
    }

    private static void load(String s) {
        loadedSeed = s;
        try {
            SpireConfig c = config(s);
            totalCount = Math.max(0, c.getInt("count"));
            totalStrength = Math.max(0, c.getInt("strength"));
            totalDexterity = Math.max(0, c.getInt("dexterity"));
            battles = Math.max(0, c.getInt("battles"));
        } catch (Throwable t) {
            totalCount = 0;
            totalStrength = 0;
            totalDexterity = 0;
            battles = 0;
        }
    }

    private static void save(String s) {
        try {
            SpireConfig c = config(s);
            c.setInt("count", totalCount);
            c.setInt("strength", totalStrength);
            c.setInt("dexterity", totalDexterity);
            c.setInt("battles", battles);
            c.save();
        } catch (Throwable t) {
            // 忽略持久化错误
        }
    }

    public static void save() {
        save(seed());
    }

    /** 战斗开始：加载对局并记录本场基准。 */
    public static void startCombat() {
        ensureLoaded();
        baseCount = totalCount;
        baseStrength = totalStrength;
        baseDexterity = totalDexterity;
        battleIndex = battles;
    }

    /** 确认一次黑闪：更新本局累计成长（与原作 Growth.Add 一致）。 */
    public static void confirmFlash(int combatFlashes) {
        Balance rules = Balance.active;
        totalCount = baseCount + combatFlashes;
        totalStrength = baseStrength + (rules.has(Balance.BONUS_STRENGTH) ? combatFlashes : 0);
        totalDexterity = baseDexterity + (rules.has(Balance.BONUS_DEXTERITY) ? combatFlashes : 0);
        save();
    }

    /** 战斗结束：推进战斗序号。 */
    public static void endCombat() {
        battles = battleIndex + 1;
        save();
    }
}
