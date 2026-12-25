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

/** 野性：每回合打出的前若干张 0 费攻击牌会放回手牌。 */
public class FeralPower extends Sts2Power {
    public static final String POWER_ID = "Sts2Port:Feral";
    private int usedThisTurn = 0;

    public FeralPower(AbstractCreature owner, int amount) {
        super(POWER_ID, "feral", owner, amount, PowerType.BUFF);
    }

    @Override
    public void atStartOfTurn() {
        this.usedThisTurn = 0;
    }

    @Override
    public void onUseCard(AbstractCard card, UseCardAction action) {
        if (card == null || card.purgeOnUse || card.type != AbstractCard.CardType.ATTACK || this.usedThisTurn >= this.amount) {
            return;
        }
        int spent;
        if (card.freeToPlayOnce || card.isInAutoplay) {
            spent = 0;
        } else if (card.cost == -1) {
            spent = card.energyOnUse;
        } else {
            spent = card.costForTurn;
        }
        if (spent <= 0) {
            this.usedThisTurn++;
            this.flash();
            card.returnToHand = true;
        }
    }
}
