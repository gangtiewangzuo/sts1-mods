package chiya.sts2port;

import chiya.sts2port.card.RocketPunchCard;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.AbstractPower;

import java.util.ArrayList;

/** 状态牌生成通知：驱动能力触发与火箭飞拳减费。 */
public final class StatusTracker {
    public interface StatusListener {
        void onStatusGenerated(AbstractCard statusCard);
    }

    private StatusTracker() {
    }

    public static void onStatusGenerated(AbstractCard statusCard) {
        if (AbstractDungeon.player == null || statusCard == null || statusCard.type != AbstractCard.CardType.STATUS) {
            return;
        }
        CardGroup[] piles = {AbstractDungeon.player.hand, AbstractDungeon.player.drawPile, AbstractDungeon.player.discardPile};
        for (CardGroup grp : piles) {
            if (grp == null) {
                continue;
            }
            for (AbstractCard c : new ArrayList<AbstractCard>(grp.group)) {
                if (c instanceof RocketPunchCard) {
                    ((RocketPunchCard) c).reduceCostUntilPlayed();
                }
            }
        }
        for (AbstractPower p : new ArrayList<AbstractPower>(AbstractDungeon.player.powers)) {
            if (p instanceof StatusListener) {
                ((StatusListener) p).onStatusGenerated(statusCard);
            }
        }
    }
}
