package chiya.enchant.relic;

import chiya.enchant.CloneCampfireOption;
import chiya.enchant.CloneEnchant;
import chiya.enchant.EnchantRelic;
import chiya.enchant.EnchantText;
import chiya.enchant.EnchantUtil;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.ui.campfire.AbstractCampfireOption;

import java.util.ArrayList;

/** 佩尔的增生组织：拾起时选择一张牌附魔：克隆 4；并在营火处提供「克隆」选项。 */
public class PaelsGrowthRelic extends EnchantRelic {
    public static final String ID = "CardEnchant:PaelsGrowth";

    public PaelsGrowthRelic() {
        super(ID, "card_enchant/paels_growth.png", RelicTier.BOSS, LandingSound.CLINK);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void onEquip() {
        CardGroup group = EnchantUtil.deckGroup(new CloneEnchant());
        startSelection(group, 1, false,
                EnchantText.t("选择一张牌附魔：克隆 4", "Choose a card to enchant: Clone 4"),
                cards -> {
                    if (!cards.isEmpty() && EnchantUtil.enchant(cards.get(0), new CloneEnchant(), 4)) {
                        flash();
                    }
                });
    }

    @Override
    public void addCampfireOption(ArrayList<AbstractCampfireOption> options) {
        options.add(new CloneCampfireOption());
    }

    @Override
    public AbstractRelic makeCopy() {
        return new PaelsGrowthRelic();
    }
}
