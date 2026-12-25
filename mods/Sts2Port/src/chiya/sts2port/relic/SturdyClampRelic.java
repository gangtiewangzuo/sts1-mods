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

public class SturdyClampRelic extends CustomRelic {
    public static final String ID = "Sts2Port:SturdyClamp";
    private int savedBlock = 0;

    public SturdyClampRelic() {
        super(ID, "sts2port/sturdy_clamp.png", RelicTier.RARE, LandingSound.HEAVY);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void atPreBattle() {
        this.savedBlock = 0;
    }

    @Override
    public void atTurnStart() {
        this.savedBlock = AbstractDungeon.player.currentBlock;
    }

    @Override
    public void atTurnStartPostDraw() {
        if (this.savedBlock > 0) {
            AbstractPlayer p = AbstractDungeon.player;
            if (!p.hasPower("Barricade") && !p.hasPower("Blur")) {
                int keep = Math.min(this.savedBlock, 10);
                if (p.currentBlock < keep) {
                    p.currentBlock = keep;
                    this.flash();
                }
            }
        }
        this.savedBlock = 0;
    }

    @Override
    public AbstractRelic makeCopy() {
        return new SturdyClampRelic();
    }
}
