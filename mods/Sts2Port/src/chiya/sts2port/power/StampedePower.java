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

/** 惊逃：回合结束时随机打出手牌中的若干张攻击牌。 */
public class StampedePower extends Sts2Power {
    public static final String POWER_ID = "Sts2Port:Stampede";

    public StampedePower(AbstractCreature owner, int amount) {
        super(POWER_ID, "stampede", owner, amount, PowerType.BUFF);
    }

    public void playAtEndOfTurn() {
        for (int i = 0; i < this.amount; i++) {
            ArrayList<AbstractCard> cands = new ArrayList<AbstractCard>();
            for (AbstractCard c : AbstractDungeon.player.hand.group) {
                if (c.type == AbstractCard.CardType.ATTACK && c.cost != -2) {
                    cands.add(c);
                }
            }
            if (cands.isEmpty()) {
                break;
            }
            AbstractCard pick = cands.get(AbstractDungeon.cardRandomRng.random(cands.size() - 1));
            AbstractMonster target = null;
            if (pick.target == AbstractCard.CardTarget.ENEMY || pick.target == AbstractCard.CardTarget.SELF_AND_ENEMY) {
                target = AbstractDungeon.getMonsters().getRandomMonster(null, true, AbstractDungeon.cardRandomRng);
            }
            pick.freeToPlayOnce = true;
            AbstractDungeon.player.useCard(pick, target, 0);
        }
    }
}
