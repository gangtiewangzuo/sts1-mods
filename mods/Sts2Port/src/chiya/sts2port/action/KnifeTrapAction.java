package chiya.sts2port.action;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.tempCards.Shiv;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

import java.util.ArrayList;

/** 刀刃陷阱：将消耗牌堆中的所有小刀对目标打出（升级时先升级它们）。 */
public class KnifeTrapAction extends AbstractGameAction {
    private final AbstractMonster target;
    private final boolean upgrade;

    public KnifeTrapAction(AbstractMonster target, boolean upgrade) {
        this.target = target;
        this.upgrade = upgrade;
        this.actionType = ActionType.DAMAGE;
    }

    @Override
    public void update() {
        ArrayList<AbstractCard> shivs = new ArrayList<AbstractCard>();
        for (AbstractCard c : AbstractDungeon.player.exhaustPile.group) {
            if (c instanceof Shiv) {
                shivs.add(c);
            }
        }
        for (AbstractCard c : shivs) {
            if (this.upgrade && !c.upgraded) {
                c.upgrade();
            }
            AutoPlayUtils.playFromPile(c, AbstractDungeon.player.exhaustPile, this.target, true);
        }
        this.isDone = true;
    }
}
