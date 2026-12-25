package chiya.sts2port.action;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.StrengthPower;
import com.megacrit.cardcrawl.powers.VulnerablePower;

/** 主宰：获得等同目标易伤层数的力量。 */
public class DominateAction extends AbstractGameAction {
    private final AbstractMonster target;

    public DominateAction(AbstractMonster target) {
        this.target = target;
        this.duration = 0.1f;
    }

    @Override
    public void update() {
        if (this.target != null && this.target.hasPower("Vulnerable") && AbstractDungeon.player != null) {
            VulnerablePower v = (VulnerablePower) this.target.getPower("Vulnerable");
            if (v != null && v.amount > 0) {
                this.addToTop(new ApplyPowerAction(AbstractDungeon.player, AbstractDungeon.player,
                        new StrengthPower(AbstractDungeon.player, v.amount), v.amount));
            }
        }
        this.isDone = true;
    }
}
