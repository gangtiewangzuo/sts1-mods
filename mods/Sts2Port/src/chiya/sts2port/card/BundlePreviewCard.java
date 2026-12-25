package chiya.sts2port.card;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/** 卷轴箱使用的卡包预览牌（仅用于网格选择展示，不进入牌组）。 */
public class BundlePreviewCard extends Sts2ColorlessCard {
    private static final String IMG = "images/cards/sts2port/fuel.png";

    public BundlePreviewCard(String name, String desc) {
        super("Sts2Port:BundlePreview", name, IMG, -2, desc, CardType.SKILL, CardColor.COLORLESS,
                CardRarity.SPECIAL, CardTarget.NONE);
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
    }

    @Override
    public void upgrade() {
    }

    @Override
    public AbstractCard makeCopy() {
        return new BundlePreviewCard(this.name, this.rawDescription);
    }
}
