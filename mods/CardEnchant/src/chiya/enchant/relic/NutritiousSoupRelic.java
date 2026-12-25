package chiya.enchant.relic;

import chiya.enchant.EnchantRelic;
import chiya.enchant.EnchantUtil;
import chiya.enchant.TezcataraEmberEnchant;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/** 营养汤：拾起时，为牌组中所有基础「打击」附魔：特兹卡塔拉的余烬 1。 */
public class NutritiousSoupRelic extends EnchantRelic {
    public static final String ID = "CardEnchant:NutritiousSoup";

    public NutritiousSoupRelic() {
        super(ID, "card_enchant/nutritious_soup.png", RelicTier.BOSS, LandingSound.FLAT);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void onEquip() {
        if (AbstractDungeon.player == null || AbstractDungeon.player.masterDeck == null) {
            return;
        }
        for (AbstractCard c : AbstractDungeon.player.masterDeck.group) {
            if (c != null && c.rarity == AbstractCard.CardRarity.BASIC
                    && c.hasTag(AbstractCard.CardTags.STRIKE)) {
                EnchantUtil.enchant(c, new TezcataraEmberEnchant(), 1);
            }
        }
        flash();
    }

    @Override
    public AbstractRelic makeCopy() {
        return new NutritiousSoupRelic();
    }
}
