package chiya.blackflash;

import com.megacrit.cardcrawl.actions.GameActionManager;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import java.util.IdentityHashMap;
import java.util.Map;

/** 敌人黑闪：意图预告、蓄力、命中与眩晕取消，对应原作 EnemyFlash / Forecast。 */
public final class EnemyFlash {
    private static final class Forecast {
        int serial = 0;
        int round = -1;
        String intent = null;
        boolean winning = false;
        boolean lockedOut = false;
        boolean resolving = false;
        boolean charged = false;
        boolean struck = false;

        boolean predict(String seed, int floor, int battle, int turn, String id, String move, double enemyPercent) {
            if (resolving) {
                return charged;
            }
            if (lockedOut) {
                return false;
            }
            if (round != turn || intent == null || !intent.equals(move)) {
                round = turn;
                intent = move;
                String s = seed + "/bf.enemy/" + id + "/" + turn + "/" + move;
                winning = Odds.sample(s, floor, battle, serial) < enemyPercent;
            }
            return winning;
        }

        void cancelMarked() {
            lockedOut = true;
            charged = false;
            winning = false;
            intent = null;
        }

        void start(boolean charge) {
            charged = charge && !lockedOut;
            resolving = true;
            struck = false;
        }

        void hit() {
            if (resolving) {
                struck = true;
            }
        }

        void finish() {
            if (struck) {
                lockedOut = false;
                serial++;
            }
            resolving = false;
            charged = false;
            struck = false;
            intent = null;
        }
    }

    private static final class Plan {
        final Forecast roll = new Forecast();
        BlackFlashState.Strike burst;
    }

    private static final Map<AbstractMonster, Plan> plans = new IdentityHashMap<>();
    private static boolean enabled = false;
    private static boolean initialized = false;
    private static String seed = "";
    private static long seedValue = 0L;
    private static int floor = 0;
    private static int number = 0;

    private EnemyFlash() {
    }

    public static void reset() {
        plans.clear();
        enabled = false;
        initialized = false;
        seed = "";
        seedValue = 0L;
        floor = 0;
        number = 0;
    }

    public static void begin() {
        reset();
        initialized = true;
        if (Balance.active.enemy) {
            enabled = true;
            RunState.ensureLoaded();
            seed = RunState.seed();
            seedValue = seedValue();
            floor = AbstractDungeon.floorNum;
            number = RunState.battleIndex;
        }
    }

    private static long seedValue() {
        return com.megacrit.cardcrawl.core.Settings.seed == null ? 0L : com.megacrit.cardcrawl.core.Settings.seed.longValue();
    }

    private static void ensure() {
        if (!initialized || seedValue != seedValue() || floor != AbstractDungeon.floorNum || number != RunState.battleIndex) {
            begin();
        }
    }

    public static boolean active() {
        ensure();
        return enabled && Balance.active.enemy && BlackFlashState.inCombat();
    }

    private static Plan plan(AbstractMonster m) {
        Plan p = plans.get(m);
        if (p == null) {
            p = new Plan();
            plans.put(m, p);
        }
        return p;
    }

    private static boolean isAttackIntent(AbstractMonster.Intent intent) {
        return intent == AbstractMonster.Intent.ATTACK
                || intent == AbstractMonster.Intent.ATTACK_BUFF
                || intent == AbstractMonster.Intent.ATTACK_DEBUFF
                || intent == AbstractMonster.Intent.ATTACK_DEFEND;
    }

    private static String monsterKey(AbstractMonster m) {
        int idx = 0;
        try {
            if (AbstractDungeon.getMonsters() != null) {
                idx = AbstractDungeon.getMonsters().monsters.indexOf(m);
            }
        } catch (Throwable ignored) {
        }
        return (m.id == null ? "?" : m.id) + "#" + idx;
    }

    /** 该敌人本回合的攻击意图是否带电（预告会黑闪）。 */
    public static boolean marked(AbstractMonster m) {
        if (!active() || m == null || m.isDying || m.isDead || m.halfDead || m.isEscaping) {
            return false;
        }
        if (m.hasPower(BlackFlashStunPower.POWER_ID)) {
            return false;
        }
        if (!isAttackIntent(m.intent)) {
            return false;
        }
        return plan(m).roll.predict(seed, floor, number, GameActionManager.turn, monsterKey(m),
                String.valueOf(m.nextMove), Balance.active.enemyPercent());
    }

    /** 击晕带电敌人：取消本次黑闪。 */
    public static void onStunned(AbstractMonster m) {
        if (m == null) {
            return;
        }
        Plan p = plans.get(m);
        if (p != null) {
            p.roll.cancelMarked();
        }
    }

    /** 怪物行动前调用：确定本回合是否蓄力。 */
    public static void onMonsterTurnStart(AbstractMonster m) {
        if (!active() || m == null || !isAttackIntent(m.intent)) {
            return;
        }
        Plan p = plan(m);
        if (!p.roll.resolving) {
            boolean charge = marked(m);
            p.roll.start(charge);
            p.burst = charge ? new BlackFlashState.Strike(null, false) : null;
        }
    }

    public static boolean isCharged(AbstractMonster m) {
        if (!active() || m == null) {
            return false;
        }
        Plan p = plans.get(m);
        return p != null && p.roll.resolving && p.roll.charged;
    }

    /** 蓄力中的敌人命中玩家。 */
    public static void onEnemyHitPlayer(AbstractMonster m, com.megacrit.cardcrawl.characters.AbstractPlayer player) {
        Plan p = plans.get(m);
        if (p != null) {
            p.roll.hit();
            if (p.roll.resolving && p.roll.charged && player != null) {
                if (p.burst == null) {
                    p.burst = new BlackFlashState.Strike(null, false);
                }
                BlackFlashVfx.play(p.burst, player);
            }
        }
    }

    /** 玩家回合开始时结算上一轮怪物行动。 */
    public static void finishRound() {
        for (Plan p : plans.values()) {
            if (p.roll.resolving) {
                p.roll.finish();
            }
        }
    }

    public static boolean inCombatRoom() {
        return AbstractDungeon.getCurrRoom() != null
                && AbstractDungeon.getCurrRoom().phase == AbstractRoom.RoomPhase.COMBAT;
    }
}
