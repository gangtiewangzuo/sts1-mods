package chiya.enchant.card;

import com.megacrit.cardcrawl.actions.defect.AnimateOrbAction;
import com.megacrit.cardcrawl.actions.defect.EvokeOrbAction;
import com.megacrit.cardcrawl.actions.defect.EvokeWithoutRemovingOrbAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/** 四重释放（先古版本的双重释放）：1 费技能，激发你的下一个充能球 4 次。 */
public class QuadcastCard extends AncientCard {
    public static final String ID = "CardEnchant:Quadcast";
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    private static final String IMG = "images/cards/card_enchant/quadcast.png";

    public QuadcastCard() {
        super(ID, NAME, IMG, 1, DESCRIPTION, CardType.SKILL, CardColor.BLUE, CardRarity.SPECIAL, CardTarget.NONE);
        this.baseMagicNumber = 4;
        this.magicNumber = this.baseMagicNumber;
        this.showEvokeValue = true;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        int times = Math.max(1, this.magicNumber);
        for (int i = 0; i < times - 1; i++) {
            this.addToBot(new AnimateOrbAction(1));
            this.addToBot(new EvokeWithoutRemovingOrbAction(1));
        }
        this.addToBot(new AnimateOrbAction(1));
        this.addToBot(new EvokeOrbAction(1));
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
        return new QuadcastCard();
    }
}
