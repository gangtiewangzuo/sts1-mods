package chiya.sts2port.relic;

import basemod.abstracts.CustomRelic;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.rooms.AbstractRoom;

import java.util.ArrayList;

/**
 * 阶段4 遗物公共基类：提供拾取时的网格选牌流程（参考原版 EmptyCage / CardEnchant 的写法）。
 */
public abstract class Sts2Relic extends CustomRelic {
    public interface SelectionHandler {
        void onSelected(ArrayList<AbstractCard> cards);
    }

    private transient SelectionHandler pendingHandler;
    private transient boolean waitingForGrid = false;
    private transient AbstractRoom.RoomPhase savedPhase = null;

    protected Sts2Relic(String id, String imgName, RelicTier tier, LandingSound sfx) {
        super(id, imgName, tier, sfx);
    }

    protected void startSelection(CardGroup group, int count, boolean anyNumber, String prompt, SelectionHandler handler) {
        startSelection(group, count, anyNumber, prompt, false, false, false, handler);
    }

    protected void startSelection(CardGroup group, int count, boolean anyNumber, String prompt,
                                  boolean forUpgrade, boolean forTransform, boolean forPurge, SelectionHandler handler) {
        if (group == null || group.group.isEmpty()) {
            if (handler != null) {
                handler.onSelected(new ArrayList<AbstractCard>());
            }
            return;
        }
        pendingHandler = handler;
        waitingForGrid = true;
        try {
            AbstractRoom room = AbstractDungeon.getCurrRoom();
            if (room != null && room.phase != AbstractRoom.RoomPhase.COMBAT) {
                savedPhase = room.phase;
                room.phase = AbstractRoom.RoomPhase.INCOMPLETE;
            }
        } catch (Throwable ignored) {
        }
        if (AbstractDungeon.isScreenUp) {
            AbstractDungeon.dynamicBanner.hide();
            AbstractDungeon.overlayMenu.cancelButton.hide();
            AbstractDungeon.previousScreen = AbstractDungeon.screen;
        }
        if (anyNumber) {
            AbstractDungeon.gridSelectScreen.open(group, count, true, prompt);
        } else {
            AbstractDungeon.gridSelectScreen.open(group, count, prompt, forUpgrade, forTransform, false, forPurge);
        }
    }

    @Override
    public void update() {
        super.update();
        if (!waitingForGrid) {
            return;
        }
        if (AbstractDungeon.screen == AbstractDungeon.CurrentScreen.GRID) {
            return;
        }
        waitingForGrid = false;
        ArrayList<AbstractCard> selected = new ArrayList<AbstractCard>(AbstractDungeon.gridSelectScreen.selectedCards);
        AbstractDungeon.gridSelectScreen.selectedCards.clear();
        try {
            AbstractRoom room = AbstractDungeon.getCurrRoom();
            if (room != null && room.phase == AbstractRoom.RoomPhase.INCOMPLETE) {
                room.phase = savedPhase != null ? savedPhase : AbstractRoom.RoomPhase.COMPLETE;
            }
        } catch (Throwable ignored) {
        }
        savedPhase = null;
        SelectionHandler h = pendingHandler;
        pendingHandler = null;
        if (h != null) {
            h.onSelected(selected);
        }
    }
}
