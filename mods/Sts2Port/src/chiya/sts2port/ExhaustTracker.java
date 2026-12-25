package chiya.sts2port;

import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/** 记录本回合是否消耗过卡牌（用于邪眼等卡牌）。 */
public final class ExhaustTracker {
    private static int lastExhaustTurn = -1;

    private ExhaustTracker() {
    }

    public static void reset() {
        lastExhaustTurn = -1;
    }

    public static void recordExhaust() {
        if (AbstractDungeon.actionManager != null) {
            lastExhaustTurn = AbstractDungeon.actionManager.turn;
        }
    }

    public static boolean exhaustedThisTurn() {
        return AbstractDungeon.actionManager != null && lastExhaustTurn == AbstractDungeon.actionManager.turn;
    }
}
