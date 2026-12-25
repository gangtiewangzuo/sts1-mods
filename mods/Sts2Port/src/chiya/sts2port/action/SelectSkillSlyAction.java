package chiya.sts2port.action;

import chiya.sts2port.SlyHelper;
import chiya.sts2port.Sts2Text;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

import java.util.ArrayList;

/** 手上技法：选择手牌中的一张技能牌，使其本回合获得奇巧。 */
public class SelectSkillSlyAction extends AbstractGameAction {
    private final AbstractPlayer p = AbstractDungeon.player;
    private final AbstractCard source;
    private final ArrayList<AbstractCard> cannot = new ArrayList<AbstractCard>();

    public SelectSkillSlyAction(AbstractCard source) {
        this.source = source;
        this.actionType = ActionType.CARD_MANIPULATION;
        this.duration = 0.25f;
    }

    private boolean eligible(AbstractCard c) {
        return c != this.source && c.type == AbstractCard.CardType.SKILL && !SlyHelper.isSly(c);
    }

    @Override
    public void update() {
        if (this.duration == Settings.ACTION_DUR_FAST) {
            for (AbstractCard c : this.p.hand.group) {
                if (!this.eligible(c)) {
                    this.cannot.add(c);
                }
            }
            if (this.cannot.size() == this.p.hand.group.size()) {
                this.isDone = true;
                return;
            }
            if (this.p.hand.group.size() - this.cannot.size() == 1) {
                for (AbstractCard c : this.p.hand.group) {
                    if (this.eligible(c)) {
                        SlyHelper.setSlyThisTurn(c);
                        c.superFlash();
                    }
                }
                this.isDone = true;
                return;
            }
            this.p.hand.group.removeAll(this.cannot);
            if (this.p.hand.group.size() > 1) {
                AbstractDungeon.handCardSelectScreen.open(Sts2Text.selectSkill(), 1, false, false, false, false);
                this.tickDuration();
                return;
            }
            if (this.p.hand.group.size() == 1) {
                AbstractCard c = this.p.hand.getTopCard();
                SlyHelper.setSlyThisTurn(c);
                c.superFlash();
                this.returnCards();
                this.isDone = true;
            }
        }
        if (!AbstractDungeon.handCardSelectScreen.wereCardsRetrieved) {
            for (AbstractCard c : AbstractDungeon.handCardSelectScreen.selectedCards.group) {
                SlyHelper.setSlyThisTurn(c);
                c.superFlash();
            }
            this.returnCards();
            AbstractDungeon.handCardSelectScreen.wereCardsRetrieved = true;
            AbstractDungeon.handCardSelectScreen.selectedCards.group.clear();
            this.isDone = true;
        }
        this.tickDuration();
    }

    private void returnCards() {
        for (AbstractCard c : this.cannot) {
            this.p.hand.addToTop(c);
        }
        this.p.hand.refreshHandLayout();
    }
}
