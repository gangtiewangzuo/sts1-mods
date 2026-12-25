package chiya.sts2port.action;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/** 万向斩：对目标造成伤害，并对其他敌人造成等量伤害。 */
public class OmnisliceAction extends AbstractGameAction {
    private final AbstractMonster target;
    private final int damage;
    private final DamageInfo.DamageType type;

    public OmnisliceAction(AbstractMonster target, int damage, DamageInfo.DamageType type) {
        this.target = target;
        this.damage = damage;
        this.type = type;
        this.actionType = ActionType.DAMAGE;
    }

    @Override
    public void update() {
        if (this.target != null && !this.target.isDeadOrEscaped() && this.target.currentHealth > 0) {
            int hpBefore = this.target.currentHealth;
            int blockBefore = this.target.currentBlock;
            this.target.damage(new DamageInfo(AbstractDungeon.player, this.damage, this.type));
            int dealt = (blockBefore - this.target.currentBlock) + (hpBefore - this.target.currentHealth);
            if (dealt > 0) {
                for (AbstractMonster m : AbstractDungeon.getMonsters().monsters) {
                    if (m == this.target || m.isDying || m.isDeadOrEscaped() || m.currentHealth <= 0 || m.isEscaping) {
                        continue;
                    }
                    m.damage(new DamageInfo(AbstractDungeon.player, dealt, DamageInfo.DamageType.THORNS));
                }
            }
        }
        this.isDone = true;
    }
}
