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

/** 雷霆：激发闪电充能球时对被命中的敌人造成伤害。 */
public class ThunderPower extends Sts2Power {
    public static final String POWER_ID = "Sts2Port:Thunder";

    public ThunderPower(AbstractCreature owner, int amount) {
        super(POWER_ID, "thunder", owner, amount, PowerType.BUFF);
    }

    public static void onLightningEvoked(AbstractCreature player) {
        if (player == null) {
            return;
        }
        AbstractPower p = player.getPower(POWER_ID);
        if (p == null) {
            return;
        }
        p.flash();
        int amt = p.amount;
        if (player.hasPower("Electro")) {
            AbstractDungeon.actionManager.addToBottom(new DamageAllEnemiesAction(player,
                    DamageInfo.createDamageMatrix(amt, true), DamageInfo.DamageType.THORNS,
                    AbstractGameAction.AttackEffect.NONE));
        } else {
            AbstractDungeon.actionManager.addToBottom(new DamageRandomEnemyAction(
                    new DamageInfo(player, amt, DamageInfo.DamageType.THORNS), AbstractGameAction.AttackEffect.NONE));
        }
    }
}
