package chiya.sts2port.relic;

import basemod.abstracts.CustomRelic;
import chiya.sts2port.power.PlatingPower;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/** 护喉甲（尖塔2，普通遗物）：战斗开始时获得 4 层覆甲。 */
public class GorgetRelic extends CustomRelic {
    public static final String ID = "Sts2Port:Gorget";

    public GorgetRelic() {
        super(ID, "sts2port/gorget.png", RelicTier.COMMON, LandingSound.HEAVY);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void atBattleStart() {
        this.flash();
        this.addToBot(new ApplyPowerAction(AbstractDungeon.player, AbstractDungeon.player,
                new PlatingPower(AbstractDungeon.player, 4), 4));
    }

    @Override
    public AbstractRelic makeCopy() {
        return new GorgetRelic();
    }
}
