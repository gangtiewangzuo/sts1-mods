package chiya.sts2port.relic;

import basemod.abstracts.CustomRelic;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/** 音叉（尖塔2，罕见遗物）：每打出 10 张技能牌，获得 7 点格挡。 */
public class TuningForkRelic extends CustomRelic {
    public static final String ID = "Sts2Port:TuningFork";

    public TuningForkRelic() {
        super(ID, "sts2port/tuning_fork.png", RelicTier.UNCOMMON, LandingSound.CLINK);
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
    public void onUseCard(AbstractCard card, UseCardAction action) {
        if (card != null && card.type == AbstractCard.CardType.SKILL && AbstractDungeon.player != null) {
            this.counter++;
            if (this.counter >= 10) {
                this.counter = 0;
                this.flash();
                this.addToBot(new GainBlockAction(AbstractDungeon.player, AbstractDungeon.player, 7));
            }
        }
    }

    @Override
    public AbstractRelic makeCopy() {
        return new TuningForkRelic();
    }
}
