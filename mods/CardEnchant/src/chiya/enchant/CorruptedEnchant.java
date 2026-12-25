package chiya.enchant;

import com.megacrit.cardcrawl.actions.common.LoseHPAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

public class CorruptedEnchant extends AbstractEnchantmentModifier {
    public static final String ID = PREFIX + "corrupted";

    public CorruptedEnchant() {
    }

    @Override
    public String key() {
        return "corrupted";
    }

    @Override
    public String displayName() {
        return EnchantText.t("腐化", "Corrupted");
    }

    @Override
    public String effectText(int stacks) {
        return EnchantText.t("攻击伤害 ×1.5；每次打出失去 2 点生命",
                "Attack damage ×1.5; lose 2 HP when played");
    }

    @Override
    public boolean canEnchant(AbstractCard card) {
        return card.type == AbstractCard.CardType.ATTACK;
    }

    @Override
    public float modifyDamage(float damage, DamageInfo.DamageType type, AbstractCard card, AbstractMonster target) {
        if (type == DamageInfo.DamageType.NORMAL) {
            return damage * 1.5f;
        }
        return damage;
    }

    @Override
    public void onUse(AbstractCard card, AbstractCreature target, UseCardAction action) {
        if (AbstractDungeon.player != null) {
            addToBot(new LoseHPAction(AbstractDungeon.player, AbstractDungeon.player, 2));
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
