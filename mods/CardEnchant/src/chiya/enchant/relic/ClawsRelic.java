package chiya.enchant.relic;

import chiya.enchant.EnchantRelic;
import chiya.enchant.EnchantText;
import chiya.enchant.EnchantUtil;
import chiya.enchant.card.MaulCard;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndObtainEffect;

/** 利爪：拾起时，将至多 6 张牌变化为「撕咬」，保留升级与可兼容的附魔。 */
public class ClawsRelic extends EnchantRelic {
    public static final String ID = "CardEnchant:Claws";
    private static final int MAX_CARDS = 6;

    public ClawsRelic() {
        super(ID, "card_enchant/claws.png", RelicTier.BOSS, LandingSound.HEAVY);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void onEquip() {
        CardGroup group = CardGroup.getGroupWithoutBottledCards(EnchantUtil.purgeableGroup(null));
        startSelection(group, MAX_CARDS, true,
                EnchantText.t("选择至多 6 张牌变化为「撕咬」", "Choose up to 6 cards to Transform into Maul"),
                cards -> {
                    if (cards.isEmpty()) {
                        return;
                    }
                    int n = cards.size();
                    for (int i = 0; i < n; i++) {
                        AbstractCard old = cards.get(i);
                        AbstractCard maul = new MaulCard();
                        EnchantUtil.copyUpgrade(old, maul);
                        EnchantUtil.copyEnchantments(old, maul);
                        AbstractDungeon.player.masterDeck.removeCard(old);
                        float x = Settings.WIDTH / 2.0f + (i - (n - 1) / 2.0f) * 120.0f * Settings.scale;
                        float y = Settings.HEIGHT / 2.0f;
                        AbstractDungeon.effectsQueue.add(new ShowCardAndObtainEffect(maul, x, y));
                    }
                    flash();
                });
    }

    @Override
    public AbstractRelic makeCopy() {
        return new ClawsRelic();
    }
}
