package chiya.blackflash;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ReducePowerAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.monsters.EnemyMoveInfo;
import com.megacrit.cardcrawl.powers.AbstractPower;
import java.lang.reflect.Field;

/** 黑闪眩晕：跳过敌人下一次行动，并取消其带电黑闪。 */
public class BlackFlashStunPower extends AbstractPower {
    public static final String POWER_ID = "BlackFlashStun";
    private byte moveByte;
    private AbstractMonster.Intent moveIntent;
    private EnemyMoveInfo move;

    public BlackFlashStunPower(AbstractMonster owner, int amount) {
        this.name = UiText.stunName();
        this.ID = POWER_ID;
        this.owner = owner;
        this.amount = amount;
        this.type = PowerType.DEBUFF;
        this.isTurnBased = true;
        this.updateDescription();
        try {
            this.loadRegion("weak");
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void updateDescription() {
        this.description = UiText.stunDesc();
    }

    @Override
    public void onInitialApplication() {
        if (!(this.owner instanceof AbstractMonster)) {
            return;
        }
        final AbstractMonster m = (AbstractMonster) this.owner;
        EnemyFlash.onStunned(m);
        this.moveByte = m.nextMove;
        this.moveIntent = m.intent;
        try {
            Field f = AbstractMonster.class.getDeclaredField("move");
            f.setAccessible(true);
            this.move = (EnemyMoveInfo) f.get(m);
        } catch (Throwable t) {
            this.move = null;
        }
        AbstractDungeon.actionManager.addToBottom(new AbstractGameAction() {
            @Override
            public void update() {
                try {
                    Field f = AbstractMonster.class.getDeclaredField("move");
                    f.setAccessible(true);
                    EnemyMoveInfo stunMove = new EnemyMoveInfo(BlackFlashStunPower.this.moveByte, AbstractMonster.Intent.STUN, -1, 0, false);
                    f.set(m, stunMove);
                    m.createIntent();
                } catch (Throwable ignored) {
                }
                this.isDone = true;
            }
        });
    }

    @Override
    public void onRemove() {
        if (!(this.owner instanceof AbstractMonster)) {
            return;
        }
        AbstractMonster m = (AbstractMonster) this.owner;
        if (m.isDying || m.isDead) {
            return;
        }
        try {
            if (this.move != null) {
                m.setMove(this.moveByte, this.moveIntent, this.move.baseDamage, this.move.multiplier, this.move.isMultiDamage);
            } else {
                m.setMove(this.moveByte, this.moveIntent);
            }
            m.createIntent();
            m.applyPowers();
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void atEndOfRound() {
        if (this.amount <= 0) {
            AbstractDungeon.actionManager.addToBottom(new RemoveSpecificPowerAction(this.owner, this.owner, this));
        } else {
            AbstractDungeon.actionManager.addToBottom(new ReducePowerAction(this.owner, this.owner, this, 1));
        }
    }
}
