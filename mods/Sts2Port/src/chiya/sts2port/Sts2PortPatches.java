package chiya.sts2port;

import basemod.ReflectionHacks;
import chiya.sts2port.card.HowlFromBeyondCard;
import chiya.sts2port.power.AccelerantPower;
import chiya.sts2port.power.CrueltyPower;
import chiya.sts2port.power.FanOfKnivesPower;
import chiya.sts2port.power.FreePowerPower;
import chiya.sts2port.power.FreeSkillPower;
import chiya.sts2port.power.PhantomBladesPower;
import chiya.sts2port.power.StampedePower;
import chiya.sts2port.power.StratagemPower;
import chiya.sts2port.power.ThunderPower;
import chiya.sts2port.power.TrackingPower;
import chiya.sts2port.relic.*;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.evacipated.cardcrawl.modthespire.lib.SpireField;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.EmptyDeckShuffleAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInDiscardAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInDiscardAndDeckAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInDrawPileAction;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.actions.common.ShuffleAction;
import com.megacrit.cardcrawl.actions.unique.PoisonLoseHpAction;
import com.megacrit.cardcrawl.actions.utility.NewQueueCardAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.cards.CardQueueItem;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.cards.tempCards.Shiv;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.orbs.AbstractOrb;
import com.megacrit.cardcrawl.orbs.EmptyOrbSlot;
import com.megacrit.cardcrawl.orbs.Lightning;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.PoisonPower;
import com.megacrit.cardcrawl.powers.StrengthPower;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rewards.RewardItem;
import com.megacrit.cardcrawl.rewards.RewardSave;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.saveAndContinue.SaveFile;
import com.megacrit.cardcrawl.rooms.CampfireUI;
import com.megacrit.cardcrawl.rooms.MonsterRoom;
import com.megacrit.cardcrawl.rooms.MonsterRoomElite;
import com.megacrit.cardcrawl.rooms.RestRoom;
import com.megacrit.cardcrawl.screens.CombatRewardScreen;
import com.megacrit.cardcrawl.screens.DungeonMapScreen;
import com.megacrit.cardcrawl.ui.buttons.ProceedButton;
import com.megacrit.cardcrawl.ui.campfire.AbstractCampfireOption;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;

import java.util.ArrayList;

/** 本 mod 的公共补丁：特殊卡排除出随机卡池、消耗追踪、奇巧/重放/统计、伤害修正、阶段3遗物等。 */
public class Sts2PortPatches {
    /** 当前正在结算 useCard 的卡牌（阶段3遗物判断用）。 */
    public static AbstractCard currentCard = null;
    /** 白星等额外奖励构造时，避免重复触发奖励类遗物。 */
    public static boolean suppressRewardHooks = false;

    private static void removeSpecialCards(ArrayList<AbstractCard> tmpPool) {
        if (tmpPool == null) {
            return;
        }
        for (int i = tmpPool.size() - 1; i >= 0; i--) {
            AbstractCard c = tmpPool.get(i);
            if (c != null && c.cardID != null && c.cardID.startsWith(Sts2PortMod.PREFIX)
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

    @SpirePatch(clz = AbstractCard.class, method = "triggerOnExhaust")
    public static class ExhaustTrackerPatch {
        @SpirePostfixPatch
        public static void Postfix(AbstractCard __instance) {
            if (AbstractDungeon.player != null && AbstractDungeon.getCurrRoom() != null
                    && AbstractDungeon.getCurrRoom().phase == AbstractRoom.RoomPhase.COMBAT) {
                ExhaustTracker.recordExhaust();
            }
        }
    }

    /** 奇巧：手牌中被弃时本回合免费打出；同时统计弃牌。 */
    @SpirePatch(clz = AbstractCard.class, method = "triggerOnManualDiscard")
    public static class ManualDiscardPatch {
        @SpirePostfixPatch
        public static void Postfix(AbstractCard __instance) {
            if (AbstractDungeon.player == null || AbstractDungeon.getCurrRoom() == null
                    || AbstractDungeon.getCurrRoom().phase != AbstractRoom.RoomPhase.COMBAT) {
                return;
            }
            CombatTracker.onDiscard(__instance);
            if (SlyHelper.isSly(__instance) && __instance.type != AbstractCard.CardType.CURSE) {
                if (AbstractDungeon.player.discardPile.group.remove(__instance)) {
                    __instance.freeToPlayOnce = true;
                    __instance.unhover();
                    __instance.current_x = __instance.target_x = Settings.WIDTH / 2.0f;
                    __instance.current_y = __instance.target_y = Settings.HEIGHT / 2.0f;
                    AbstractDungeon.player.limbo.addToBottom(__instance);
                    AbstractDungeon.actionManager.addToTop(new NewQueueCardAction(__instance, true, true, true));
                }
            }
        }
    }

    /** 抽牌统计。 */
    @SpirePatch(clz = AbstractCard.class, method = "triggerWhenDrawn")
    public static class DrawTrackerPatch {
        @SpirePostfixPatch
        public static void Postfix(AbstractCard __instance) {
            if (AbstractDungeon.player != null && AbstractDungeon.getCurrRoom() != null
                    && AbstractDungeon.getCurrRoom().phase == AbstractRoom.RoomPhase.COMBAT) {
                CombatTracker.onDraw(__instance);
                AbstractRelic bellows = AbstractDungeon.player.getRelic(BellowsRelic.ID);
                if (bellows instanceof BellowsRelic) {
                    ((BellowsRelic) bellows).onCardDrawn(__instance);
                }
            }
        }
    }

    /** 出牌统计与重放。 */
    @SpirePatch(clz = AbstractPlayer.class, method = "useCard",
            paramtypez = {AbstractCard.class, AbstractMonster.class, int.class})
    public static class UseCardPatch {
        @SpirePrefixPatch
        public static void Prefix(AbstractPlayer __instance, AbstractCard c, AbstractMonster monster, int energyOnUse) {
            currentCard = c;
        }

        @SpirePostfixPatch
        public static void Postfix(AbstractPlayer __instance, AbstractCard c, AbstractMonster monster, int energyOnUse) {
            if (c == null) {
                currentCard = null;
                return;
            }
            VambraceRelic.markIfTriggered(c);
            AbstractRelic lamp = __instance.getRelic(UnsettlingLampRelic.ID);
            if (lamp instanceof UnsettlingLampRelic) {
                ((UnsettlingLampRelic) lamp).finishCard();
            }
            currentCard = null;
            CombatTracker.onCardPlayed(c);
            int n = ReplayHelper.get(c);
            if (n > 0 && !c.purgeOnUse) {
                for (int i = 0; i < n; i++) {
                    AbstractCard tmp = c.makeSameInstanceOf();
                    __instance.limbo.addToBottom(tmp);
                    tmp.current_x = c.current_x;
                    tmp.current_y = c.current_y;
                    tmp.target_x = (float) Settings.WIDTH / 2.0f - 300.0f * Settings.scale;
                    tmp.target_y = (float) Settings.HEIGHT / 2.0f;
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
    }

    /** 能量消耗统计（核能钻击）。 */
    @SpirePatch(clz = EnergyPanel.class, method = "useEnergy", paramtypez = {int.class})
    public static class EnergyUsePatch {
        @SpirePostfixPatch
        public static void Postfix(int e) {
            CombatTracker.onEnergySpent(e);
        }
    }

    /** 玩家回合开始时重置回合内统计。 */
    @SpirePatch(clz = AbstractPlayer.class, method = "applyStartOfTurnCards")
    public static class TurnStartResetPatch {
        @SpirePostfixPatch
        public static void Postfix(AbstractPlayer __instance) {
            CombatTracker.resetTurn();
            SlyHelper.clearTemp();
        }
    }

    /** 玩家失去生命统计。 */
    @SpirePatch(clz = AbstractPlayer.class, method = "damage", paramtypez = {DamageInfo.class})
    public static class PlayerDamagePatch {
        private static int hpBefore;

        @SpirePrefixPatch
        public static void Prefix(AbstractPlayer __instance, DamageInfo info) {
            hpBefore = __instance.currentHealth;
            if (info != null && info.output > 0) {
                AbstractRelic br = __instance.getRelic(BeatingRemnantRelic.ID);
                if (br instanceof BeatingRemnantRelic) {
                    int remaining = 20 - ((BeatingRemnantRelic) br).getDamageThisTurn();
                    if (remaining < 0) {
                        remaining = 0;
                    }
                    int orig = info.output;
                    if (info.type == DamageInfo.DamageType.HP_LOSS) {
                        info.output = Math.min(info.output, remaining);
                    } else {
                        info.output = Math.min(info.output, __instance.currentBlock + remaining);
                    }
                    if (info.output < orig) {
                        br.flash();
                    }
                }
            }
        }

        @SpirePostfixPatch
        public static void Postfix(AbstractPlayer __instance, DamageInfo info) {
            int lost = hpBefore - __instance.currentHealth;
            if (lost > 0) {
                CombatTracker.onHpLost(lost);
                if (__instance.currentHealth > 0) {
                    AbstractRelic dt = __instance.getRelic(DemonTongueRelic.ID);
                    if (dt instanceof DemonTongueRelic) {
                        ((DemonTongueRelic) dt).onPlayerHpLost(lost);
                    }
                }
                AbstractRelic br = __instance.getRelic(BeatingRemnantRelic.ID);
                if (br instanceof BeatingRemnantRelic) {
                    ((BeatingRemnantRelic) br).addDamage(lost);
                }
                if (info != null && info.type != DamageInfo.DamageType.HP_LOSS) {
                    AbstractRelic ll = __instance.getRelic(LavaLampRelic.ID);
                    if (ll instanceof LavaLampRelic) {
                        ((LavaLampRelic) ll).onPlayerDamaged();
                    }
                }
            }
        }
    }

    /** 下一张技能/能力牌免费。 */
    @SpirePatch(clz = AbstractCard.class, method = "freeToPlay")
    public static class FreeCardPatch {
        @SpirePrefixPatch
        public static SpireReturn<Boolean> Prefix(AbstractCard __instance) {
            if (AbstractDungeon.player != null && AbstractDungeon.getCurrRoom() != null
                    && AbstractDungeon.getCurrRoom().phase == AbstractRoom.RoomPhase.COMBAT) {
                if (__instance.type == AbstractCard.CardType.SKILL && AbstractDungeon.player.hasPower(FreeSkillPower.POWER_ID)) {
                    return SpireReturn.Return(Boolean.TRUE);
                }
                if (__instance.type == AbstractCard.CardType.POWER && AbstractDungeon.player.hasPower(FreePowerPower.POWER_ID)) {
                    return SpireReturn.Return(Boolean.TRUE);
                }
            }
            return SpireReturn.Continue();
        }
    }

    /** 残酷 / 跟踪：对易伤 / 虚弱目标的伤害加成。 */
    @SpirePatch(clz = AbstractCard.class, method = "calculateCardDamage", paramtypez = {AbstractMonster.class})
    public static class DamageBonusPatch {
        @SpirePostfixPatch
        public static void Postfix(AbstractCard __instance, AbstractMonster mo) {
            if (AbstractDungeon.player == null || AbstractDungeon.getCurrRoom() == null) {
                return;
            }
            AbstractPower cruelty = AbstractDungeon.player.getPower(CrueltyPower.POWER_ID);
            AbstractPower tracking = AbstractDungeon.player.getPower(TrackingPower.POWER_ID);
            if (cruelty == null && tracking == null) {
                return;
            }
            Boolean multiObj = ReflectionHacks.getPrivate(__instance, AbstractCard.class, "isMultiDamage");
            boolean multi = multiObj != null && multiObj.booleanValue();
            if (!multi && mo != null) {
                if (cruelty != null && mo.hasPower("Vulnerable")) {
                    __instance.damage = (int) Math.floor(__instance.damage * (1.5f + cruelty.amount / 100.0f) / 1.5f);
                    __instance.isDamageModified = true;
                }
                if (tracking != null && mo.hasPower("Weak")) {
                    __instance.damage = (int) Math.floor(__instance.damage * (1.0f + tracking.amount / 100.0f));
                    __instance.isDamageModified = true;
                }
            } else if (multi) {
                ArrayList<AbstractMonster> ms = AbstractDungeon.getCurrRoom().monsters.monsters;
                for (int i = 0; i < ms.size() && i < __instance.multiDamage.length; i++) {
                    AbstractMonster m = ms.get(i);
                    if (m == null || m.isDying || m.isEscaping) {
                        continue;
                    }
                    float d = __instance.multiDamage[i];
                    if (cruelty != null && m.hasPower("Vulnerable")) {
                        d = d * (1.5f + cruelty.amount / 100.0f) / 1.5f;
                    }
                    if (tracking != null && m.hasPower("Weak")) {
                        d = d * (1.0f + tracking.amount / 100.0f);
                    }
                    __instance.multiDamage[i] = (int) Math.floor(d);
                    __instance.isDamageModified = true;
                }
                if (__instance.multiDamage.length > 0) {
                    __instance.damage = __instance.multiDamage[0];
                }
            }
        }
    }

    /** 触媒：中毒额外触发。 */
    @SpirePatch(clz = PoisonPower.class, method = "atStartOfTurn")
    public static class AccelerantPatch {
        @SpirePostfixPatch
        public static void Postfix(PoisonPower __instance) {
            if (__instance.owner == null) {
                return;
            }
            AbstractPower acc = __instance.owner.getPower(AccelerantPower.POWER_ID);
            if (acc == null) {
                return;
            }
            for (int i = 0; i < acc.amount; i++) {
                AbstractDungeon.actionManager.addToBottom(new PoisonLoseHpAction(__instance.owner,
                        AbstractDungeon.player, __instance.amount, com.megacrit.cardcrawl.actions.AbstractGameAction.AttackEffect.POISON));
            }
        }
    }

    /** 刀扇：小刀攻击所有敌人。 */
    @SpirePatch(clz = Shiv.class, method = "use", paramtypez = {AbstractPlayer.class, AbstractMonster.class})
    public static class FanOfKnivesShivPatch {
        @SpirePrefixPatch
        public static SpireReturn<Void> Prefix(Shiv __instance, AbstractPlayer p, AbstractMonster m) {
            if (p != null && p.hasPower(FanOfKnivesPower.POWER_ID)) {
                AbstractDungeon.actionManager.addToBottom(new com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction(p,
                        DamageInfo.createDamageMatrix(__instance.damage, true), __instance.damageTypeForTurn,
                        com.megacrit.cardcrawl.actions.AbstractGameAction.AttackEffect.SLASH_HORIZONTAL));
                return SpireReturn.Return(null);
            }
            return SpireReturn.Continue();
        }
    }

    /** 幻影之刃：新加入手牌的小刀获得保留。 */
    @SpirePatch(clz = CardGroup.class, method = "addToHand", paramtypez = {AbstractCard.class})
    public static class ShivRetainPatch {
        @SpirePostfixPatch
        public static void Postfix(CardGroup __instance, AbstractCard c) {
            if (c instanceof Shiv && AbstractDungeon.player != null
                    && AbstractDungeon.player.hasPower(PhantomBladesPower.POWER_ID)) {
                c.retain = true;
            }
        }
    }

    /** 状态牌生成通知：手牌。 */
    @SpirePatch(clz = MakeTempCardInHandAction.class, method = "update")
    public static class StatusGenHandPatch {
        @SpirePostfixPatch
        public static void Postfix(MakeTempCardInHandAction __instance) {
            if (__instance.isDone) {
                AbstractCard c = ReflectionHacks.getPrivate(__instance, MakeTempCardInHandAction.class, "c");
                if (c != null && c.type == AbstractCard.CardType.STATUS) {
                    int n = Math.max(1, __instance.amount);
                    for (int i = 0; i < n; i++) {
                        StatusTracker.onStatusGenerated(c);
                    }
                }
            }
        }
    }

    /** 状态牌生成通知：弃牌堆。 */
    @SpirePatch(clz = MakeTempCardInDiscardAction.class, method = "update")
    public static class StatusGenDiscardPatch {
        @SpirePostfixPatch
        public static void Postfix(MakeTempCardInDiscardAction __instance) {
            if (__instance.isDone) {
                AbstractCard c = ReflectionHacks.getPrivate(__instance, MakeTempCardInDiscardAction.class, "c");
                if (c != null && c.type == AbstractCard.CardType.STATUS) {
                    Integer n = ReflectionHacks.getPrivate(__instance, MakeTempCardInDiscardAction.class, "numCards");
                    int cnt = n == null ? 1 : Math.max(1, n.intValue());
                    for (int i = 0; i < cnt; i++) {
                        StatusTracker.onStatusGenerated(c);
                    }
                }
            }
        }
    }

    /** 状态牌生成通知：抽牌堆。 */
    @SpirePatch(clz = MakeTempCardInDrawPileAction.class, method = "update")
    public static class StatusGenDrawPatch {
        @SpirePostfixPatch
        public static void Postfix(MakeTempCardInDrawPileAction __instance) {
            if (__instance.isDone) {
                AbstractCard c = ReflectionHacks.getPrivate(__instance, MakeTempCardInDrawPileAction.class, "cardToMake");
                if (c != null && c.type == AbstractCard.CardType.STATUS) {
                    int n = Math.max(1, __instance.amount);
                    for (int i = 0; i < n; i++) {
                        StatusTracker.onStatusGenerated(c);
                    }
                }
            }
        }
    }

    /** 状态牌生成通知：弃牌堆+抽牌堆。 */
    @SpirePatch(clz = MakeTempCardInDiscardAndDeckAction.class, method = "update")
    public static class StatusGenDiscardDeckPatch {
        @SpirePostfixPatch
        public static void Postfix(MakeTempCardInDiscardAndDeckAction __instance) {
            if (__instance.isDone) {
                AbstractCard c = ReflectionHacks.getPrivate(__instance, MakeTempCardInDiscardAndDeckAction.class, "cardToMake");
                if (c != null && c.type == AbstractCard.CardType.STATUS) {
                    StatusTracker.onStatusGenerated(c);
                }
            }
        }
    }

    /** 野性：返回手牌后清理标记。 */
    @SpirePatch(clz = UseCardAction.class, method = "update")
    public static class ReturnToHandResetPatch {
        @SpirePostfixPatch
        public static void Postfix(UseCardAction __instance) {
            if (__instance.isDone) {
                AbstractCard c = ReflectionHacks.getPrivate(__instance, UseCardAction.class, "targetCard");
                if (c != null && c.returnToHand) {
                    c.returnToHand = false;
                }
            }
        }
    }

    /** 雷霆：激发闪电充能球。 */
    @SpirePatch(clz = AbstractPlayer.class, method = "evokeOrb")
    public static class EvokeOrbPatch {
        private static AbstractOrb orb;

        @SpirePrefixPatch
        public static void Prefix(AbstractPlayer __instance) {
            orb = null;
            if (!__instance.orbs.isEmpty() && !(__instance.orbs.get(0) instanceof EmptyOrbSlot)) {
                orb = __instance.orbs.get(0);
            }
        }

        @SpirePostfixPatch
        public static void Postfix(AbstractPlayer __instance) {
            if (orb instanceof Lightning) {
                ThunderPower.onLightningEvoked(__instance);
            }
            orb = null;
        }
    }

    /** 雷霆：不消耗充能球的激发。 */
    @SpirePatch(clz = AbstractPlayer.class, method = "evokeWithoutLosingOrb")
    public static class EvokeWithoutLosingOrbPatch {
        private static AbstractOrb orb;

        @SpirePrefixPatch
        public static void Prefix(AbstractPlayer __instance) {
            orb = null;
            if (!__instance.orbs.isEmpty() && !(__instance.orbs.get(0) instanceof EmptyOrbSlot)) {
                orb = __instance.orbs.get(0);
            }
        }

        @SpirePostfixPatch
        public static void Postfix(AbstractPlayer __instance) {
            if (orb instanceof Lightning) {
                ThunderPower.onLightningEvoked(__instance);
            }
            orb = null;
        }
    }

    /** 计策：洗牌触发。 */
    @SpirePatch(clz = EmptyDeckShuffleAction.class, method = "update")
    public static class EmptyShufflePatch {
        private static EmptyDeckShuffleAction lastNotified = null;

        @SpirePostfixPatch
        public static void Postfix(EmptyDeckShuffleAction __instance) {
            if (AbstractDungeon.player == null || lastNotified == __instance) {
                return;
            }
            lastNotified = __instance;
            AbstractPower p = AbstractDungeon.player.getPower(StratagemPower.POWER_ID);
            if (p instanceof StratagemPower) {
                ((StratagemPower) p).onShuffle();
            }
        }
    }

    @SpirePatch(clz = ShuffleAction.class, method = "update")
    public static class ShuffleActionPatch {
        @SpirePostfixPatch
        public static void Postfix(ShuffleAction __instance) {
            if (AbstractDungeon.player == null || !__instance.isDone) {
                return;
            }
            CardGroup g = ReflectionHacks.getPrivate(__instance, ShuffleAction.class, "group");
            if (g == AbstractDungeon.player.drawPile) {
                AbstractPower p = AbstractDungeon.player.getPower(StratagemPower.POWER_ID);
                if (p instanceof StratagemPower) {
                    ((StratagemPower) p).onShuffle();
                }
            }
        }
    }

    /** 惊逃与彼岸咆哮：回合结束时的自动打出。 */
    @SpirePatch(clz = AbstractRoom.class, method = "endTurn")
    public static class EndTurnAutoPlayPatch {
        @SpirePrefixPatch
        public static void Prefix(AbstractRoom __instance) {
            if (AbstractDungeon.player == null || __instance.phase != AbstractRoom.RoomPhase.COMBAT) {
                return;
            }
            AbstractRelic ps = AbstractDungeon.player.getRelic(ParryingShieldRelic.ID);
            if (ps instanceof ParryingShieldRelic) {
                ((ParryingShieldRelic) ps).onEndTurn();
            }
            AbstractRelic rb = AbstractDungeon.player.getRelic(RippleBasinRelic.ID);
            if (rb instanceof RippleBasinRelic) {
                ((RippleBasinRelic) rb).onEndTurn();
            }
            AbstractRelic sf = AbstractDungeon.player.getRelic(ScreamingFlagonRelic.ID);
            if (sf instanceof ScreamingFlagonRelic) {
                ((ScreamingFlagonRelic) sf).onEndTurn();
            }
            AbstractPower sp = AbstractDungeon.player.getPower(StampedePower.POWER_ID);
            if (sp instanceof StampedePower) {
                ((StampedePower) sp).playAtEndOfTurn();
            }
            ArrayList<AbstractCard> howls = new ArrayList<AbstractCard>();
            for (AbstractCard c : AbstractDungeon.player.exhaustPile.group) {
                if (c instanceof HowlFromBeyondCard) {
                    howls.add(c);
                }
            }
            for (AbstractCard c : howls) {
                AbstractDungeon.player.exhaustPile.group.remove(c);
                c.unhover();
                c.current_x = c.target_x = Settings.WIDTH / 2.0f;
                c.current_y = c.target_y = Settings.HEIGHT / 2.0f;
                AbstractDungeon.player.limbo.addToBottom(c);
                c.freeToPlayOnce = true;
                AbstractDungeon.player.useCard(c, null, 0);
            }
        }
    }

    /** 礼帽：金币获取 +25%。 */
    @SpirePatch(clz = AbstractPlayer.class, method = "gainGold", paramtypez = {int.class})
    public static class BowlerHatPatch {
        @SpirePrefixPatch
        public static SpireReturn<Void> Prefix(AbstractPlayer __instance, int amount) {
            if (BowlerHatRelic.tryHandleGainGold(__instance, amount)) {
                return SpireReturn.Return(null);
            }
            return SpireReturn.Continue();
        }
    }

    /** 紫水晶茄子：战斗金币奖励额外 +15。 */
    @SpirePatch(clz = AbstractRoom.class, method = "addGoldToRewards", paramtypez = {int.class})
    public static class AmethystAuberginePatch {
        private static boolean inPatch = false;

        @SpirePostfixPatch
        public static void Postfix(AbstractRoom __instance, int gold) {
            if (inPatch || !(__instance instanceof MonsterRoom)) {
                return;
            }
            if (AbstractDungeon.player == null || !AbstractDungeon.player.hasRelic(AmethystAubergineRelic.ID)) {
                return;
            }
            inPatch = true;
            try {
                boolean found = false;
                for (RewardItem ri : __instance.rewards) {
                    if (ri != null && ri.type == RewardItem.RewardType.GOLD) {
                        ri.incrementGold(15);
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    __instance.rewards.add(new RewardItem(15));
                }
            } finally {
                inPatch = false;
            }
            AbstractRelic r = AbstractDungeon.player.getRelic(AmethystAubergineRelic.ID);
            if (r != null) {
                r.flash();
            }
        }
    }

    /** 卡牌奖励生成后：脏地毯（加入无色牌）、耐久糖果（额外能力牌）、熔岩灯（无伤升级奖励）。 */
    @SpirePatch(clz = RewardItem.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {})
    public static class CardRewardItemPatch {
        @SpirePostfixPatch
        public static void Postfix(RewardItem __instance) {
            if (suppressRewardHooks || __instance == null || __instance.type != RewardItem.RewardType.CARD
                    || __instance.cards == null || __instance.cards.isEmpty()) {
                return;
            }
            if (AbstractDungeon.player == null || AbstractDungeon.getCurrRoom() == null) {
                return;
            }
            DingyRugRelic.applyToRewardCards(__instance);
            if (AbstractDungeon.getCurrRoom() instanceof MonsterRoom) {
                LastingCandyRelic.applyToReward(__instance);
                LavaLampRelic.applyToReward(__instance);
            }
            SilverCrucibleRelic.applyToReward(__instance);
        }
    }

    /** 白星：精英额外掉落一次稀有卡牌奖励。 */
    @SpirePatch(clz = MonsterRoomElite.class, method = "dropReward")
    public static class WhiteStarPatch {
        @SpirePostfixPatch
        public static void Postfix(MonsterRoomElite __instance) {
            if (AbstractDungeon.player == null || !AbstractDungeon.player.hasRelic(WhiteStarRelic.ID)) {
                return;
            }
            AbstractRelic r = AbstractDungeon.player.getRelic(WhiteStarRelic.ID);
            if (r != null) {
                r.flash();
            }
            // 走标准卡牌奖励生成流程：保留尖塔2 的“全稀有”掷点（BossEncounter 稀有概率 100%），
            // 同时让问号牌等遗物的 changeNumberOfCardsInReward、亮片等卡牌奖励附魔、以及
            // 脏地毯 / 耐久糖果 / 熔岩灯 / 白银熔炉等奖励遗物都能正常联动。
            AbstractRoom room = AbstractDungeon.getCurrRoom();
            int oldBaseRare = room.baseRareCardChance;
            int oldBaseUncommon = room.baseUncommonCardChance;
            int oldRare = room.rareCardChance;
            int oldUncommon = room.uncommonCardChance;
            room.baseRareCardChance = 100;
            room.baseUncommonCardChance = 0;
            RewardItem item;
            try {
                item = new RewardItem();
            } finally {
                room.baseRareCardChance = oldBaseRare;
                room.baseUncommonCardChance = oldBaseUncommon;
                room.rareCardChance = oldRare;
                room.uncommonCardChance = oldUncommon;
            }
            if (item != null && item.cards != null && !item.cards.isEmpty()) {
                __instance.addCardReward(item);
            }
        }
    }

    /**
     * 白星等额外卡牌奖励（存放在当前房间 rewards 里的 CARD 奖励）在未选择就退出重进后仍然保留。
     * 原版 SaveFile 只记录 CARD 类型不记录牌面，读档时 loadPostCombat 直接跳过 CARD 奖励导致丢失。
     * 这里把牌面（卡牌 ID 与升级次数）序列化进 RewardSave.id，读档后再还原成 RewardItem 放回房间奖励。
     */
    @SpirePatch(clz = SaveFile.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {SaveFile.SaveType.class})
    public static class WhiteStarSavePatch {
        @SpirePostfixPatch
        public static void Postfix(SaveFile __instance) {
            if (__instance == null || __instance.combat_rewards == null || AbstractDungeon.getCurrRoom() == null) {
                return;
            }
            ArrayList<RewardItem> rewards = AbstractDungeon.getCurrRoom().rewards;
            if (rewards == null) {
                return;
            }
            int n = Math.min(rewards.size(), __instance.combat_rewards.size());
            for (int i = 0; i < n; i++) {
                RewardSave rs = __instance.combat_rewards.get(i);
                RewardItem ri = rewards.get(i);
                if (rs == null || ri == null || rs.id != null || !"CARD".equals(rs.type)) {
                    continue;
                }
                if (ri.type != RewardItem.RewardType.CARD || ri.cards == null || ri.cards.isEmpty()) {
                    continue;
                }
                StringBuilder sb = new StringBuilder();
                for (AbstractCard c : ri.cards) {
                    if (c == null || c.cardID == null) {
                        continue;
                    }
                    if (sb.length() > 0) {
                        sb.append(';');
                    }
                    sb.append(c.cardID).append('|').append(c.timesUpgraded);
                }
                if (sb.length() > 0) {
                    rs.id = sb.toString();
                }
            }
        }
    }

    @SpirePatch(clz = CardCrawlGame.class, method = "loadPostCombat", paramtypez = {SaveFile.class})
    public static class WhiteStarLoadPatch {
        private static boolean pendingRestore = false;

        @SpirePrefixPatch
        public static void Prefix(CardCrawlGame __instance, SaveFile saveFile) {
            pendingRestore = saveFile != null && saveFile.post_combat && !saveFile.smoked
                    && saveFile.combat_rewards != null;
        }

        @SpirePostfixPatch
        public static void Postfix(CardCrawlGame __instance, SaveFile saveFile) {
            boolean restore = pendingRestore;
            pendingRestore = false;
            if (!restore || saveFile == null || saveFile.combat_rewards == null) {
                return;
            }
            AbstractRoom room = AbstractDungeon.getCurrRoom();
            if (room == null || room.rewards == null) {
                return;
            }
            for (int i = 0; i < saveFile.combat_rewards.size(); i++) {
                RewardSave rs = saveFile.combat_rewards.get(i);
                if (rs == null || !"CARD".equals(rs.type) || rs.id == null || rs.id.isEmpty()) {
                    continue;
                }
                ArrayList<AbstractCard> cards = deserializeRewardCards(rs.id);
                if (cards.isEmpty()) {
                    continue;
                }
                RewardItem item = createRestoredCardReward(cards);
                if (item == null) {
                    continue;
                }
                int idx = Math.min(i, room.rewards.size());
                room.rewards.add(idx, item);
            }
        }
    }

    private static ArrayList<AbstractCard> deserializeRewardCards(String data) {
        ArrayList<AbstractCard> out = new ArrayList<AbstractCard>();
        for (String part : data.split(";")) {
            if (part == null || part.isEmpty()) {
                continue;
            }
            String[] kv = part.split("\\|");
            String id = kv[0];
            int up = 0;
            if (kv.length > 1) {
                try {
                    up = Integer.parseInt(kv[1]);
                } catch (Throwable ignored) {
                }
            }
            AbstractCard base = CardLibrary.getCard(id);
            if (base == null) {
                continue;
            }
            AbstractCard c = base.makeCopy();
            if (c == null) {
                continue;
            }
            for (int k = 0; k < up && c.canUpgrade(); k++) {
                c.upgrade();
            }
            out.add(c);
        }
        return out;
    }

    /** 构造一个仅含指定牌面的卡牌奖励；临时屏蔽奖励遗物钩子并回滚卡牌随机数，避免影响原版奖励序列。 */
    private static RewardItem createRestoredCardReward(ArrayList<AbstractCard> cards) {
        boolean oldSuppress = suppressRewardHooks;
        suppressRewardHooks = true;
        boolean rngSaved = false;
        long s0 = 0L;
        long s1 = 0L;
        int counter = 0;
        int blizz = AbstractDungeon.cardBlizzRandomizer;
        try {
            if (AbstractDungeon.cardRng != null && AbstractDungeon.cardRng.random != null) {
                s0 = AbstractDungeon.cardRng.random.getState(0);
                s1 = AbstractDungeon.cardRng.random.getState(1);
                counter = AbstractDungeon.cardRng.counter;
                rngSaved = true;
            }
            RewardItem item = new RewardItem();
            item.cards = cards;
            return item;
        } catch (Throwable t) {
            return null;
        } finally {
            if (rngSaved) {
                AbstractDungeon.cardRng.random.setState(s0, s1);
                AbstractDungeon.cardRng.counter = counter;
            }
            AbstractDungeon.cardBlizzRandomizer = blizz;
            suppressRewardHooks = oldSuppress;
        }
    }

    /** 力量获取类遗物（破损头盔 / 不安之灯）对 ApplyPowerAction 的数值翻倍。 */
    @SpirePatch(clz = ApplyPowerAction.class, method = SpirePatch.CONSTRUCTOR,
            paramtypez = {AbstractCreature.class, AbstractCreature.class, AbstractPower.class, int.class, boolean.class,
                    AbstractGameAction.AttackEffect.class})
    public static class ApplyPowerConstructorPatch {
        @SpirePostfixPatch
        public static void Postfix(ApplyPowerAction __instance, AbstractCreature target, AbstractCreature source,
                                   AbstractPower powerToApply, int stackAmount, boolean isFast,
                                   AbstractGameAction.AttackEffect effect) {
            if (AbstractDungeon.player == null || target == null || powerToApply == null || stackAmount <= 0) {
                return;
            }
            AbstractPlayer p = AbstractDungeon.player;
            if (target == p && powerToApply instanceof StrengthPower) {
                AbstractRelic r = p.getRelic(RuinedHelmetRelic.ID);
                if (r instanceof RuinedHelmetRelic && ((RuinedHelmetRelic) r).tryDoubleStrength()) {
                    powerToApply.amount *= 2;
                    __instance.amount *= 2;
                    return;
                }
            }
            if (currentCard != null && source == p && target != p && target instanceof AbstractMonster
                    && powerToApply.type == AbstractPower.PowerType.DEBUFF && !target.hasPower("Artifact")) {
                AbstractRelic r = p.getRelic(UnsettlingLampRelic.ID);
                if (r instanceof UnsettlingLampRelic && ((UnsettlingLampRelic) r).isActive()) {
                    ((UnsettlingLampRelic) r).markDoubled();
                    powerToApply.amount *= 2;
                    __instance.amount *= 2;
                }
            }
        }
    }

    /** 节拍器：统计生成的充能球。 */
    @SpirePatch(clz = AbstractPlayer.class, method = "channelOrb", paramtypez = {AbstractOrb.class})
    public static class MetronomeChannelPatch {
        @SpirePostfixPatch
        public static void Postfix(AbstractPlayer __instance, AbstractOrb orb) {
            if (__instance == null || AbstractDungeon.getCurrRoom() == null
                    || AbstractDungeon.getCurrRoom().phase != AbstractRoom.RoomPhase.COMBAT) {
                return;
            }
            AbstractRelic r = __instance.getRelic(MetronomeRelic.ID);
            if (r instanceof MetronomeRelic) {
                ((MetronomeRelic) r).onOrbChanneled();
            }
        }
    }

    /** 护臂：每场战斗第一张提供格挡的牌格挡翻倍。 */
    @SpirePatch(clz = AbstractCard.class, method = "applyPowersToBlock")
    public static class VambraceBlockPatch {
        @SpirePostfixPatch
        public static void Postfix(AbstractCard __instance) {
            if (VambraceRelic.shouldDouble(__instance)) {
                __instance.block *= 2;
                __instance.isBlockModified = true;
            }
        }
    }

    /** 小帐篷：休息处可连续选择多个选项（选完一个后火堆重新打开，且「继续」按钮始终可用，可随时离开）。 */
    @SpirePatch(clz = AbstractCampfireOption.class, method = "update")
    public static class MiniatureTentOptionPatch {
        private static boolean wasSelected = false;

        @SpirePrefixPatch
        public static void Prefix(AbstractCampfireOption __instance) {
            wasSelected = false;
            if (AbstractDungeon.getCurrRoom() instanceof RestRoom) {
                RestRoom room = (RestRoom) AbstractDungeon.getCurrRoom();
                if (room.campfireUI != null) {
                    wasSelected = room.campfireUI.somethingSelected;
                }
            }
        }

        @SpirePostfixPatch
        public static void Postfix(AbstractCampfireOption __instance) {
            if (AbstractDungeon.player == null || !AbstractDungeon.player.hasRelic(MiniatureTentRelic.ID)) {
                return;
            }
            if (!(AbstractDungeon.getCurrRoom() instanceof RestRoom)) {
                return;
            }
            RestRoom room = (RestRoom) AbstractDungeon.getCurrRoom();
            if (room.campfireUI == null) {
                return;
            }
            // 只有 somethingSelected 由 false 变 true 才说明选项真的被使用（手机上 Amethyst 的确认流程里第一次点击只弹确认按钮，useOption 尚未执行）
            if (room.campfireUI.somethingSelected && !wasSelected && __instance.usable) {
                __instance.usable = false;
                // 选项演出期间保持 INCOMPLETE，避免「继续」按钮在演出中误触发
                room.phase = AbstractRoom.RoomPhase.INCOMPLETE;
                AbstractDungeon.overlayMenu.proceedButton.hide();
                System.out.println("[Sts2Port] tent option used: " + __instance.getClass().getSimpleName());
            }
        }
    }

    @SpirePatch(clz = CampfireUI.class, method = "updateTouchscreen")
    public static class MiniatureTentTouchPatch {
        private static AbstractCampfireOption before = null;

        @SpirePrefixPatch
        public static void Prefix(CampfireUI __instance) {
            before = __instance.touchOption;
        }

        @SpirePostfixPatch
        public static void Postfix(CampfireUI __instance) {
            if (before != null && __instance.somethingSelected && before.usable
                    && AbstractDungeon.player != null && AbstractDungeon.player.hasRelic(MiniatureTentRelic.ID)) {
                before.usable = false;
                if (AbstractDungeon.getCurrRoom() instanceof RestRoom) {
                    ((RestRoom) AbstractDungeon.getCurrRoom()).phase = AbstractRoom.RoomPhase.INCOMPLETE;
                }
                AbstractDungeon.overlayMenu.proceedButton.hide();
            }
        }
    }

    @SpirePatch(clz = RestRoom.class, method = "update")
    public static class MiniatureTentRestPatch {
        @SpirePostfixPatch
        public static void Postfix(RestRoom __instance) {
            if (AbstractDungeon.player == null || !AbstractDungeon.player.hasRelic(MiniatureTentRelic.ID)) {
                return;
            }
            if (AbstractDungeon.screen == AbstractDungeon.CurrentScreen.NONE
                    && AbstractDungeon.previousScreen == AbstractDungeon.CurrentScreen.COMBAT_REWARD) {
                AbstractDungeon.previousScreen = null;
            }
            if (__instance.phase != AbstractRoom.RoomPhase.COMPLETE) {
                return;
            }
            CampfireUI ui = __instance.campfireUI;
            if (ui == null) {
                return;
            }
            ArrayList<AbstractCampfireOption> buttons = ReflectionHacks.getPrivate(ui, CampfireUI.class, "buttons");
            if (buttons == null) {
                return;
            }
            boolean anyUsable = false;
            for (AbstractCampfireOption o : buttons) {
                if (o != null && o.usable) {
                    anyUsable = true;
                    break;
                }
            }
            if (!anyUsable) {
                return;
            }
            // 仍有可用选项：重新打开火堆界面允许继续选择；保持 COMPLETE 让「继续」按钮可用（可随时离开）。
            ui.somethingSelected = false;
            CampfireUI.hidden = false;
            ReflectionHacks.setPrivate(ui, CampfireUI.class, "hideStuffTimer", 0.5f);
        }
    }

    /** 小帐篷：把挖掘奖励界面收起并回到火堆（可继续选其他选项，也可随时点「继续」离开）。 */
    private static void returnToCampfire(RestRoom room, String source) {
        // 清理挖掘奖励界面留下的状态（否则之后切屏会因 rewardTime 被拉回空奖励界面）
        room.rewardTime = false;
        room.rewards.clear();
        if (AbstractDungeon.combatRewardScreen != null) {
            AbstractDungeon.combatRewardScreen.clear();
        }
        AbstractDungeon.previousScreen = null;
        AbstractDungeon.isScreenUp = false;
        AbstractDungeon.screen = AbstractDungeon.CurrentScreen.NONE;
        room.phase = AbstractRoom.RoomPhase.COMPLETE;
        room.rewardPopOutTimer = 0.0f;
        int usableCount = -1;
        if (room.campfireUI != null) {
            ArrayList<AbstractCampfireOption> buttons = ReflectionHacks.getPrivate(room.campfireUI,
                    CampfireUI.class, "buttons");
            usableCount = 0;
            if (buttons != null) {
                for (AbstractCampfireOption o : buttons) {
                    if (o != null && o.usable) {
                        usableCount++;
                    }
                }
            }
            // 无论是否还有可用选项都重新显示火堆界面（用完的选项显示为灰色，玩家可随时点「继续」离开）
            room.campfireUI.somethingSelected = false;
            CampfireUI.hidden = false;
            ReflectionHacks.setPrivate(room.campfireUI, CampfireUI.class, "hideStuffTimer", 0.5f);
        }
        System.out.println("[Sts2Port] dig return -> campfire (" + source + "), usableOptions=" + usableCount);
        AbstractDungeon.overlayMenu.proceedButton.hide();
    }

    /**
     * 小帐篷：挖掘奖励界面里把遗物领完后自动回到火堆，不依赖点奖励界面的「继续」按钮（手机运行时上该按钮可能点不动）。
     */
    @SpirePatch(clz = CombatRewardScreen.class, method = "update")
    public static class MiniatureTentDigReturnPatch {
        @SpirePostfixPatch
        public static void Postfix(CombatRewardScreen __instance) {
            if (AbstractDungeon.player == null || !AbstractDungeon.player.hasRelic(MiniatureTentRelic.ID)) {
                return;
            }
            if (AbstractDungeon.screen != AbstractDungeon.CurrentScreen.COMBAT_REWARD) {
                return;
            }
            if (!(AbstractDungeon.getCurrRoom() instanceof RestRoom)) {
                return;
            }
            RestRoom room = (RestRoom) AbstractDungeon.getCurrRoom();
            if (!room.rewardTime) {
                return;
            }
            if (__instance == null || !__instance.rewards.isEmpty()) {
                return;
            }
            // 挖掘奖励已全部领完：关闭奖励界面并回到火堆
            AbstractDungeon.previousScreen = null;
            AbstractDungeon.closeCurrentScreen();
            if (AbstractDungeon.screen == AbstractDungeon.CurrentScreen.COMBAT_REWARD) {
                AbstractDungeon.screen = AbstractDungeon.CurrentScreen.NONE;
            }
            returnToCampfire(room, "auto");
        }
    }

    /**
     * 小帐篷：若玩家在自动返回前点了奖励界面的「继续」，原本会打开地图离开火堆。
     * 这里标记该情形，由 DungeonMapScreen.open 拦截，改为回到火堆。
     */
    @SpirePatch(clz = ProceedButton.class, method = "update")
    public static class MiniatureTentProceedPatch {
        public static boolean returnToCampfire = false;
        private static boolean loggedReady = false;

        @SpirePrefixPatch
        public static void Prefix(ProceedButton __instance) {
            boolean now = AbstractDungeon.player != null
                    && AbstractDungeon.player.hasRelic(MiniatureTentRelic.ID)
                    && AbstractDungeon.screen == AbstractDungeon.CurrentScreen.COMBAT_REWARD
                    && AbstractDungeon.getCurrRoom() instanceof RestRoom
                    && AbstractDungeon.combatRewardScreen != null
                    && AbstractDungeon.combatRewardScreen.rewards.isEmpty();
            if (now && !loggedReady) {
                loggedReady = true;
                System.out.println("[Sts2Port] dig reward screen ready to return to campfire");
            } else if (!now) {
                loggedReady = false;
            }
            returnToCampfire = now;
            if (returnToCampfire) {
                // 关闭奖励界面时确保回到 NONE，而不是被 previousScreen 重新打开
                AbstractDungeon.previousScreen = null;
            }
        }

        @SpirePostfixPatch
        public static void Postfix(ProceedButton __instance) {
            returnToCampfire = false;
        }
    }

    @SpirePatch(clz = DungeonMapScreen.class, method = "open", paramtypez = {boolean.class})
    public static class MiniatureTentMapPatch {
        @SpirePrefixPatch
        public static SpireReturn<Void> Prefix(DungeonMapScreen __instance, boolean doScrollingAnimation) {
            if (!MiniatureTentProceedPatch.returnToCampfire) {
                return SpireReturn.Continue();
            }
            MiniatureTentProceedPatch.returnToCampfire = false;
            if (AbstractDungeon.player == null || !AbstractDungeon.player.hasRelic(MiniatureTentRelic.ID)
                    || !(AbstractDungeon.getCurrRoom() instanceof RestRoom)) {
                return SpireReturn.Continue();
            }
            RestRoom room = (RestRoom) AbstractDungeon.getCurrRoom();
            returnToCampfire(room, "proceed");
            return SpireReturn.Return(null);
        }
    }
}
