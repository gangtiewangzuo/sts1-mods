package chiya.sts2port.relic;

import basemod.abstracts.CustomRelic;
import chiya.sts2port.*;
import chiya.sts2port.action.*;
import chiya.sts2port.card.*;
import chiya.sts2port.orbs.*;
import chiya.sts2port.power.*;
import chiya.sts2port.potion.PotionShapedRockPotion;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.actions.defect.*;
import com.megacrit.cardcrawl.actions.utility.*;
import com.megacrit.cardcrawl.actions.unique.LoseEnergyAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.cards.tempCards.Shiv;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.*;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.orbs.*;
import com.megacrit.cardcrawl.potions.*;
import com.megacrit.cardcrawl.powers.*;
import com.megacrit.cardcrawl.relics.*;
import com.megacrit.cardcrawl.rewards.RewardItem;
import com.megacrit.cardcrawl.rooms.*;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndAddToHandEffect;

import java.util.ArrayList;

public class BeltBuckleRelic extends CustomRelic {
    public static final String ID = "Sts2Port:BeltBuckle";
    private boolean dexApplied = false;

    public BeltBuckleRelic() {
        super(ID, "sts2port/belt_buckle.png", RelicTier.SHOP, LandingSound.CLINK);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    private static boolean hasAnyPotion(AbstractPlayer p) {
        for (AbstractPotion pot : p.potions) {
            if (pot != null && !(pot instanceof PotionSlot)) {
                return true;
            }
        }
        return false;
    }

    public void refresh() {
        if (AbstractDungeon.player == null || AbstractDungeon.getCurrRoom() == null
                || AbstractDungeon.getCurrRoom().phase != AbstractRoom.RoomPhase.COMBAT) {
            return;
        }
        AbstractPlayer p = AbstractDungeon.player;
        boolean has = hasAnyPotion(p);
        if (!has && !this.dexApplied) {
            this.dexApplied = true;
            this.flash();
            this.addToBot(new ApplyPowerAction(p, p, new DexterityPower(p, 2), 2));
        } else if (has && this.dexApplied) {
            this.dexApplied = false;
            this.flash();
            this.addToBot(new ApplyPowerAction(p, p, new DexterityPower(p, -2), -2));
        }
    }

    @Override
    public void onEquip() {
        this.dexApplied = false;
        this.refresh();
    }

    @Override
    public void atPreBattle() {
        this.dexApplied = false;
    }

    @Override
    public void atBattleStart() {
        this.refresh();
    }

    @Override
    public void atTurnStart() {
        this.refresh();
    }

    public static void refreshIfOwned() {
        if (AbstractDungeon.player == null) {
            return;
        }
        AbstractRelic r = AbstractDungeon.player.getRelic(ID);
        if (r instanceof BeltBuckleRelic) {
            ((BeltBuckleRelic) r).refresh();
        }
    }

    @Override
    public AbstractRelic makeCopy() {
        return new BeltBuckleRelic();
    }
}
