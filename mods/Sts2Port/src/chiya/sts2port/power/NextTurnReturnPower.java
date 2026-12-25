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

/** 下回合开始时将指定卡牌返回手牌（巨石投掷 / 无休手斧）。 */
public class NextTurnReturnPower extends Sts2Power {
    public static final String POWER_ID = "Sts2Port:NextTurnReturn";
    private static final ArrayList<AbstractCard> PENDING = new ArrayList<AbstractCard>();

    public NextTurnReturnPower(AbstractCreature owner, int amount) {
        super(POWER_ID, "next_turn_return", owner, amount, PowerType.BUFF);
    }

    public static void register(AbstractCard card) {
        if (card != null) {
            PENDING.add(card);
        }
    }

    @Override
    public void atStartOfTurn() {
        if (this.owner != null && this.owner.isPlayer) {
            for (AbstractCard c : new ArrayList<AbstractCard>(PENDING)) {
                if (AbstractDungeon.player.discardPile.group.contains(c)) {
                    if (AbstractDungeon.player.hand.size() < 10) {
                        AbstractDungeon.player.discardPile.moveToHand(c, AbstractDungeon.player.discardPile);
                    }
                } else if (AbstractDungeon.player.drawPile.group.contains(c)) {
                    if (AbstractDungeon.player.hand.size() < 10) {
                        AbstractDungeon.player.drawPile.moveToHand(c, AbstractDungeon.player.drawPile);
                    }
                }
            }
            PENDING.clear();
            this.addToBot(new RemoveSpecificPowerAction(this.owner, this.owner, POWER_ID));
        }
    }

    public static void resetBattle() {
        PENDING.clear();
    }
}
