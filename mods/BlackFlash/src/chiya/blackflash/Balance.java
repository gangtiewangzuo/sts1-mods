package chiya.blackflash;

/** 黑闪数值规则，对应原作 Balance。 */
public final class Balance {
    public static final int TRIGGER_ATTACK = 1;
    public static final int TRIGGER_ORB = 2;
    public static final int TRIGGER_RELIC = 4;

    public static final int BONUS_STUN = 1;
    public static final int BONUS_STRENGTH = 2;
    public static final int BONUS_DEXTERITY = 4;
    public static final int BONUS_ENERGY = 8;
    public static final int BONUS_HEAL = 16;

    public static final int DAMAGE_UNCHANGED = 0;
    public static final int DAMAGE_MULTIPLY = 1;
    public static final int DAMAGE_POWER = 2;

    /** 概率上限档位：0 低 10%，1 中 30%，2 高 50%。 */
    public int tier = 1;
    /** 伤害模式。 */
    public int damage = DAMAGE_MULTIPLY;
    /** 附带效果位掩码。 */
    public int effects = BONUS_STUN | BONUS_STRENGTH;
    /** 是否开启敌人黑闪。 */
    public boolean enemy = false;
    /** 敌人黑闪概率，单位 0.1%（默认 15 = 1.5%）。 */
    public int enemyTenths = 15;
    /** 触发来源位掩码（默认攻击牌、充能球、遗物全部开启，可在设置中单独关闭）。 */
    public int sources = TRIGGER_ATTACK | TRIGGER_ORB | TRIGGER_RELIC;

    /** 当前生效规则（单机下即设置本身）。 */
    public static Balance active = new Balance();

    public int cap() {
        if (tier == 0) {
            return 10;
        }
        if (tier == 2) {
            return 50;
        }
        return 30;
    }

    public boolean allows(int source) {
        return (sources & source) != 0;
    }

    public boolean has(int bit) {
        return (effects & bit) != 0;
    }

    public double enemyPercent() {
        return enemyTenths / 10.0;
    }

    public int amplify(int original) {
        if (original <= 0 || damage == DAMAGE_UNCHANGED) {
            return original;
        }
        if (original >= 999999999) {
            return 999999999;
        }
        double num;
        if (damage == DAMAGE_MULTIPLY) {
            num = original * 2.5;
        } else {
            num = Math.min(999999999.0, Math.pow(original, 2.5));
        }
        num = Math.floor(num);
        return (int) Math.max(original, Math.min(999999999.0, num));
    }

    public void resetRules() {
        tier = 1;
        damage = DAMAGE_MULTIPLY;
        effects = BONUS_STUN | BONUS_STRENGTH;
        enemy = false;
        enemyTenths = 15;
        sources = TRIGGER_ATTACK | TRIGGER_ORB | TRIGGER_RELIC;
    }
}
