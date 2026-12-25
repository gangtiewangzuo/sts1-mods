package chiya.enchant;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.utility.NewQueueCardAction;
import com.megacrit.cardcrawl.actions.utility.UnlimboAction;
import com.megacrit.cardcrawl.actions.utility.WaitAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.rooms.AbstractRoom;

import java.util.ArrayList;
import java.util.List;

/**
 * 首回合抽牌后自动打出所有带「注能」附魔的技能牌（参考 PlayTopCardAction 的实现）。
 */
public class ImbuedAutoPlayAction extends AbstractGameAction {
    public ImbuedAutoPlayAction() {
        this.duration = 0.0f;
        this.actionType = ActionType.SPECIAL;
    }

    @Override
    public void update() {
        AbstractRoom room = null;
        try {
            room = AbstractDungeon.getCurrRoom();
        } catch (Throwable ignored) {
        }
        if (AbstractDungeon.player == null || room == null || room.phase != AbstractRoom.RoomPhase.COMBAT) {
            this.isDone = true;
            return;
        }
        List<AbstractCard> toPlay = new ArrayList<>();
        for (AbstractCard c : AbstractDungeon.player.hand.group) {
            if (c != null && EnchantState.hasModifier(c, ImbuedEnchant.class)) {
                toPlay.add(c);
            }
        }
        for (AbstractCard c : AbstractDungeon.player.drawPile.group) {
            if (c != null && EnchantState.hasModifier(c, ImbuedEnchant.class)) {
                toPlay.add(c);
            }
        }
        for (AbstractCard card : toPlay) {
            AbstractCreature target = pickTarget(card);
            if (AbstractDungeon.player.drawPile.group.contains(card)) {
                AbstractDungeon.player.drawPile.group.remove(card);
                if (AbstractDungeon.getCurrRoom() != null) {
                    AbstractDungeon.getCurrRoom().souls.remove(card);
                }
                AbstractDungeon.player.limbo.group.add(card);
                card.current_y = -200.0f * Settings.scale;
                card.target_x = (float) Settings.WIDTH / 2.0f + 200.0f * Settings.xScale;
                card.target_y = (float) Settings.HEIGHT / 2.0f;
                card.targetAngle = 0.0f;
                card.lighten(false);
                card.drawScale = 0.12f;
                card.targetDrawScale = 0.75f;
                card.applyPowers();
                addToTop(new NewQueueCardAction(card, target, false, true));
                addToTop(new UnlimboAction(card));
                if (!Settings.FAST_MODE) {
                    addToTop(new WaitAction(Settings.ACTION_DUR_MED));
                } else {
                    addToTop(new WaitAction(Settings.ACTION_DUR_FASTER));
                }
            } else {
                addToTop(new NewQueueCardAction(card, target, false, true));
            }
        }
        this.isDone = true;
    }

    private static AbstractCreature pickTarget(AbstractCard card) {
        if (card != null && (card.target == AbstractCard.CardTarget.ENEMY
                || card.target == AbstractCard.CardTarget.SELF_AND_ENEMY)
                && AbstractDungeon.getMonsters() != null) {
            AbstractMonster m = AbstractDungeon.getMonsters().getRandomMonster(null, true, AbstractDungeon.cardRandomRng);
            return m;
        }
        return null;
    }
}
