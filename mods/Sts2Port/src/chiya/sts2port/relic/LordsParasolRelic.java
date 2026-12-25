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

public class LordsParasolRelic extends Sts2Relic {
    public static final String ID = "Sts2Port:LordsParasol";

    public LordsParasolRelic() {
        super(ID, "sts2port/lords_parasol.png", RelicTier.BOSS, LandingSound.CLINK);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    /** 进入商店时由补丁调用：免费获得商店全部商品。 */
    public static void buyEverything() {
        if (AbstractDungeon.player == null || !AbstractDungeon.player.hasRelic(ID)) {
            return;
        }
        ShopScreen shop = AbstractDungeon.shopScreen;
        if (shop == null) {
            return;
        }
        ArrayList<AbstractCard> cards = new ArrayList<AbstractCard>();
        if (shop.coloredCards != null) {
            cards.addAll(shop.coloredCards);
        }
        if (shop.colorlessCards != null) {
            cards.addAll(shop.colorlessCards);
        }
        for (AbstractCard c : cards) {
            if (c != null) {
                AbstractDungeon.topLevelEffects.add(new FastCardObtainEffect(c, c.current_x, c.current_y));
            }
        }
        if (shop.coloredCards != null) {
            shop.coloredCards.clear();
        }
        if (shop.colorlessCards != null) {
            shop.colorlessCards.clear();
        }
        ArrayList<StoreRelic> relics = basemod.ReflectionHacks.getPrivate(shop, ShopScreen.class, "relics");
        if (relics != null) {
            for (StoreRelic sr : new ArrayList<StoreRelic>(relics)) {
                if (sr != null && !sr.isPurchased && sr.relic != null) {
                    sr.isPurchased = true;
                    sr.hide();
                    Sts2RelicUtil.obtainRelic(sr.relic);
                }
            }
        }
        ArrayList<StorePotion> potions = basemod.ReflectionHacks.getPrivate(shop, ShopScreen.class, "potions");
        if (potions != null) {
            for (StorePotion sp : new ArrayList<StorePotion>(potions)) {
                if (sp != null && !sp.isPurchased && sp.potion != null) {
                    if (AbstractDungeon.player.obtainPotion(sp.potion)) {
                        sp.isPurchased = true;
                        sp.hide();
                    }
                }
            }
        }
        AbstractRelic r = AbstractDungeon.player.getRelic(ID);
        if (r != null) {
            r.flash();
        }
    }

    @Override
    public AbstractRelic makeCopy() {
        return new LordsParasolRelic();
    }
}
