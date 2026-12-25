package chiya.enchant;

import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

public class AdroitEnchant extends AbstractEnchantmentModifier {
    public static final String ID = PREFIX + "adroit";

    public AdroitEnchant() {
    }

    @Override
    public String key() {
        return "adroit";
    }

    @Override
    public String displayName() {
        return EnchantText.t("伶俐", "Adroit");
    }

    @Override
    public String effectText(int stacks) {
        return EnchantText.t("打出时获得 " + stacks + " 点格挡", "Gain " + stacks + " Block when played");
    }

    @Override
    public boolean stackable() {
        return true;
    }

    @Override
    public void onUse(AbstractCard card, AbstractCreature target, UseCardAction action) {
        if (AbstractDungeon.player != null && EnchantState.isFirstModifier(card, this)) {
            addToBot(new GainBlockAction(AbstractDungeon.player, AbstractDungeon.player, stacks(card)));
        }
    }
}
