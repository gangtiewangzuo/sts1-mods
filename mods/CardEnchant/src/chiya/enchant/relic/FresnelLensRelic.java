package chiya.enchant.relic;

import chiya.enchant.EnchantRelic;
import chiya.enchant.EnchantUtil;
import chiya.enchant.NimbleEnchant;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/** 菲涅耳透镜：每当你将一张带有格挡的牌加入牌组时，为那张牌附魔：灵巧 2。 */
public class FresnelLensRelic extends EnchantRelic {
    public static final String ID = "CardEnchant:FresnelLens";

    public FresnelLensRelic() {
        super(ID, "card_enchant/fresnel_lens.png", RelicTier.UNCOMMON, LandingSound.MAGICAL);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void onObtainCard(AbstractCard card) {
        if (card == null || chiya.enchant.EnchantState.hasModifier(card, NimbleEnchant.class)) {
            return;
        }
        if (EnchantUtil.enchant(card, new NimbleEnchant(), 2)) {
            flash();
        }
    }

    @Override
    public AbstractRelic makeCopy() {
        return new FresnelLensRelic();
    }
}
