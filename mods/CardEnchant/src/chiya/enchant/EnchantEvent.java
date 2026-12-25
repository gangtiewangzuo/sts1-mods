package chiya.enchant;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.events.AbstractImageEvent;
import com.megacrit.cardcrawl.localization.EventStrings;

import java.util.ArrayList;

/**
 * 附魔相关事件的公共基类：统一处理事件文案、网格选牌回调与结束页。
 */
public abstract class EnchantEvent extends AbstractImageEvent {
    public interface SelectionHandler {
        void onSelected(ArrayList<AbstractCard> cards);
    }

    protected final String eventId;
    protected final String[] desc;
    protected final String[] opt;

    private boolean finished = false;
    private transient SelectionHandler pendingHandler;
    private transient boolean waitingForGrid = false;

    private static String nameOf(String id) {
        return CardCrawlGame.languagePack.getEventString(id).NAME;
    }

    private static String introOf(String id) {
        return CardCrawlGame.languagePack.getEventString(id).DESCRIPTIONS[0];
    }

    protected EnchantEvent(String id, String imgPath) {
        super(nameOf(id), introOf(id), imgPath);
        this.eventId = id;
        EventStrings es = CardCrawlGame.languagePack.getEventString(id);
        this.desc = es.DESCRIPTIONS;
        this.opt = es.OPTIONS;
    }

    protected abstract void onOption(int buttonPressed);

    @Override
    protected final void buttonEffect(int buttonPressed) {
        if (finished) {
            openMap();
            return;
        }
        onOption(buttonPressed);
    }

    protected void finishWith(String bodyText) {
        this.finished = true;
        this.imageEventText.updateBodyText(bodyText);
        this.imageEventText.updateDialogOption(0, EnchantText.t("[ 前进 ]", "[ Proceed ]"));
        this.imageEventText.clearRemainingOptions();
    }

    protected void endEvent() {
        openMap();
    }

    protected void openEnchantSelect(CardGroup group, int count, boolean anyNumber, String prompt, SelectionHandler handler) {
        openGrid(group, count, prompt, false, false, anyNumber, false, handler);
    }

    protected void openUpgradeSelect(CardGroup group, String prompt, SelectionHandler handler) {
        openGrid(group, 1, prompt, true, false, false, false, handler);
    }

    protected void openRemoveSelect(CardGroup group, int count, String prompt, SelectionHandler handler) {
        openGrid(group, count, prompt, false, false, false, true, handler);
    }

    protected void openTransformSelect(CardGroup group, int count, String prompt, SelectionHandler handler) {
        openGrid(group, count, prompt, false, true, false, false, handler);
    }

    private void openGrid(CardGroup group, int count, String prompt, boolean forUpgrade, boolean forTransform,
                          boolean anyNumber, boolean forPurge, SelectionHandler handler) {
        if (group == null || group.group.isEmpty()) {
            if (handler != null) {
                handler.onSelected(new ArrayList<AbstractCard>());
            }
            return;
        }
        pendingHandler = handler;
        waitingForGrid = true;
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
        ArrayList<AbstractCard> selected = new ArrayList<>(AbstractDungeon.gridSelectScreen.selectedCards);
        AbstractDungeon.gridSelectScreen.selectedCards.clear();
        SelectionHandler h = pendingHandler;
        pendingHandler = null;
        if (h != null) {
            h.onSelected(selected);
        }
    }
}
