package chiya.sts2port.card;

import basemod.abstracts.CustomCard;
import chiya.sts2port.ExhaustTracker;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/** 邪眼（尖塔2）：1 费技能，获得 8 点格挡；本回合消耗过牌则再获得 8 点格挡。升级 +3 格挡。 */
public class EvilEyeCard extends CustomCard {
    public static final String ID = "Sts2Port:EvilEye";
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    private static final String IMG = "images/cards/sts2port/evil_eye.png";

    public EvilEyeCard() {
        super(ID, NAME, IMG, 1, DESCRIPTION, CardType.SKILL, CardColor.RED, CardRarity.UNCOMMON, CardTarget.SELF);
        this.baseBlock = 8;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        int times = ExhaustTracker.exhaustedThisTurn() ? 2 : 1;
        for (int i = 0; i < times; i++) {
            this.addToBot(new GainBlockAction(p, p, this.block));
        }
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            this.upgradeName();
            this.upgradeBlock(3);
            this.initializeDescription();
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new EvilEyeCard();
    }
}
