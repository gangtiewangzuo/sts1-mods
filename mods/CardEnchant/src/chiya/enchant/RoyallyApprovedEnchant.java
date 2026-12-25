package chiya.enchant;

import com.megacrit.cardcrawl.cards.AbstractCard;

public class RoyallyApprovedEnchant extends AbstractEnchantmentModifier {
    public static final String ID = PREFIX + "royally_approved";

    private transient boolean captured = false;
    private transient boolean originalRetain = false;
    private transient boolean originalInnate = false;

    public RoyallyApprovedEnchant() {
    }

    @Override
    public String key() {
        return "royally_approved";
    }

    @Override
    public String displayName() {
        return EnchantText.t("王室认证", "Royally Approved");
    }

    @Override
    public String effectText(int stacks) {
        return EnchantText.t("获得固有与保留", "Gain Innate and Retain");
    }

    @Override
    public boolean canEnchant(AbstractCard card) {
        return card.type == AbstractCard.CardType.ATTACK || card.type == AbstractCard.CardType.SKILL;
    }

    @Override
    public void onInitialApplication(AbstractCard card) {
        if (!captured) {
            originalRetain = card.selfRetain;
            originalInnate = card.isInnate;
            captured = true;
        }
        card.selfRetain = true;
        card.isInnate = true;
    }

    @Override
    public void onRemove(AbstractCard card) {
        if (captured) {
            card.selfRetain = originalRetain;
            card.isInnate = originalInnate;
            captured = false;
        }
    }
}
