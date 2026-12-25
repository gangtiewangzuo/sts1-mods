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

public class SilverCrucibleRelic extends Sts2Relic {
    public static final String ID = "Sts2Port:SilverCrucible";
    private int timesUsed = 0;
    private boolean firstChestUsed = false;

    public SilverCrucibleRelic() {
        super(ID, "sts2port/silver_crucible.png", RelicTier.SPECIAL, LandingSound.MAGICAL);
        this.counter = 3;
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    /** 卡牌奖励生成后由补丁调用：前 3 次奖励升级。 */
    public static void applyToReward(RewardItem item) {
        if (AbstractDungeon.player == null || item == null || item.cards == null || item.cards.isEmpty()) {
            return;
        }
        AbstractRelic r = AbstractDungeon.player.getRelic(ID);
        if (!(r instanceof SilverCrucibleRelic)) {
            return;
        }
        SilverCrucibleRelic sc = (SilverCrucibleRelic) r;
        if (sc.timesUsed >= 3) {
            return;
        }
        for (AbstractCard c : item.cards) {
            if (c != null && c.canUpgrade()) {
                c.upgrade();
            }
        }
        sc.timesUsed++;
        sc.counter = Math.max(0, 3 - sc.timesUsed);
        sc.flash();
    }

    /** 打开宝箱时由补丁调用：第一个宝箱为空。 */
    public static boolean shouldEmptyChest(boolean bossChest) {
        if (bossChest || AbstractDungeon.player == null) {
            return false;
        }
        AbstractRelic r = AbstractDungeon.player.getRelic(ID);
        if (!(r instanceof SilverCrucibleRelic)) {
            return false;
        }
        SilverCrucibleRelic sc = (SilverCrucibleRelic) r;
        if (sc.firstChestUsed) {
            return false;
        }
        sc.firstChestUsed = true;
        sc.flash();
        return true;
    }

    @Override
    public AbstractRelic makeCopy() {
        return new SilverCrucibleRelic();
    }
}
