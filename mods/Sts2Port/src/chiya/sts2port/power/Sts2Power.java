package chiya.sts2port.power;

import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;

/** 尖塔2移植能力公共基类。 */
public abstract class Sts2Power extends AbstractPower {
    protected final PowerStrings strings;

    protected Sts2Power(String id, String iconName, AbstractCreature owner, int amount, PowerType type) {
        this.ID = id;
        this.owner = owner;
        this.amount = amount;
        this.type = type;
        this.strings = CardCrawlGame.languagePack.getPowerStrings(id);
        this.name = this.strings.NAME;
        this.region48 = PowerIcons.load("images/powers/sts2port/" + iconName + "48.png");
        this.region128 = PowerIcons.load("images/powers/sts2port/" + iconName + "128.png");
        this.updateDescription();
    }

    @Override
    public void updateDescription() {
        if (this.strings.DESCRIPTIONS.length == 1) {
            this.description = this.strings.DESCRIPTIONS[0];
        } else {
            this.description = this.strings.DESCRIPTIONS[0] + this.amount + this.strings.DESCRIPTIONS[1];
        }
    }
}
