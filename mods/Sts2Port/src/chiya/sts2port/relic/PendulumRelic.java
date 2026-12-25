package chiya.sts2port.relic;

import basemod.abstracts.CustomRelic;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/** 摆动球（尖塔2，普通遗物）：每 3 个回合，抽 1 张牌。 */
public class PendulumRelic extends CustomRelic {
    public static final String ID = "Sts2Port:Pendulum";

    public PendulumRelic() {
        super(ID, "sts2port/pendulum.png", RelicTier.COMMON, LandingSound.CLINK);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void atBattleStart() {
        this.counter = 0;
    }

    @Override
    public void atTurnStartPostDraw() {
        if (AbstractDungeon.player == null) {
            return;
        }
        this.counter++;
        if (this.counter >= 3) {
            this.counter = 0;
            this.flash();
            this.addToBot(new DrawCardAction(AbstractDungeon.player, 1));
        }
    }

    @Override
    public AbstractRelic makeCopy() {
        return new PendulumRelic();
    }
}
