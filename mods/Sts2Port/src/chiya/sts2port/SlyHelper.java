package chiya.sts2port;

import chiya.sts2port.card.Sts2Card;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

/** 「奇巧」状态管理：卡牌自带奇巧 / 本回合临时获得 / 本场战斗获得。 */
public final class SlyHelper {
    private static final Map<AbstractCard, Integer> tempSly =
            Collections.synchronizedMap(new IdentityHashMap<AbstractCard, Integer>());
    private static final Set<AbstractCard> combatSly =
            Collections.newSetFromMap(new IdentityHashMap<AbstractCard, Boolean>());

    private SlyHelper() {
    }

    public static void resetBattle() {
        tempSly.clear();
        combatSly.clear();
    }

    public static void clearTemp() {
        tempSly.clear();
    }

    public static void setSlyThisTurn(AbstractCard c) {
        if (c != null && AbstractDungeon.actionManager != null) {
            tempSly.put(c, AbstractDungeon.actionManager.turn);
        }
    }

    public static void setSlyCombat(AbstractCard c) {
        if (c != null) {
            combatSly.add(c);
        }
    }

    public static boolean isSly(AbstractCard c) {
        if (c == null) {
            return false;
        }
        if (c instanceof Sts2Card && ((Sts2Card) c).slyKeyword) {
            return true;
        }
        if (combatSly.contains(c)) {
            return true;
        }
        Integer t = tempSly.get(c);
        return t != null && AbstractDungeon.actionManager != null && t.intValue() == AbstractDungeon.actionManager.turn;
    }
}
