package chiya.sts2port.relic;

import basemod.abstracts.CustomRelic;
import chiya.sts2port.*;
import chiya.sts2port.action.*;
import chiya.sts2port.card.*;
import chiya.sts2port.orbs.*;
import chiya.sts2port.power.*;
import chiya.sts2port.potion.*;
import chiya.sts2port.ui.*;
import chiya.sts2port.vfx.*;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.GameActionManager;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.actions.defect.*;
import com.megacrit.cardcrawl.actions.utility.*;
import com.megacrit.cardcrawl.actions.unique.*;
import com.megacrit.cardcrawl.actions.watcher.*;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.cards.status.Dazed;
import com.megacrit.cardcrawl.cards.colorless.Apparition;
import com.megacrit.cardcrawl.cards.colorless.Apotheosis;
import com.megacrit.cardcrawl.cards.tempCards.Shiv;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.*;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.*;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.orbs.*;
import com.megacrit.cardcrawl.potions.*;
import com.megacrit.cardcrawl.powers.*;
import com.megacrit.cardcrawl.relics.*;
import com.megacrit.cardcrawl.rewards.RewardItem;
import com.megacrit.cardcrawl.rewards.chests.AbstractChest;
import com.megacrit.cardcrawl.rooms.*;
import com.megacrit.cardcrawl.map.MapEdge;
import com.megacrit.cardcrawl.map.MapRoomNode;
import com.megacrit.cardcrawl.shop.ShopScreen;
import com.megacrit.cardcrawl.shop.StorePotion;
import com.megacrit.cardcrawl.shop.StoreRelic;
import com.megacrit.cardcrawl.ui.campfire.AbstractCampfireOption;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndObtainEffect;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndAddToHandEffect;
import com.megacrit.cardcrawl.vfx.FastCardObtainEffect;

import java.util.ArrayList;
import java.util.HashSet;

public class NeowsBonesRelic extends Sts2Relic {
    public static final String ID = "Sts2Port:NeowsBones";

    public NeowsBonesRelic() {
        super(ID, "sts2port/neows_bones.png", RelicTier.SPECIAL, LandingSound.MAGICAL);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    private static ArrayList<AbstractRelic> neowPool() {
        ArrayList<AbstractRelic> pool = new ArrayList<AbstractRelic>();
        pool.add(new ArcaneScrollRelic());
        pool.add(new BoomingConchRelic());
        pool.add(new FishingRodRelic());
        pool.add(new GoldenPearlRelic());
        pool.add(new KaleidoscopeRelic());
        pool.add(new LeadPaperweightRelic());
        pool.add(new LostCofferRelic());
        pool.add(new NeowsTormentRelic());
        pool.add(new NewLeafRelic());
        pool.add(new PhialHolsterRelic());
        pool.add(new PreciseScissorsRelic());
        pool.add(new ScrollBoxesRelic());
        pool.add(new WingedBootsRelic());
        pool.add(new LavaRockRelic());
        pool.add(new NeowsTalismanRelic());
        pool.add(new NutritiousOysterRelic());
        pool.add(new PomanderRelic());
        pool.add(new SmallCapsuleRelic());
        pool.add(new StoneHumidifierRelic());
        pool.add(new CursedPearlRelic());
        pool.add(new DowsingRodRelic());
        pool.add(new HeftyTabletRelic());
        pool.add(new LargeCapsuleRelic());
        pool.add(new LeafyPoulticeRelic());
        pool.add(new NeowsSacrificeRelic());
        pool.add(new PrecariousShearsRelic());
        pool.add(new SilverCrucibleRelic());
        return pool;
    }

    @Override
    public void onEquip() {
        ArrayList<AbstractRelic> pool = neowPool();
        for (int i = 0; i < 2 && !pool.isEmpty(); i++) {
            int idx = AbstractDungeon.cardRandomRng.random(pool.size() - 1);
            Sts2RelicUtil.obtainRelic(pool.remove(idx));
        }
        Sts2RelicUtil.obtainCard(AbstractDungeon.returnRandomCurse());
        this.flash();
    }

    @Override
    public AbstractRelic makeCopy() {
        return new NeowsBonesRelic();
    }
}
