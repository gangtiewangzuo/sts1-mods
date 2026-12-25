package chiya.sts2port.action;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

import java.util.ArrayList;

/** 随机打出弃牌堆中的若干张攻击牌。 */
public class PlayRandomAttacksFromDiscardAction extends AbstractGameAction {
    private final int count;

    public PlayRandomAttacksFromDiscardAction(int count) {
        this.count = count;
        this.actionType = ActionType.CARD_MANIPULATION;
    }

    @Override
    public void update() {
        for (int i = 0; i < this.count; i++) {
            ArrayList<AbstractCard> cands = new ArrayList<AbstractCard>();
            for (AbstractCard c : AbstractDungeon.player.discardPile.group) {
                if (c.type == AbstractCard.CardType.ATTACK && c.cost != -2) {
                    cands.add(c);
                }
            }
            if (cands.isEmpty()) {
                break;
            }
            AbstractCard pick = cands.get(AbstractDungeon.cardRandomRng.random(cands.size() - 1));
            AutoPlayUtils.playFromPile(pick, AbstractDungeon.player.discardPile, null, true);
        }
        this.isDone = true;
    }
}
