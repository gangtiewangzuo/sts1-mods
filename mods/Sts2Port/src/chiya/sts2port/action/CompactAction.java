package chiya.sts2port.action;

import chiya.sts2port.card.FuelCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.TransformCardInHandAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

import java.util.ArrayList;

/** 压缩：将手牌中的所有状态牌变化为燃料。 */
public class CompactAction extends AbstractGameAction {
    private final boolean upgraded;

    public CompactAction(boolean upgraded) {
        this.upgraded = upgraded;
        this.actionType = ActionType.CARD_MANIPULATION;
    }

    @Override
    public void update() {
        ArrayList<Integer> indexes = new ArrayList<Integer>();
        for (int i = 0; i < AbstractDungeon.player.hand.group.size(); i++) {
            AbstractCard c = AbstractDungeon.player.hand.group.get(i);
            if (c.type == AbstractCard.CardType.STATUS) {
                indexes.add(i);
            }
        }
        for (int idx : indexes) {
            AbstractCard fuel = new FuelCard();
            if (this.upgraded) {
                fuel.upgrade();
            }
            this.addToBot(new TransformCardInHandAction(idx, fuel));
        }
        this.isDone = true;
    }
}
