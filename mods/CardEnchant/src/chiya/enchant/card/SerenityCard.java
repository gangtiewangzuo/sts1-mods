package chiya.enchant.card;

import chiya.enchant.power.RestfulPower;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.watcher.ChangeStanceAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/** 宁静（先古版本的警惕，来自尖塔2 Watcher mod）：2 费技能，获得 12 点格挡与「休闲」，进入平静。 */
public class SerenityCard extends AncientCard {
    public static final String ID = "CardEnchant:Serenity";
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    private static final String IMG = "images/cards/card_enchant/serenity.png";

    public SerenityCard() {
        super(ID, NAME, IMG, 2, DESCRIPTION, CardType.SKILL, CardColor.PURPLE, CardRarity.SPECIAL, CardTarget.SELF);
        this.baseBlock = 12;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        this.addToBot(new GainBlockAction(p, p, this.block));
        this.addToBot(new ApplyPowerAction(p, p, new RestfulPower(p), 1));
        this.addToBot(new ChangeStanceAction("Calm"));
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            this.upgradeName();
            this.upgradeBlock(4);
            this.selfRetain = true;
            this.rawDescription = cardStrings.UPGRADE_DESCRIPTION;
            this.initializeDescription();
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new SerenityCard();
    }
}
