package chiya.enchant.event;

import chiya.enchant.EnchantEvent;
import chiya.enchant.EnchantText;
import chiya.enchant.EnchantUtil;
import chiya.enchant.SlitherEnchant;
import com.megacrit.cardcrawl.cards.CardGroup;

/**
 * 木雕：蛇——为一张牌附魔：蛇行 1。
 * 尖塔1 没有「啄击」「坚韧之环」，因此鸟/圆环两个变化选项暂不实现，只保留蛇与离开。
 */
public class WoodCarvingsEvent extends EnchantEvent {
    public static final String ID = "CardEnchant:WoodCarvings";

    public WoodCarvingsEvent() {
        super(ID, "images/events/card_enchant/wood_carvings.jpg");
        CardGroup group = EnchantUtil.deckGroup(new SlitherEnchant());
        if (!group.group.isEmpty()) {
            this.imageEventText.setDialogOption(opt[0]);
        } else {
            this.imageEventText.setDialogOption(opt[3], true);
        }
        this.imageEventText.setDialogOption(opt[1]);
    }

    @Override
    protected void onOption(int buttonPressed) {
        if (buttonPressed == 0) {
            CardGroup group = EnchantUtil.deckGroup(new SlitherEnchant());
            openEnchantSelect(group, 1, false,
                    EnchantText.t("选择一张牌附魔：蛇行 1", "Choose a card to enchant: Slither 1"),
                    cards -> {
                        if (!cards.isEmpty()) {
                            EnchantUtil.enchant(cards.get(0), new SlitherEnchant(), 1);
                        }
                        finishWith(desc[1]);
                    });
        } else {
            endEvent();
        }
    }
}
