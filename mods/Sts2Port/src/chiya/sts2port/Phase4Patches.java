package chiya.sts2port;

import basemod.ReflectionHacks;
import chiya.sts2port.card.DowsingCard;
import chiya.sts2port.card.GuiltyCard;
import chiya.sts2port.power.SpeedsterPower;
import chiya.sts2port.power.StunnedPower;
import chiya.sts2port.relic.*;
import chiya.sts2port.ui.CookCampfireOption;
import chiya.sts2port.ui.PaelsWingSacrificeButton;
import chiya.sts2port.vfx.Sts2FinishCampfireEffect;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.actions.GameActionManager;
import com.megacrit.cardcrawl.actions.common.DrawCardAction;
import com.megacrit.cardcrawl.actions.common.EmptyDeckShuffleAction;
import com.megacrit.cardcrawl.actions.common.ShuffleAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.cards.CardQueueItem;
import com.megacrit.cardcrawl.cards.SoulGroup;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.map.MapEdge;
import com.megacrit.cardcrawl.map.MapRoomNode;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rewards.RewardItem;
import com.megacrit.cardcrawl.rewards.chests.AbstractChest;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.rooms.CampfireUI;
import com.megacrit.cardcrawl.rooms.MonsterRoom;
import com.megacrit.cardcrawl.rooms.MonsterRoomBoss;
import com.megacrit.cardcrawl.rooms.MonsterRoomElite;
import com.megacrit.cardcrawl.rooms.RestRoom;
import com.megacrit.cardcrawl.rooms.ShopRoom;
import com.megacrit.cardcrawl.saveAndContinue.SaveFile;
import com.megacrit.cardcrawl.screens.CardRewardScreen;
import com.megacrit.cardcrawl.ui.buttons.PeekButton;
import com.megacrit.cardcrawl.ui.buttons.SingingBowlButton;
import com.megacrit.cardcrawl.ui.campfire.RestOption;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.WeakHashMap;

/** 阶段4 遗物与配套卡牌的公共补丁。 */
public class Phase4Patches {

    // ---------------- 抽牌数量修正（阶段4抽牌类遗物） ----------------

    @SpirePatch(clz = AbstractPlayer.class, method = "applyStartOfCombatPreDrawLogic")
    public static class CombatStartDrawOnPatch {
        @SpirePrefixPatch
        public static void Prefix() {
            DrawAmountPatch.inCombatStartDraw = true;
        }
    }

    @SpirePatch(clz = AbstractPlayer.class, method = "applyStartOfCombatLogic")
    public static class CombatStartDrawOffPatch {
        @SpirePrefixPatch
        public static void Prefix() {
            DrawAmountPatch.inCombatStartDraw = false;
        }
    }

    @SpirePatch(clz = DrawCardAction.class, method = SpirePatch.CONSTRUCTOR,
            paramtypez = {AbstractCreature.class, int.class, boolean.class})
    public static class DrawAmountPatch {
        public static boolean inCombatStartDraw = false;
        /** 回合开始整手抽牌对应的 DrawCardAction（速行者据此排除整手抽牌）。 */
        public static final Set<DrawCardAction> HAND_DRAW_ACTIONS =
                Collections.newSetFromMap(new WeakHashMap<DrawCardAction, Boolean>());

        @SpirePostfixPatch
        public static void Postfix(DrawCardAction __instance, AbstractCreature source, int amount, boolean endTurnDraw) {
            if (AbstractDungeon.player == null || AbstractDungeon.getCurrRoom() == null
                    || AbstractDungeon.getCurrRoom().phase != AbstractRoom.RoomPhase.COMBAT) {
                return;
            }
            AbstractPlayer p = AbstractDungeon.player;
            boolean turnStart = endTurnDraw;
            boolean combatStart = !endTurnDraw && inCombatStartDraw && source == p;
            if (turnStart || combatStart) {
                HAND_DRAW_ACTIONS.add(__instance);
            }
            if (!turnStart && !combatStart) {
                if (p.hasRelic(FiddleRelic.ID) && !AbstractDungeon.actionManager.turnHasEnded
                        && (source == p || source == null)) {
                    AbstractRelic r = p.getRelic(FiddleRelic.ID);
                    if (r != null) {
                        r.flash();
                    }
                    __instance.amount = 0;
                }
                return;
            }
            int delta = 0;
            if (p.hasRelic(PaelsBloodRelic.ID)) {
                delta += 1;
            }
            if (p.hasRelic(FiddleRelic.ID)) {
                delta += 2;
            }
            if (p.hasRelic(RingOfTheDrakeRelic.ID) && GameActionManager.turn <= 3) {
                delta += 2;
            }
            if (p.hasRelic(BigMushroomRelic.ID) && GameActionManager.turn <= 1) {
                delta -= 2;
            }
            if (p.hasRelic(PollinousCoreRelic.ID)) {
                AbstractRelic r = p.getRelic(PollinousCoreRelic.ID);
                if (r instanceof PollinousCoreRelic) {
                    delta += ((PollinousCoreRelic) r).onHandDraw();
                }
            }
            if (delta != 0) {
                __instance.amount = Math.max(0, __instance.amount + delta);
            }
        }
    }

    @SpirePatch(clz = DrawCardAction.class, method = "update")
    public static class HandDrawFlagPatch {
        @SpirePrefixPatch
        public static void Prefix(DrawCardAction __instance) {
            SpeedsterPower.inHandDraw = DrawAmountPatch.HAND_DRAW_ACTIONS.contains(__instance);
        }

        @SpirePostfixPatch
        public static void Postfix(DrawCardAction __instance) {
            SpeedsterPower.inHandDraw = false;
        }
    }

    // ---------------- 骨茶：初始手牌逐张升级 ----------------

    @SpirePatch(clz = AbstractCard.class, method = "triggerWhenDrawn")
    public static class BoneTeaDrawPatch {
        @SpirePostfixPatch
        public static void Postfix(AbstractCard __instance) {
            if (AbstractDungeon.player != null && AbstractDungeon.getCurrRoom() != null
                    && AbstractDungeon.getCurrRoom().phase == AbstractRoom.RoomPhase.COMBAT) {
                BoneTeaRelic.onCardDrawn(__instance);
            }
        }
    }

    // ---------------- 艳丽围巾：第 5 张牌免费 ----------------

    @SpirePatch(clz = AbstractCard.class, method = "freeToPlay")
    public static class BrilliantScarfFreePatch {
        @SpirePrefixPatch
        public static SpireReturn<Boolean> Prefix(AbstractCard __instance) {
            if (BrilliantScarfRelic.isFifthCardFree(__instance)) {
                return SpireReturn.Return(Boolean.TRUE);
            }
            return SpireReturn.Continue();
        }
    }

    // ---------------- 带刺手甲：能力牌费用 +1 ----------------

    @SpirePatch(clz = AbstractCard.class, method = "hasEnoughEnergy")
    public static class SpikedGauntletsEnergyPatch {
        @SpirePostfixPatch
        public static boolean Postfix(boolean __result, AbstractCard __instance) {
            if (!__result) {
                return false;
            }
            if (SpikedGauntletsRelic.appliesExtraCost(__instance) && !__instance.freeToPlay() && !__instance.isInAutoplay) {
                if (EnergyPanel.totalCount < __instance.costForTurn + 1) {
                    __instance.cantUseMessage = AbstractCard.TEXT[11];
                    return false;
                }
            }
            return true;
        }
    }

    @SpirePatch(clz = AbstractPlayer.class, method = "useCard",
            paramtypez = {AbstractCard.class, AbstractMonster.class, int.class})
    public static class SpikedGauntletsUsePatch {
        @SpirePrefixPatch
        public static void Prefix(AbstractPlayer __instance, AbstractCard c, AbstractMonster monster, int energyOnUse) {
            if (c != null && SpikedGauntletsRelic.appliesExtraCost(c) && !c.freeToPlay() && !c.isInAutoplay) {
                __instance.energy.use(1);
            }
        }
    }

    // ---------------- 佩尔的士兵：格挡翻倍并休眠 ----------------

    @SpirePatch(clz = AbstractCard.class, method = "applyPowersToBlock")
    public static class PaelsLegionBlockPatch {
        @SpirePostfixPatch
        public static void Postfix(AbstractCard __instance) {
            if (PaelsLegionRelic.shouldDouble(__instance)) {
                __instance.block *= 2;
                __instance.isBlockModified = true;
            }
        }
    }

    @SpirePatch(clz = AbstractPlayer.class, method = "useCard",
            paramtypez = {AbstractCard.class, AbstractMonster.class, int.class})
    public static class PaelsLegionUsePatch {
        @SpirePostfixPatch
        public static void Postfix(AbstractPlayer __instance, AbstractCard c, AbstractMonster monster, int energyOnUse) {
            if (c != null) {
                PaelsLegionRelic.markIfTriggered(c);
            }
        }
    }

    // ---------------- 投斧 & 历史课：出牌记录 ----------------

    @SpirePatch(clz = AbstractPlayer.class, method = "useCard",
            paramtypez = {AbstractCard.class, AbstractMonster.class, int.class})
    public static class UseCardPhase4Patch {
        @SpirePostfixPatch
        public static void Postfix(AbstractPlayer __instance, AbstractCard c, AbstractMonster monster, int energyOnUse) {
            if (c == null) {
                return;
            }
            HistoryCourseRelic.recordAttack(c);
            if (ThrowingAxeRelic.tryTrigger(__instance) && !c.purgeOnUse) {
                AbstractCard tmp = c.makeSameInstanceOf();
                __instance.limbo.addToBottom(tmp);
                tmp.current_x = c.current_x;
                tmp.current_y = c.current_y;
                tmp.target_x = Settings.WIDTH / 2.0f - 300.0f * Settings.scale;
                tmp.target_y = Settings.HEIGHT / 2.0f;
                if (monster != null) {
                    tmp.calculateCardDamage(monster);
                }
                tmp.purgeOnUse = true;
                tmp.freeToPlayOnce = true;
                AbstractDungeon.actionManager.addCardQueueItem(
                        new CardQueueItem(tmp, monster, energyOnUse, true, true), true);
            }
        }
    }

    // ---------------- 休息处：石炉加湿器 / 烹饪 ----------------

    @SpirePatch(clz = RestOption.class, method = "useOption")
    public static class StoneHumidifierRestPatch {
        @SpirePostfixPatch
        public static void Postfix() {
            StoneHumidifierRelic.onRestSiteRest();
        }
    }

    @SpirePatch(clz = RestRoom.class, method = "update")
    public static class CookRestRoomPatch {
        @SpirePostfixPatch
        public static void Postfix(RestRoom __instance) {
            if (!CookCampfireOption.pendingCook) {
                return;
            }
            if (AbstractDungeon.screen == AbstractDungeon.CurrentScreen.GRID) {
                return;
            }
            CookCampfireOption.pendingCook = false;
            ArrayList<AbstractCard> selected = new ArrayList<AbstractCard>(AbstractDungeon.gridSelectScreen.selectedCards);
            AbstractDungeon.gridSelectScreen.selectedCards.clear();
            if (selected.size() >= 2) {
                for (AbstractCard c : selected) {
                    if (AbstractDungeon.player != null) {
                        AbstractDungeon.player.masterDeck.removeCard(c);
                    }
                }
                Sts2RelicUtil.gainMaxHp(5);
                if (AbstractDungeon.player != null) {
                    AbstractRelic r = AbstractDungeon.player.getRelic(MeatCleaverRelic.ID);
                    if (r != null) {
                        r.flash();
                    }
                }
                AbstractDungeon.effectList.add(new Sts2FinishCampfireEffect());
            } else {
                __instance.phase = AbstractRoom.RoomPhase.INCOMPLETE;
                if (__instance.campfireUI != null) {
                    __instance.campfireUI.somethingSelected = false;
                    CampfireUI.hidden = false;
                    ReflectionHacks.setPrivate(__instance.campfireUI, CampfireUI.class, "hideStuffTimer", 0.5f);
                }
            }
        }
    }

    // ---------------- 愧疚：战斗胜利后计数移除 ----------------

    @SpirePatch(clz = AbstractPlayer.class, method = "onVictory")
    public static class GuiltyVictoryPatch {
        @SpirePostfixPatch
        public static void Postfix() {
            GuiltyCard.onCombatVictory();
        }
    }

    // ---------------- 探寻：进入 ? 房间计数 ----------------

    @SpirePatch(clz = AbstractDungeon.class, method = "nextRoomTransition", paramtypez = {SaveFile.class})
    public static class DowsingRoomPatch {
        @SpirePostfixPatch
        public static void Postfix() {
            if (AbstractDungeon.player == null || AbstractDungeon.currMapNode == null
                    || AbstractDungeon.getCurrRoom() == null) {
                return;
            }
            if ("?".equals(AbstractDungeon.currMapNode.getRoomSymbol(true))) {
                DowsingCard.onEnterUnknownRoom();
            }
        }
    }

    // ---------------- 宾邦：获得卡牌时额外复制一张 ----------------

    @SpirePatch(clz = SoulGroup.class, method = "obtain", paramtypez = {AbstractCard.class, boolean.class})
    public static class BingBongObtainPatch {
        @SpirePostfixPatch
        public static void Postfix(SoulGroup __instance, AbstractCard card, boolean obtainCard) {
            if (!obtainCard || card == null || AbstractDungeon.player == null
                    || !AbstractDungeon.player.hasRelic(BingBongRelic.ID)) {
                return;
            }
            AbstractCard copy = card.makeStatEquivalentCopy();
            AbstractDungeon.player.masterDeck.addToTop(copy);
            AbstractRelic r = AbstractDungeon.player.getRelic(BingBongRelic.ID);
            if (r != null) {
                r.flash();
            }
        }
    }

    // ---------------- 熔岩石 / 旺购神秘券：战斗奖励追加 ----------------

    @SpirePatch(clz = MonsterRoom.class, method = "dropReward")
    public static class Phase4DropRewardPatch {
        @SpirePostfixPatch
        public static void Postfix(MonsterRoom __instance) {
            if (__instance instanceof MonsterRoomBoss) {
                LavaRockRelic.onBossDropReward((MonsterRoomBoss) __instance);
            } else {
                WongosMysteryTicketRelic.onCombatDropReward(__instance);
            }
        }
    }

    @SpirePatch(clz = MonsterRoomElite.class, method = "dropReward")
    public static class Phase4EliteDropRewardPatch {
        @SpirePostfixPatch
        public static void Postfix(MonsterRoomElite __instance) {
            WongosMysteryTicketRelic.onCombatDropReward(__instance);
        }
    }

    // ---------------- 白银熔炉：第一个宝箱为空 ----------------

    @SpirePatch(clz = AbstractChest.class, method = "open", paramtypez = {boolean.class})
    public static class SilverCrucibleChestPatch {
        @SpirePrefixPatch
        public static SpireReturn<Void> Prefix(AbstractChest __instance, boolean bossChest) {
            if (SilverCrucibleRelic.shouldEmptyChest(bossChest)) {
                __instance.isOpen = true;
                return SpireReturn.Return(null);
            }
            return SpireReturn.Continue();
        }
    }

    // ---------------- 棱彩宝石：卡牌奖励包含其他颜色 ----------------

    @SpirePatch(clz = AbstractDungeon.class, method = "getRewardCards")
    public static class PrismaticGemRewardPatch {
        @SpirePostfixPatch
        public static ArrayList<AbstractCard> Postfix(ArrayList<AbstractCard> __result) {
            if (AbstractDungeon.player == null || __result == null
                    || !AbstractDungeon.player.hasRelic(PrismaticGemRelic.ID)) {
                return __result;
            }
            HashSet<String> used = new HashSet<String>();
            for (int i = 0; i < __result.size(); i++) {
                AbstractCard old = __result.get(i);
                if (old == null) {
                    continue;
                }
                AbstractCard.CardRarity rarity = old.rarity;
                if (rarity != AbstractCard.CardRarity.COMMON && rarity != AbstractCard.CardRarity.UNCOMMON
                        && rarity != AbstractCard.CardRarity.RARE) {
                    continue;
                }
                AbstractCard c = Sts2RelicUtil.anyColorCard(rarity, used);
                if (c != null) {
                    __result.set(i, c);
                }
            }
            return __result;
        }
    }

    // ---------------- 大～抱抱：洗牌时加入煤灰 ----------------

    @SpirePatch(clz = EmptyDeckShuffleAction.class, method = "update")
    public static class BiiigHugEmptyShufflePatch {
        private static EmptyDeckShuffleAction last = null;

        @SpirePostfixPatch
        public static void Postfix(EmptyDeckShuffleAction __instance) {
            if (__instance.isDone && last != __instance) {
                last = __instance;
                BiiigHugRelic.onDrawPileShuffle();
            }
        }
    }

    @SpirePatch(clz = ShuffleAction.class, method = "update")
    public static class BiiigHugShufflePatch {
        @SpirePostfixPatch
        public static void Postfix(ShuffleAction __instance) {
            if (!__instance.isDone) {
                return;
            }
            CardGroup g = ReflectionHacks.getPrivate(__instance, ShuffleAction.class, "group");
            if (g != null && AbstractDungeon.player != null && g == AbstractDungeon.player.drawPile) {
                BiiigHugRelic.onDrawPileShuffle();
            }
        }
    }

    // ---------------- 佩尔之眼：空过回合额外回合 ----------------

    @SpirePatch(clz = AbstractRoom.class, method = "endTurn")
    public static class PaelsEyeEndTurnPatch {
        @SpirePrefixPatch
        public static void Prefix(AbstractRoom __instance) {
            if (AbstractDungeon.player != null) {
                PaelsEyeRelic.onPlayerEndTurn(AbstractDungeon.player);
            }
        }
    }

    // ---------------- 佩尔之翼：卡牌奖励界面的「献祭」按钮 ----------------

    /** 打开真实卡牌奖励界面（战斗奖励/捕梦网等经 open 打开）时，拥有佩尔之翼则显示「献祭」按钮。 */
    @SpirePatch(clz = CardRewardScreen.class, method = "open",
            paramtypez = {ArrayList.class, RewardItem.class, String.class})
    public static class PaelsWingOpenPatch {
        @SpirePostfixPatch
        public static void Postfix() {
            PaelsWingSacrificeButton.onCardRewardOpened();
        }
    }

    /** 发现/三选一/起草等非卡牌奖励界面不显示献祭按钮。 */
    @SpirePatch(clz = CardRewardScreen.class, method = "customCombatOpen",
            paramtypez = {ArrayList.class, String.class, boolean.class})
    public static class PaelsWingCustomOpenPatch {
        @SpirePostfixPatch
        public static void Postfix() {
            PaelsWingSacrificeButton.deactivate();
        }
    }

    @SpirePatch(clz = CardRewardScreen.class, method = "chooseOneOpen", paramtypez = {ArrayList.class})
    public static class PaelsWingChooseOneOpenPatch {
        @SpirePostfixPatch
        public static void Postfix() {
            PaelsWingSacrificeButton.deactivate();
        }
    }

    @SpirePatch(clz = CardRewardScreen.class, method = "draftOpen", paramtypez = {})
    public static class PaelsWingDraftOpenPatch {
        @SpirePostfixPatch
        public static void Postfix() {
            PaelsWingSacrificeButton.deactivate();
        }
    }

    @SpirePatch(clz = CardRewardScreen.class, method = "discoveryOpen", paramtypez = {})
    public static class PaelsWingDiscoveryOpenPatch {
        @SpirePostfixPatch
        public static void Postfix() {
            PaelsWingSacrificeButton.deactivate();
        }
    }

    /** 卡牌奖励界面每帧更新献祭按钮；界面已关闭（选牌/跳过/颂钵/献祭）时收起按钮。 */
    @SpirePatch(clz = CardRewardScreen.class, method = "update")
    public static class PaelsWingButtonUpdatePatch {
        @SpirePostfixPatch
        public static void Postfix() {
            if (AbstractDungeon.screen != AbstractDungeon.CurrentScreen.CARD_REWARD) {
                PaelsWingSacrificeButton.deactivate();
                return;
            }
            if (PeekButton.isPeeking || AbstractDungeon.ftue != null) {
                return;
            }
            PaelsWingSacrificeButton.get().update();
        }
    }

    /** 渲染献祭按钮（与跳过/颂钵按钮同一排）。 */
    @SpirePatch(clz = CardRewardScreen.class, method = "render", paramtypez = {SpriteBatch.class})
    public static class PaelsWingButtonRenderPatch {
        @SpirePostfixPatch
        public static void Postfix(CardRewardScreen __instance, SpriteBatch sb) {
            if (AbstractDungeon.ftue != null) {
                return;
            }
            PaelsWingSacrificeButton.get().render(sb);
        }
    }

    /** 颂钵：把卡牌奖励转为 +2 最大生命值时同样消耗了该卡牌奖励，计入佩尔之翼的献祭（含捕梦网奖励）。 */
    @SpirePatch(clz = SingingBowlButton.class, method = "onClick")
    public static class PaelsWingBowlPatch {
        @SpirePostfixPatch
        public static void Postfix() {
            if (AbstractDungeon.screen != AbstractDungeon.CurrentScreen.CARD_REWARD
                    || AbstractDungeon.cardRewardScreen == null) {
                return;
            }
            PaelsWingRelic.onCardRewardSkipped("bowl");
        }
    }

    // ---------------- 黄金罗盘：替换地图 ----------------

    @SpirePatch(clz = AbstractDungeon.class, method = "generateMap")
    public static class GoldenCompassMapPatch {
        @SpirePostfixPatch
        public static void Postfix() {
            if (GoldenCompassRelic.consumePending()) {
                GoldenCompassRelic.replaceMap();
            }
        }
    }

    // ---------------- 领主阳伞：商店免费拿光 ----------------

    @SpirePatch(clz = ShopRoom.class, method = "onPlayerEntry")
    public static class LordsParasolShopPatch {
        @SpirePostfixPatch
        public static void Postfix() {
            LordsParasolRelic.buyEverything();
        }
    }

    // ---------------- 羽翼之靴：无视路线 ----------------

    @SpirePatch(clz = MapRoomNode.class, method = "wingedIsConnectedTo")
    public static class WingedBootsConnectPatch {
        @SpirePostfixPatch
        public static boolean Postfix(boolean __result, MapRoomNode __instance, MapRoomNode node) {
            if (__result) {
                return true;
            }
            if (node == null || !WingedBootsRelic.hasFreeTravel(AbstractDungeon.player)) {
                return false;
            }
            for (MapEdge e : __instance.getEdges()) {
                if (e != null && e.dstY == node.y) {
                    return true;
                }
            }
            return false;
        }
    }

    @SpirePatch(clz = MapRoomNode.class, method = "update")
    public static class WingedBootsUsePatch {
        private static boolean clickedBefore = false;
        private static boolean normalConn = true;

        @SpirePrefixPatch
        public static void Prefix(MapRoomNode __instance) {
            clickedBefore = false;
            normalConn = true;
            if (AbstractDungeon.screen == AbstractDungeon.CurrentScreen.MAP
                    && AbstractDungeon.dungeonMapScreen != null
                    && AbstractDungeon.dungeonMapScreen.clicked
                    && AbstractDungeon.getCurrMapNode() != null) {
                clickedBefore = true;
                normalConn = AbstractDungeon.getCurrMapNode().isConnectedTo(__instance);
            }
        }

        @SpirePostfixPatch
        public static void Postfix(MapRoomNode __instance) {
            if (!clickedBefore) {
                return;
            }
            clickedBefore = false;
            if (AbstractDungeon.dungeonMapScreen == null || AbstractDungeon.dungeonMapScreen.clicked) {
                return;
            }
            if (!normalConn && WingedBootsRelic.hasFreeTravel(AbstractDungeon.player)) {
                WingedBootsRelic.useFreeTravel(AbstractDungeon.player);
            }
        }
    }

    // ---------------- 击晕：跳过怪物下一次行动 ----------------

    @SpirePatch(clz = GameActionManager.class, method = "getNextAction")
    public static class StunSkipTurnPatch {
        public static javassist.expr.ExprEditor Instrument() {
            return new javassist.expr.ExprEditor() {
                @Override
                public void edit(javassist.expr.MethodCall m) throws javassist.CannotCompileException {
                    if (m.getClassName().equals("com.megacrit.cardcrawl.monsters.AbstractMonster")
                            && m.getMethodName().equals("takeTurn")) {
                        m.replace("if (!m.hasPower(\"Sts2Port:Stunned\")) { $_ = $proceed($$); }");
                    }
                }
            };
        }
    }

    @SpirePatch(clz = AbstractMonster.class, method = "rollMove")
    public static class StunRollMovePatch {
        @SpirePrefixPatch
        public static SpireReturn<Void> Prefix(AbstractMonster __instance) {
            if (__instance.hasPower(StunnedPower.POWER_ID)) {
                return SpireReturn.Return(null);
            }
            return SpireReturn.Continue();
        }
    }
}
