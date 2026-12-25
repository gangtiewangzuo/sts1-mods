package chiya.sts2port.action;

import chiya.sts2port.power.ThunderPower;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.orbs.AbstractOrb;
import com.megacrit.cardcrawl.orbs.EmptyOrbSlot;
import com.megacrit.cardcrawl.orbs.Lightning;

/** 激发最右侧（最后生成）的充能球。 */
public class EvokeLastOrbAction extends AbstractGameAction {
    public EvokeLastOrbAction() {
        this.actionType = ActionType.DAMAGE;
    }

    @Override
    public void update() {
        int idx = -1;
        for (int i = AbstractDungeon.player.orbs.size() - 1; i >= 0; i--) {
            if (!(AbstractDungeon.player.orbs.get(i) instanceof EmptyOrbSlot)) {
                idx = i;
                break;
            }
        }
        if (idx >= 0) {
            AbstractOrb orb = AbstractDungeon.player.orbs.get(idx);
            orb.onEvoke();
            if (orb instanceof Lightning) {
                ThunderPower.onLightningEvoked(AbstractDungeon.player);
            }
            AbstractDungeon.player.orbs.set(idx, new EmptyOrbSlot(orb.cX, orb.cY));
            for (int i = 0; i < AbstractDungeon.player.orbs.size(); i++) {
                AbstractDungeon.player.orbs.get(i).setSlot(i, AbstractDungeon.player.maxOrbs);
            }
        }
        this.isDone = true;
    }
}
