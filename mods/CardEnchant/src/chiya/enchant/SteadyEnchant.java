package chiya.enchant;

import com.megacrit.cardcrawl.cards.AbstractCard;

public class SteadyEnchant extends AbstractEnchantmentModifier {
    public static final String ID = PREFIX + "steady";

    private transient boolean captured = false;
    private transient boolean originalRetain = false;

    public SteadyEnchant() {
    }

    @Override
    public String key() {
        return "steady";
    }

    @Override
    public String displayName() {
        return EnchantText.t("稳定", "Steady");
    }

    @Override
    public String effectText(int stacks) {
        return EnchantText.t("获得保留", "Gain Retain");
    }

    @Override
    public void onInitialApplication(AbstractCard card) {
        if (!captured) {
            originalRetain = card.selfRetain;
            captured = true;
        }
        card.selfRetain = true;
    }

    @Override
    public void onRemove(AbstractCard card) {
        if (captured) {
            card.selfRetain = originalRetain;
            captured = false;
        }
    }
}
