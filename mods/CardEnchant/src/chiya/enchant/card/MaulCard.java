package chiya.enchant.card;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/** 撕咬（利爪生成）：1 费攻击，造成 5 点伤害两次；本场战斗中使所有「撕咬」的伤害增加 2。 */
public class MaulCard extends Sts2ColorlessCard {
    public static final String ID = "CardEnchant:Maul";
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    private static final String IMG = "images/cards/card_enchant/maul.png";

    public MaulCard() {
        super(ID, NAME, IMG, 1, DESCRIPTION, CardType.ATTACK, CardColor.COLORLESS, CardRarity.SPECIAL, CardTarget.ENEMY);
        this.baseDamage = 5;
        this.baseMagicNumber = 2;
        this.magicNumber = this.baseMagicNumber;
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        this.addToBot(new DamageAction(m, new DamageInfo(p, this.damage, this.damageTypeForTurn),
                AbstractGameAction.AttackEffect.BLUNT_HEAVY));
        this.addToBot(new DamageAction(m, new DamageInfo(p, this.damage, this.damageTypeForTurn),
                AbstractGameAction.AttackEffect.BLUNT_HEAVY));
        this.buffAllMauls(this.magicNumber);
    }

    private void buffAllMauls(int inc) {
        if (AbstractDungeon.player == null) {
            return;
        }
        boolean buffedSelf = false;
        buffedSelf |= buffPile(AbstractDungeon.player.hand, inc);
        buffedSelf |= buffPile(AbstractDungeon.player.drawPile, inc);
        buffedSelf |= buffPile(AbstractDungeon.player.discardPile, inc);
        buffedSelf |= buffPile(AbstractDungeon.player.exhaustPile, inc);
        buffedSelf |= buffPile(AbstractDungeon.player.limbo, inc);
        if (!buffedSelf) {
            this.baseDamage += inc;
            this.applyPowers();
            this.initializeDescription();
        }
    }

    private boolean buffPile(CardGroup pile, int inc) {
        if (pile == null) {
            return false;
        }
        boolean buffedSelf = false;
        for (AbstractCard c : pile.group) {
            if (c instanceof MaulCard) {
                c.baseDamage += inc;
                c.applyPowers();
                c.initializeDescription();
                if (c == this) {
                    buffedSelf = true;
                }
            }
        }
        return buffedSelf;
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            this.upgradeName();
            this.upgradeDamage(1);
            this.upgradeMagicNumber(1);
            this.initializeDescription();
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new MaulCard();
    }
}
