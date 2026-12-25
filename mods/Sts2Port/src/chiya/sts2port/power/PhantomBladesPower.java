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

/** 幻影之刃：小刀获得保留；每回合第一张小刀额外造成伤害。 */
public class PhantomBladesPower extends Sts2Power {
    public static final String POWER_ID = "Sts2Port:PhantomBlades";
    private boolean usedThisTurn = false;

    public PhantomBladesPower(AbstractCreature owner, int amount) {
        super(POWER_ID, "phantom_blades", owner, amount, PowerType.BUFF);
        applyRetain();
    }

    public static void applyRetain() {
        if (AbstractDungeon.player == null) {
            return;
        }
        for (AbstractCard c : AbstractDungeon.player.hand.group) {
            if (c instanceof Shiv) {
                c.retain = true;
            }
        }
        for (AbstractCard c : AbstractDungeon.player.drawPile.group) {
            if (c instanceof Shiv) {
                c.retain = true;
            }
        }
        for (AbstractCard c : AbstractDungeon.player.discardPile.group) {
            if (c instanceof Shiv) {
                c.retain = true;
            }
        }
    }

    @Override
    public void atStartOfTurn() {
        this.usedThisTurn = false;
    }

    @Override
    public void onCardDraw(AbstractCard card) {
        if (card instanceof Shiv) {
            card.retain = true;
        }
    }

    @Override
    public void onUseCard(AbstractCard card, UseCardAction action) {
        if (card instanceof Shiv && !this.usedThisTurn && !card.purgeOnUse) {
            this.usedThisTurn = true;
            this.flash();
            if (action.target != null && action.target instanceof AbstractMonster) {
                this.addToBot(new DamageAction((AbstractMonster) action.target,
                        new DamageInfo(this.owner, this.amount, DamageInfo.DamageType.THORNS),
                        AbstractGameAction.AttackEffect.SLASH_DIAGONAL));
            } else {
                this.addToBot(new DamageAllEnemiesAction(this.owner, DamageInfo.createDamageMatrix(this.amount, true),
                        DamageInfo.DamageType.THORNS, AbstractGameAction.AttackEffect.SLASH_HORIZONTAL));
            }
        }
    }
}
