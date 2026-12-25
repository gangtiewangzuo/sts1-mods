package chiya.enchant;

import com.megacrit.cardcrawl.cards.AbstractCard;

public class SoulsPowerEnchant extends AbstractEnchantmentModifier {
    public static final String ID = PREFIX + "souls_power";

    private transient boolean captured = false;
    private transient boolean originalExhaust = false;

    public SoulsPowerEnchant() {
    }

    @Override
    public String key() {
        return "souls_power";
    }

    @Override
    public String displayName() {
        return EnchantText.t("灵魂之力", "Soul's Power");
    }

    @Override
    public String effectText(int stacks) {
        return EnchantText.t("移除消耗", "Remove Exhaust");
    }

    @Override
    public boolean canEnchant(AbstractCard card) {
        return card.exhaust;
    }

    @Override
    public void onInitialApplication(AbstractCard card) {
        if (!captured) {
            originalExhaust = card.exhaust;
            captured = true;
        }
        card.exhaust = false;
    }

    @Override
    public void onRemove(AbstractCard card) {
        if (captured) {
            card.exhaust = originalExhaust;
            captured = false;
        }
    }
}
