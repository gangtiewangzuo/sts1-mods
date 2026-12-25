package chiya.sts2port.action;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.unique.PoisonLoseHpAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.PoisonPower;

/** 立即触发所有敌人的中毒。 */
public class TriggerPoisonAllAction extends AbstractGameAction {
    public TriggerPoisonAllAction() {
        this.actionType = ActionType.DAMAGE;
    }

    @Override
    public void update() {
        for (AbstractMonster m : AbstractDungeon.getMonsters().monsters) {
            if (m.isDying || m.isDeadOrEscaped() || m.currentHealth <= 0) {
                continue;
            }
            if (m.hasPower("Poison")) {
                PoisonPower p = (PoisonPower) m.getPower("Poison");
                if (p != null && p.amount > 0) {
                    this.addToBot(new PoisonLoseHpAction(m, AbstractDungeon.player, p.amount, AttackEffect.POISON));
                }
            }
        }
        this.isDone = true;
    }
}
