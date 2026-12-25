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

public class ToyBoxRelic extends Sts2Relic {
    public static final String ID = "Sts2Port:ToyBox";
    private int combatsSeen = 0;
    private ArrayList<String> waxIds = new ArrayList<String>();

    public ToyBoxRelic() {
        super(ID, "sts2port/toy_box.png", RelicTier.BOSS, LandingSound.MAGICAL);
        this.counter = 0;
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void onEquip() {
        for (int i = 0; i < 5; i++) {
            AbstractRelic r = AbstractDungeon.returnRandomRelic(AbstractDungeon.returnRandomRelicTier());
            if (r != null) {
                this.waxIds.add(r.relicId);
                Sts2RelicUtil.obtainRelic(r);
            }
        }
        this.flash();
    }

    @Override
    public void onVictory() {
        if (AbstractDungeon.player == null || AbstractDungeon.player.isDying || this.waxIds.isEmpty()) {
            return;
        }
        this.combatsSeen++;
        this.counter = this.combatsSeen % 3;
        if (this.combatsSeen % 3 == 0) {
            String id = this.waxIds.remove(0);
            AbstractRelic r = AbstractDungeon.player.getRelic(id);
            if (r != null) {
                AbstractDungeon.player.relics.remove(r);
                r.onUnequip();
            }
            this.flash();
            if (this.waxIds.isEmpty()) {
                this.grayscale = true;
                this.counter = -1;
            }
        }
    }

    @Override
    public AbstractRelic makeCopy() {
        return new ToyBoxRelic();
    }
}
