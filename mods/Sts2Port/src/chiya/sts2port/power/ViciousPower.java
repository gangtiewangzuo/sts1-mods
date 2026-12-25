package chiya.sts2port.power;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.VulnerablePower;

/** 凶恶：每当你给予易伤时，抽牌。 */
public class ViciousPower extends AbstractPower {
    public static final String POWER_ID = "Sts2Port:Vicious";
    private static final PowerStrings strings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    private static TextureAtlas.AtlasRegion icon48;
    private static TextureAtlas.AtlasRegion icon128;

    public ViciousPower(AbstractCreature owner, int amount) {
        this.owner = owner;
        this.amount = amount;
        this.type = PowerType.BUFF;
        this.name = strings.NAME;
        this.ID = POWER_ID;
        this.region48 = region48();
        this.region128 = region128();
        this.updateDescription();
    }

    private static TextureAtlas.AtlasRegion region48() {
        if (icon48 == null) {
            icon48 = PowerIcons.load("images/powers/sts2port/vicious48.png");
        }
        return icon48;
    }

    private static TextureAtlas.AtlasRegion region128() {
        if (icon128 == null) {
            icon128 = PowerIcons.load("images/powers/sts2port/vicious128.png");
        }
        return icon128;
    }

    @Override
    public void updateDescription() {
        this.description = strings.DESCRIPTIONS[0] + this.amount + strings.DESCRIPTIONS[1];
    }

    @Override
    public void onApplyPower(AbstractPower power, AbstractCreature target, AbstractCreature source) {
        if (!(power instanceof VulnerablePower) || target == null || source != this.owner) {
            return;
        }
        if (target == this.owner || target.isPlayer) {
            return;
        }
        if (power.amount <= 0 || target.hasPower("Artifact")) {
            return;
        }
        this.flash();
        this.addToBot(new DrawCardAction(this.owner, this.amount));
    }
}
