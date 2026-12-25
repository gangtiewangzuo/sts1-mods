package chiya.sts2port.card;

import basemod.abstracts.CustomCard;
import chiya.sts2port.*;
import chiya.sts2port.action.*;
import chiya.sts2port.orbs.*;
import chiya.sts2port.power.*;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.actions.defect.*;
import com.megacrit.cardcrawl.actions.utility.*;
import com.megacrit.cardcrawl.actions.unique.*;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.*;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.orbs.*;
import com.megacrit.cardcrawl.powers.*;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndAddToHandEffect;

import java.util.ArrayList;
import java.util.HashSet;

public class AbundanceCard extends AncientCard {
    public static final String ID = "Sts2Port:Abundance";
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    private static final String IMG = "images/cards/sts2port/abundance.png";

    public AbundanceCard() {
        super(ID, NAME, IMG, 1, DESCRIPTION, CardType.SKILL, CardColor.COLORLESS, CardRarity.SPECIAL, CardTarget.SELF);
        this.exhaust = true;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        final ArrayList<AbstractCard> choices = new ArrayList<AbstractCard>();
        HashSet<String> used = new HashSet<String>();
        AbstractCard.CardColor own = AbstractCard.CardColor.RED;
        if (p.chosenClass == AbstractPlayer.PlayerClass.THE_SILENT) {
            own = AbstractCard.CardColor.GREEN;
        } else if (p.chosenClass == AbstractPlayer.PlayerClass.DEFECT) {
            own = AbstractCard.CardColor.BLUE;
        } else if (p.chosenClass == AbstractPlayer.PlayerClass.WATCHER) {
            own = AbstractCard.CardColor.PURPLE;
        }
        ArrayList<AbstractCard> pool = new ArrayList<AbstractCard>();
        for (AbstractCard c : CardLibrary.cards.values()) {
            if (c == null || c.color != own || c.type != CardType.POWER) {
                continue;
            }
            if (c.rarity != CardRarity.COMMON && c.rarity != CardRarity.UNCOMMON && c.rarity != CardRarity.RARE) {
                continue;
            }
            pool.add(c);
        }
        int guard = 0;
        while (choices.size() < 3 && !pool.isEmpty() && guard < 100) {
            guard++;
            AbstractCard c = pool.get(AbstractDungeon.cardRandomRng.random(pool.size() - 1));
            if (used.contains(c.cardID)) {
                continue;
            }
            used.add(c.cardID);
            AbstractCard copy = c.makeCopy();
            if (copy.canUpgrade()) {
                copy.upgrade();
            }
            choices.add(copy);
        }
        if (choices.isEmpty()) {
            return;
        }
        AbstractDungeon.effectList.add(new Sts2CardChoiceEffect(choices,
                Sts2Text.t("选择一张能力牌加入手牌。", "Choose a Power to add to your hand."), false, false) {
            @Override
            protected void onPick(AbstractCard card) {
                AbstractCard c = card.makeStatEquivalentCopy();
                c.setCostForTurn(0);
                c.freeToPlayOnce = true;
                AbstractDungeon.effectsQueue.add(new ShowCardAndAddToHandEffect(c, Settings.WIDTH / 2.0f, Settings.HEIGHT / 2.0f));
            }
        });
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            this.upgradeName();
            this.upgradeBaseCost(0);
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new AbundanceCard();
    }
}
