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

public class VambraceRelic extends CustomRelic {
    public static final String ID = "Sts2Port:Vambrace";
    private boolean usedThisCombat = false;

    public VambraceRelic() {
        super(ID, "sts2port/vambrace.png", RelicTier.UNCOMMON, LandingSound.HEAVY);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void atPreBattle() {
        this.usedThisCombat = false;
    }

    public boolean isActive() {
        return !this.usedThisCombat;
    }

    public void markUsed() {
        this.usedThisCombat = true;
        this.flash();
    }

    public static boolean shouldDouble(AbstractCard c) {
        if (c == null || AbstractDungeon.player == null) {
            return false;
        }
        if (c.baseBlock <= 0 || c.type == AbstractCard.CardType.STATUS || c.type == AbstractCard.CardType.CURSE) {
            return false;
        }
        AbstractRelic r = AbstractDungeon.player.getRelic(ID);
        return r instanceof VambraceRelic && ((VambraceRelic) r).isActive();
    }

    public static void markIfTriggered(AbstractCard c) {
        if (c == null || AbstractDungeon.player == null) {
            return;
        }
        if (c.baseBlock <= 0 || c.block <= 0 || c.type == AbstractCard.CardType.STATUS || c.type == AbstractCard.CardType.CURSE) {
            return;
        }
        AbstractRelic r = AbstractDungeon.player.getRelic(ID);
        if (r instanceof VambraceRelic && ((VambraceRelic) r).isActive()) {
            ((VambraceRelic) r).markUsed();
        }
    }

    @Override
    public AbstractRelic makeCopy() {
        return new VambraceRelic();
    }
}
