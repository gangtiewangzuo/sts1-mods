package chiya.sts2port;

import com.megacrit.cardcrawl.cards.AbstractCard;

/** 战斗内统计（用于卡牌动态数值与触发）。 */
public final class CombatTracker {
    private static int cardsPlayedThisCombat = 0;
    private static int attackCardsPlayedThisTurn = 0;
    private static int skillCardsPlayedThisTurn = 0;
    private static int discardsThisTurn = 0;
    private static int hpLossEventsThisCombat = 0;
    private static boolean hpLostThisTurn = false;
    private static int cardsDrawnThisCombat = 0;
    private static int energySpentThisTurn = 0;

    private CombatTracker() {
    }

    public static void resetBattle() {
        cardsPlayedThisCombat = 0;
        attackCardsPlayedThisTurn = 0;
        skillCardsPlayedThisTurn = 0;
        discardsThisTurn = 0;
        hpLossEventsThisCombat = 0;
        hpLostThisTurn = false;
        cardsDrawnThisCombat = 0;
        energySpentThisTurn = 0;
    }

    public static void resetTurn() {
        attackCardsPlayedThisTurn = 0;
        skillCardsPlayedThisTurn = 0;
        discardsThisTurn = 0;
        hpLostThisTurn = false;
        energySpentThisTurn = 0;
    }

    public static void onCardPlayed(AbstractCard c) {
        if (c == null) {
            return;
        }
        cardsPlayedThisCombat++;
        if (c.type == AbstractCard.CardType.ATTACK) {
            attackCardsPlayedThisTurn++;
        } else if (c.type == AbstractCard.CardType.SKILL) {
            skillCardsPlayedThisTurn++;
        }
    }

    public static void onDiscard(AbstractCard c) {
        discardsThisTurn++;
    }

    public static void onDraw(AbstractCard c) {
        cardsDrawnThisCombat++;
    }

    public static void onHpLost(int amount) {
        if (amount > 0) {
            hpLostThisTurn = true;
            hpLossEventsThisCombat++;
        }
    }

    public static void onEnergySpent(int e) {
        if (e > 0) {
            energySpentThisTurn += e;
        }
    }

    public static int cardsPlayedThisCombat() {
        return cardsPlayedThisCombat;
    }

    public static int attackCardsPlayedThisTurn() {
        return attackCardsPlayedThisTurn;
    }

    public static int skillCardsPlayedThisTurn() {
        return skillCardsPlayedThisTurn;
    }

    public static int discardsThisTurn() {
        return discardsThisTurn;
    }

    public static int hpLossEventsThisCombat() {
        return hpLossEventsThisCombat;
    }

    public static boolean hpLostThisTurn() {
        return hpLostThisTurn;
    }

    public static int cardsDrawnThisCombat() {
        return cardsDrawnThisCombat;
    }

    public static int energySpentThisTurn() {
        return energySpentThisTurn;
    }
}
