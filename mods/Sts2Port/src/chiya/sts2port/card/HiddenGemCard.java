package chiya.sts2port.card;

import chiya.sts2port.*;
import chiya.sts2port.action.*;
import chiya.sts2port.orbs.*;
import chiya.sts2port.power.*;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.actions.defect.*;
import com.megacrit.cardcrawl.actions.utility.*;
import com.megacrit.cardcrawl.actions.watcher.WallopAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.cards.status.*;
import com.megacrit.cardcrawl.cards.tempCards.Shiv;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.orbs.*;
import com.megacrit.cardcrawl.powers.*;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;

import java.util.ArrayList;

public class HiddenGemCard extends Sts2ColorlessCard {
    public static final String ID = "Sts2Port:HiddenGem";
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    private static final String IMG = "images/cards/sts2port/hidden_gem.png";

    public HiddenGemCard() {
        super(ID, NAME, IMG, 1, DESCRIPTION, CardType.SKILL, CardColor.COLORLESS, CardRarity.RARE, CardTarget.SELF);
        this.baseMagicNumber = 2;
        this.magicNumber = this.baseMagicNumber;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        ArrayList<AbstractCard> pool = new ArrayList<AbstractCard>();
        ArrayList<AbstractCard> preferred = new ArrayList<AbstractCard>();
        for (AbstractCard c : p.drawPile.group) {
            if (c.cost != -2 && ReplayHelper.get(c) < 1) {
                pool.add(c);
                if (c.type == CardType.ATTACK || c.type == CardType.SKILL || c.type == CardType.POWER) {
                    preferred.add(c);
                }
            }
        }
        ArrayList<AbstractCard> cands = preferred.isEmpty() ? pool : preferred;
        if (!cands.isEmpty()) {
            AbstractCard pick = cands.get(AbstractDungeon.cardRandomRng.random(cands.size() - 1));
            ReplayHelper.add(pick, this.magicNumber);
            pick.superFlash();
        }
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            this.upgradeName();
            this.upgradeMagicNumber(1);
            this.initializeDescription();
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new HiddenGemCard();
    }
}
