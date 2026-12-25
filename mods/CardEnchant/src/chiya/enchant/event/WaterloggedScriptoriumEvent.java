package chiya.enchant.event;

import chiya.enchant.EnchantEvent;
import chiya.enchant.EnchantText;
import chiya.enchant.EnchantUtil;
import chiya.enchant.SteadyEnchant;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/** 水漫缮写室：最大生命 +6；或花 55 金为 1 张牌附魔：稳定；或花 99 金为 2 张牌附魔：稳定。 */
public class WaterloggedScriptoriumEvent extends EnchantEvent {
    public static final String ID = "CardEnchant:WaterloggedScriptorium";

    public WaterloggedScriptoriumEvent() {
        super(ID, "images/events/card_enchant/waterlogged_scriptorium.jpg");
        int gold = AbstractDungeon.player != null ? AbstractDungeon.player.gold : 0;
        CardGroup steady = EnchantUtil.deckGroup(new SteadyEnchant());

        this.imageEventText.setDialogOption(opt[0]);

        if (gold >= 55 && steady.group.size() >= 1) {
            this.imageEventText.setDialogOption(opt[1]);
        } else if (gold < 55) {
            this.imageEventText.setDialogOption(opt[4], true);
        } else {
            this.imageEventText.setDialogOption(opt[6], true);
        }

        if (gold >= 99 && steady.group.size() >= 2) {
            this.imageEventText.setDialogOption(opt[2]);
        } else if (gold < 99) {
            this.imageEventText.setDialogOption(opt[5], true);
        } else {
            this.imageEventText.setDialogOption(opt[7], true);
        }
    }

    @Override
    protected void onOption(int buttonPressed) {
        if (buttonPressed == 0) {
            AbstractDungeon.player.increaseMaxHp(6, true);
            finishWith(desc[1]);
        } else if (buttonPressed == 1) {
            AbstractDungeon.player.loseGold(55);
            CardGroup group = EnchantUtil.deckGroup(new SteadyEnchant());
            openEnchantSelect(group, 1, false,
                    EnchantText.t("选择一张牌附魔：稳定 1", "Choose a card to enchant: Steady 1"),
                    cards -> {
                        if (!cards.isEmpty()) {
                            EnchantUtil.enchant(cards.get(0), new SteadyEnchant(), 1);
                        }
                        finishWith(desc[2]);
                    });
        } else if (buttonPressed == 2) {
            AbstractDungeon.player.loseGold(99);
            CardGroup group = EnchantUtil.deckGroup(new SteadyEnchant());
            openEnchantSelect(group, 2, false,
                    EnchantText.t("选择 2 张牌附魔：稳定 1", "Choose 2 cards to enchant: Steady 1"),
                    cards -> {
                        for (AbstractCard c : cards) {
                            EnchantUtil.enchant(c, new SteadyEnchant(), 1);
                        }
                        finishWith(desc[3]);
                    });
        }
    }
}
