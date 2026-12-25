package chiya.enchant;

import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.WeakPower;

public class InkyEnchant extends AbstractEnchantmentModifier {
    public static final String ID = PREFIX + "inky";

    public InkyEnchant() {
    }

    @Override
    public String key() {
        return "inky";
    }

    @Override
    public String displayName() {
        return EnchantText.t("墨影", "Inky");
    }

    @Override
    public String effectText(int stacks) {
        return EnchantText.t("打出时施加 " + stacks + " 层虚弱", "Apply " + stacks + " Weak when played");
    }

    @Override
    public boolean stackable() {
        return true;
    }

    @Override
    public boolean canEnchant(AbstractCard card) {
        return card.type == AbstractCard.CardType.ATTACK
                || card.target == AbstractCard.CardTarget.ENEMY
                || card.target == AbstractCard.CardTarget.ALL_ENEMY
                || card.target == AbstractCard.CardTarget.SELF_AND_ENEMY;
    }

    @Override
    public void onUse(AbstractCard card, AbstractCreature target, UseCardAction action) {
        if (AbstractDungeon.player == null || !EnchantState.isFirstModifier(card, this)) {
            return;
        }
        int s = stacks(card);
        if (target instanceof AbstractMonster) {
            AbstractMonster m = (AbstractMonster) target;
            if (!m.isDeadOrEscaped()) {
                addToBot(new ApplyPowerAction(m, AbstractDungeon.player, new WeakPower(m, s, false), s));
            }
            return;
        }
        if (card.target == AbstractCard.CardTarget.ALL_ENEMY) {
            for (AbstractMonster m : AbstractDungeon.getMonsters().monsters) {
                if (!m.isDeadOrEscaped()) {
                    addToBot(new ApplyPowerAction(m, AbstractDungeon.player, new WeakPower(m, s, false), s));
                }
            }
            return;
        }
        AbstractMonster m = AbstractDungeon.getMonsters().getRandomMonster(null, true, AbstractDungeon.cardRandomRng);
        if (m != null) {
            addToBot(new ApplyPowerAction(m, AbstractDungeon.player, new WeakPower(m, s, false), s));
        }
    }
}
