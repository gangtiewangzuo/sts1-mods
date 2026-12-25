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

/** 劫难：每打出一张攻击牌，将一张随机攻击牌加入手牌。 */
public class CalamityPower extends Sts2Power {
    public static final String POWER_ID = "Sts2Port:Calamity";

    public CalamityPower(AbstractCreature owner, int amount) {
        super(POWER_ID, "calamity", owner, amount, PowerType.BUFF);
    }

    @Override
    public void onUseCard(AbstractCard card, UseCardAction action) {
        if (card != null && !card.purgeOnUse && card.type == AbstractCard.CardType.ATTACK) {
            this.flash();
            for (int i = 0; i < this.amount; i++) {
                AbstractCard c = AbstractDungeon.returnTrulyRandomCardInCombat(AbstractCard.CardType.ATTACK).makeStatEquivalentCopy();
                this.addToBot(new MakeTempCardInHandAction(c));
            }
        }
    }
}
