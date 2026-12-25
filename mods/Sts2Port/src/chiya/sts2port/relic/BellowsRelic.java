package chiya.sts2port.relic;

import basemod.abstracts.CustomRelic;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/** 风箱：每场战斗开始时的手牌将被升级。 */
public class BellowsRelic extends CustomRelic {
    public static final String ID = "Sts2Port:Bellows";
    private boolean pending = false;
    private int remaining = 0;

    public BellowsRelic() {
        super(ID, "sts2port/bellows.png", RelicTier.RARE, LandingSound.SOLID);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void atBattleStart() {
        this.pending = true;
        this.remaining = AbstractDungeon.player.masterHandSize;
    }

    public void onCardDrawn(AbstractCard c) {
        if (!this.pending || c == null) {
            return;
        }
        if (this.remaining <= 0) {
            this.pending = false;
            return;
        }
        boolean any = false;
        if (c.canUpgrade()) {
            c.upgrade();
            any = true;
        }
        this.remaining--;
        if (this.remaining <= 0) {
            this.pending = false;
        }
        if (any) {
            this.flash();
        }
    }

    @Override
    public AbstractRelic makeCopy() {
        return new BellowsRelic();
    }
}
