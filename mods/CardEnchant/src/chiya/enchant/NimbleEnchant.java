package chiya.enchant;

import com.megacrit.cardcrawl.cards.AbstractCard;

public class NimbleEnchant extends AbstractEnchantmentModifier {
    public static final String ID = PREFIX + "nimble";

    public NimbleEnchant() {
    }

    @Override
    public String key() {
        return "nimble";
    }

    @Override
    public String displayName() {
        return EnchantText.t("灵巧", "Nimble");
    }

    @Override
    public String effectText(int stacks) {
        return EnchantText.t("格挡 +" + stacks, "Block +" + stacks);
    }

    @Override
    public boolean stackable() {
        return true;
    }

    @Override
    public boolean canEnchant(AbstractCard card) {
        return card.baseBlock > 0;
    }

    @Override
    public float modifyBlock(float block, AbstractCard card) {
        return block + 1.0f;
    }

    @Override
    public void onInitialApplication(AbstractCard card) {
        refreshCard(card);
    }

    @Override
    public void onRemove(AbstractCard card) {
        refreshCard(card);
    }
}
