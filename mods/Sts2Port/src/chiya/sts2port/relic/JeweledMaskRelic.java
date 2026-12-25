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

public class JeweledMaskRelic extends Sts2Relic {
    public static final String ID = "Sts2Port:JeweledMask";

    public JeweledMaskRelic() {
        super(ID, "sts2port/jeweled_mask.png", RelicTier.BOSS, LandingSound.MAGICAL);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void atBattleStart() {
        ArrayList<AbstractCard> powers = new ArrayList<AbstractCard>();
        ArrayList<AbstractCard> nonInnate = new ArrayList<AbstractCard>();
        for (AbstractCard c : AbstractDungeon.player.drawPile.group) {
            if (c != null && c.type == AbstractCard.CardType.POWER) {
                powers.add(c);
                if (!c.isInnate) {
                    nonInnate.add(c);
                }
            }
        }
        ArrayList<AbstractCard> pool = nonInnate.isEmpty() ? powers : nonInnate;
        if (pool.isEmpty()) {
            return;
        }
        final AbstractCard pick = pool.get(AbstractDungeon.cardRandomRng.random(pool.size() - 1));
        this.flash();
        AbstractDungeon.actionManager.addToBottom(new AbstractGameAction() {
            @Override
            public void update() {
                if (AbstractDungeon.player.drawPile.group.remove(pick) && AbstractDungeon.player.hand.size() < 10) {
                    pick.setCostForTurn(0);
                    pick.freeToPlayOnce = true;
                    pick.unhover();
                    pick.lighten(true);
                    pick.setAngle(0.0f);
                    pick.drawScale = 0.12f;
                    pick.targetDrawScale = 0.75f;
                    pick.current_x = CardGroup.DRAW_PILE_X;
                    pick.current_y = CardGroup.DRAW_PILE_Y;
                    AbstractDungeon.player.hand.addToTop(pick);
                    AbstractDungeon.player.hand.refreshHandLayout();
                    AbstractDungeon.player.hand.applyPowers();
                }
                this.isDone = true;
            }
        });
    }

    @Override
    public AbstractRelic makeCopy() {
        return new JeweledMaskRelic();
    }
}
