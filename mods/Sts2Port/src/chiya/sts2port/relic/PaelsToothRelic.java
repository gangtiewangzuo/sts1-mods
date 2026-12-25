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

public class PaelsToothRelic extends Sts2Relic {
    public static final String ID = "Sts2Port:PaelsTooth";
    private ArrayList<AbstractCard> devoured = new ArrayList<AbstractCard>();

    public PaelsToothRelic() {
        super(ID, "sts2port/paels_tooth.png", RelicTier.BOSS, LandingSound.HEAVY);
        this.counter = 0;
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void onEquip() {
        CardGroup group = Sts2RelicUtil.upgradableGroup();
        int n = Math.min(5, group.group.size());
        if (n <= 0) {
            return;
        }
        startSelection(group, n, false,
                Sts2Text.t("选择 " + n + " 张可升级的牌移除", "Choose " + n + " upgradable cards to remove"), false, false, true,
                new SelectionHandler() {
                    @Override
                    public void onSelected(ArrayList<AbstractCard> cards) {
                        for (AbstractCard c : cards) {
                            devoured.add(c.makeCopy());
                            Sts2RelicUtil.removeFromDeck(c);
                        }
                        counter = devoured.size();
                        flash();
                    }
                });
    }

    @Override
    public void onVictory() {
        if (AbstractDungeon.player == null || AbstractDungeon.player.isDying || this.devoured.isEmpty()) {
            return;
        }
        this.flash();
        int idx = AbstractDungeon.cardRandomRng.random(this.devoured.size() - 1);
        AbstractCard c = this.devoured.remove(idx);
        if (c.canUpgrade()) {
            c.upgrade();
        }
        Sts2RelicUtil.obtainCard(c);
        this.counter = this.devoured.size();
        if (this.devoured.isEmpty()) {
            this.grayscale = true;
        }
    }

    @Override
    public AbstractRelic makeCopy() {
        return new PaelsToothRelic();
    }
}
