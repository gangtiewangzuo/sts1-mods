package chiya.enchant;

import basemod.abstracts.AbstractCardModifier;
import basemod.helpers.CardModifierManager;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

import java.util.ArrayList;
import java.util.Collections;
import java.util.function.Predicate;

/**
 * 遗物/事件共用的附魔施加、筛选与刷新工具。
 */
public final class EnchantUtil {
    private EnchantUtil() {
    }

    public static boolean canEnchant(AbstractCard card, AbstractEnchantmentModifier mod) {
        return card != null && mod != null && mod.shouldApply(card);
    }

    /**
     * 给卡牌施加附魔。可叠加附魔按层数添加多个修饰器实例，非叠加附魔只加 1 层。
     */
    public static boolean enchant(AbstractCard card, AbstractEnchantmentModifier mod, int stacks) {
        if (card == null || mod == null || stacks <= 0) {
            return false;
        }
        if (!mod.shouldApply(card)) {
            return false;
        }
        int n = mod.stackable() ? stacks : 1;
        for (int i = 0; i < n; i++) {
            CardModifierManager.addModifier(card, mod.makeCopy());
        }
        refresh(card);
        return true;
    }

    public static void refresh(AbstractCard card) {
        if (card == null) {
            return;
        }
        try {
            card.initializeDescription();
        } catch (Throwable ignored) {
        }
        try {
            card.applyPowers();
        } catch (Throwable ignored) {
        }
    }

    /** 从主牌组中筛出可被指定附魔附魔的牌（返回引用）。 */
    public static CardGroup deckGroup(AbstractEnchantmentModifier mod) {
        return deckGroup(c -> canEnchant(c, mod));
    }

    public static CardGroup deckGroup(Predicate<AbstractCard> filter) {
        CardGroup g = new CardGroup(CardGroup.CardGroupType.UNSPECIFIED);
        if (AbstractDungeon.player == null || AbstractDungeon.player.masterDeck == null) {
            return g;
        }
        for (AbstractCard c : AbstractDungeon.player.masterDeck.group) {
            if (c != null && filter.test(c)) {
                g.group.add(c);
            }
        }
        return g;
    }

    /** 可被移除/变化的牌：排除原版不可移除诅咒与永恒牌。 */
    public static CardGroup purgeableGroup(Predicate<AbstractCard> extra) {
        CardGroup g = new CardGroup(CardGroup.CardGroupType.UNSPECIFIED);
        if (AbstractDungeon.player == null || AbstractDungeon.player.masterDeck == null) {
            return g;
        }
        for (AbstractCard c : AbstractDungeon.player.masterDeck.getPurgeableCards().group) {
            if (c == null || TezcataraEmberEnchant.hasEternal(c)) {
                continue;
            }
            if (extra != null && !extra.test(c)) {
                continue;
            }
            g.group.add(c);
        }
        return g;
    }

    public static ArrayList<AbstractCard> shuffled(ArrayList<AbstractCard> cards) {
        ArrayList<AbstractCard> copy = new ArrayList<>(cards);
        long seed = AbstractDungeon.miscRng != null ? AbstractDungeon.miscRng.randomLong() : System.nanoTime();
        Collections.shuffle(copy, new java.util.Random(seed));
        return copy;
    }

    /** 洗牌后的可附魔牌组（用于王室印章等）。 */
    public static CardGroup shuffledDeckGroup(AbstractEnchantmentModifier mod) {
        CardGroup src = deckGroup(mod);
        CardGroup out = new CardGroup(CardGroup.CardGroupType.UNSPECIFIED);
        out.group.addAll(shuffled(src.group));
        return out;
    }

    public static boolean hasAny(Predicate<AbstractCard> filter) {
        if (AbstractDungeon.player == null || AbstractDungeon.player.masterDeck == null) {
            return false;
        }
        for (AbstractCard c : AbstractDungeon.player.masterDeck.group) {
            if (c != null && filter.test(c)) {
                return true;
            }
        }
        return false;
    }

    /** 把旧牌的升级状态与升级次数复制到新牌（转化时保留升级）。 */
    public static void copyUpgrade(AbstractCard from, AbstractCard to) {
        if (from == null || to == null || from == to || !from.upgraded) {
            return;
        }
        int times = Math.max(1, from.timesUpgraded);
        for (int i = 0; i < times; i++) {
            to.upgrade();
        }
    }

    /** 把旧牌的附魔复制到新牌（转化时保留附魔）。 */
    public static void copyEnchantments(AbstractCard oldCard, AbstractCard newCard) {
        if (oldCard == null || newCard == null || oldCard == newCard) {
            return;
        }
        ArrayList<AbstractCardModifier> mods = new ArrayList<>(CardModifierManager.modifiers(oldCard));
        boolean changed = false;
        for (AbstractCardModifier m : mods) {
            if (!(m instanceof AbstractEnchantmentModifier)) {
                continue;
            }
            AbstractCardModifier copy = m.makeCopy();
            if (copy.shouldApply(newCard)) {
                CardModifierManager.addModifier(newCard, copy);
                changed = true;
            }
        }
        if (changed) {
            refresh(newCard);
        }
    }
}
