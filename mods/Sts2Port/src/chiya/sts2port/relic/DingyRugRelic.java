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

public class DingyRugRelic extends CustomRelic {
    public static final String ID = "Sts2Port:DingyRug";

    public DingyRugRelic() {
        super(ID, "sts2port/dingy_rug.png", RelicTier.SHOP, LandingSound.FLAT);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    public static void applyToRewardCards(RewardItem item) {
        if (item == null || item.cards == null || item.cards.isEmpty()) {
            return;
        }
        AbstractPlayer p = AbstractDungeon.player;
        if (p == null || !p.hasRelic(ID)) {
            return;
        }
        for (int i = 0; i < item.cards.size(); i++) {
            AbstractCard c = item.cards.get(i);
            if (c == null) {
                continue;
            }
            AbstractCard.CardRarity rarity = c.rarity;
            if (rarity != AbstractCard.CardRarity.COMMON && rarity != AbstractCard.CardRarity.UNCOMMON
                    && rarity != AbstractCard.CardRarity.RARE) {
                continue;
            }
            CardGroup classPool = rarity == AbstractCard.CardRarity.RARE ? AbstractDungeon.rareCardPool
                    : (rarity == AbstractCard.CardRarity.UNCOMMON ? AbstractDungeon.uncommonCardPool : AbstractDungeon.commonCardPool);
            int classCount = 0;
            for (AbstractCard x : classPool.group) {
                if (x.rarity == rarity) {
                    classCount++;
                }
            }
            ArrayList<AbstractCard> col = new ArrayList<AbstractCard>();
            for (AbstractCard x : AbstractDungeon.colorlessCardPool.group) {
                if (x.rarity == rarity) {
                    col.add(x);
                }
            }
            if (col.isEmpty()) {
                continue;
            }
            int total = classCount + col.size();
            if (AbstractDungeon.cardRandomRng.random(total - 1) < col.size()) {
                AbstractCard pick = col.get(AbstractDungeon.cardRandomRng.random(col.size() - 1));
                int guard = 0;
                boolean dupe = true;
                while (dupe && guard < 30) {
                    guard++;
                    dupe = false;
                    for (AbstractCard other : item.cards) {
                        if (other != c && other != null && other.cardID.equals(pick.cardID)) {
                            dupe = true;
                            break;
                        }
                    }
                    if (dupe) {
                        pick = col.get(AbstractDungeon.cardRandomRng.random(col.size() - 1));
                    }
                }
                item.cards.set(i, pick.makeCopy());
            }
        }
    }

    @Override
    public AbstractRelic makeCopy() {
        return new DingyRugRelic();
    }
}
