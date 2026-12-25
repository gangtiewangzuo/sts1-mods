package chiya.sts2port.relic;

import basemod.abstracts.CustomRelic;
import chiya.sts2port.*;
import chiya.sts2port.action.*;
import chiya.sts2port.card.*;
import chiya.sts2port.orbs.*;
import chiya.sts2port.power.*;
import chiya.sts2port.potion.PotionShapedRockPotion;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.actions.defect.*;
import com.megacrit.cardcrawl.actions.utility.*;
import com.megacrit.cardcrawl.actions.unique.LoseEnergyAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.cards.tempCards.Shiv;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.*;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.orbs.*;
import com.megacrit.cardcrawl.potions.*;
import com.megacrit.cardcrawl.powers.*;
import com.megacrit.cardcrawl.relics.*;
import com.megacrit.cardcrawl.rewards.RewardItem;
import com.megacrit.cardcrawl.rooms.*;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndAddToHandEffect;

import java.util.ArrayList;

public class LastingCandyRelic extends CustomRelic {
    public static final String ID = "Sts2Port:LastingCandy";
    private int combatRewardsSeen = 0;

    public LastingCandyRelic() {
        super(ID, "sts2port/lasting_candy.png", RelicTier.UNCOMMON, LandingSound.FLAT);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    public static void applyToReward(RewardItem item) {
        if (item == null || item.cards == null || item.cards.isEmpty()) {
            return;
        }
        if (!(AbstractDungeon.getCurrRoom() instanceof MonsterRoom)) {
            return;
        }
        AbstractPlayer p = AbstractDungeon.player;
        if (p == null || !p.hasRelic(ID)) {
            return;
        }
        AbstractRelic r = p.getRelic(ID);
        if (!(r instanceof LastingCandyRelic)) {
            return;
        }
        LastingCandyRelic relic = (LastingCandyRelic) r;
        relic.combatRewardsSeen++;
        relic.counter = relic.combatRewardsSeen % 2;
        if (relic.combatRewardsSeen % 2 == 0) {
            return;
        }
        ArrayList<AbstractCard> pool = new ArrayList<AbstractCard>();
        for (AbstractCard c : AbstractDungeon.srcCommonCardPool.group) {
            if (c.type == AbstractCard.CardType.POWER) {
                pool.add(c);
            }
        }
        for (AbstractCard c : AbstractDungeon.srcUncommonCardPool.group) {
            if (c.type == AbstractCard.CardType.POWER) {
                pool.add(c);
            }
        }
        for (AbstractCard c : AbstractDungeon.srcRareCardPool.group) {
            if (c.type == AbstractCard.CardType.POWER) {
                pool.add(c);
            }
        }
        if (pool.isEmpty()) {
            return;
        }
        ArrayList<AbstractCard> filtered = new ArrayList<AbstractCard>();
        for (AbstractCard c : pool) {
            boolean dupe = false;
            for (AbstractCard o : item.cards) {
                if (o != null && o.cardID.equals(c.cardID)) {
                    dupe = true;
                    break;
                }
            }
            if (!dupe) {
                filtered.add(c);
            }
        }
        ArrayList<AbstractCard> use = filtered.isEmpty() ? pool : filtered;
        AbstractCard pick = use.get(AbstractDungeon.cardRandomRng.random(use.size() - 1));
        item.cards.add(pick.makeCopy());
        relic.flash();
    }

    @Override
    public AbstractRelic makeCopy() {
        return new LastingCandyRelic();
    }
}
