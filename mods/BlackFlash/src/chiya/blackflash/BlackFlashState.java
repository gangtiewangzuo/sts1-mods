package chiya.blackflash;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.actions.common.HealAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.orbs.AbstractOrb;
import com.megacrit.cardcrawl.powers.DexterityPower;
import com.megacrit.cardcrawl.powers.StrengthPower;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** 玩家侧黑闪判定、伤害倍率与附带效果，对应原作 Mechanics。 */
public final class BlackFlashState {
    /** 一次打出的攻击牌（或一次直接伤害）对应的一次判定。 */
    public static final class Strike {
        public final AbstractCard card;
        public final boolean instant;
        public boolean rolled;
        public boolean won;
        public boolean confirmed;
        public boolean finished;
        public double chance;
        public final List<AbstractMonster> victims = new ArrayList<>();

        public Strike(AbstractCard card) {
            this(card, card == null
                    || card.target == AbstractCard.CardTarget.ALL_ENEMY
                    || card.target == AbstractCard.CardTarget.ALL);
        }

        public Strike(AbstractCard card, boolean instant) {
            this.card = card;
            this.instant = instant;
        }

        public boolean isInstant() {
            return instant;
        }
    }

    static Strike activeStrike = null;
    static boolean inUseCardCall = false;

    /** 本回合对敌人造成的未格挡伤害。 */
    public static int turnDamage = 0;
    /** 本场战斗已确认的黑闪次数。 */
    public static int combatFlashes = 0;
    /** 本场战斗判定次数（作为确定性随机的 attempt）。 */
    public static int attempts = 0;

    // 单次 damage() 调用内共享的临时状态
    private static int hpBefore = 0;
    private static Strike lastStrike = null;
    private static boolean lastPlayerToEnemy = false;

    /** 动作创建者标签：充能球 / 遗物。 */
    static final Map<AbstractGameAction, Integer> actionTags = new IdentityHashMap<>();
    private static final Map<String, Integer> classTags = new HashMap<>();

    private BlackFlashState() {
    }

    public static boolean inCombat() {
        return AbstractDungeon.getCurrRoom() != null
                && AbstractDungeon.getCurrRoom().phase == AbstractRoom.RoomPhase.COMBAT
                && AbstractDungeon.player != null
                && !AbstractDungeon.player.isDead;
    }

    public static void resetBattle() {
        activeStrike = null;
        inUseCardCall = false;
        turnDamage = 0;
        combatFlashes = 0;
        attempts = 0;
        hpBefore = 0;
        lastStrike = null;
        lastPlayerToEnemy = false;
        actionTags.clear();
        EnemyFlash.begin();
    }

    public static void endBattle() {
        activeStrike = null;
        inUseCardCall = false;
        lastStrike = null;
        lastPlayerToEnemy = false;
        actionTags.clear();
        EnemyFlash.reset();
    }

    public static void resetTurn() {
        turnDamage = 0;
        EnemyFlash.finishRound();
    }

    /** 玩家打出一张牌（AbstractPlayer.useCard 前缀）。 */
    public static void onUseCardStart(AbstractCard c) {
        if (activeStrike != null) {
            activeStrike.finished = true;
        }
        activeStrike = null;
        inUseCardCall = true;
        if (c != null && c.type == AbstractCard.CardType.ATTACK
                && Balance.active.allows(Balance.TRIGGER_ATTACK) && inCombat()) {
            activeStrike = new Strike(c);
        }
    }

    public static void onUseCardEnd() {
        inUseCardCall = false;
    }

    /** 对敌人造成伤害前：判定黑闪并放大 info.output。 */
    public static void beforeEnemyDamage(AbstractMonster target, DamageInfo info) {
        lastStrike = null;
        lastPlayerToEnemy = false;
        if (target != null) {
            hpBefore = target.currentHealth;
        }
        if (!inCombat() || info == null || target == null) {
            return;
        }
        AbstractPlayer p = AbstractDungeon.player;
        // 部分遗物伤害的 source 为 null（如 Mercury Hourglass / Letter Opener），同样算作玩家伤害
        if ((info.owner != p && info.owner != null) || target.isPlayer || target.isDying || target.isDead) {
            return;
        }
        lastPlayerToEnemy = true;

        Strike s = null;
        AbstractCard inUse = p.cardInUse;
        if (info.type == DamageInfo.DamageType.NORMAL) {
            if (inUse != null && inUse.type == AbstractCard.CardType.ATTACK
                    && Balance.active.allows(Balance.TRIGGER_ATTACK)) {
                if (activeStrike == null || activeStrike.card != inUse || activeStrike.finished) {
                    if (activeStrike != null) {
                        activeStrike.finished = true;
                    }
                    activeStrike = new Strike(inUse);
                }
                s = activeStrike;
            } else if (inUse == null && inUseCardCall && activeStrike != null && !activeStrike.finished) {
                s = activeStrike;
            }
        }
        if (s == null && (Balance.active.allows(Balance.TRIGGER_ORB) || Balance.active.allows(Balance.TRIGGER_RELIC))) {
            int source = classify(info);
            if (source != 0 && Balance.active.allows(source)) {
                s = new Strike(null);
            }
        }
        if (s != null) {
            if (!s.rolled) {
                s.chance = Odds.percent(turnDamage, combatFlashes);
                double sample = Odds.sample(RunState.seed(), AbstractDungeon.floorNum, RunState.battleIndex, attempts++);
                s.won = sample < s.chance;
                s.rolled = true;
            }
            if (s.won) {
                info.output = Balance.active.amplify(info.output);
                lastStrike = s;
            }
        }
    }

    /** 对敌人造成伤害后：累计回合伤害并确认黑闪命中。 */
    public static void afterEnemyDamage(AbstractMonster target, DamageInfo info) {
        if (!inCombat() || !lastPlayerToEnemy || target == null) {
            lastStrike = null;
            lastPlayerToEnemy = false;
            return;
        }
        int unblocked = Math.max(0, hpBefore - target.currentHealth);
        if (unblocked > 0) {
            turnDamage = (int) Math.min(1000000000L, (long) turnDamage + unblocked);
            if (lastStrike != null && lastStrike.won) {
                confirm(lastStrike, target);
            }
        }
        lastStrike = null;
        lastPlayerToEnemy = false;
    }

    private static void confirm(Strike s, AbstractMonster target) {
        if (s.victims.contains(target)) {
            return;
        }
        s.victims.add(target);
        if (!s.confirmed) {
            s.confirmed = true;
            combatFlashes++;
            RunState.confirmFlash(combatFlashes);
            queueBonusEffects(s);
        }
        BlackFlashVfx.play(s, target);
    }

    /** 伤害来源分类：充能球 / 遗物。 */
    private static int classify(DamageInfo info) {
        AbstractGameAction cur = AbstractDungeon.actionManager == null ? null : AbstractDungeon.actionManager.currentAction;
        if (cur != null) {
            Integer tag = actionTags.get(cur);
            if (tag != null && tag != 0) {
                return tag;
            }
        }
        StackTraceElement[] st = Thread.currentThread().getStackTrace();
        for (StackTraceElement e : st) {
            String cn = e.getClassName();
            if (cn == null || cn.startsWith("chiya.blackflash") || cn.startsWith("java.")
                    || cn.startsWith("com.megacrit.cardcrawl.core") || cn.startsWith("com.megacrit.cardcrawl.monsters")) {
                continue;
            }
            Integer c = classifyClass(cn);
            if (c != null && c != 0) {
                return c;
            }
        }
        if (cur != null) {
            String low = cur.getClass().getName().toLowerCase();
            if (low.contains("orb")) {
                return Balance.TRIGGER_ORB;
            }
        }
        return 0;
    }

    /** 在动作入队时根据调用栈给伤害动作打标签。 */
    public static int tagCreator() {
        StackTraceElement[] st = Thread.currentThread().getStackTrace();
        for (StackTraceElement e : st) {
            String cn = e.getClassName();
            if (cn == null || cn.startsWith("chiya.blackflash") || cn.startsWith("java.")
                    || cn.startsWith("com.megacrit.cardcrawl.core")
                    || cn.startsWith("com.megacrit.cardcrawl.actions.GameActionManager")
                    || cn.startsWith("com.megacrit.cardcrawl.actions.AbstractGameAction")) {
                continue;
            }
            Integer c = classifyClass(cn);
            if (c != null && c != 0) {
                return c;
            }
        }
        return 0;
    }

    private static Integer classifyClass(String cn) {
        Integer cached = classTags.get(cn);
        if (cached != null) {
            return cached;
        }
        int r = 0;
        try {
            Class<?> cls = Class.forName(cn, false, AbstractOrb.class.getClassLoader());
            if (AbstractOrb.class.isAssignableFrom(cls)) {
                r = Balance.TRIGGER_ORB;
            } else if (AbstractRelic.class.isAssignableFrom(cls)) {
                r = Balance.TRIGGER_RELIC;
            }
            // 卡牌类不在此分类：卡牌伤害由牌类型（攻击牌）决定
        } catch (Throwable t) {
            String low = cn.toLowerCase();
            String simple = low.substring(low.lastIndexOf('.') + 1);
            if (simple.contains("orb")) {
                r = Balance.TRIGGER_ORB;
            } else if (simple.contains("relic")) {
                r = Balance.TRIGGER_RELIC;
            }
        }
        if (r == 0) {
            String low = cn.toLowerCase();
            String simple = low.substring(low.lastIndexOf('.') + 1);
            if (simple.contains("orb")) {
                r = Balance.TRIGGER_ORB;
            } else if (simple.contains("relic")) {
                r = Balance.TRIGGER_RELIC;
            }
        }
        classTags.put(cn, r);
        return r;
    }

    /** 动作入队钩子：记录伤害动作的来源。 */
    public static void tagAction(AbstractGameAction action) {
        if (action == null) {
            return;
        }
        // 默认只开启攻击牌触发时，完全跳过调用栈分析（对手机性能更友好）
        if (!Balance.active.allows(Balance.TRIGGER_ORB) && !Balance.active.allows(Balance.TRIGGER_RELIC)) {
            return;
        }
        if (action instanceof DamageAction || action instanceof DamageAllEnemiesAction) {
            int tag = tagCreator();
            if (tag != 0) {
                actionTags.put(action, tag);
            }
        }
    }

    private static boolean enemiesAlive() {
        if (AbstractDungeon.getCurrRoom() == null || AbstractDungeon.getMonsters() == null) {
            return false;
        }
        for (AbstractMonster m : AbstractDungeon.getMonsters().monsters) {
            if (!m.isDeadOrEscaped() && !m.isDying && !m.isDead) {
                return true;
            }
        }
        return false;
    }

    /** 在卡牌结算完成后追加附带效果（治疗 → 力量/敏捷 → 能量 → 眩晕）。 */
    private static void queueBonusEffects(final Strike s) {
        AbstractDungeon.actionManager.addToBottom(new AbstractGameAction() {
            @Override
            public void update() {
                if (this.duration == Settings.ACTION_DUR_FAST) {
                    if (inCombat()) {
                        applyBonusEffects(s);
                    }
                }
                this.tickDuration();
            }

            {
                this.duration = Settings.ACTION_DUR_FAST;
                this.actionType = ActionType.SPECIAL;
            }
        });
    }

    private static void applyBonusEffects(final Strike s) {
        AbstractPlayer p = AbstractDungeon.player;
        if (p == null || p.isDead) {
            return;
        }
        Balance b = Balance.active;
        boolean enemies = enemiesAlive();

        // 逆序 addToTop，使实际执行顺序为：治疗 → 力量 → 敏捷 → 能量 → 眩晕
        if (b.has(Balance.BONUS_STUN) && enemies) {
            AbstractDungeon.actionManager.addToTop(new AbstractGameAction() {
                @Override
                public void update() {
                    if (this.duration == Settings.ACTION_DUR_FAST) {
                        if (inCombat()) {
                            AbstractMonster victim = null;
                            for (AbstractMonster m : s.victims) {
                                if (m != null && !m.isDying && !m.isDead && !m.isEscaping
                                        && !m.hasPower(BlackFlashStunPower.POWER_ID)
                                        && AbstractDungeon.getMonsters().monsters.contains(m)) {
                                    victim = m;
                                    break;
                                }
                            }
                            if (victim != null) {
                                AbstractDungeon.actionManager.addToTop(new ApplyPowerAction(victim, AbstractDungeon.player,
                                        new BlackFlashStunPower(victim, 1), 1));
                            }
                        }
                    }
                    this.tickDuration();
                }

                {
                    this.duration = Settings.ACTION_DUR_FAST;
                    this.actionType = ActionType.DEBUFF;
                }
            });
        }
        if (b.has(Balance.BONUS_ENERGY) && p.currentHealth > 0) {
            AbstractDungeon.actionManager.addToTop(new GainEnergyAction(1));
        }
        if (enemies) {
            if (b.has(Balance.BONUS_DEXTERITY)) {
                AbstractDungeon.actionManager.addToTop(new ApplyPowerAction(p, p, new DexterityPower(p, 1), 1));
            }
            if (b.has(Balance.BONUS_STRENGTH)) {
                AbstractDungeon.actionManager.addToTop(new ApplyPowerAction(p, p, new StrengthPower(p, 1), 1));
            }
        }
        if (b.has(Balance.BONUS_HEAL) && p.currentHealth > 0 && p.currentHealth < p.maxHealth) {
            AbstractDungeon.actionManager.addToTop(new HealAction(p, p, 10));
        }
    }
}
