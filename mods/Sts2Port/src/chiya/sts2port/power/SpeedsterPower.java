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

/** 速行者：回合内每抽一张牌，对所有敌人造成伤害。 */
public class SpeedsterPower extends Sts2Power {
    public static final String POWER_ID = "Sts2Port:Speedster";
    /** 回合开始的整手抽牌进行中（对应尖塔2 的 fromHandDraw，不触发本能力）。 */
    public static boolean inHandDraw = false;

    public SpeedsterPower(AbstractCreature owner, int amount) {
        super(POWER_ID, "speedster", owner, amount, PowerType.BUFF);
    }

    @Override
    public void onCardDraw(AbstractCard card) {
        if (inHandDraw) {
            return;
        }
        if (this.owner != null && this.owner.isPlayer && AbstractDungeon.actionManager != null
                && !AbstractDungeon.actionManager.turnHasEnded && AbstractDungeon.getCurrRoom() != null
                && AbstractDungeon.getCurrRoom().phase == AbstractRoom.RoomPhase.COMBAT) {
            this.addToBot(new DamageAllEnemiesAction(this.owner, DamageInfo.createDamageMatrix(this.amount, true),
                    DamageInfo.DamageType.THORNS, AbstractGameAction.AttackEffect.SLASH_HORIZONTAL));
        }
    }
}
