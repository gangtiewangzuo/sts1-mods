package chiya.sts2port.relic;

import basemod.abstracts.CustomRelic;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.vfx.ObtainPotionEffect;

/** 小邮箱（尖塔2，罕见遗物）：每当你休息时，获得 2 瓶随机药水。 */
public class TinyMailboxRelic extends CustomRelic {
    public static final String ID = "Sts2Port:TinyMailbox";

    public TinyMailboxRelic() {
        super(ID, "sts2port/tiny_mailbox.png", RelicTier.UNCOMMON, LandingSound.CLINK);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void onRest() {
        this.flash();
        for (int i = 0; i < 2; i++) {
            AbstractDungeon.topLevelEffects.add(new ObtainPotionEffect(AbstractDungeon.returnRandomPotion()));
        }
    }

    @Override
    public AbstractRelic makeCopy() {
        return new TinyMailboxRelic();
    }
}
