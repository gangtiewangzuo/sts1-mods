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

/** 坚定不移：每回合第一次从卡牌获得的格挡翻倍。 */
public class UnmovablePower extends Sts2Power {
    public static final String POWER_ID = "Sts2Port:Unmovable";
    private boolean usedThisTurn = false;

    public UnmovablePower(AbstractCreature owner, int amount) {
        super(POWER_ID, "unmovable", owner, amount, PowerType.BUFF);
    }

    @Override
    public void atStartOfTurn() {
        this.usedThisTurn = false;
    }

    @Override
    public float modifyBlock(float blockAmount, AbstractCard card) {
        if (card != null && !this.usedThisTurn && blockAmount > 0.0f) {
            return blockAmount * 2.0f;
        }
        return blockAmount;
    }

    @Override
    public void onGainedBlock(float blockAmount) {
        if (blockAmount > 0.0f) {
            this.usedThisTurn = true;
        }
    }
}
