package chiya.sts2port.action;

import chiya.sts2port.Sts2Text;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/** 熵：选择手牌中的若干张牌并变化为随机牌。 */
public class EntropyAction extends AbstractGameAction {
    private final int amount;

    public EntropyAction(int amount) {
        this.amount = Math.max(1, amount);
        this.actionType = ActionType.CARD_MANIPULATION;
        this.duration = Settings.ACTION_DUR_FAST;
    }

    @Override
    public void update() {
        if (this.duration == Settings.ACTION_DUR_FAST) {
            if (AbstractDungeon.player.hand.isEmpty()) {
                this.isDone = true;
                return;
            }
            AbstractDungeon.handCardSelectScreen.open(Sts2Text.transformCard(),
                    Math.min(this.amount, AbstractDungeon.player.hand.size()), false, false, false, false);
            this.tickDuration();
            return;
        }
        if (!AbstractDungeon.handCardSelectScreen.wereCardsRetrieved) {
            for (AbstractCard old : AbstractDungeon.handCardSelectScreen.selectedCards.group) {
                AbstractCard nc = AbstractDungeon.returnTrulyRandomCardInCombat().makeStatEquivalentCopy();
                nc.current_x = old.current_x;
                nc.current_y = old.current_y;
                nc.target_x = old.target_x;
                nc.target_y = old.target_y;
                nc.drawScale = 0.12f;
                nc.targetDrawScale = 0.75f;
                AbstractDungeon.player.hand.addToTop(nc);
            }
            AbstractDungeon.handCardSelectScreen.selectedCards.group.clear();
            AbstractDungeon.handCardSelectScreen.wereCardsRetrieved = true;
            AbstractDungeon.player.hand.refreshHandLayout();
            AbstractDungeon.player.hand.applyPowers();
            this.isDone = true;
        }
        this.tickDuration();
    }
}
