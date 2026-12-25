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

public class DowsingCard extends Sts2ColorlessCard {
    public static final String ID = "Sts2Port:Dowsing";
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    private static final String IMG = "images/cards/sts2port/dowsing.png";

    public DowsingCard() {
        super(ID, NAME, IMG, -2, DESCRIPTION, CardType.SKILL, CardColor.COLORLESS, CardRarity.SPECIAL, CardTarget.NONE);
    }

    @Override
    public boolean canUse(AbstractPlayer p, AbstractMonster m) {
        return false;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
    }

    @Override
    public void upgrade() {
    }

    /** 进入 ? 房间后计数，满 5 个后变为「富足」。 */
    public static void onEnterUnknownRoom() {
        if (AbstractDungeon.player == null) {
            return;
        }
        ArrayList<AbstractCard> hits = new ArrayList<AbstractCard>();
        for (AbstractCard c : AbstractDungeon.player.masterDeck.group) {
            if (c instanceof DowsingCard) {
                hits.add(c);
            }
        }
        for (AbstractCard c : hits) {
            c.misc++;
            if (c.misc >= 5) {
                AbstractCard ab = new AbundanceCard();
                AbstractDungeon.player.masterDeck.removeCard(c);
                AbstractDungeon.player.masterDeck.addToTop(ab);
            }
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new DowsingCard();
    }
}
