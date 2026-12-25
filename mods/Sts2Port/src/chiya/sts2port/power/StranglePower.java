package chiya.sts2port.power;

import chiya.sts2port.*;
import chiya.sts2port.action.*;
import chiya.sts2port.card.*;
import chiya.sts2port.orbs.*;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.actions.defect.*;
import com.megacrit.cardcrawl.actions.utility.*;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardQueueItem;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.cards.tempCards.Shiv;
import com.megacrit.cardcrawl.core.*;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.orbs.*;
import com.megacrit.cardcrawl.powers.*;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;

import java.util.ArrayList;
import java.util.List;

/** 紧勒：本回合每打出一张牌，该敌人失去生命。 */
public class StranglePower extends Sts2Power {
    public static final String POWER_ID = "Sts2Port:Strangle";

    public StranglePower(AbstractCreature owner, int amount) {
        super(POWER_ID, "strangle", owner, amount, PowerType.DEBUFF);
        this.isTurnBased = true;
    }

    @Override
    public void onUseCard(AbstractCard card, UseCardAction action) {
        if (card != null && !card.purgeOnUse && !card.cardID.equals(StrangleCard.ID)) {
            this.flash();
            this.addToBot(new LoseHPAction(this.owner, AbstractDungeon.player, this.amount));
        }
    }

    @Override
    public void atEndOfRound() {
        this.addToBot(new RemoveSpecificPowerAction(this.owner, this.owner, POWER_ID));
    }
}
