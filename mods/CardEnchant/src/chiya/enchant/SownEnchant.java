package chiya.enchant;

import com.megacrit.cardcrawl.actions.common.GainEnergyAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

public class SownEnchant extends AbstractEnchantmentModifier {
    public static final String ID = PREFIX + "sown";

    public SownEnchant() {
    }

    @Override
    public String key() {
        return "sown";
    }

    @Override
    public String displayName() {
        return EnchantText.t("播种", "Sown");
    }

    @Override
    public String effectText(int stacks) {
        return EnchantText.t("打出时获得 " + stacks + " 点能量（每场战斗一次）",
                "Gain " + stacks + " Energy when played (once per combat)");
    }

    @Override
    public boolean stackable() {
        return true;
    }

    @Override
    public void onUse(AbstractCard card, AbstractCreature target, UseCardAction action) {
        if (AbstractDungeon.player == null || EnchantState.isUsed(card, key()) || !EnchantState.isFirstModifier(card, this)) {
            return;
        }
        EnchantState.markUsed(card, key());
        addToBot(new GainEnergyAction(stacks(card)));
    }
}
