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

/** 绯红披风：回合开始时失去 1 点生命并获得格挡。 */
public class CrimsonMantlePower extends Sts2Power {
    public static final String POWER_ID = "Sts2Port:CrimsonMantle";

    public CrimsonMantlePower(AbstractCreature owner, int amount) {
        super(POWER_ID, "crimson_mantle", owner, amount, PowerType.BUFF);
    }

    @Override
    public void atStartOfTurn() {
        this.flash();
        this.addToBot(new LoseHPAction(this.owner, this.owner, 1));
        this.addToBot(new GainBlockAction(this.owner, this.owner, this.amount));
    }
}
