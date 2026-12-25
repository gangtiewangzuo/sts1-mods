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

public class KusarigamaRelic extends CustomRelic {
    public static final String ID = "Sts2Port:Kusarigama";
    private int attacksThisTurn = 0;

    public KusarigamaRelic() {
        super(ID, "sts2port/kusarigama.png", RelicTier.UNCOMMON, LandingSound.SOLID);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void atPreBattle() {
        this.attacksThisTurn = 0;
        this.counter = -1;
    }

    @Override
    public void atTurnStart() {
        this.attacksThisTurn = 0;
        this.counter = -1;
    }

    @Override
    public void onUseCard(AbstractCard card, UseCardAction action) {
        if (card == null || card.type != AbstractCard.CardType.ATTACK
                || AbstractDungeon.getCurrRoom() == null || AbstractDungeon.getCurrRoom().phase != AbstractRoom.RoomPhase.COMBAT) {
            return;
        }
        this.attacksThisTurn++;
        if (this.attacksThisTurn % 3 == 0) {
            this.flash();
            this.counter = -1;
            this.addToBot(new DamageRandomEnemyAction(
                    new DamageInfo(AbstractDungeon.player, 6, DamageInfo.DamageType.THORNS),
                    AbstractGameAction.AttackEffect.SLASH_HORIZONTAL));
        } else {
            this.counter = this.attacksThisTurn % 3;
        }
    }

    @Override
    public AbstractRelic makeCopy() {
        return new KusarigamaRelic();
    }
}
