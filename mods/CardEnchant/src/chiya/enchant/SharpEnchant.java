package chiya.enchant;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class SharpEnchant extends AbstractEnchantmentModifier {
    public static final String ID = PREFIX + "sharp";

    public SharpEnchant() {
    }

    @Override
    public String key() {
        return "sharp";
    }

    @Override
    public String displayName() {
        return EnchantText.t("锋利", "Sharp");
    }

    @Override
    public String effectText(int stacks) {
        return EnchantText.t("攻击牌伤害 +" + stacks, "Attack damage +" + stacks);
    }

    @Override
    public boolean stackable() {
        return true;
    }

    @Override
    public boolean canEnchant(AbstractCard card) {
        return card.type == AbstractCard.CardType.ATTACK;
    }

    @Override
    public float modifyDamage(float damage, DamageInfo.DamageType type, AbstractCard card, AbstractMonster target) {
        if (type == DamageInfo.DamageType.NORMAL) {
            return damage + 1.0f;
        }
        return damage;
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
