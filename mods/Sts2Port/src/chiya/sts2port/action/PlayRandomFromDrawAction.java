package chiya.sts2port.action;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

import java.util.ArrayList;

/** 随机打出抽牌堆中的若干张牌。 */
public class PlayRandomFromDrawAction extends AbstractGameAction {
    private final int count;

    public PlayRandomFromDrawAction(int count) {
        this.count = count;
        this.actionType = ActionType.CARD_MANIPULATION;
    }

    @Override
    public void update() {
        for (int i = 0; i < this.count; i++) {
            ArrayList<AbstractCard> cands = new ArrayList<AbstractCard>();
            for (AbstractCard c : AbstractDungeon.player.drawPile.group) {
                if (c.cost != -2) {
                    cands.add(c);
                }
            }
            if (cands.isEmpty()) {
                for (AbstractCard c : AbstractDungeon.player.drawPile.group) {
                    cands.add(c);
                }
            }
            if (cands.isEmpty()) {
                break;
            }
            AbstractCard pick = cands.get(AbstractDungeon.cardRandomRng.random(cands.size() - 1));
            AutoPlayUtils.playFromPile(pick, AbstractDungeon.player.drawPile, null, true);
        }
        this.isDone = true;
    }
}
