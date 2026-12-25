package chiya.sts2port.action;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.GameActionManager;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;

import java.util.ArrayList;

/** 低语耳环：瓦库自动打出玩家第一回合的手牌（最多 13 张，按当前能量预算）。 */
public class VakuuAutoPlayAction extends AbstractGameAction {
    private boolean done = false;

    @Override
    public void update() {
        if (this.done) {
            this.isDone = true;
            return;
        }
        this.done = true;
        if (AbstractDungeon.player == null || AbstractDungeon.getCurrRoom() == null
                || AbstractDungeon.getCurrRoom().phase != com.megacrit.cardcrawl.rooms.AbstractRoom.RoomPhase.COMBAT) {
            this.isDone = true;
            return;
        }
        if (GameActionManager.turn != 1) {
            this.isDone = true;
            return;
        }
        int budget = EnergyPanel.totalCount;
        int played = 0;
        ArrayList<AbstractCard> snapshot = new ArrayList<AbstractCard>(AbstractDungeon.player.hand.group);
        for (AbstractCard c : snapshot) {
            if (played >= 13) {
                break;
            }
            if (c == null || !AbstractDungeon.player.hand.group.contains(c)) {
                continue;
            }
            if (c.costForTurn == -1) {
                continue;
            }
            int cost = c.freeToPlay() ? 0 : Math.max(0, c.costForTurn);
            if (cost > budget) {
                continue;
            }
            AbstractMonster target = null;
            if (c.target == AbstractCard.CardTarget.ENEMY || c.target == AbstractCard.CardTarget.SELF_AND_ENEMY) {
                target = AbstractDungeon.getMonsters().getRandomMonster(null, true, AbstractDungeon.cardRandomRng);
            }
            if (!c.canUse(AbstractDungeon.player, target)) {
                continue;
            }
            budget -= cost;
            played++;
            AutoPlayUtils.playFromPile(c, AbstractDungeon.player.hand, target, false);
        }
        this.isDone = true;
    }
}
