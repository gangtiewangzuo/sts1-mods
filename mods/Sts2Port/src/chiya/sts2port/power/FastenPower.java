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

/** 勒紧：防御牌额外提供格挡。 */
public class FastenPower extends Sts2Power {
    public static final String POWER_ID = "Sts2Port:Fasten";

    public FastenPower(AbstractCreature owner, int amount) {
        super(POWER_ID, "fasten", owner, amount, PowerType.BUFF);
    }

    private boolean isDefend(AbstractCard card) {
        if (card == null) {
            return false;
        }
        if (card.hasTag(AbstractCard.CardTags.STARTER_DEFEND)) {
            return true;
        }
        String id = card.cardID == null ? "" : card.cardID.toLowerCase();
        if (id.contains("defend")) {
            return true;
        }
        String n = card.name == null ? "" : card.name;
        return n.contains("防御") || n.toLowerCase().contains("defend");
    }

    @Override
    public float modifyBlock(float blockAmount, AbstractCard card) {
        if (this.isDefend(card) && blockAmount > 0.0f) {
            return blockAmount + this.amount;
        }
        return blockAmount;
    }
}
