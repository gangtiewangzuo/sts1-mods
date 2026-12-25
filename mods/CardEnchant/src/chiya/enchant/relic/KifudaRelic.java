package chiya.enchant.relic;

import chiya.enchant.AdroitEnchant;
import chiya.enchant.EnchantRelic;
import chiya.enchant.EnchantText;
import chiya.enchant.EnchantUtil;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/** 木札：拾起时，从牌组中选择至多 3 张牌附魔：伶俐 3。 */
public class KifudaRelic extends EnchantRelic {
    public static final String ID = "CardEnchant:Kifuda";

    public KifudaRelic() {
        super(ID, "card_enchant/kifuda.png", RelicTier.SHOP, LandingSound.FLAT);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void onEquip() {
        CardGroup group = EnchantUtil.deckGroup(new AdroitEnchant());
        startSelection(group, 3, true,
                EnchantText.t("选择至多 3 张牌附魔：伶俐 3", "Choose up to 3 cards to enchant: Adroit 3"),
                cards -> {
                    for (AbstractCard c : cards) {
                        EnchantUtil.enchant(c, new AdroitEnchant(), 3);
                    }
                    if (!cards.isEmpty()) {
                        flash();
                    }
                });
    }

    @Override
    public AbstractRelic makeCopy() {
        return new KifudaRelic();
    }
}
