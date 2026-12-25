package chiya.blackflash;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.ScreenShake;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.GameActionManager;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import java.lang.reflect.Field;

/** ModTheSpire 补丁集合。 */
public final class Patches {
    private Patches() {
    }

    @SpirePatch(clz = AbstractPlayer.class, method = "useCard")
    public static class UseCardPatch {
        public static void Prefix(AbstractPlayer __instance, AbstractCard c, AbstractMonster monster, int energyOnUse) {
            if (__instance != null && __instance == AbstractDungeon.player) {
                BlackFlashState.onUseCardStart(c);
            }
        }

        public static void Postfix(AbstractPlayer __instance, AbstractCard c, AbstractMonster monster, int energyOnUse) {
            if (__instance != null && __instance == AbstractDungeon.player) {
                BlackFlashState.onUseCardEnd();
            }
        }
    }

    @SpirePatch(clz = AbstractMonster.class, method = "damage")
    public static class MonsterDamagePatch {
        public static void Prefix(AbstractMonster __instance, DamageInfo info) {
            BlackFlashState.beforeEnemyDamage(__instance, info);
        }

        public static void Postfix(AbstractMonster __instance, DamageInfo info) {
            BlackFlashState.afterEnemyDamage(__instance, info);
        }
    }

    @SpirePatch(clz = AbstractPlayer.class, method = "damage")
    public static class PlayerDamagePatch {
        public static void Prefix(AbstractPlayer __instance, DamageInfo info) {
            if (info == null || !(info.owner instanceof AbstractMonster)) {
                return;
            }
            AbstractMonster m = (AbstractMonster) info.owner;
            if (!EnemyFlash.isCharged(m) || info.type != DamageInfo.DamageType.NORMAL) {
                return;
            }
            boolean already = false;
            int baseIntent = m.getIntentBaseDmg();
            if (baseIntent > 0) {
                int amp = Balance.active.amplify(baseIntent);
                if (amp != baseIntent && info.base == amp) {
                    already = true;
                }
            }
            if (!already) {
                info.output = Balance.active.amplify(info.output);
            }
            EnemyFlash.onEnemyHitPlayer(m, __instance);
        }
    }

    @SpirePatch(clz = AbstractMonster.class, method = "calculateDamage")
    public static class MonsterIntentDamagePatch {
        private static Field intentDmgField;

        public static void Postfix(AbstractMonster __instance) {
            if (__instance == null || !EnemyFlash.marked(__instance)) {
                return;
            }
            try {
                if (intentDmgField == null) {
                    intentDmgField = AbstractMonster.class.getDeclaredField("intentDmg");
                    intentDmgField.setAccessible(true);
                }
                int raw = intentDmgField.getInt(__instance);
                if (raw > 0) {
                    intentDmgField.setInt(__instance, Balance.active.amplify(raw));
                }
            } catch (Throwable ignored) {
            }
        }
    }

    @SpirePatch(clz = GameActionManager.class, method = "addToBottom")
    public static class AddToBottomPatch {
        public static void Prefix(GameActionManager __instance, AbstractGameAction action) {
            BlackFlashState.tagAction(action);
        }
    }

    @SpirePatch(clz = GameActionManager.class, method = "addToTop")
    public static class AddToTopPatch {
        public static void Prefix(GameActionManager __instance, AbstractGameAction action) {
            BlackFlashState.tagAction(action);
        }
    }

    @SpirePatch(clz = AbstractMonster.class, method = "rollMove")
    public static class RollMovePatch {
        public static SpireReturn<Void> Prefix(AbstractMonster __instance) {
            if (__instance != null && __instance.hasPower(BlackFlashStunPower.POWER_ID)) {
                return SpireReturn.Return(null);
            }
            return SpireReturn.Continue();
        }
    }

    /** 黑闪抖动期间，即使游戏设置里关闭了屏幕震动也临时启用（由本 mod 的「抖动」开关控制）。 */
    @SpirePatch(clz = ScreenShake.class, method = "update", paramtypez = {FitViewport.class})
    public static class BlackFlashScreenShakePatch {
        private static boolean restoreDisabled = false;

        @SpirePrefixPatch
        public static void Prefix() {
            restoreDisabled = false;
            if (!Settings.SCREEN_SHAKE && BlackFlashVfx.forcedShakeActive()) {
                Settings.SCREEN_SHAKE = true;
                restoreDisabled = true;
            }
        }

        @SpirePostfixPatch
        public static void Postfix() {
            if (restoreDisabled) {
                Settings.SCREEN_SHAKE = false;
                restoreDisabled = false;
            }
        }
    }
}
