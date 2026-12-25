package chiya.enchant;

import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class MomentumEnchant extends AbstractEnchantmentModifier {
    public static final String ID = PREFIX + "momentum";

    public MomentumEnchant() {
    }

    @Override
    public String key() {
        return "momentum";
    }

    @Override
    public String displayName() {
        return EnchantText.t("动量", "Momentum");
    }

    @Override
    public String effectText(int stacks) {
        return EnchantText.t("每次打出后此牌伤害 +" + stacks + "（本场战斗）",
                "After each play, this card gains +" + stacks + " damage this combat");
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
        if (type == DamageInfo.DamageType.NORMAL && EnchantState.isFirstModifier(card, this)) {
            return damage + EnchantState.getMomentum(card);
        }
        return damage;
    }

    @Override
    public void onUse(AbstractCard card, AbstractCreature target, UseCardAction action) {
        if (EnchantState.isFirstModifier(card, this)) {
            EnchantState.addMomentum(card, stacks(card));
        }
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
