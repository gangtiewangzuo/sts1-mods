package chiya.enchant;

import basemod.abstracts.CustomRelic;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rooms.AbstractRoom;

import java.util.ArrayList;

/**
 * 附魔相关遗物的公共基类：提供拾取时的选牌流程（参考原版 EmptyCage 的写法）。
 */
public abstract class EnchantRelic extends CustomRelic {
    public interface SelectionHandler {
        void onSelected(ArrayList<AbstractCard> cards);
    }

    private transient SelectionHandler pendingHandler;
    private transient boolean waitingForGrid = false;
    private transient AbstractRoom.RoomPhase savedPhase = null;

    protected EnchantRelic(String id, String imgName, RelicTier tier, LandingSound sfx) {
        super(id, imgName, tier, sfx);
    }

    /**
     * 打开网格选牌。group 为空时立即以空列表回调。
     *
     * @param anyNumber true 表示可选 0~count 张并手动确认；false 表示必须选满 count 张后自动关闭
     */
    protected void startSelection(CardGroup group, int count, boolean anyNumber, String prompt, SelectionHandler handler) {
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
            AbstractDungeon.gridSelectScreen.open(group, count, prompt, false, false, false, false);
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
        ArrayList<AbstractCard> selected = new ArrayList<>(AbstractDungeon.gridSelectScreen.selectedCards);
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

    @Override
    public AbstractRelic makeCopy() {
        try {
            return getClass().getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
