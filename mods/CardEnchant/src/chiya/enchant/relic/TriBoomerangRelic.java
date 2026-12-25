package chiya.enchant.relic;

import chiya.enchant.EnchantRelic;
import chiya.enchant.EnchantText;
import chiya.enchant.EnchantUtil;
import chiya.enchant.InstinctEnchant;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/** 三刃回旋镖：从牌组中选择 3 张攻击牌附魔：本能 1。 */
public class TriBoomerangRelic extends EnchantRelic {
    public static final String ID = "CardEnchant:TriBoomerang";

    public TriBoomerangRelic() {
        super(ID, "card_enchant/tri_boomerang.png", RelicTier.BOSS, LandingSound.CLINK);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void onEquip() {
        CardGroup group = EnchantUtil.deckGroup(new InstinctEnchant());
        if (group.group.isEmpty()) {
            return;
        }
        int n = Math.min(3, group.group.size());
        startSelection(group, n, false,
                EnchantText.t("选择 " + n + " 张攻击牌附魔：本能 1", "Choose " + n + " Attacks to enchant: Instinct 1"),
                cards -> {
                    for (AbstractCard c : cards) {
                        EnchantUtil.enchant(c, new InstinctEnchant(), 1);
                    }
                    if (!cards.isEmpty()) {
                        flash();
                    }
                });
    }

    @Override
    public AbstractRelic makeCopy() {
        return new TriBoomerangRelic();
    }
}
