package chiya.enchant;

import com.megacrit.cardcrawl.cards.AbstractCard;

public class ImbuedEnchant extends AbstractEnchantmentModifier {
    public static final String ID = PREFIX + "imbued";

    public ImbuedEnchant() {
    }

    @Override
    public String key() {
        return "imbued";
    }

    @Override
    public String displayName() {
        return EnchantText.t("注能", "Imbued");
    }

    @Override
    public String effectText(int stacks) {
        return EnchantText.t("战斗开始时沉入抽牌堆底部；首回合抽牌后自动打出",
                "Starts at the bottom of your draw pile; auto-played after drawing on turn 1");
    }

    @Override
    public boolean canEnchant(AbstractCard card) {
        return card.type == AbstractCard.CardType.SKILL;
    }
}
