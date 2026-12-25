package chiya.enchant;

import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

public class SwiftEnchant extends AbstractEnchantmentModifier {
    public static final String ID = PREFIX + "swift";

    public SwiftEnchant() {
    }

    @Override
    public String key() {
        return "swift";
    }

    @Override
    public String displayName() {
        return EnchantText.t("迅速", "Swift");
    }

    @Override
    public String effectText(int stacks) {
        return EnchantText.t("打出时抽 " + stacks + " 张牌（每场战斗一次）",
                "Draw " + stacks + " card(s) when played (once per combat)");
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
        addToBot(new DrawCardAction(AbstractDungeon.player, stacks(card)));
    }
}
