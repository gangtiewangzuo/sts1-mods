package chiya.enchant;

import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.core.AbstractCreature;

public class SlumberingEssenceEnchant extends AbstractEnchantmentModifier {
    public static final String ID = PREFIX + "slumbering_essence";

    public SlumberingEssenceEnchant() {
    }

    @Override
    public String key() {
        return "slumbering_essence";
    }

    @Override
    public String displayName() {
        return EnchantText.t("沉眠精华", "Slumbering Essence");
    }

    @Override
    public String effectText(int stacks) {
        return EnchantText.t("回合结束时若在手牌中，费用 -1（直到打出）",
                "If in hand at end of turn, costs 1 less until played");
    }

    @Override
    public boolean canEnchant(AbstractCard card) {
        return card.cost >= 0;
    }

    @Override
    public void atEndOfTurn(AbstractCard card, CardGroup group) {
        if (card == null || group == null || group.type != CardGroup.CardGroupType.HAND) {
            return;
        }
        if (card.cost <= 0) {
            return;
        }
        card.updateCost(-1);
        EnchantState.addSlumberReduction(card, 1);
    }

    @Override
    public void onUse(AbstractCard card, AbstractCreature target, UseCardAction action) {
        restoreCost(card);
    }

    @Override
    public void onRemove(AbstractCard card) {
        restoreCost(card);
    }

    private void restoreCost(AbstractCard card) {
        if (card == null) {
            return;
        }
        int red = EnchantState.getSlumberReduction(card);
        if (red > 0) {
            card.updateCost(red);
            EnchantState.clearSlumberReduction(card);
        }
    }
}
