package chiya.enchant.event;

import chiya.enchant.EnchantEvent;
import chiya.enchant.EnchantText;
import chiya.enchant.EnchantUtil;
import chiya.enchant.SoulsPowerEnchant;
import chiya.enchant.relic.ForgottenSoulRelic;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.cards.curses.Decay;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndObtainEffect;

/** 遗忘之墓：加入腐朽 + 为带消耗的牌附魔：灵魂之力 1；或获得遗物「遗忘之魂」。 */
public class GraveOfTheForgottenEvent extends EnchantEvent {
    public static final String ID = "CardEnchant:GraveOfTheForgotten";

    public GraveOfTheForgottenEvent() {
        super(ID, "images/events/card_enchant/grave_of_the_forgotten.jpg");
        CardGroup group = EnchantUtil.deckGroup(new SoulsPowerEnchant());
        if (!group.group.isEmpty()) {
            this.imageEventText.setDialogOption(opt[0]);
        } else {
            this.imageEventText.setDialogOption(opt[2], true);
        }
        this.imageEventText.setDialogOption(opt[1]);
    }

    @Override
    protected void onOption(int buttonPressed) {
        if (buttonPressed == 0) {
            CardGroup group = EnchantUtil.deckGroup(new SoulsPowerEnchant());
            openEnchantSelect(group, 1, false,
                    EnchantText.t("选择一张带消耗的牌附魔：灵魂之力 1", "Choose an Exhaust card to enchant: Soul's Power 1"),
                    cards -> {
                        if (!cards.isEmpty()) {
                            EnchantUtil.enchant(cards.get(0), new SoulsPowerEnchant(), 1);
                        }
                        AbstractDungeon.effectsQueue.add(new ShowCardAndObtainEffect(
                                new Decay(), Settings.WIDTH / 2.0f, Settings.HEIGHT / 2.0f));
                        finishWith(desc[1]);
                    });
        } else {
            AbstractDungeon.getCurrRoom().spawnRelicAndObtain(Settings.WIDTH / 2.0f, Settings.HEIGHT / 2.0f,
                    new ForgottenSoulRelic());
            finishWith(desc[2]);
        }
    }
}
