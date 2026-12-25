package chiya.enchant.relic;

import chiya.enchant.EnchantRelic;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/** 羽翼护符：每次卡牌奖励中，随机一张牌被附魔：迅速 1（实际处理见 RewardEnchantHelper）。 */
public class WingCharmRelic extends EnchantRelic {
    public static final String ID = "CardEnchant:WingCharm";

    public WingCharmRelic() {
        super(ID, "card_enchant/wing_charm.png", RelicTier.SHOP, LandingSound.CLINK);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public AbstractRelic makeCopy() {
        return new WingCharmRelic();
    }
}
