package chiya.sts2port.action;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/** 把指定的一张攻击牌从弃牌堆放入手牌并升级（好勇斗狠）。 */
public class AttackFromDiscardToHandAction extends AbstractGameAction {
    private final AbstractCard card;

    public AttackFromDiscardToHandAction(AbstractCard card) {
        this.card = card;
        this.duration = 0.0f;
        this.actionType = AbstractGameAction.ActionType.CARD_MANIPULATION;
    }

    @Override
    public void update() {
        if (AbstractDungeon.player != null && this.card != null
                && AbstractDungeon.player.discardPile.group.contains(this.card)) {
            AbstractDungeon.player.discardPile.removeCard(this.card);
            AbstractDungeon.player.hand.addToHand(this.card);
            this.card.lighten(false);
            if (this.card.canUpgrade()) {
                this.card.upgrade();
            }
            this.card.applyPowers();
            this.card.initializeDescription();
            AbstractDungeon.player.hand.refreshHandLayout();
        }
        this.isDone = true;
    }
}
