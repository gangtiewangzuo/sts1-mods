package chiya.enchant;

import basemod.abstracts.AbstractCardModifier;
import basemod.helpers.CardModifierManager;
import com.megacrit.cardcrawl.cards.AbstractCard;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 战斗内的临时状态（不进入存档），每场战斗开始/结束时清空。
 * 按卡牌 UUID 记录，这样重放产生的同源副本（makeSameInstanceOf 共享 UUID）能共享状态。
 */
public final class EnchantState {
    private static final Map<UUID, Set<String>> USED = new HashMap<>();
    private static final Map<UUID, Integer> MOMENTUM = new HashMap<>();
    private static final Map<UUID, Integer> SLUMBER_REDUCTION = new HashMap<>();

    private EnchantState() {
    }

    public static void clearCombatState() {
        USED.clear();
        MOMENTUM.clear();
        SLUMBER_REDUCTION.clear();
    }

    private static UUID key(AbstractCard card) {
        return card == null ? null : card.uuid;
    }

    public static int rawCount(AbstractCard card, String id) {
        if (card == null) {
            return 0;
        }
        int n = 0;
        for (AbstractCardModifier m : CardModifierManager.modifiers(card)) {
            if (m != null && id.equals(m.identifier(card))) {
                n++;
            }
        }
        return n;
    }

    public static int countStacks(AbstractCard card, String id) {
        if (card == null) {
            return 1;
        }
        return Math.max(1, rawCount(card, id));
    }

    public static boolean isFirstModifier(AbstractCard card, AbstractCardModifier self) {
        if (card == null || self == null) {
            return true;
        }
        String id = self.identifier(card);
        for (AbstractCardModifier m : CardModifierManager.modifiers(card)) {
            if (m == self) {
                return true;
            }
            if (m != null && id.equals(m.identifier(card))) {
                return false;
            }
        }
        return true;
    }

    public static boolean hasModifier(AbstractCard card, Class<? extends AbstractCardModifier> cls) {
        if (card == null || cls == null) {
            return false;
        }
        for (AbstractCardModifier m : CardModifierManager.modifiers(card)) {
            if (cls.isInstance(m)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isUsed(AbstractCard card, String key) {
        UUID id = key(card);
        if (id == null) {
            return false;
        }
        Set<String> set = USED.get(id);
        return set != null && set.contains(key);
    }

    public static void markUsed(AbstractCard card, String key) {
        UUID id = key(card);
        if (id == null) {
            return;
        }
        USED.computeIfAbsent(id, k -> new HashSet<>()).add(key);
    }

    public static int getMomentum(AbstractCard card) {
        UUID id = key(card);
        if (id == null) {
            return 0;
        }
        Integer v = MOMENTUM.get(id);
        return v == null ? 0 : v;
    }

    public static void addMomentum(AbstractCard card, int amount) {
        UUID id = key(card);
        if (id == null) {
            return;
        }
        MOMENTUM.put(id, getMomentum(card) + amount);
    }

    public static int getSlumberReduction(AbstractCard card) {
        UUID id = key(card);
        if (id == null) {
            return 0;
        }
        Integer v = SLUMBER_REDUCTION.get(id);
        return v == null ? 0 : v;
    }

    public static void addSlumberReduction(AbstractCard card, int amount) {
        UUID id = key(card);
        if (id == null) {
            return;
        }
        SLUMBER_REDUCTION.put(id, getSlumberReduction(card) + amount);
    }

    public static void clearSlumberReduction(AbstractCard card) {
        UUID id = key(card);
        if (id != null) {
            SLUMBER_REDUCTION.remove(id);
        }
    }
}
