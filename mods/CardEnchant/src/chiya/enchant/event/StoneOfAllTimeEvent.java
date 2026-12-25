package chiya.enchant.event;

import chiya.enchant.EnchantEvent;
import chiya.enchant.EnchantText;
import chiya.enchant.EnchantUtil;
import chiya.enchant.VigorousEnchant;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.potions.AbstractPotion;
import com.megacrit.cardcrawl.potions.PotionSlot;

/** 永恒之石：喝药抬起（失去随机药水，最大生命 +10）或用力去推（失去 6 生命，攻击牌附魔：活力 8）。 */
public class StoneOfAllTimeEvent extends EnchantEvent {
    public static final String ID = "CardEnchant:StoneOfAllTime";

    public StoneOfAllTimeEvent() {
        super(ID, "images/events/card_enchant/stone_of_all_time.jpg");
        if (hasPotion()) {
            this.imageEventText.setDialogOption(opt[0]);
        } else {
            this.imageEventText.setDialogOption(opt[3], true);
        }
        CardGroup vig = EnchantUtil.deckGroup(new VigorousEnchant());
        if (!vig.group.isEmpty()) {
            this.imageEventText.setDialogOption(opt[1]);
        } else {
            this.imageEventText.setDialogOption(opt[4], true);
        }
    }

    private static boolean hasPotion() {
        if (AbstractDungeon.player == null || AbstractDungeon.player.potions == null) {
            return false;
        }
        for (AbstractPotion p : AbstractDungeon.player.potions) {
            if (p != null && !(p instanceof PotionSlot)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void onOption(int buttonPressed) {
        if (buttonPressed == 0) {
            AbstractPotion p = AbstractDungeon.player.getRandomPotion();
            if (p != null) {
                AbstractDungeon.player.removePotion(p);
                AbstractDungeon.player.increaseMaxHp(10, true);
            }
            finishWith(desc[1]);
        } else if (buttonPressed == 1) {
            AbstractDungeon.player.damage(new DamageInfo(null, 6, DamageInfo.DamageType.HP_LOSS));
            CardGroup group = EnchantUtil.deckGroup(new VigorousEnchant());
            openEnchantSelect(group, 1, false,
                    EnchantText.t("选择一张攻击牌附魔：活力 8", "Choose an Attack to enchant: Vigorous 8"),
                    cards -> {
                        if (!cards.isEmpty()) {
                            EnchantUtil.enchant(cards.get(0), new VigorousEnchant(), 8);
                        }
                        finishWith(desc[2]);
                    });
        }
    }
}
