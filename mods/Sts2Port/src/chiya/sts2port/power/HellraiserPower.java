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

/** 地狱狂徒：抽到名字含“打击”的攻击牌时自动对随机敌人打出。 */
public class HellraiserPower extends Sts2Power {
    public static final String POWER_ID = "Sts2Port:Hellraiser";
    private int autoPlayedThisTurn = 0;

    public HellraiserPower(AbstractCreature owner, int amount) {
        super(POWER_ID, "hellraiser", owner, amount, PowerType.BUFF);
    }

    @Override
    public void atStartOfTurn() {
        this.autoPlayedThisTurn = 0;
    }

    @Override
    public void onCardDraw(AbstractCard card) {
        if (card == null || card.purgeOnUse || card.type != AbstractCard.CardType.ATTACK) {
            return;
        }
        if (this.autoPlayedThisTurn >= 9) {
            return;
        }
        String n = card.name == null ? "" : card.name;
        boolean strike = card.hasTag(AbstractCard.CardTags.STRIKE)
                || n.toLowerCase().contains("strike") || n.contains("打击");
        if (strike) {
            this.autoPlayedThisTurn++;
            this.flash();
            card.freeToPlayOnce = true;
            AbstractMonster m = AbstractDungeon.getMonsters().getRandomMonster(null, true, AbstractDungeon.cardRandomRng);
            AbstractDungeon.actionManager.addCardQueueItem(
                    new CardQueueItem(card, m, EnergyPanel.getCurrentEnergy(), true, true), true);
        }
    }
}
