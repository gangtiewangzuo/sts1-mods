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

/** 怀旧：每回合首次打出攻击或技能牌时，将其置于抽牌堆顶端。 */
public class NostalgiaPower extends Sts2Power {
    public static final String POWER_ID = "Sts2Port:Nostalgia";
    private int usedThisTurn = 0;

    public NostalgiaPower(AbstractCreature owner, int amount) {
        super(POWER_ID, "nostalgia", owner, amount, PowerType.BUFF);
    }

    @Override
    public void atStartOfTurn() {
        this.usedThisTurn = 0;
    }

    @Override
    public void onAfterUseCard(AbstractCard card, UseCardAction action) {
        if (card == null || card.purgeOnUse) {
            return;
        }
        if (card.type != AbstractCard.CardType.ATTACK && card.type != AbstractCard.CardType.SKILL) {
            return;
        }
        if (this.usedThisTurn < this.amount) {
            this.usedThisTurn++;
            this.flash();
            action.reboundCard = true;
        }
    }
}
