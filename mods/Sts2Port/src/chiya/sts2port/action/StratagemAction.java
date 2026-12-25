package chiya.sts2port.action;

import chiya.sts2port.Sts2Text;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/** 计策：洗牌后从抽牌堆中选择若干张牌加入手牌。 */
public class StratagemAction extends AbstractGameAction {
    private final int amount;
    private boolean opened = false;

    public StratagemAction(int amount) {
        this.amount = Math.max(1, amount);
        this.actionType = ActionType.CARD_MANIPULATION;
        this.duration = Settings.ACTION_DUR_MED;
    }

    @Override
    public void update() {
        if (this.duration == Settings.ACTION_DUR_MED) {
            CardGroup tmp = new CardGroup(CardGroup.CardGroupType.UNSPECIFIED);
            for (AbstractCard c : AbstractDungeon.player.drawPile.group) {
                tmp.addToRandomSpot(c);
            }
            if (tmp.size() == 0) {
                this.isDone = true;
                return;
            }
            if (tmp.size() <= this.amount) {
                for (AbstractCard c : new java.util.ArrayList<AbstractCard>(tmp.group)) {
                    this.moveToHand(c);
                }
                this.isDone = true;
                return;
            }
            AbstractDungeon.gridSelectScreen.open(tmp, this.amount, Sts2Text.chooseCardInDrawPile(), false);
            this.opened = true;
            this.tickDuration();
            return;
        }
        if (this.opened && !AbstractDungeon.gridSelectScreen.selectedCards.isEmpty()) {
            for (AbstractCard c : AbstractDungeon.gridSelectScreen.selectedCards) {
                this.moveToHand(c);
            }
            AbstractDungeon.gridSelectScreen.selectedCards.clear();
            this.isDone = true;
        }
        this.tickDuration();
    }

    private void moveToHand(AbstractCard c) {
        AbstractPlayer p = AbstractDungeon.player;
        if (p.hand.size() >= 10) {
            p.drawPile.moveToDiscardPile(c);
            p.createHandIsFullDialog();
        } else {
            p.drawPile.moveToHand(c, p.drawPile);
        }
    }
}
