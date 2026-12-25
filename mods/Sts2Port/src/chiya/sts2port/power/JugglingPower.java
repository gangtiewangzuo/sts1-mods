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

/** 杂耍：每回合打出的第三张攻击牌复制一张到手牌。 */
public class JugglingPower extends Sts2Power {
    public static final String POWER_ID = "Sts2Port:Juggling";
    private int attacksThisTurn;

    public JugglingPower(AbstractCreature owner, int amount) {
        super(POWER_ID, "juggling", owner, amount, PowerType.BUFF);
        this.attacksThisTurn = CombatTracker.attackCardsPlayedThisTurn();
    }

    @Override
    public void atStartOfTurn() {
        this.attacksThisTurn = 0;
    }

    @Override
    public void onUseCard(AbstractCard card, UseCardAction action) {
        if (card != null && card.type == AbstractCard.CardType.ATTACK) {
            this.attacksThisTurn++;
            if (this.attacksThisTurn == 3) {
                this.flash();
                for (int i = 0; i < this.amount; i++) {
                    this.addToBot(new MakeTempCardInHandAction(card.makeStatEquivalentCopy()));
                }
            }
        }
    }
}
