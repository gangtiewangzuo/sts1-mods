package chiya.enchant;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class TezcataraEmberEnchant extends AbstractEnchantmentModifier {
    public static final String ID = PREFIX + "tezcatara_ember";

    private transient boolean captured = false;
    private transient int originalCost = 0;
    private transient int originalCostForTurn = 0;
    private transient boolean originalIsCostModified = false;
    private transient boolean originalIsCostModifiedForTurn = false;

    public TezcataraEmberEnchant() {
    }

    @Override
    public String key() {
        return "tezcatara_ember";
    }

    @Override
    public String displayName() {
        return EnchantText.t("特兹卡塔拉的余烬", "Tezcatara's Ember");
    }

    @Override
    public String effectText(int stacks) {
        return EnchantText.t("费用变为 0；获得永恒（无法从牌组移除）；攻击伤害 +3",
                "Costs 0; Eternal (cannot be removed from deck); attack damage +3");
    }

    @Override
    public boolean canEnchant(AbstractCard card) {
        return card.cost >= 0;
    }

    @Override
    public void onInitialApplication(AbstractCard card) {
        if (!captured) {
            originalCost = card.cost;
            originalCostForTurn = card.costForTurn;
            originalIsCostModified = card.isCostModified;
            originalIsCostModifiedForTurn = card.isCostModifiedForTurn;
            captured = true;
        }
        if (card.cost > 0) {
            card.updateCost(-card.cost);
        }
        card.cost = 0;
        card.costForTurn = 0;
        card.isCostModified = true;
        card.isCostModifiedForTurn = true;
        refreshCard(card);
    }

    @Override
    public void onRemove(AbstractCard card) {
        if (captured) {
            card.cost = originalCost;
            card.costForTurn = originalCostForTurn;
            card.isCostModified = originalIsCostModified;
            card.isCostModifiedForTurn = originalIsCostModifiedForTurn;
            captured = false;
            refreshCard(card);
        }
    }

    @Override
    public float modifyDamage(float damage, DamageInfo.DamageType type, AbstractCard card, AbstractMonster target) {
        if (type == DamageInfo.DamageType.NORMAL) {
            return damage + 3.0f;
        }
        return damage;
    }

    public static boolean hasEternal(AbstractCard card) {
        return EnchantState.hasModifier(card, TezcataraEmberEnchant.class);
    }
}
