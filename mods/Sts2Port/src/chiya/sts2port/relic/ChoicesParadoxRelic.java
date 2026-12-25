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

public class ChoicesParadoxRelic extends Sts2Relic {
    public static final String ID = "Sts2Port:ChoicesParadox";

    public ChoicesParadoxRelic() {
        super(ID, "sts2port/choices_paradox.png", RelicTier.BOSS, LandingSound.MAGICAL);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void atBattleStart() {
        AbstractCard.CardColor own = Sts2RelicUtil.colorOf(AbstractDungeon.player.chosenClass);
        ArrayList<AbstractCard> pool = new ArrayList<AbstractCard>();
        for (AbstractCard c : CardLibrary.cards.values()) {
            if (c == null || c.color != own) {
                continue;
            }
            if (c.rarity != AbstractCard.CardRarity.COMMON && c.rarity != AbstractCard.CardRarity.UNCOMMON
                    && c.rarity != AbstractCard.CardRarity.RARE) {
                continue;
            }
            pool.add(c);
        }
        ArrayList<AbstractCard> choices = new ArrayList<AbstractCard>();
        HashSet<String> used = new HashSet<String>();
        int guard = 0;
        while (choices.size() < 5 && !pool.isEmpty() && guard < 120) {
            guard++;
            AbstractCard c = pool.get(AbstractDungeon.cardRandomRng.random(pool.size() - 1));
            if (used.contains(c.cardID)) {
                continue;
            }
            used.add(c.cardID);
            AbstractCard copy = c.makeCopy();
            copy.selfRetain = true;
            choices.add(copy);
        }
        if (choices.isEmpty()) {
            return;
        }
        this.flash();
        AbstractDungeon.effectList.add(new Sts2CardChoiceEffect(choices,
                Sts2Text.t("选择一张牌加入手牌", "Choose a card to add to your hand"), false, false) {
            @Override
            protected void onPick(AbstractCard card) {
                AbstractCard c = card.makeStatEquivalentCopy();
                c.selfRetain = true;
                AbstractDungeon.effectsQueue.add(new ShowCardAndAddToHandEffect(c,
                        Settings.WIDTH / 2.0f, Settings.HEIGHT / 2.0f));
            }
        });
    }

    @Override
    public AbstractRelic makeCopy() {
        return new ChoicesParadoxRelic();
    }
}
