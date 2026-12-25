package chiya.sts2port.action;

import chiya.sts2port.Sts2Text;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

import java.util.ArrayList;

/** 探寻打击：从抽牌堆随机若干张牌中选择一张加入手牌。 */
public class SeekerStrikeAction extends AbstractGameAction {
    private final int count;
    private boolean opened = false;

    public SeekerStrikeAction(int count) {
        this.count = count;
        this.actionType = ActionType.CARD_MANIPULATION;
        this.duration = Settings.ACTION_DUR_MED;
    }

    @Override
    public void update() {
        if (this.duration == Settings.ACTION_DUR_MED) {
            CardGroup tmp = new CardGroup(CardGroup.CardGroupType.UNSPECIFIED);
            ArrayList<AbstractCard> pool = new ArrayList<AbstractCard>(AbstractDungeon.player.drawPile.group);
            for (int i = 0; i < this.count && !pool.isEmpty(); i++) {
                AbstractCard c = pool.remove(AbstractDungeon.cardRandomRng.random(pool.size() - 1));
                tmp.addToRandomSpot(c);
            }
            if (tmp.size() == 0) {
                this.isDone = true;
                return;
            }
            if (tmp.size() == 1) {
                this.moveToHand(tmp.getTopCard());
                this.isDone = true;
                return;
            }
            AbstractDungeon.gridSelectScreen.open(tmp, 1, Sts2Text.chooseCardFromDrawPileShort(), false);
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
