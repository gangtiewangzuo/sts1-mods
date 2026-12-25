package chiya.enchant.event;

import chiya.enchant.CorruptedEnchant;
import chiya.enchant.EnchantEvent;
import chiya.enchant.EnchantText;
import chiya.enchant.EnchantUtil;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndObtainEffect;

/** 共生体：为一张攻击牌附魔：腐化 1；或变化一张牌。 */
public class SymbioteEvent extends EnchantEvent {
    public static final String ID = "CardEnchant:Symbiote";

    public SymbioteEvent() {
        super(ID, "images/events/card_enchant/symbiote.jpg");
        CardGroup corr = EnchantUtil.deckGroup(new CorruptedEnchant());
        if (!corr.group.isEmpty()) {
            this.imageEventText.setDialogOption(opt[0]);
        } else {
            this.imageEventText.setDialogOption(opt[3], true);
        }
        CardGroup trans = CardGroup.getGroupWithoutBottledCards(EnchantUtil.purgeableGroup(null));
        if (!trans.group.isEmpty()) {
            this.imageEventText.setDialogOption(opt[1]);
        } else {
            this.imageEventText.setDialogOption(opt[4], true);
        }
    }

    @Override
    protected void onOption(int buttonPressed) {
        if (buttonPressed == 0) {
            CardGroup group = EnchantUtil.deckGroup(new CorruptedEnchant());
            openEnchantSelect(group, 1, false,
                    EnchantText.t("选择一张攻击牌附魔：腐化 1", "Choose an Attack to enchant: Corrupted 1"),
                    cards -> {
                        if (!cards.isEmpty()) {
                            EnchantUtil.enchant(cards.get(0), new CorruptedEnchant(), 1);
                        }
                        finishWith(desc[1]);
                    });
        } else if (buttonPressed == 1) {
            CardGroup trans = CardGroup.getGroupWithoutBottledCards(EnchantUtil.purgeableGroup(null));
            openTransformSelect(trans, 1,
                    EnchantText.t("选择一张牌变化", "Choose a card to transform"),
                    cards -> {
                        if (!cards.isEmpty()) {
                            AbstractCard old = cards.get(0);
                            AbstractDungeon.player.masterDeck.removeCard(old);
                            AbstractDungeon.transformCard(old, false, AbstractDungeon.miscRng);
                            AbstractCard nc = AbstractDungeon.getTransformedCard();
                            if (nc != null) {
                                AbstractDungeon.effectsQueue.add(new ShowCardAndObtainEffect(nc,
                                        Settings.WIDTH / 2.0f, Settings.HEIGHT / 2.0f));
                            }
                        }
                        finishWith(desc[2]);
                    });
        }
    }
}
