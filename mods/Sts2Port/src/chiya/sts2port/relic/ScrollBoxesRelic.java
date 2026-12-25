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

public class ScrollBoxesRelic extends Sts2Relic {
    public static final String ID = "Sts2Port:ScrollBoxes";

    public ScrollBoxesRelic() {
        super(ID, "sts2port/scroll_boxes.png", RelicTier.SPECIAL, LandingSound.CLINK);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    private static AbstractCard pickCard(ArrayList<AbstractCard> pool, HashSet<String> used) {
        ArrayList<AbstractCard> avail = new ArrayList<AbstractCard>();
        for (AbstractCard c : pool) {
            if (c != null && !used.contains(c.cardID)) {
                avail.add(c);
            }
        }
        if (avail.isEmpty()) {
            return null;
        }
        AbstractCard pick = avail.get(AbstractDungeon.cardRandomRng.random(avail.size() - 1));
        used.add(pick.cardID);
        return pick.makeCopy();
    }

    private static ArrayList<AbstractCard> buildBundle(ArrayList<AbstractCard> commons, ArrayList<AbstractCard> uncommons,
                                                       HashSet<String> used) {
        ArrayList<AbstractCard> bundle = new ArrayList<AbstractCard>();
        for (int i = 0; i < 2; i++) {
            AbstractCard c = pickCard(commons, used);
            if (c != null) {
                bundle.add(c);
            }
        }
        AbstractCard u = pickCard(uncommons, used);
        if (u != null) {
            bundle.add(u);
        }
        return bundle;
    }

    private static String bundleDesc(ArrayList<AbstractCard> bundle) {
        StringBuilder sb = new StringBuilder(Sts2Text.t("包含：", "Contains:"));
        for (AbstractCard c : bundle) {
            sb.append(" NL ").append(c.name);
        }
        return sb.toString();
    }

    @Override
    public void onEquip() {
        AbstractCard.CardColor own = Sts2RelicUtil.colorOf(AbstractDungeon.player.chosenClass);
        ArrayList<AbstractCard> commons = new ArrayList<AbstractCard>();
        ArrayList<AbstractCard> uncommons = new ArrayList<AbstractCard>();
        for (AbstractCard c : CardLibrary.cards.values()) {
            if (c == null || c.color != own) {
                continue;
            }
            if (c.rarity == AbstractCard.CardRarity.COMMON) {
                commons.add(c);
            } else if (c.rarity == AbstractCard.CardRarity.UNCOMMON) {
                uncommons.add(c);
            }
        }
        HashSet<String> used = new HashSet<String>();
        final ArrayList<AbstractCard> bundleA = buildBundle(commons, uncommons, used);
        final ArrayList<AbstractCard> bundleB = buildBundle(commons, uncommons, used);
        if (bundleA.isEmpty() && bundleB.isEmpty()) {
            return;
        }
        final BundlePreviewCard previewA = new BundlePreviewCard(Sts2Text.t("卡包一", "Pack 1"), bundleDesc(bundleA));
        final BundlePreviewCard previewB = new BundlePreviewCard(Sts2Text.t("卡包二", "Pack 2"), bundleDesc(bundleB));
        CardGroup group = new CardGroup(CardGroup.CardGroupType.UNSPECIFIED);
        group.addToTop(previewA);
        group.addToTop(previewB);
        startSelection(group, 1, false,
                Sts2Text.t("选择 1 个卡牌包加入你的牌组", "Choose 1 pack to add to your Deck"), false, false, false,
                new SelectionHandler() {
                    @Override
                    public void onSelected(ArrayList<AbstractCard> cards) {
                        ArrayList<AbstractCard> chosen = null;
                        if (!cards.isEmpty() && cards.get(0) == previewA) {
                            chosen = bundleA;
                        } else if (!cards.isEmpty() && cards.get(0) == previewB) {
                            chosen = bundleB;
                        }
                        if (chosen != null) {
                            for (AbstractCard c : chosen) {
                                Sts2RelicUtil.obtainCard(c);
                            }
                            flash();
                        }
                    }
                });
    }

    @Override
    public AbstractRelic makeCopy() {
        return new ScrollBoxesRelic();
    }
}
