package chiya.sts2port.power;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.ReducePowerAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;

/** 覆甲（尖塔2 Plating）：回合结束时获得等同层数的格挡，回合开始时减少 1 层。 */
public class PlatingPower extends AbstractPower {
    public static final String POWER_ID = "Sts2Port:Plating";
    private static final PowerStrings strings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    private static TextureAtlas.AtlasRegion icon48;
    private static TextureAtlas.AtlasRegion icon128;
    private int appliedTurn = -1;

    public PlatingPower(AbstractCreature owner, int amount) {
        this.owner = owner;
        this.amount = amount;
        this.type = PowerType.BUFF;
        this.name = strings.NAME;
        this.ID = POWER_ID;
        this.region48 = region48();
        this.region128 = region128();
        this.appliedTurn = AbstractDungeon.actionManager != null ? AbstractDungeon.actionManager.turn : -1;
        this.updateDescription();
    }

    private static TextureAtlas.AtlasRegion region48() {
        if (icon48 == null) {
            icon48 = PowerIcons.load("images/powers/sts2port/plating48.png");
        }
        return icon48;
    }

    private static TextureAtlas.AtlasRegion region128() {
        if (icon128 == null) {
            icon128 = PowerIcons.load("images/powers/sts2port/plating128.png");
        }
        return icon128;
    }

    @Override
    public void updateDescription() {
        this.description = strings.DESCRIPTIONS[0] + this.amount + strings.DESCRIPTIONS[1];
    }

    @Override
    public void stackPower(int stackAmount) {
        this.fontScale = 8.0f;
        this.amount += stackAmount;
        this.updateDescription();
    }

    @Override
    public void atEndOfTurnPreEndTurnCards(boolean isPlayer) {
        this.flash();
        this.addToBot(new GainBlockAction(this.owner, this.owner, this.amount));
    }

    @Override
    public void atStartOfTurnPostDraw() {
        if (this.owner != null && this.owner.isPlayer && AbstractDungeon.actionManager != null
                && this.appliedTurn >= 0 && AbstractDungeon.actionManager.turn > this.appliedTurn) {
            this.addToBot(new ReducePowerAction(this.owner, this.owner, POWER_ID, 1));
        }
    }
}
