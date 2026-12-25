package chiya.sts2port.action;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageRandomEnemyAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

import java.util.ArrayList;

/** 散射炮：消耗所有状态牌，每消耗一张随机对敌人造成伤害。 */
public class FlakCannonAction extends AbstractGameAction {
    private final int damage;
    private final DamageInfo.DamageType type;

    public FlakCannonAction(int damage, DamageInfo.DamageType type) {
        this.damage = damage;
        this.type = type;
        this.actionType = ActionType.EXHAUST;
    }

    @Override
    public void update() {
        ArrayList<AbstractCard> statuses = new ArrayList<AbstractCard>();
        for (AbstractCard c : AbstractDungeon.player.hand.group) {
            if (c.type == AbstractCard.CardType.STATUS) {
                statuses.add(c);
            }
        }
        for (AbstractCard c : statuses) {
            AbstractDungeon.player.hand.moveToExhaustPile(c);
        }
        for (int i = 0; i < statuses.size(); i++) {
            this.addToBot(new DamageRandomEnemyAction(new DamageInfo(AbstractDungeon.player, this.damage, this.type),
                    AttackEffect.BLUNT_HEAVY));
        }
        this.isDone = true;
    }
}
