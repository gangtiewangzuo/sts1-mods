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

/** 熵：回合开始时变化手牌中的若干张牌。 */
public class EntropyPower extends Sts2Power {
    public static final String POWER_ID = "Sts2Port:Entropy";

    public EntropyPower(AbstractCreature owner, int amount) {
        super(POWER_ID, "entropy", owner, amount, PowerType.BUFF);
    }

    @Override
    public void atStartOfTurnPostDraw() {
        if (!AbstractDungeon.player.hand.isEmpty()) {
            this.flash();
            this.addToBot(new EntropyAction(this.amount));
        }
    }
}
