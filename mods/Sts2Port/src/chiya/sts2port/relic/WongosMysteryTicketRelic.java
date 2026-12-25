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

public class WongosMysteryTicketRelic extends Sts2Relic {
    public static final String ID = "Sts2Port:WongosMysteryTicket";
    private int combatsFinished = 0;
    private boolean gaveRelic = false;

    public WongosMysteryTicketRelic() {
        super(ID, "sts2port/wongos_mystery_ticket.png", RelicTier.SPECIAL, LandingSound.CLINK);
        this.counter = 5;
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void onVictory() {
        if (this.gaveRelic || AbstractDungeon.player == null || AbstractDungeon.player.isDying) {
            return;
        }
        this.combatsFinished++;
        this.counter = Math.max(0, 5 - this.combatsFinished);
    }

    public static void onCombatDropReward(MonsterRoom room) {
        if (AbstractDungeon.player == null) {
            return;
        }
        AbstractRelic r = AbstractDungeon.player.getRelic(ID);
        if (!(r instanceof WongosMysteryTicketRelic)) {
            return;
        }
        WongosMysteryTicketRelic t = (WongosMysteryTicketRelic) r;
        if (t.gaveRelic || t.combatsFinished < 5) {
            return;
        }
        t.gaveRelic = true;
        t.counter = 0;
        t.flash();
        for (int i = 0; i < 3; i++) {
            AbstractRelic relic = AbstractDungeon.returnRandomRelic(AbstractDungeon.returnRandomRelicTier());
            if (relic != null) {
                room.rewards.add(new RewardItem(relic));
            }
        }
    }

    @Override
    public AbstractRelic makeCopy() {
        return new WongosMysteryTicketRelic();
    }
}
