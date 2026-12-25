package chiya.sts2port.action;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

import java.util.ArrayList;

/** 回响斩击：对所有敌人造成伤害；若击杀任意敌人则重复一次。 */
public class EchoingSlashAction extends AbstractGameAction {
    private final int[] multiDamage;
    private final DamageInfo.DamageType type;

    public EchoingSlashAction(AbstractCreature source, int[] multiDamage, DamageInfo.DamageType type) {
        this.source = source;
        this.multiDamage = multiDamage;
        this.type = type;
        this.actionType = ActionType.DAMAGE;
    }

    @Override
    public void update() {
        ArrayList<AbstractMonster> monsters = AbstractDungeon.getCurrRoom().monsters.monsters;
        if (AbstractDungeon.getCurrRoom().monsters.areMonstersBasicallyDead()) {
            this.isDone = true;
            return;
        }
        boolean killed = false;
        for (int i = 0; i < monsters.size(); i++) {
            AbstractMonster m = monsters.get(i);
            if (m.isDying || m.isDeadOrEscaped() || m.currentHealth <= 0 || m.isEscaping) {
                continue;
            }
            int dmg = i < this.multiDamage.length ? this.multiDamage[i] : this.multiDamage[0];
            int hpBefore = m.currentHealth;
            m.damage(new DamageInfo(this.source, dmg, this.type));
            if (hpBefore > 0 && m.currentHealth <= 0) {
                killed = true;
            }
        }
        if (killed && !AbstractDungeon.getCurrRoom().monsters.areMonstersBasicallyDead()) {
            this.addToTop(new EchoingSlashAction(this.source, this.multiDamage, this.type));
        }
        this.isDone = true;
    }
}
