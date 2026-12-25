package chiya.sts2port.action;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.cards.CardQueueItem;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;

/** 自动打出卡牌的公共工具。 */
public final class AutoPlayUtils {
    private AutoPlayUtils() {
    }

    public static AbstractMonster randomTarget() {
        return AbstractDungeon.getMonsters().getRandomMonster(null, true, AbstractDungeon.cardRandomRng);
    }

    /**
     * 从指定牌堆移除卡牌并自动打出（免费）。
     */
    public static void playFromPile(AbstractCard card, CardGroup pile, AbstractMonster target, boolean free) {
        if (card == null) {
            return;
        }
        if (pile != null) {
            pile.group.remove(card);
        }
        card.unhover();
        card.lighten(true);
        card.setAngle(0.0f);
        card.drawScale = 0.12f;
        card.targetDrawScale = 0.75f;
        card.current_x = CardGroup.DRAW_PILE_X;
        card.current_y = CardGroup.DRAW_PILE_Y;
        AbstractDungeon.player.limbo.addToBottom(card);
        if (free) {
            card.freeToPlayOnce = true;
        }
        AbstractMonster t = target;
        if (t == null && (card.target == AbstractCard.CardTarget.ENEMY || card.target == AbstractCard.CardTarget.SELF_AND_ENEMY)) {
            t = randomTarget();
        }
        AbstractDungeon.actionManager.addCardQueueItem(
                new CardQueueItem(card, t, EnergyPanel.getCurrentEnergy(), true, true), true);
    }
}
