package chiya.sts2port.action;

import chiya.sts2port.power.TheHuntPower;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.rewards.RewardItem;

/** 狩猎：造成伤害；若斩杀则额外获得一次卡牌奖励。 */
public class TheHuntAction extends AbstractGameAction {
    private final AbstractMonster target;
    private final int damage;
    private final DamageInfo.DamageType type;

    public TheHuntAction(AbstractMonster target, int damage, DamageInfo.DamageType type) {
        this.target = target;
        this.damage = damage;
        this.type = type;
        this.actionType = ActionType.DAMAGE;
    }

    @Override
    public void update() {
        if (this.target != null && !this.target.isDeadOrEscaped() && this.target.currentHealth > 0) {
            int hpBefore = this.target.currentHealth;
            this.target.damage(new DamageInfo(AbstractDungeon.player, this.damage, this.type));
            if (hpBefore > 0 && this.target.currentHealth <= 0) {
                AbstractDungeon.getCurrRoom().addCardReward(new RewardItem());
                this.addToTop(new ApplyPowerAction(AbstractDungeon.player, AbstractDungeon.player,
                        new TheHuntPower(AbstractDungeon.player, 1), 1));
            }
        }
        this.isDone = true;
    }
}
