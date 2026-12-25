package chiya.enchant.event;

import chiya.enchant.EnchantEvent;
import chiya.enchant.EnchantText;
import chiya.enchant.EnchantUtil;
import chiya.enchant.SpiralEnchant;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/** 螺旋漩涡：为一张基础打击/防御附魔：涡旋 1；或回复 33% 最大生命。 */
public class SpiralingWhirlpoolEvent extends EnchantEvent {
    public static final String ID = "CardEnchant:SpiralingWhirlpool";

    public SpiralingWhirlpoolEvent() {
        super(ID, "images/events/card_enchant/spiraling_whirlpool.jpg");
        CardGroup group = EnchantUtil.deckGroup(new SpiralEnchant());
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
            CardGroup group = EnchantUtil.deckGroup(new SpiralEnchant());
            openEnchantSelect(group, 1, false,
                    EnchantText.t("选择一张基础打击/防御附魔：涡旋 1", "Choose a Basic Strike/Defend to enchant: Spiral 1"),
                    cards -> {
                        if (!cards.isEmpty()) {
                            EnchantUtil.enchant(cards.get(0), new SpiralEnchant(), 1);
                        }
                        finishWith(desc[1]);
                    });
        } else if (buttonPressed == 1) {
            int heal = (int) (AbstractDungeon.player.maxHealth * 0.33f);
            if (heal > 0) {
                AbstractDungeon.player.heal(heal);
            }
            finishWith(desc[2]);
        }
    }
}
