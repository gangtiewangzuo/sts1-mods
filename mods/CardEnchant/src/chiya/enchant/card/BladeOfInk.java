package chiya.enchant.card;

import basemod.abstracts.CustomCard;
import chiya.enchant.EnchantUtil;
import chiya.enchant.InkyEnchant;
import com.megacrit.cardcrawl.actions.common.MakeTempCardInHandAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.tempCards.Shiv;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/** 墨之刃：1 费稀有技能，将 2（升级 3）张附魔了「墨影 1」的小刀加入手牌。 */
public class BladeOfInk extends CustomCard {
    public static final String ID = "CardEnchant:BladeOfInk";
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    private static final String IMG = "images/cards/card_enchant/blade_of_ink.png";

    public BladeOfInk() {
        super(ID, NAME, IMG, 1, DESCRIPTION, CardType.SKILL, CardColor.GREEN, CardRarity.RARE, CardTarget.SELF);
        this.baseMagicNumber = 2;
        this.magicNumber = this.baseMagicNumber;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        Shiv shiv = new Shiv();
        EnchantUtil.enchant(shiv, new InkyEnchant(), 1);
        AbstractDungeon.actionManager.addToBottom(new MakeTempCardInHandAction(shiv, this.magicNumber));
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
        return new BladeOfInk();
    }
}
