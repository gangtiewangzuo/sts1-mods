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

public class RainbowRingRelic extends CustomRelic {
    public static final String ID = "Sts2Port:RainbowRing";
    private boolean attack = false;
    private boolean skill = false;
    private boolean power = false;
    private boolean activated = false;

    public RainbowRingRelic() {
        super(ID, "sts2port/rainbow_ring.png", RelicTier.RARE, LandingSound.FLAT);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    private void reset() {
        this.attack = false;
        this.skill = false;
        this.power = false;
        this.activated = false;
    }

    @Override
    public void atPreBattle() {
        this.reset();
    }

    @Override
    public void atTurnStart() {
        this.reset();
    }

    @Override
    public void onUseCard(AbstractCard card, UseCardAction action) {
        if (this.activated || card == null || AbstractDungeon.getCurrRoom() == null
                || AbstractDungeon.getCurrRoom().phase != AbstractRoom.RoomPhase.COMBAT) {
            return;
        }
        if (card.type == AbstractCard.CardType.ATTACK) {
            this.attack = true;
        } else if (card.type == AbstractCard.CardType.SKILL) {
            this.skill = true;
        } else if (card.type == AbstractCard.CardType.POWER) {
            this.power = true;
        }
        if (this.attack && this.skill && this.power) {
            this.activated = true;
            this.flash();
            AbstractPlayer p = AbstractDungeon.player;
            this.addToBot(new ApplyPowerAction(p, p, new StrengthPower(p, 1), 1));
            this.addToBot(new ApplyPowerAction(p, p, new DexterityPower(p, 1), 1));
        }
    }

    @Override
    public AbstractRelic makeCopy() {
        return new RainbowRingRelic();
    }
}
