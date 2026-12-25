package chiya.enchant;

import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class VigorousEnchant extends AbstractEnchantmentModifier {
    public static final String ID = PREFIX + "vigorous";

    public VigorousEnchant() {
    }

    @Override
    public String key() {
        return "vigorous";
    }

    @Override
    public String displayName() {
        return EnchantText.t("活力", "Vigorous");
    }

    @Override
    public String effectText(int stacks) {
        return EnchantText.t("伤害 +" + stacks + "，每场战斗首次打出后失效",
                "Damage +" + stacks + ", expires after first play each combat");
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
        if (type == DamageInfo.DamageType.NORMAL && !EnchantState.isUsed(card, key())) {
            return damage + 1.0f;
        }
        return damage;
    }

    @Override
    public void onUse(AbstractCard card, AbstractCreature target, UseCardAction action) {
        EnchantState.markUsed(card, key());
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
