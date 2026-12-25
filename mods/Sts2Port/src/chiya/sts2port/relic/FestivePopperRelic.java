package chiya.sts2port.relic;

import basemod.abstracts.CustomRelic;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/** 节日拉炮（尖塔2，普通遗物）：每场战斗第一回合开始时，对所有敌人造成 9 点伤害。 */
public class FestivePopperRelic extends CustomRelic {
    public static final String ID = "Sts2Port:FestivePopper";
    private transient boolean triggered = false;

    public FestivePopperRelic() {
        super(ID, "sts2port/festive_popper.png", RelicTier.COMMON, LandingSound.CLINK);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void atBattleStart() {
        this.triggered = false;
    }

    @Override
    public void atTurnStart() {
        if (!this.triggered && AbstractDungeon.player != null) {
            this.triggered = true;
            this.flash();
            this.addToBot(new DamageAllEnemiesAction(AbstractDungeon.player,
                    DamageInfo.createDamageMatrix(9, true), DamageInfo.DamageType.THORNS,
                    AbstractGameAction.AttackEffect.BLUNT_HEAVY));
        }
    }

    @Override
    public AbstractRelic makeCopy() {
        return new FestivePopperRelic();
    }
}
