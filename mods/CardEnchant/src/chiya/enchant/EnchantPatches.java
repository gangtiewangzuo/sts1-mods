package chiya.enchant;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.random.Random;

public class EnchantPatches {
    @SpirePatch(clz = CardGroup.class, method = "shuffle", paramtypez = {})
    public static class PerfectFitShuffleNoArg {
        @SpirePostfixPatch
        public static void Postfix(CardGroup __instance) {
            PerfectFitEnchant.onShuffled(__instance);
        }
    }

    @SpirePatch(clz = CardGroup.class, method = "shuffle", paramtypez = {Random.class})
    public static class PerfectFitShuffleRng {
        @SpirePostfixPatch
        public static void Postfix(CardGroup __instance, Random rng) {
            PerfectFitEnchant.onShuffled(__instance);
        }
    }

    @SpirePatch(clz = CardGroup.class, method = "removeCard", paramtypez = {AbstractCard.class})
    public static class EternalBlockRemoveCard {
        @SpirePrefixPatch
        public static SpireReturn<Void> Prefix(CardGroup __instance, AbstractCard c) {
            if (__instance != null && __instance.type == CardGroup.CardGroupType.MASTER_DECK
                    && c != null && TezcataraEmberEnchant.hasEternal(c)) {
                return SpireReturn.Return();
            }
            return SpireReturn.Continue();
        }
    }

    @SpirePatch(clz = CardGroup.class, method = "removeCard", paramtypez = {String.class})
    public static class EternalBlockRemoveCardById {
        @SpirePrefixPatch
        public static SpireReturn<Boolean> Prefix(CardGroup __instance, String targetID) {
            if (__instance != null && __instance.type == CardGroup.CardGroupType.MASTER_DECK && targetID != null) {
                for (AbstractCard c : __instance.group) {
                    if (c != null && targetID.equals(c.cardID) && TezcataraEmberEnchant.hasEternal(c)) {
                        return SpireReturn.Return(false);
                    }
                }
            }
            return SpireReturn.Continue();
        }
    }

    @SpirePatch(clz = AbstractDungeon.class, method = "transformCard",
            paramtypez = {AbstractCard.class, boolean.class, Random.class})
    public static class EternalBlockTransform {
        @SpirePrefixPatch
        public static SpireReturn<Void> Prefix(AbstractCard c, boolean autoUpgrade, Random rng) {
            if (c != null && TezcataraEmberEnchant.hasEternal(c)) {
                AbstractDungeon.transformedCard = c;
                return SpireReturn.Return();
            }
            return SpireReturn.Continue();
        }
    }

    @SpirePatch(clz = AbstractDungeon.class, method = "srcTransformCard", paramtypez = {AbstractCard.class})
    public static class EternalBlockSrcTransform {
        @SpirePrefixPatch
        public static SpireReturn<Void> Prefix(AbstractCard c) {
            if (c != null && TezcataraEmberEnchant.hasEternal(c)) {
                AbstractDungeon.transformedCard = c;
                return SpireReturn.Return();
            }
            return SpireReturn.Continue();
        }
    }
}
