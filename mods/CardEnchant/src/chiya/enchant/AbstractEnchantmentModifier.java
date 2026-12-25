package chiya.enchant;

import basemod.abstracts.AbstractCardModifier;
import basemod.helpers.CardModifierManager;
import basemod.helpers.TooltipInfo;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

import java.util.ArrayList;
import java.util.List;

/**
 * 所有附魔修饰器的公共基类。
 * 继承 AbstractCardModifier 后会被 Loadout 自动扫描并显示在卡牌修改器界面中。
 */
public abstract class AbstractEnchantmentModifier extends AbstractCardModifier {
    public static final String PREFIX = "enchant:";

    /** 附魔内部键，例如 "sharp"，identifier 为 "enchant:" + key */
    public abstract String key();

    /** 附魔显示名称（本地化） */
    public abstract String displayName();

    /** 当前层数下的效果描述（本地化） */
    public abstract String effectText(int stacks);

    /** 是否允许同种附魔叠加（层数=同 ID 修饰器数量） */
    public boolean stackable() {
        return false;
    }

    /** 卡牌类型/属性限制 */
    public boolean canEnchant(AbstractCard card) {
        return true;
    }

    @Override
    public String identifier(AbstractCard card) {
        return PREFIX + key();
    }

    public int stacks(AbstractCard card) {
        if (card == null) {
            return 1;
        }
        return EnchantState.countStacks(card, identifier(card));
    }

    @Override
    public boolean shouldApply(AbstractCard card) {
        if (card == null) {
            return true;
        }
        if (card.type == AbstractCard.CardType.STATUS || card.type == AbstractCard.CardType.CURSE) {
            return false;
        }
        if (card.cost == -2) {
            return false;
        }
        String myId = identifier(card);
        boolean same = false;
        for (AbstractCardModifier m : CardModifierManager.modifiers(card)) {
            if (m == this || !(m instanceof AbstractEnchantmentModifier)) {
                continue;
            }
            if (myId.equals(m.identifier(card))) {
                same = true;
            } else {
                return false;
            }
        }
        if (same && !stackable()) {
            return false;
        }
        return canEnchant(card);
    }

    @Override
    public List<TooltipInfo> additionalTooltips(AbstractCard card) {
        if (card != null && !EnchantState.isFirstModifier(card, this)) {
            return new ArrayList<>();
        }
        int s = card == null ? 1 : stacks(card);
        List<TooltipInfo> list = new ArrayList<>();
        String title = displayName() + (s > 1 ? " ×" + s : "");
        String body = effectText(s);
        if (stackable()) {
            body = body + EnchantText.t("（可叠加）", " (Stackable)");
        }
        list.add(new TooltipInfo(title, body));
        return list;
    }

    @Override
    public String modifyDescription(String rawDescription, AbstractCard card) {
        if (card == null) {
            return rawDescription;
        }
        if (!EnchantState.isFirstModifier(card, this)) {
            return rawDescription;
        }
        int s = stacks(card);
        String line = EnchantText.t("附魔·", "Enchant: ") + displayName()
                + (s > 1 ? "×" + s : "") + "：" + effectText(s);
        return rawDescription + " NL " + line;
    }

    protected void refreshCard(AbstractCard card) {
        try {
            if (card != null && AbstractDungeon.player != null) {
                card.applyPowers();
            }
        } catch (Throwable ignored) {
        }
    }

    @Override
    public AbstractCardModifier makeCopy() {
        try {
            return getClass().getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
