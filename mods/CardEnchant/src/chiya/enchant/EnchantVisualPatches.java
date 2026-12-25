package chiya.enchant;

import basemod.ReflectionHacks;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.screens.SingleCardViewPopup;

/** 附魔卡面视觉补丁：标题紫色（尖塔2 #EE82EE，升级时上方保留绿色）与左侧附魔页签图标。 */
public class EnchantVisualPatches {

    @SpirePatch(clz = AbstractCard.class, method = "renderTitle")
    public static class EnchantedTitlePatch {
        @SpirePrefixPatch
        public static SpireReturn<Void> Prefix(AbstractCard __instance, SpriteBatch sb) {
            if (EnchantVisuals.renderEnchantedTitle(__instance, sb)) {
                return SpireReturn.Return(null);
            }
            return SpireReturn.Continue();
        }
    }

    /** 大图查看界面（SingleCardViewPopup）单独绘制标题，这里同步为附魔紫色（升级时上方绿色）。 */
    @SpirePatch(clz = SingleCardViewPopup.class, method = "renderTitle")
    public static class EnchantedSingleViewTitlePatch {
        @SpirePrefixPatch
        public static SpireReturn<Void> Prefix(SingleCardViewPopup __instance, SpriteBatch sb) {
            AbstractCard card = ReflectionHacks.getPrivate(__instance, SingleCardViewPopup.class, "card");
            if (card == null || card.isLocked || !card.isSeen || !EnchantVisuals.hasEnchantment(card)) {
                return SpireReturn.Continue();
            }
            EnchantVisuals.renderTitleAt(sb, FontHelper.SCP_cardTitleFont_small, card.name,
                    Settings.WIDTH / 2.0f, Settings.HEIGHT / 2.0f + 338.0f * Settings.scale,
                    0.0f, 0.0f, 0.0f, 1.0f, card.upgraded || SingleCardViewPopup.isViewingUpgrade);
            return SpireReturn.Return(null);
        }
    }

    @SpirePatch(clz = AbstractCard.class, method = "render", paramtypez = {SpriteBatch.class, boolean.class})
    public static class EnchantTabRenderPatch {
        @SpirePostfixPatch
        public static void Postfix(AbstractCard __instance, SpriteBatch sb, boolean selected) {
            EnchantVisuals.renderTab(__instance, sb);
        }
    }

    @SpirePatch(clz = AbstractCard.class, method = "renderInLibrary", paramtypez = {SpriteBatch.class})
    public static class EnchantTabLibraryPatch {
        @SpirePostfixPatch
        public static void Postfix(AbstractCard __instance, SpriteBatch sb) {
            EnchantVisuals.renderTab(__instance, sb);
        }
    }

    @SpirePatch(clz = AbstractCard.class, method = "renderWithSelections", paramtypez = {SpriteBatch.class})
    public static class EnchantTabSelectionPatch {
        @SpirePostfixPatch
        public static void Postfix(AbstractCard __instance, SpriteBatch sb) {
            EnchantVisuals.renderTab(__instance, sb);
        }
    }
}
