package chiya.sts2port.action;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/** 抽牌直到抽到一张非攻击牌。 */
public class DrawUntilNonAttackAction extends AbstractGameAction {
    public DrawUntilNonAttackAction() {
        this.duration = 0.05f;
        this.actionType = ActionType.DRAW;
    }

    @Override
    public void update() {
        AbstractPlayer p = AbstractDungeon.player;
        if (p.hand.size() >= 10) {
            this.isDone = true;
            return;
        }
        if (p.drawPile.isEmpty()) {
            if (p.discardPile.isEmpty()) {
                this.isDone = true;
                return;
            }
            p.drawPile.group.addAll(p.discardPile.group);
            p.discardPile.group.clear();
            p.drawPile.shuffle(AbstractDungeon.shuffleRng);
        }
        AbstractCard top = p.drawPile.getTopCard();
        p.draw(1);
        p.onCardDrawOrDiscard();
        if (top.type != AbstractCard.CardType.ATTACK) {
            this.isDone = true;
        }
    }
}
