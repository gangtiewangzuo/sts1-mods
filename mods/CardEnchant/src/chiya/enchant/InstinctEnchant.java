package chiya.enchant;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class InstinctEnchant extends AbstractEnchantmentModifier {
    public static final String ID = PREFIX + "instinct";

    public InstinctEnchant() {
    }

    @Override
    public String key() {
        return "instinct";
    }

    @Override
    public String displayName() {
        return EnchantText.t("本能", "Instinct");
    }

    @Override
    public String effectText(int stacks) {
        return EnchantText.t("攻击伤害 ×2", "Attack damage ×2");
    }

    @Override
    public boolean canEnchant(AbstractCard card) {
        return card.type == AbstractCard.CardType.ATTACK;
    }

    @Override
    public float modifyDamage(float damage, DamageInfo.DamageType type, AbstractCard card, AbstractMonster target) {
        if (type == DamageInfo.DamageType.NORMAL) {
            return damage * 2.0f;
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
