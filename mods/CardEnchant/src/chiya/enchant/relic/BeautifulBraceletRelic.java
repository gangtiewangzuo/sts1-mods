package chiya.enchant.relic;

import chiya.enchant.EnchantRelic;
import chiya.enchant.EnchantUtil;
import chiya.enchant.SwiftEnchant;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.relics.AbstractRelic;

import java.util.ArrayList;

/** 华美手镯：拾起时，为牌组中随机 4 张牌附魔：迅速 2。 */
public class BeautifulBraceletRelic extends EnchantRelic {
    public static final String ID = "CardEnchant:BeautifulBracelet";

    public BeautifulBraceletRelic() {
        super(ID, "card_enchant/beautiful_bracelet.png", RelicTier.BOSS, LandingSound.CLINK);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void onEquip() {
        CardGroup eligible = EnchantUtil.deckGroup(new SwiftEnchant());
        ArrayList<AbstractCard> list = EnchantUtil.shuffled(eligible.group);
        int n = Math.min(4, list.size());
        for (int i = 0; i < n; i++) {
            EnchantUtil.enchant(list.get(i), new SwiftEnchant(), 2);
        }
        flash();
    }

    @Override
    public AbstractRelic makeCopy() {
        return new BeautifulBraceletRelic();
    }
}
