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

public class FurCoatRelic extends Sts2Relic {
    public static final String ID = "Sts2Port:FurCoat";
    private transient boolean marked = false;
    private transient int actMarked = -1;
    private transient HashSet<String> markedCoords = new HashSet<String>();

    public FurCoatRelic() {
        super(ID, "sts2port/fur_coat.png", RelicTier.BOSS, LandingSound.HEAVY);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    private void ensureMarked() {
        if (AbstractDungeon.map == null || AbstractDungeon.map.isEmpty()) {
            return;
        }
        if (this.marked && this.actMarked == AbstractDungeon.actNum) {
            return;
        }
        this.marked = true;
        this.actMarked = AbstractDungeon.actNum;
        this.markedCoords.clear();
        ArrayList<String> pool = new ArrayList<String>();
        for (ArrayList<MapRoomNode> row : AbstractDungeon.map) {
            for (MapRoomNode n : row) {
                if (n != null && n.room instanceof MonsterRoom && !(n.room instanceof MonsterRoomBoss)) {
                    pool.add(n.x + "," + n.y);
                }
            }
        }
        for (int i = 0; i < 8 && !pool.isEmpty(); i++) {
            int idx = AbstractDungeon.mapRng.random(pool.size() - 1);
            this.markedCoords.add(pool.remove(idx));
        }
    }

    @Override
    public void onEquip() {
        this.marked = false;
        this.actMarked = -1;
        ensureMarked();
    }

    @Override
    public void atPreBattle() {
        ensureMarked();
    }

    @Override
    public void atBattleStart() {
        ensureMarked();
        if (AbstractDungeon.currMapNode == null) {
            return;
        }
        String key = AbstractDungeon.currMapNode.x + "," + AbstractDungeon.currMapNode.y;
        if (!this.markedCoords.contains(key)) {
            return;
        }
        AbstractRoom room = AbstractDungeon.getCurrRoom();
        if (room == null || room.monsters == null) {
            return;
        }
        this.flash();
        for (AbstractMonster m : room.monsters.monsters) {
            if (m != null && !m.isDying && !m.isDeadOrEscaped()) {
                m.currentHealth = 1;
                m.healthBarUpdatedEvent();
            }
        }
    }

    @Override
    public AbstractRelic makeCopy() {
        return new FurCoatRelic();
    }
}
