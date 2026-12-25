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

/** 冷却剂：回合开始时每种不同充能球提供格挡。 */
public class CoolantPower extends Sts2Power {
    public static final String POWER_ID = "Sts2Port:Coolant";

    public CoolantPower(AbstractCreature owner, int amount) {
        super(POWER_ID, "coolant", owner, amount, PowerType.BUFF);
    }

    @Override
    public void atStartOfTurn() {
        java.util.HashSet<String> ids = new java.util.HashSet<String>();
        for (AbstractOrb o : AbstractDungeon.player.orbs) {
            if (o != null && !(o instanceof EmptyOrbSlot)) {
                ids.add(o.ID);
            }
        }
        if (!ids.isEmpty()) {
            this.flash();
            this.addToBot(new GainBlockAction(this.owner, this.owner, ids.size() * this.amount));
        }
    }
}
