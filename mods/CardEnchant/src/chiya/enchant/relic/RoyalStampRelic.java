package chiya.enchant.relic;

import chiya.enchant.EnchantRelic;
import chiya.enchant.EnchantText;
import chiya.enchant.EnchantUtil;
import chiya.enchant.RoyallyApprovedEnchant;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/** 王室印章：拾起时，将可附魔牌洗牌后选择一张（攻击牌或技能牌）附魔：王室认证 1。 */
public class RoyalStampRelic extends EnchantRelic {
    public static final String ID = "CardEnchant:RoyalStamp";

    public RoyalStampRelic() {
        super(ID, "card_enchant/royal_stamp.png", RelicTier.SHOP, LandingSound.SOLID);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void onEquip() {
        CardGroup group = EnchantUtil.shuffledDeckGroup(new RoyallyApprovedEnchant());
        startSelection(group, 1, false,
                EnchantText.t("选择一张攻击牌或技能牌附魔：王室认证 1", "Choose an Attack or Skill to enchant: Royally Approved 1"),
                cards -> {
                    if (!cards.isEmpty() && EnchantUtil.enchant(cards.get(0), new RoyallyApprovedEnchant(), 1)) {
                        flash();
                    }
                });
    }

    @Override
    public AbstractRelic makeCopy() {
        return new RoyalStampRelic();
    }
}
