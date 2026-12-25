package chiya.sts2port.action;

import chiya.sts2port.Sts2Text;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

import java.util.ArrayList;

/** 从弃牌堆选择至多 N 张牌加入手牌（涅奥之怒）。 */
public class SelectFromDiscardToHandAction extends AbstractGameAction {
    private final int maxCards;
    private boolean opened = false;

    public SelectFromDiscardToHandAction(int maxCards) {
        this.maxCards = maxCards;
        this.actionType = ActionType.CARD_MANIPULATION;
        this.duration = Settings.ACTION_DUR_FAST;
    }

    @Override
    public void update() {
        if (!opened) {
            if (AbstractDungeon.player.discardPile.isEmpty() || AbstractDungeon.player.hand.size() >= 10) {
                this.isDone = true;
                return;
            }
            CardGroup tmp = new CardGroup(CardGroup.CardGroupType.UNSPECIFIED);
            for (AbstractCard c : AbstractDungeon.player.discardPile.group) {
                tmp.addToTop(c);
            }
            int space = 10 - AbstractDungeon.player.hand.size();
            int n = Math.min(this.maxCards, Math.min(space, tmp.size()));
            if (n <= 0) {
                this.isDone = true;
                return;
            }
            opened = true;
            AbstractDungeon.gridSelectScreen.open(tmp, n, true,
                    Sts2Text.t("选择至多 " + n + " 张牌加入手牌", "Choose up to " + n + " cards to add to your hand"));
            return;
        }
        if (AbstractDungeon.screen == AbstractDungeon.CurrentScreen.GRID) {
            return;
        }
        ArrayList<AbstractCard> selected = new ArrayList<AbstractCard>(AbstractDungeon.gridSelectScreen.selectedCards);
        AbstractDungeon.gridSelectScreen.selectedCards.clear();
        int space = 10 - AbstractDungeon.player.hand.size();
        for (AbstractCard c : selected) {
            if (space <= 0) {
                break;
            }
            AbstractDungeon.player.discardPile.group.remove(c);
            c.unhover();
            c.lighten(true);
            c.setAngle(0.0f);
            c.drawScale = 0.12f;
            c.targetDrawScale = 0.75f;
            c.current_x = CardGroup.DISCARD_PILE_X;
            c.current_y = CardGroup.DISCARD_PILE_Y;
            AbstractDungeon.player.hand.addToTop(c);
            space--;
        }
        AbstractDungeon.player.hand.refreshHandLayout();
        AbstractDungeon.player.hand.applyPowers();
        this.isDone = true;
    }
}
