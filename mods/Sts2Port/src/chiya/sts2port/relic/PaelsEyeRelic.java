package chiya.sts2port.relic;

import basemod.abstracts.CustomRelic;
import chiya.sts2port.*;
import chiya.sts2port.action.*;
import chiya.sts2port.card.*;
import chiya.sts2port.orbs.*;
import chiya.sts2port.power.*;
import chiya.sts2port.potion.*;
import chiya.sts2port.ui.*;
import chiya.sts2port.vfx.*;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.GameActionManager;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.actions.defect.*;
import com.megacrit.cardcrawl.actions.utility.*;
import com.megacrit.cardcrawl.actions.unique.*;
import com.megacrit.cardcrawl.actions.watcher.*;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.cards.status.Dazed;
import com.megacrit.cardcrawl.cards.colorless.Apparition;
import com.megacrit.cardcrawl.cards.colorless.Apotheosis;
import com.megacrit.cardcrawl.cards.tempCards.Shiv;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.*;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.*;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.orbs.*;
import com.megacrit.cardcrawl.potions.*;
import com.megacrit.cardcrawl.powers.*;
import com.megacrit.cardcrawl.relics.*;
import com.megacrit.cardcrawl.rewards.RewardItem;
import com.megacrit.cardcrawl.rewards.chests.AbstractChest;
import com.megacrit.cardcrawl.rooms.*;
import com.megacrit.cardcrawl.map.MapEdge;
import com.megacrit.cardcrawl.map.MapRoomNode;
import com.megacrit.cardcrawl.shop.ShopScreen;
import com.megacrit.cardcrawl.shop.StorePotion;
import com.megacrit.cardcrawl.shop.StoreRelic;
import com.megacrit.cardcrawl.ui.campfire.AbstractCampfireOption;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndObtainEffect;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndAddToHandEffect;
import com.megacrit.cardcrawl.vfx.FastCardObtainEffect;

import java.util.ArrayList;
import java.util.HashSet;

public class PaelsEyeRelic extends Sts2Relic {
    public static final String ID = "Sts2Port:PaelsEye";
    private boolean usedThisCombat = false;

    public PaelsEyeRelic() {
        super(ID, "sts2port/paels_eye.png", RelicTier.BOSS, LandingSound.MAGICAL);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void atPreBattle() {
        this.usedThisCombat = false;
    }

    /** 玩家点击结束回合时由补丁调用；满足条件时消耗手牌并跳过敌方回合。 */
    public static void onPlayerEndTurn(AbstractPlayer p) {
        if (p == null || AbstractDungeon.getCurrRoom() == null
                || AbstractDungeon.getCurrRoom().phase != AbstractRoom.RoomPhase.COMBAT) {
            return;
        }
        AbstractRelic r = p.getRelic(ID);
        if (!(r instanceof PaelsEyeRelic)) {
            return;
        }
        PaelsEyeRelic eye = (PaelsEyeRelic) r;
        if (eye.usedThisCombat) {
            return;
        }
        if (!AbstractDungeon.actionManager.cardsPlayedThisTurn.isEmpty()) {
            return;
        }
        if (GameActionManager.turn == 1 && p.hasRelic(WhisperingEarringRelic.ID)) {
            return;
        }
        eye.usedThisCombat = true;
        eye.flash();
        ArrayList<AbstractCard> handCopy = new ArrayList<AbstractCard>(p.hand.group);
        for (AbstractCard c : handCopy) {
            p.hand.moveToExhaustPile(c);
        }
        AbstractDungeon.getCurrRoom().skipMonsterTurn = true;
    }

    @Override
    public AbstractRelic makeCopy() {
        return new PaelsEyeRelic();
    }
}
