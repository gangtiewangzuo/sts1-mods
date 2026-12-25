package chiya.sts2port.action;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

import java.util.ArrayList;

/** 随机打出抽牌堆中的 1 张攻击牌。 */
public class PlayRandomAttackFromDrawAction extends AbstractGameAction {
    public PlayRandomAttackFromDrawAction() {
        this.actionType = ActionType.CARD_MANIPULATION;
    }

    @Override
    public void update() {
        ArrayList<AbstractCard> attacks = new ArrayList<AbstractCard>();
        for (AbstractCard c : AbstractDungeon.player.drawPile.group) {
            if (c.type == AbstractCard.CardType.ATTACK && c.cost != -2) {
                attacks.add(c);
            }
        }
        if (attacks.isEmpty()) {
            for (AbstractCard c : AbstractDungeon.player.drawPile.group) {
                if (c.type == AbstractCard.CardType.ATTACK) {
                    attacks.add(c);
                }
            }
        }
        if (!attacks.isEmpty()) {
            AbstractCard pick = attacks.get(AbstractDungeon.cardRandomRng.random(attacks.size() - 1));
            AutoPlayUtils.playFromPile(pick, AbstractDungeon.player.drawPile, null, true);
        }
        this.isDone = true;
    }
}
