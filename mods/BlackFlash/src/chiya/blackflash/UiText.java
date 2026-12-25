package chiya.blackflash;

import com.megacrit.cardcrawl.core.Settings;

/** 中英文文本，跟随游戏语言。 */
public final class UiText {
    private UiText() {
    }

    public static boolean zh() {
        return Settings.language == Settings.GameLanguage.ZHS || Settings.language == Settings.GameLanguage.ZHT;
    }

    public static String t(String zh, String en) {
        return zh() ? zh : en;
    }

    // 战斗中状态栏
    public static String statusLabel0() {
        return t("黑闪   ", "Black Flash   ");
    }

    public static String statusLabel1() {
        return t("%     ·     回合伤害  ", "%   ·   Turn damage  ");
    }

    public static String statusLabel2() {
        return t("     ·     本局  ", "   ·   Flashes this run  ");
    }

    public static String statusLabel3() {
        return t(" 次", "");
    }

    // 设置面板
    public static String panelTitle() {
        return t("黑闪 · Black Flash", "Black Flash");
    }

    public static String panelSubtitle() {
        return t("移植自《杀戮尖塔2》 原作 Chiya 0.9.3", "Ported from Slay the Spire 2 by Chiya 0.9.3");
    }

    public static String badgeName() {
        return t("黑闪 · Black Flash", "Black Flash");
    }

    public static String badgeDesc() {
        return t("移植自《杀戮尖塔2》的黑闪 MOD。点击配置黑闪概率、伤害与演出。",
                "Ported Black Flash mod from Slay the Spire 2. Click to configure.");
    }

    public static String sectionVisual() {
        return t("黑闪演出", "Visuals");
    }

    public static String sectionRules() {
        return t("黑闪规则", "Rules");
    }

    public static String enabled() {
        return t("黑闪演出", "Enable visuals & audio");
    }

    public static String enabledTip() {
        return t("控制战斗中的黑闪画面和声音", "Enable Black Flash visuals and audio");
    }

    public static String style() {
        return t("画面风格", "Visual style");
    }

    public static String styleA() {
        return t("A 压光", "A Dim");
    }

    public static String styleB() {
        return t("B 红黑", "B Red");
    }

    public static String motion() {
        return t("电弧慢放", "Arc speed");
    }

    public static String motionNormal() {
        return t("原速 1×", "Full 1×");
    }

    public static String motionSlow() {
        return t("慢放 0.4×", "Slow 0.4×");
    }

    public static String motionDetail() {
        return t("默认 0.2×", "Default 0.2×");
    }

    public static String sound() {
        return t("黑闪音效", "Sound");
    }

    public static String soundTip() {
        return t("电流、主冲击和回震", "Electric arcs, impact and aftershock");
    }

    public static String hold() {
        return t("单体定格", "Hit freeze");
    }

    public static String holdTip() {
        return t("只定格单体命中的画面，群攻立即爆发", "Freeze single targets only, never area hits");
    }

    public static String shake() {
        return t("屏幕抖动", "Screen shake");
    }

    public static String shakeTip() {
        return t("命中时画面震动，开启减弱闪烁后暂停", "Shake on hit unless Reduce Flashes is on");
    }

    public static String gentle() {
        return t("减弱闪烁", "Reduce flashes");
    }

    public static String gentleTip() {
        return t("停用高反差切帧、定格、震动和镜头扭曲", "No sharp cuts, freeze, shake or distortion");
    }

    public static String indicator() {
        return t("显示概率", "Show chance");
    }

    public static String indicatorTip() {
        return t("战斗中显示当前触发概率与本局黑闪次数", "Show current chance and flashes this run");
    }

    public static String sources() {
        return t("触发条件 · 可多选（默认全开）", "Trigger sources (multi-select)");
    }

    public static String sourceAttack() {
        return t("攻击牌", "Attack cards");
    }

    public static String sourceOrb() {
        return t("充能球伤害", "Orb damage");
    }

    public static String sourceRelic() {
        return t("遗物伤害", "Relic damage");
    }

    public static String chanceCap() {
        return t("黑闪概率上限", "Chance cap");
    }

    public static String capLow() {
        return t("低 10%", "Low 10%");
    }

    public static String capMed() {
        return t("中 30%", "Medium 30%");
    }

    public static String capHigh() {
        return t("高 50%", "High 50%");
    }

    public static String damageMode() {
        return t("黑闪伤害", "Flash damage");
    }

    public static String damageNone() {
        return t("无附加伤害", "No extra damage");
    }

    public static String damageMultiply() {
        return t("2.5 倍", "× 2.5");
    }

    public static String damagePower() {
        return t("2.5 次方", "Power of 2.5");
    }

    public static String effects() {
        return t("附带效果 · 多选", "Bonus effects");
    }

    public static String effectStun() {
        return t("眩晕敌人", "Stun an enemy");
    }

    public static String effectStrength() {
        return t("+1 力量", "+1 Strength");
    }

    public static String effectDexterity() {
        return t("+1 敏捷", "+1 Dexterity");
    }

    public static String effectEnergy() {
        return t("回复 1 点能量", "+1 Energy");
    }

    public static String effectHeal() {
        return t("回复 10 点生命", "Heal 10 HP");
    }

    public static String enemyFlash() {
        return t("敌人黑闪", "Enemy flashes");
    }

    public static String enemyFlashTip() {
        return t("警告，极有可能破坏游戏体验", "Warning! May seriously disrupt gameplay.");
    }

    public static String enemyChance() {
        return t("敌人黑闪概率", "Enemy chance");
    }

    public static String noteRule() {
        return t("基础概率 1.5%，所选来源共用概率。每次群攻只判定一次。",
                "Starts at 1.5% across selected sources. One roll per area hit.");
    }

    public static String noteDamage() {
        return t("6 点伤害 → %s 点", "6 damage → %s");
    }

    public static String noteNoSource() {
        return t("未选择触发条件，玩家不会打出黑闪。", "No triggers selected. Players cannot land a Black Flash.");
    }

    public static String noteEnemy1() {
        return t("敌人沿用上方伤害档位，多段攻击只判定一次。攻击意图带电时将触发黑闪。",
                "Enemies use your damage mode. One roll per attack. Sparks mark their attack intent.");
    }

    public static String noteEnemy2() {
        return t("此时击晕敌人可取消黑闪，且其下一次攻击必定不闪。",
                "Stun an enemy with sparks to cancel its flash and prevent one on its next attack.");
    }

    public static String resetAll() {
        return t("恢复默认设置", "Reset all");
    }

    public static String resetRules() {
        return t("数值默认值", "Reset rules");
    }

    public static String autoSave() {
        return t("修改后自动保存", "Changes save automatically");
    }

    public static String stunName() {
        return t("黑闪眩晕", "Black Flash Stun");
    }

    public static String stunDesc() {
        return t("被黑闪击晕，跳过下一次行动。", "Stunned by a Black Flash. Skips its next turn.");
    }
}
