package chiya.enchant;

import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.AbstractCreature;

public class GlamEnchant extends AbstractEnchantmentModifier {
    public static final String ID = PREFIX + "glam";

    public GlamEnchant() {
    }

    @Override
    public String key() {
        return "glam";
    }

    @Override
    public String displayName() {
        return EnchantText.t("华彩", "Glam");
    }

    @Override
    public String effectText(int stacks) {
        return EnchantText.t("每场战斗首次打出时额外打出一次",
                "Extra play the first time played each combat");
    }

    @Override
    public void onUse(AbstractCard card, AbstractCreature target, UseCardAction action) {
        if (card == null || card.purgeOnUse || EnchantState.isUsed(card, key())) {
            return;
        }
        EnchantState.markUsed(card, key());
        ReplayHelper.queueReplay(card, target);
    }
}
