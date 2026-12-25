package chiya.sts2port.ui;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.ui.campfire.AbstractCampfireOption;

import java.lang.reflect.Method;

/** 营火选项「烹饪」：从牌组中移除 2 张牌并获得 5 点最大生命值（切肉刀提供）。 */
public class CookCampfireOption extends AbstractCampfireOption {
    public static boolean pendingCook = false;

    private static boolean eternalLookupDone = false;
    private static Method eternalCheck = null;

    private static boolean zh() {
        return Settings.language != null && Settings.language.name().startsWith("ZH");
    }

    public CookCampfireOption() {
        this.label = zh() ? "烹饪" : "Cook";
        this.description = zh() ? "从牌组中移除 2 张牌，获得 5 点最大生命值。"
                : "Remove 2 cards from your Deck and gain 5 Max HP.";
        this.usable = removableCount() >= 2;
        this.img = ImageMaster.CAMPFIRE_REST_BUTTON;
    }

    /** 卡牌附魔 mod 的「特兹卡塔拉的余烬」会拦截从牌组移除，这类牌不能出现在烹饪候选里。 */
    private static boolean isEternal(AbstractCard c) {
        if (c == null) {
            return false;
        }
        if (!eternalLookupDone) {
            eternalLookupDone = true;
            try {
                Class<?> cls = Class.forName("chiya.enchant.TezcataraEmberEnchant");
                eternalCheck = cls.getMethod("hasEternal", AbstractCard.class);
            } catch (Throwable ignored) {
                eternalCheck = null;
            }
        }
        if (eternalCheck == null) {
            return false;
        }
        try {
            Object r = eternalCheck.invoke(null, c);
            return r instanceof Boolean && (Boolean) r;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** 烹饪可选的牌：可移除、未装在瓶子里、且没有无法移除的附魔（与原版净化一致）。 */
    private static CardGroup cookableCards() {
        CardGroup out = new CardGroup(CardGroup.CardGroupType.UNSPECIFIED);
        if (AbstractDungeon.player == null || AbstractDungeon.player.masterDeck == null) {
            return out;
        }
        CardGroup noBottle = CardGroup.getGroupWithoutBottledCards(
                AbstractDungeon.player.masterDeck.getPurgeableCards());
        for (AbstractCard c : noBottle.group) {
            if (c != null && !isEternal(c)) {
                out.group.add(c);
            }
        }
        return out;
    }

    private static int removableCount() {
        return cookableCards().group.size();
    }

    @Override
    public void useOption() {
        if (!this.usable || AbstractDungeon.player == null) {
            return;
        }
        CardGroup group = cookableCards();
        if (group.group.size() < 2) {
            return;
        }
        pendingCook = true;
        AbstractDungeon.gridSelectScreen.open(group, 2,
                zh() ? "选择 2 张牌移除" : "Choose 2 cards to remove", false, false, false, true);
    }
}
