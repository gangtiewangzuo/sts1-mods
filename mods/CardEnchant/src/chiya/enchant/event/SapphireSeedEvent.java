package chiya.enchant.event;

import chiya.enchant.EnchantEvent;
import chiya.enchant.EnchantText;
import chiya.enchant.EnchantUtil;
import chiya.enchant.SownEnchant;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.vfx.UpgradeShineEffect;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardBrieflyEffect;

/** 蓝宝石种子：吃下（回复 9 生命并升级 1 张牌）或种植（附魔：播种 1）。 */
public class SapphireSeedEvent extends EnchantEvent {
    public static final String ID = "CardEnchant:SapphireSeed";

    public SapphireSeedEvent() {
        super(ID, "images/events/card_enchant/sapphire_seed.jpg");
        boolean canUpgrade = AbstractDungeon.player != null && AbstractDungeon.player.masterDeck != null
                && AbstractDungeon.player.masterDeck.hasUpgradableCards();
        if (canUpgrade) {
            this.imageEventText.setDialogOption(opt[0]);
        } else {
            this.imageEventText.setDialogOption(opt[3], true);
        }
        CardGroup sown = EnchantUtil.deckGroup(new SownEnchant());
        if (!sown.group.isEmpty()) {
            this.imageEventText.setDialogOption(opt[1]);
        } else {
            this.imageEventText.setDialogOption(opt[4], true);
        }
    }

    @Override
    protected void onOption(int buttonPressed) {
        if (buttonPressed == 0) {
            AbstractDungeon.player.heal(9);
            CardGroup group = AbstractDungeon.player.masterDeck.getUpgradableCards();
            openUpgradeSelect(group,
                    EnchantText.t("选择一张牌升级", "Choose a card to upgrade"),
                    cards -> {
                        if (!cards.isEmpty()) {
                            AbstractCard c = cards.get(0);
                            c.upgrade();
                            AbstractDungeon.player.bottledCardUpgradeCheck(c);
                            AbstractDungeon.topLevelEffects.add(new ShowCardBrieflyEffect(c.makeStatEquivalentCopy()));
                            AbstractDungeon.topLevelEffects.add(new UpgradeShineEffect(
                                    Settings.WIDTH / 2.0f, Settings.HEIGHT / 2.0f));
                        }
                        finishWith(desc[1]);
                    });
        } else if (buttonPressed == 1) {
            CardGroup group = EnchantUtil.deckGroup(new SownEnchant());
            openEnchantSelect(group, 1, false,
                    EnchantText.t("选择一张牌附魔：播种 1", "Choose a card to enchant: Sown 1"),
                    cards -> {
                        if (!cards.isEmpty()) {
                            EnchantUtil.enchant(cards.get(0), new SownEnchant(), 1);
                        }
                        finishWith(desc[2]);
                    });
        }
    }
}
