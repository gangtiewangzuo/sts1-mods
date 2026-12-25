package chiya.enchant.relic;

import chiya.enchant.EnchantRelic;
import chiya.enchant.EnchantText;
import chiya.enchant.EnchantUtil;
import chiya.enchant.SharpEnchant;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/** 扭曲锤子：拾起时，从牌组中选择至多 3 张攻击牌附魔：锋利 3。 */
public class GnarledHammerRelic extends EnchantRelic {
    public static final String ID = "CardEnchant:GnarledHammer";

    public GnarledHammerRelic() {
        super(ID, "card_enchant/gnarled_hammer.png", RelicTier.SHOP, LandingSound.HEAVY);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void onEquip() {
        CardGroup group = EnchantUtil.deckGroup(new SharpEnchant());
        startSelection(group, 3, true,
                EnchantText.t("选择至多 3 张攻击牌附魔：锋利 3", "Choose up to 3 Attacks to enchant: Sharp 3"),
                cards -> {
                    for (AbstractCard c : cards) {
                        EnchantUtil.enchant(c, new SharpEnchant(), 3);
                    }
                    if (!cards.isEmpty()) {
                        flash();
                    }
                });
    }

    @Override
    public AbstractRelic makeCopy() {
        return new GnarledHammerRelic();
    }
}
