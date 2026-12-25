package chiya.enchant.event;

import chiya.enchant.EnchantEvent;
import chiya.enchant.EnchantText;
import chiya.enchant.EnchantUtil;
import chiya.enchant.NimbleEnchant;
import chiya.enchant.SharpEnchant;
import chiya.enchant.SwiftEnchant;
import com.megacrit.cardcrawl.cards.CardGroup;

/** 自助指南：攻击牌→锋利 2 / 技能牌→灵巧 2 / 能力牌→迅速 2。 */
public class SelfHelpBookEvent extends EnchantEvent {
    public static final String ID = "CardEnchant:SelfHelpBook";

    private transient CardGroup attackGroup;
    private transient CardGroup skillGroup;
    private transient CardGroup powerGroup;

    public SelfHelpBookEvent() {
        super(ID, "images/events/card_enchant/self_help_book.jpg");
        attackGroup = EnchantUtil.deckGroup(new SharpEnchant());
        skillGroup = EnchantUtil.deckGroup(new NimbleEnchant());
        powerGroup = EnchantUtil.deckGroup(new SwiftEnchant());
        if (attackGroup.group.isEmpty() && skillGroup.group.isEmpty() && powerGroup.group.isEmpty()) {
            this.imageEventText.setDialogOption(opt[3]);
        } else {
            this.imageEventText.setDialogOption(attackGroup.group.isEmpty() ? opt[4] : opt[0],
                    attackGroup.group.isEmpty());
            this.imageEventText.setDialogOption(skillGroup.group.isEmpty() ? opt[5] : opt[1],
                    skillGroup.group.isEmpty());
            this.imageEventText.setDialogOption(powerGroup.group.isEmpty() ? opt[6] : opt[2],
                    powerGroup.group.isEmpty());
        }
    }

    @Override
    protected void onOption(int buttonPressed) {
        if (buttonPressed == 0) {
            openEnchantSelect(attackGroup, 1, false,
                    EnchantText.t("选择一张攻击牌附魔：锋利 2", "Choose an Attack to enchant: Sharp 2"),
                    cards -> {
                        if (!cards.isEmpty()) {
                            EnchantUtil.enchant(cards.get(0), new SharpEnchant(), 2);
                        }
                        finishWith(desc[1]);
                    });
        } else if (buttonPressed == 1) {
            openEnchantSelect(skillGroup, 1, false,
                    EnchantText.t("选择一张技能牌附魔：灵巧 2", "Choose a Skill to enchant: Nimble 2"),
                    cards -> {
                        if (!cards.isEmpty()) {
                            EnchantUtil.enchant(cards.get(0), new NimbleEnchant(), 2);
                        }
                        finishWith(desc[2]);
                    });
        } else if (buttonPressed == 2) {
            openEnchantSelect(powerGroup, 1, false,
                    EnchantText.t("选择一张能力牌附魔：迅速 2", "Choose a Power to enchant: Swift 2"),
                    cards -> {
                        if (!cards.isEmpty()) {
                            EnchantUtil.enchant(cards.get(0), new SwiftEnchant(), 2);
                        }
                        finishWith(desc[3]);
                    });
        } else {
            endEvent();
        }
    }
}
