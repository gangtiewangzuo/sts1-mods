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

public class LavaLampRelic extends CustomRelic {
    public static final String ID = "Sts2Port:LavaLamp";
    private boolean tookDamageThisCombat = false;

    public LavaLampRelic() {
        super(ID, "sts2port/lava_lamp.png", RelicTier.SHOP, LandingSound.FLAT);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void atPreBattle() {
        this.tookDamageThisCombat = false;
    }

    public void onPlayerDamaged() {
        if (AbstractDungeon.getCurrRoom() instanceof MonsterRoom) {
            this.tookDamageThisCombat = true;
        }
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
        if (!(r instanceof LavaLampRelic) || ((LavaLampRelic) r).tookDamageThisCombat) {
            return;
        }
        boolean any = false;
        for (AbstractCard c : item.cards) {
            if (c != null && c.canUpgrade()) {
                c.upgrade();
                any = true;
            }
        }
        if (any) {
            ((LavaLampRelic) r).flash();
        }
    }

    @Override
    public AbstractRelic makeCopy() {
        return new LavaLampRelic();
    }
}
