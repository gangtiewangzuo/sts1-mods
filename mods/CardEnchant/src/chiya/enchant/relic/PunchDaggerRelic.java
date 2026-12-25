package chiya.enchant.relic;

import chiya.enchant.EnchantRelic;
import chiya.enchant.EnchantText;
import chiya.enchant.EnchantUtil;
import chiya.enchant.MomentumEnchant;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/** 拳刃：拾起时，选择一张攻击牌附魔：动量 5。 */
public class PunchDaggerRelic extends EnchantRelic {
    public static final String ID = "CardEnchant:PunchDagger";

    public PunchDaggerRelic() {
        super(ID, "card_enchant/punch_dagger.png", RelicTier.SHOP, LandingSound.CLINK);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void onEquip() {
        CardGroup group = EnchantUtil.deckGroup(new MomentumEnchant());
        startSelection(group, 1, false,
                EnchantText.t("选择一张攻击牌附魔：动量 5", "Choose an Attack to enchant: Momentum 5"),
                cards -> {
                    if (!cards.isEmpty() && EnchantUtil.enchant(cards.get(0), new MomentumEnchant(), 5)) {
                        flash();
                    }
                });
    }

    @Override
    public AbstractRelic makeCopy() {
        return new PunchDaggerRelic();
    }
}
