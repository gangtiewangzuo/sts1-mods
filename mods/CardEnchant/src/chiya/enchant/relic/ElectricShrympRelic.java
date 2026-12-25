package chiya.enchant.relic;

import chiya.enchant.EnchantRelic;
import chiya.enchant.EnchantText;
import chiya.enchant.EnchantUtil;
import chiya.enchant.ImbuedEnchant;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/** 放电异虾：拾起时，选择一张技能牌附魔：注能 1。 */
public class ElectricShrympRelic extends EnchantRelic {
    public static final String ID = "CardEnchant:ElectricShrymp";

    public ElectricShrympRelic() {
        super(ID, "card_enchant/electric_shrymp.png", RelicTier.BOSS, LandingSound.CLINK);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void onEquip() {
        CardGroup group = EnchantUtil.deckGroup(new ImbuedEnchant());
        startSelection(group, 1, false,
                EnchantText.t("选择一张技能牌附魔：注能 1", "Choose a Skill to enchant: Imbued 1"),
                cards -> {
                    if (!cards.isEmpty() && EnchantUtil.enchant(cards.get(0), new ImbuedEnchant(), 1)) {
                        flash();
                    }
                });
    }

    @Override
    public AbstractRelic makeCopy() {
        return new ElectricShrympRelic();
    }
}
