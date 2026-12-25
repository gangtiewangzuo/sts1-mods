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

/** 自动化：每抽 10 张牌获得能量。 */
public class AutomationPower extends Sts2Power {
    public static final String POWER_ID = "Sts2Port:Automation";
    private int cardsLeft = 10;

    public AutomationPower(AbstractCreature owner, int amount) {
        super(POWER_ID, "automation", owner, amount, PowerType.BUFF);
    }

    @Override
    public void onCardDraw(AbstractCard card) {
        this.cardsLeft--;
        if (this.cardsLeft <= 0) {
            this.cardsLeft = 10;
            this.flash();
            this.addToBot(new GainEnergyAction(this.amount));
        }
    }
}
