package chiya.enchant.relic;

import chiya.enchant.EnchantRelic;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/** 亮片：之后的所有卡牌奖励都会附魔：华彩 1（实际处理见 RewardEnchantHelper）。 */
public class GlitterRelic extends EnchantRelic {
    public static final String ID = "CardEnchant:Glitter";

    public GlitterRelic() {
        super(ID, "card_enchant/glitter.png", RelicTier.BOSS, LandingSound.MAGICAL);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public AbstractRelic makeCopy() {
        return new GlitterRelic();
    }
}
