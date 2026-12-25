package chiya.enchant;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

public class SlitherEnchant extends AbstractEnchantmentModifier {
    public static final String ID = PREFIX + "slither";

    public SlitherEnchant() {
    }

    @Override
    public String key() {
        return "slither";
    }

    @Override
    public String displayName() {
        return EnchantText.t("蛇行", "Slither");
    }

    @Override
    public String effectText(int stacks) {
        return EnchantText.t("抽到此牌时，本场战斗费用随机变为 0~3",
                "When drawn, randomize this card's cost to 0-3 for this combat");
    }

    @Override
    public boolean canEnchant(AbstractCard card) {
        return card.cost >= 0;
    }

    @Override
    public void onDrawn(AbstractCard card) {
        if (card == null || AbstractDungeon.cardRandomRng == null) {
            return;
        }
        if (card.costForTurn < 0) {
            return;
        }
        int newCost = AbstractDungeon.cardRandomRng.random(3);
        card.setCostForTurn(newCost);
        if (newCost != card.cost) {
            card.isCostModifiedForTurn = true;
        }
    }
}
