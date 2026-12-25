package chiya.enchant.relic;

import chiya.enchant.EnchantRelic;
import chiya.enchant.EnchantUtil;
import chiya.enchant.GoopyEnchant;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/** 佩尔之爪：拾起时，为牌组中所有「防御」附魔：黏糊 1。 */
public class PaelsClawRelic extends EnchantRelic {
    public static final String ID = "CardEnchant:PaelsClaw";

    public PaelsClawRelic() {
        super(ID, "card_enchant/paels_claw.png", RelicTier.BOSS, LandingSound.CLINK);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void onEquip() {
        if (AbstractDungeon.player == null || AbstractDungeon.player.masterDeck == null) {
            return;
        }
        for (AbstractCard c : AbstractDungeon.player.masterDeck.group) {
            if (c != null) {
                EnchantUtil.enchant(c, new GoopyEnchant(), 1);
            }
        }
        flash();
    }

    @Override
    public AbstractRelic makeCopy() {
        return new PaelsClawRelic();
    }
}
