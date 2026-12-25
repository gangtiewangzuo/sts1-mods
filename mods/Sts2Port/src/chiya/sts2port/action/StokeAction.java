package chiya.sts2port.action;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

import java.util.ArrayList;

/** 添柴：消耗所有手牌，每消耗一张牌随机加入一张牌到手牌。 */
public class StokeAction extends AbstractGameAction {
    private final AbstractCard source;
    private final boolean upgraded;

    public StokeAction(AbstractCard source, boolean upgraded) {
        this.source = source;
        this.upgraded = upgraded;
        this.actionType = ActionType.EXHAUST;
        this.duration = 0.1f;
    }

    @Override
    public void update() {
        AbstractPlayer p = AbstractDungeon.player;
        ArrayList<AbstractCard> toExhaust = new ArrayList<AbstractCard>();
        for (AbstractCard c : p.hand.group) {
            if (c != this.source) {
                toExhaust.add(c);
            }
        }
        for (AbstractCard c : toExhaust) {
            p.hand.moveToExhaustPile(c);
        }
        for (int i = 0; i < toExhaust.size(); i++) {
            AbstractCard card = AbstractDungeon.returnTrulyRandomCardInCombat().makeStatEquivalentCopy();
            if (this.upgraded) {
                card.upgrade();
            }
            this.addToBot(new MakeTempCardInHandAction(card));
        }
        this.isDone = true;
    }
}
