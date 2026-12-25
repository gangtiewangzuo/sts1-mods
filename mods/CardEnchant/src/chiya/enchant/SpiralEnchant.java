package chiya.enchant;

import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.AbstractCreature;

public class SpiralEnchant extends AbstractEnchantmentModifier {
    public static final String ID = PREFIX + "spiral";

    public SpiralEnchant() {
    }

    @Override
    public String key() {
        return "spiral";
    }

    @Override
    public String displayName() {
        return EnchantText.t("涡旋", "Spiral");
    }

    @Override
    public String effectText(int stacks) {
        return EnchantText.t("每次打出时额外打出一次", "Extra play each time played");
    }

    @Override
    public boolean canEnchant(AbstractCard card) {
        if (card.rarity != AbstractCard.CardRarity.BASIC) {
            return false;
        }
        if (card.isStarterStrike() || card.isStarterDefend()) {
            return true;
        }
        if (card.hasTag(AbstractCard.CardTags.STRIKE) || card.hasTag(AbstractCard.CardTags.STARTER_DEFEND)) {
            return true;
        }
        String id = card.cardID == null ? "" : card.cardID.toLowerCase();
        String name = card.name == null ? "" : card.name.toLowerCase();
        return id.contains("strike") || id.contains("defend")
                || name.contains("打击") || name.contains("防御")
                || name.contains("strike") || name.contains("defend");
    }

    @Override
    public void onUse(AbstractCard card, AbstractCreature target, UseCardAction action) {
        if (card == null || card.purgeOnUse) {
            return;
        }
        ReplayHelper.queueReplay(card, target);
    }
}
