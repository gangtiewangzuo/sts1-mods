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

/** 腐蚀波：本回合每抽一张牌，给予所有敌人中毒。 */
public class CorrosiveWavePower extends Sts2Power {
    public static final String POWER_ID = "Sts2Port:CorrosiveWave";

    public CorrosiveWavePower(AbstractCreature owner, int amount) {
        super(POWER_ID, "corrosive_wave", owner, amount, PowerType.BUFF);
        this.isTurnBased = true;
    }

    @Override
    public void onCardDraw(AbstractCard card) {
        if (this.owner == null || !this.owner.isPlayer || AbstractDungeon.actionManager == null
                || AbstractDungeon.actionManager.turnHasEnded) {
            return;
        }
        for (AbstractMonster m : AbstractDungeon.getMonsters().monsters) {
            if (m.isDying || m.isDeadOrEscaped() || m.currentHealth <= 0) {
                continue;
            }
            this.addToBot(new ApplyPowerAction(m, this.owner, new PoisonPower(m, this.owner, this.amount), this.amount));
        }
    }

    @Override
    public void atEndOfTurn(boolean isPlayer) {
        if (isPlayer) {
            this.addToBot(new RemoveSpecificPowerAction(this.owner, this.owner, POWER_ID));
        }
    }
}
