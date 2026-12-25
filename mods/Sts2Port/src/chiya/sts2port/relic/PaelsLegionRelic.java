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

public class PaelsLegionRelic extends Sts2Relic {
    public static final String ID = "Sts2Port:PaelsLegion";
    private int cooldown = 0;

    public PaelsLegionRelic() {
        super(ID, "sts2port/paels_legion.png", RelicTier.BOSS, LandingSound.HEAVY);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void atPreBattle() {
        this.cooldown = 0;
        this.counter = -1;
    }

    @Override
    public void atTurnStart() {
        if (this.cooldown > 0) {
            this.cooldown--;
            if (this.cooldown <= 0) {
                this.counter = -1;
                this.flash();
            } else {
                this.counter = this.cooldown;
            }
        }
    }

    public boolean isActive() {
        return this.cooldown <= 0;
    }

    public void markUsed() {
        this.cooldown = 2;
        this.counter = 2;
        this.flash();
    }

    public static boolean shouldDouble(AbstractCard c) {
        if (c == null || AbstractDungeon.player == null) {
            return false;
        }
        if (c.baseBlock <= 0 || c.type == AbstractCard.CardType.STATUS || c.type == AbstractCard.CardType.CURSE) {
            return false;
        }
        AbstractRelic r = AbstractDungeon.player.getRelic(ID);
        return r instanceof PaelsLegionRelic && ((PaelsLegionRelic) r).isActive();
    }

    public static void markIfTriggered(AbstractCard c) {
        if (c == null || AbstractDungeon.player == null) {
            return;
        }
        if (c.baseBlock <= 0 || c.block <= 0 || c.type == AbstractCard.CardType.STATUS || c.type == AbstractCard.CardType.CURSE) {
            return;
        }
        AbstractRelic r = AbstractDungeon.player.getRelic(ID);
        if (r instanceof PaelsLegionRelic && ((PaelsLegionRelic) r).isActive()) {
            ((PaelsLegionRelic) r).markUsed();
        }
    }

    @Override
    public AbstractRelic makeCopy() {
        return new PaelsLegionRelic();
    }
}
