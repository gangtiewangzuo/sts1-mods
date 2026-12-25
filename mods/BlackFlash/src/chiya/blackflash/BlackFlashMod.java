package chiya.blackflash;

import basemod.BaseMod;
import basemod.interfaces.AddAudioSubscriber;
import basemod.interfaces.OnPlayerTurnStartSubscriber;
import basemod.interfaces.OnStartBattleSubscriber;
import basemod.interfaces.PostBattleSubscriber;
import basemod.interfaces.PostInitializeSubscriber;
import basemod.interfaces.PostRenderSubscriber;
import basemod.interfaces.PostUpdateSubscriber;
import basemod.interfaces.PreMonsterTurnSubscriber;
import basemod.interfaces.PreStartGameSubscriber;
import basemod.interfaces.StartGameSubscriber;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.DexterityPower;
import com.megacrit.cardcrawl.powers.StrengthPower;
import com.megacrit.cardcrawl.rooms.AbstractRoom;

/** 黑闪 · Black Flash（杀戮尖塔1移植版），入口类。 */
@SpireInitializer
public class BlackFlashMod implements AddAudioSubscriber, PreStartGameSubscriber, StartGameSubscriber,
        OnStartBattleSubscriber, PostBattleSubscriber, OnPlayerTurnStartSubscriber, PreMonsterTurnSubscriber,
        PostInitializeSubscriber, PostUpdateSubscriber, PostRenderSubscriber {

    public static void initialize() {
        new BlackFlashMod();
    }

    public BlackFlashMod() {
        Config.load();
        BaseMod.subscribe(this);
    }

    @Override
    public void receiveAddAudio() {
        BlackFlashVfx.registerAudio();
    }

    @Override
    public void receivePreStartGame() {
        RunState.onPreStartGame();
    }

    @Override
    public void receiveStartGame() {
        RunState.onStartGame();
    }

    @Override
    public void receiveOnBattleStart(AbstractRoom room) {
        try {
            RunState.startCombat();
            BlackFlashState.resetBattle();
            AbstractPlayer p = AbstractDungeon.player;
            if (p == null || AbstractDungeon.actionManager == null) {
                return;
            }
            int str = RunState.baseStrength;
            int dex = RunState.baseDexterity;
            if (str > 0) {
                AbstractDungeon.actionManager.addToBottom(new ApplyPowerAction(p, p, new StrengthPower(p, str), str));
            }
            if (dex > 0) {
                AbstractDungeon.actionManager.addToBottom(new ApplyPowerAction(p, p, new DexterityPower(p, dex), dex));
            }
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void receivePostBattle(AbstractRoom room) {
        try {
            RunState.endCombat();
            BlackFlashState.endBattle();
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void receiveOnPlayerTurnStart() {
        try {
            BlackFlashState.resetTurn();
        } catch (Throwable ignored) {
        }
    }

    @Override
    public boolean receivePreMonsterTurn(AbstractMonster m) {
        try {
            if (m != null && m.hasPower(BlackFlashStunPower.POWER_ID)) {
                EnemyFlash.onStunned(m);
                return false;
            }
            EnemyFlash.onMonsterTurnStart(m);
        } catch (Throwable ignored) {
        }
        return true;
    }

    @Override
    public void receivePostInitialize() {
        try {
            ConfigPanel panel = new ConfigPanel();
            ConfigPanel.ConfigPanelHolder.panel = panel;
            BaseMod.registerModBadge(ImageMaster.loadImage("blackflashResources/images/badge.png"),
                    UiText.badgeName(), "Chiya / 杀戮尖塔1移植版", UiText.badgeDesc(), panel);
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void receivePostUpdate() {
    }

    @Override
    public void receivePostRender(SpriteBatch sb) {
        try {
            BlackFlashVfx.renderIntentMarks(sb);
            BlackFlashVfx.renderStatus(sb);
        } catch (Throwable ignored) {
        }
    }
}
