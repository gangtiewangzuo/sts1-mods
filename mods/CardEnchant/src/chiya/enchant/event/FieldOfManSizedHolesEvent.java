package chiya.enchant.event;

import chiya.enchant.EnchantEvent;
import chiya.enchant.EnchantText;
import chiya.enchant.EnchantUtil;
import chiya.enchant.PerfectFitEnchant;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.cards.curses.Normality;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.vfx.cardManip.PurgeCardEffect;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndObtainEffect;

/** 人形洞穴之地：移除 2 张牌 + 凡庸，或为一张牌附魔：完美契合 1。 */
public class FieldOfManSizedHolesEvent extends EnchantEvent {
    public static final String ID = "CardEnchant:FieldOfManSizedHoles";

    public FieldOfManSizedHolesEvent() {
        super(ID, "images/events/card_enchant/field_of_man_sized_holes.jpg");
        CardGroup purgeable = EnchantUtil.purgeableGroup(null);
        if (purgeable.group.size() >= 2) {
            this.imageEventText.setDialogOption(opt[0]);
        } else {
            this.imageEventText.setDialogOption(opt[3], true);
        }
        CardGroup fit = EnchantUtil.deckGroup(new PerfectFitEnchant());
        if (!fit.group.isEmpty()) {
            this.imageEventText.setDialogOption(opt[1]);
        } else {
            this.imageEventText.setDialogOption(opt[4], true);
        }
    }

    @Override
    protected void onOption(int buttonPressed) {
        if (buttonPressed == 0) {
            CardGroup group = EnchantUtil.purgeableGroup(null);
            openRemoveSelect(group, 2,
                    EnchantText.t("选择 2 张牌移除", "Choose 2 cards to remove"),
                    cards -> {
                        for (AbstractCard c : cards) {
                            c.untip();
                            c.unhover();
                            AbstractDungeon.topLevelEffects.add(new PurgeCardEffect(c,
                                    Settings.WIDTH / 3.0f, Settings.HEIGHT / 2.0f));
                            AbstractDungeon.player.masterDeck.removeCard(c);
                        }
                        AbstractDungeon.effectsQueue.add(new ShowCardAndObtainEffect(
                                new Normality(), Settings.WIDTH / 2.0f, Settings.HEIGHT / 2.0f));
                        finishWith(desc[1]);
                    });
        } else if (buttonPressed == 1) {
            CardGroup group = EnchantUtil.deckGroup(new PerfectFitEnchant());
            openEnchantSelect(group, 1, false,
                    EnchantText.t("选择一张牌附魔：完美契合 1", "Choose a card to enchant: Perfect Fit 1"),
                    cards -> {
                        if (!cards.isEmpty()) {
                            EnchantUtil.enchant(cards.get(0), new PerfectFitEnchant(), 1);
                        }
                        finishWith(desc[2]);
                    });
        }
    }
}
