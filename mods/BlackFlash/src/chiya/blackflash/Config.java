package chiya.blackflash;

import com.evacipated.cardcrawl.modthespire.lib.SpireConfig;
import java.util.Properties;

/** 黑闪设置持久化，对应原作 Options。 */
public final class Config {
    public static final String MOD_ID = "BlackFlash";
    private static final String FILE_NAME = "config";

    public static boolean visual = true;
    public static boolean indicator = false;
    public static boolean sound = true;
    public static boolean shake = true;
    public static boolean gentle = false;
    public static boolean hold = true;
    public static int motion = 2; // 0 原速 1 慢放 2 默认
    public static int style = 1;  // 0 压光 1 红黑

    private static SpireConfig cfg;

    private Config() {
    }

    public static void load() {
        try {
            Properties defaults = new Properties();
            defaults.setProperty("enabled", "true");
            defaults.setProperty("probability", "false");
            defaults.setProperty("sound", "true");
            defaults.setProperty("shake", "true");
            defaults.setProperty("gentle", "false");
            defaults.setProperty("still", "true");
            defaults.setProperty("motion", "2");
            defaults.setProperty("color", "1");
            defaults.setProperty("chance_tier", "1");
            defaults.setProperty("damage_mode", "1");
            defaults.setProperty("effects", String.valueOf(Balance.BONUS_STUN | Balance.BONUS_STRENGTH));
            defaults.setProperty("enemy_flash", "false");
            defaults.setProperty("enemy_chance_tenths", "15");
            defaults.setProperty("trigger_sources",
                    String.valueOf(Balance.TRIGGER_ATTACK | Balance.TRIGGER_ORB | Balance.TRIGGER_RELIC));
            cfg = new SpireConfig(MOD_ID, FILE_NAME, defaults);
            visual = cfg.getBool("enabled");
            indicator = cfg.getBool("probability");
            sound = cfg.getBool("sound");
            shake = cfg.getBool("shake");
            gentle = cfg.getBool("gentle");
            hold = cfg.getBool("still");
            motion = clamp(cfg.getInt("motion"), 0, 2);
            style = clamp(cfg.getInt("color"), 0, 1);
            Balance b = Balance.active;
            b.tier = clamp(cfg.getInt("chance_tier"), 0, 2);
            b.damage = clamp(cfg.getInt("damage_mode"), 0, 2);
            b.effects = clamp(cfg.getInt("effects"), 0, 31);
            b.enemy = cfg.getBool("enemy_flash");
            b.enemyTenths = clamp(cfg.getInt("enemy_chance_tenths"), 0, 1000);
            b.sources = clamp(cfg.getInt("trigger_sources"), 0, 7);
        } catch (Throwable t) {
            // 读取失败时保留默认值
        }
    }

    public static void save() {
        if (cfg == null) {
            load();
        }
        if (cfg == null) {
            return;
        }
        try {
            Balance b = Balance.active;
            cfg.setBool("enabled", visual);
            cfg.setBool("probability", indicator);
            cfg.setBool("sound", sound);
            cfg.setBool("shake", shake);
            cfg.setBool("gentle", gentle);
            cfg.setBool("still", hold);
            cfg.setInt("motion", motion);
            cfg.setInt("color", style);
            cfg.setInt("chance_tier", b.tier);
            cfg.setInt("damage_mode", b.damage);
            cfg.setInt("effects", b.effects);
            cfg.setBool("enemy_flash", b.enemy);
            cfg.setInt("enemy_chance_tenths", b.enemyTenths);
            cfg.setInt("trigger_sources", b.sources);
            cfg.save();
        } catch (Throwable t) {
            // 保存失败忽略
        }
    }

    public static void resetAll() {
        visual = true;
        indicator = false;
        sound = true;
        shake = true;
        gentle = false;
        hold = true;
        motion = 2;
        style = 1;
        Balance.active.resetRules();
        save();
    }

    public static void resetRules() {
        Balance.active.resetRules();
        save();
    }

    private static int clamp(int v, int min, int max) {
        return v < min ? min : (v > max ? max : v);
    }
}
