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

public class GoldenCompassRelic extends Sts2Relic {
    public static final String ID = "Sts2Port:GoldenCompass";
    private boolean pending = true;

    public GoldenCompassRelic() {
        super(ID, "sts2port/golden_compass.png", RelicTier.BOSS, LandingSound.MAGICAL);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    /** 由地图生成补丁调用：若待生效则返回 true 并消耗标记。 */
    public static boolean consumePending() {
        if (AbstractDungeon.player == null) {
            return false;
        }
        AbstractRelic r = AbstractDungeon.player.getRelic(ID);
        if (!(r instanceof GoldenCompassRelic)) {
            return false;
        }
        GoldenCompassRelic g = (GoldenCompassRelic) r;
        if (!g.pending) {
            return false;
        }
        g.pending = false;
        g.flash();
        return true;
    }

    public static void replaceMap() {
        ArrayList<ArrayList<MapRoomNode>> newMap = new ArrayList<ArrayList<MapRoomNode>>();
        for (int y = 0; y < 15; y++) {
            ArrayList<MapRoomNode> row = new ArrayList<MapRoomNode>();
            for (int x = 0; x < 7; x++) {
                row.add(new MapRoomNode(x, y));
            }
            newMap.add(row);
        }
        for (int y = 0; y < 15; y++) {
            newMap.get(y).get(3).room = createRoom(y);
        }
        for (int y = 0; y < 14; y++) {
            newMap.get(y).get(3).addEdge(new MapEdge(3, y, 3, y + 1));
        }
        AbstractDungeon.map = newMap;
    }

    private static AbstractRoom createRoom(int y) {
        switch (y) {
            case 0:
            case 2:
            case 4:
                return new MonsterRoom();
            case 1:
            case 6:
            case 8:
                return new EventRoom();
            case 3:
            case 5:
            case 12:
            case 14:
                return new RestRoom();
            case 7:
            case 9:
                return new TreasureRoom();
            case 10:
                return new ShopRoom();
            case 11:
            case 13:
                return new MonsterRoomElite();
            default:
                return new MonsterRoom();
        }
    }

    @Override
    public AbstractRelic makeCopy() {
        return new GoldenCompassRelic();
    }
}
