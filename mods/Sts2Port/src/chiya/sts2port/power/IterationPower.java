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

/** 迭代：每回合第一次抽到状态牌时抽牌。 */
public class IterationPower extends Sts2Power {
    public static final String POWER_ID = "Sts2Port:Iteration";
    private int statusDrawnThisTurn = 0;

    public IterationPower(AbstractCreature owner, int amount) {
        super(POWER_ID, "iteration", owner, amount, PowerType.BUFF);
    }

    @Override
    public void atStartOfTurn() {
        this.statusDrawnThisTurn = 0;
    }

    @Override
    public void onCardDraw(AbstractCard card) {
        if (card != null && card.type == AbstractCard.CardType.STATUS) {
            this.statusDrawnThisTurn++;
            if (this.statusDrawnThisTurn == 1) {
                this.flash();
                this.addToBot(new DrawCardAction(this.owner, this.amount));
            }
        }
    }
}
