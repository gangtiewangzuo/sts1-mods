package chiya.enchant;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.random.Random;
import com.megacrit.cardcrawl.shop.ShopScreen;

import java.util.ArrayList;

/**
 * 附魔获取来源相关补丁：卡牌奖励、商店预览、转化保留附魔、先古卡排除出随机卡池。
 */
public class EnchantSourcePatches {
    private static void removeSpecialCards(ArrayList<AbstractCard> tmpPool) {
        if (tmpPool == null) {
            return;
        }
        for (int i = tmpPool.size() - 1; i >= 0; i--) {
            AbstractCard c = tmpPool.get(i);
            if (c != null && c.cardID != null && c.cardID.startsWith("CardEnchant:")
                    && c.rarity == AbstractCard.CardRarity.SPECIAL) {
                tmpPool.remove(i);
            }
        }
    }

    @SpirePatch(clz = CardLibrary.class, method = "addRedCards", paramtypez = {ArrayList.class})
    public static class ExcludeRedPoolPatch {
        @SpirePostfixPatch
        public static void Postfix(ArrayList<AbstractCard> tmpPool) {
            removeSpecialCards(tmpPool);
        }
    }

    @SpirePatch(clz = CardLibrary.class, method = "addGreenCards", paramtypez = {ArrayList.class})
    public static class ExcludeGreenPoolPatch {
        @SpirePostfixPatch
        public static void Postfix(ArrayList<AbstractCard> tmpPool) {
            removeSpecialCards(tmpPool);
        }
    }

    @SpirePatch(clz = CardLibrary.class, method = "addBlueCards", paramtypez = {ArrayList.class})
    public static class ExcludeBluePoolPatch {
        @SpirePostfixPatch
        public static void Postfix(ArrayList<AbstractCard> tmpPool) {
            removeSpecialCards(tmpPool);
        }
    }

    @SpirePatch(clz = CardLibrary.class, method = "addPurpleCards", paramtypez = {ArrayList.class})
    public static class ExcludePurplePoolPatch {
        @SpirePostfixPatch
        public static void Postfix(ArrayList<AbstractCard> tmpPool) {
            removeSpecialCards(tmpPool);
        }
    }

    @SpirePatch(clz = CardLibrary.class, method = "addColorlessCards", paramtypez = {ArrayList.class})
    public static class ExcludeColorlessPoolPatch {
        @SpirePostfixPatch
        public static void Postfix(ArrayList<AbstractCard> tmpPool) {
            removeSpecialCards(tmpPool);
        }
    }
    @SpirePatch(clz = AbstractDungeon.class, method = "getRewardCards")
    public static class RewardEnchantPatch {
        @SpirePostfixPatch
        public static ArrayList<AbstractCard> Postfix(ArrayList<AbstractCard> __result) {
            RewardEnchantHelper.applyToRewardCards(__result);
            return __result;
        }
    }

    @SpirePatch(clz = ShopScreen.class, method = "init", paramtypez = {ArrayList.class, ArrayList.class})
    public static class ShopEnchantPatch {
        @SpirePostfixPatch
        public static void Postfix(ShopScreen __instance, ArrayList<AbstractCard> coloredCards, ArrayList<AbstractCard> colorlessCards) {
            RewardEnchantHelper.applyToShopCards(coloredCards, colorlessCards);
        }
    }

    @SpirePatch(clz = AbstractDungeon.class, method = "transformCard",
            paramtypez = {AbstractCard.class, boolean.class, Random.class})
    public static class TransformPreserveEnchant {
        @SpirePostfixPatch
        public static void Postfix(AbstractCard c, boolean autoUpgrade, Random rng) {
            EnchantUtil.copyEnchantments(c, AbstractDungeon.transformedCard);
        }
    }

    @SpirePatch(clz = AbstractDungeon.class, method = "srcTransformCard", paramtypez = {AbstractCard.class})
    public static class SrcTransformPreserveEnchant {
        @SpirePostfixPatch
        public static void Postfix(AbstractCard c) {
            EnchantUtil.copyEnchantments(c, AbstractDungeon.transformedCard);
        }
    }
}
