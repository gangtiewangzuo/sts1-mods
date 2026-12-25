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

public class HistoryCourseRelic extends Sts2Relic {
    public static final String ID = "Sts2Port:HistoryCourse";
    private static AbstractCard lastAttack = null;
    private static int lastAttackTurn = -1;

    public HistoryCourseRelic() {
        super(ID, "sts2port/history_course.png", RelicTier.SPECIAL, LandingSound.FLAT);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void atPreBattle() {
        lastAttack = null;
        lastAttackTurn = -1;
    }

    public static void recordAttack(AbstractCard c) {
        if (c == null || c.type != AbstractCard.CardType.ATTACK || c.purgeOnUse || c.dontTriggerOnUseCard) {
            return;
        }
        lastAttack = c;
        lastAttackTurn = GameActionManager.turn;
    }

    @Override
    public void atTurnStartPostDraw() {
        if (GameActionManager.turn <= 1 || lastAttack == null || lastAttackTurn != GameActionManager.turn - 1) {
            return;
        }
        AbstractCard copy = lastAttack.makeStatEquivalentCopy();
        copy.purgeOnUse = true;
        copy.freeToPlayOnce = true;
        copy.unhover();
        copy.current_x = copy.target_x = Settings.WIDTH / 2.0f;
        copy.current_y = copy.target_y = Settings.HEIGHT / 2.0f;
        AbstractDungeon.player.limbo.addToBottom(copy);
        AbstractMonster target = null;
        if (copy.target == AbstractCard.CardTarget.ENEMY || copy.target == AbstractCard.CardTarget.SELF_AND_ENEMY) {
            target = AbstractDungeon.getMonsters().getRandomMonster(null, true, AbstractDungeon.cardRandomRng);
        }
        this.flash();
        AbstractDungeon.actionManager.addCardQueueItem(new com.megacrit.cardcrawl.cards.CardQueueItem(copy, target, 0, true, true), true);
    }

    @Override
    public AbstractRelic makeCopy() {
        return new HistoryCourseRelic();
    }
}
