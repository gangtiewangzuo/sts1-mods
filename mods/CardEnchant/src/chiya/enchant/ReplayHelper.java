package chiya.enchant;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardQueueItem;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.rooms.AbstractRoom;

/**
 * 参考 DoubleTapPower / BurstPower / EchoPower 的重复打出实现。
 */
public final class ReplayHelper {
    private ReplayHelper() {
    }

    public static void queueReplay(AbstractCard card, AbstractCreature target) {
        if (card == null || AbstractDungeon.player == null || AbstractDungeon.actionManager == null) {
            return;
        }
        AbstractRoom room = null;
        try {
            if (AbstractDungeon.currMapNode != null) {
                room = AbstractDungeon.getCurrRoom();
            }
        } catch (Throwable ignored) {
        }
        if (room == null || room.phase != AbstractRoom.RoomPhase.COMBAT) {
            return;
        }
        AbstractMonster m = target instanceof AbstractMonster ? (AbstractMonster) target : null;
        if (m == null && (card.target == AbstractCard.CardTarget.ENEMY
                || card.target == AbstractCard.CardTarget.SELF_AND_ENEMY)) {
            try {
                if (AbstractDungeon.getMonsters() != null) {
                    m = AbstractDungeon.getMonsters().getRandomMonster(null, true, AbstractDungeon.cardRandomRng);
                }
            } catch (Throwable ignored) {
            }
        }
        AbstractCard tmp = card.makeSameInstanceOf();
        AbstractDungeon.player.limbo.addToBottom(tmp);
        tmp.current_x = card.current_x;
        tmp.current_y = card.current_y;
        tmp.target_x = (float) Settings.WIDTH / 2.0f - 300.0f * Settings.scale;
        tmp.target_y = (float) Settings.HEIGHT / 2.0f;
        if (m != null) {
            tmp.calculateCardDamage(m);
        }
        tmp.purgeOnUse = true;
        AbstractDungeon.actionManager.addCardQueueItem(new CardQueueItem(tmp, m, card.energyOnUse, true, true), true);
    }
}
