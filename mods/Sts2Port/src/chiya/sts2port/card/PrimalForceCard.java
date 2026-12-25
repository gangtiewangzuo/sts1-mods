package chiya.sts2port.card;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

import java.util.ArrayList;

/** 原始力量（尖塔2）：0 费技能，将手牌中的所有攻击牌变化为「巨石」（升级后为「巨石+」）。 */
public class PrimalForceCard extends CustomCard {
    public static final String ID = "Sts2Port:PrimalForce";
    private static final CardStrings cardStrings = CardCrawlGame.languagePack.getCardStrings(ID);
    public static final String NAME = cardStrings.NAME;
    public static final String DESCRIPTION = cardStrings.DESCRIPTION;
    private static final String IMG = "images/cards/sts2port/primal_force.png";

    public PrimalForceCard() {
        super(ID, NAME, IMG, 0, DESCRIPTION, CardType.SKILL, CardColor.RED, CardRarity.RARE, CardTarget.SELF);
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        ArrayList<AbstractCard> attacks = new ArrayList<>();
        for (AbstractCard c : p.hand.group) {
            if (c != null && c.type == AbstractCard.CardType.ATTACK) {
                attacks.add(c);
            }
        }
        for (AbstractCard old : attacks) {
            GiantRockCard rock = new GiantRockCard();
            if (this.upgraded) {
                rock.upgrade();
            }
            int idx = p.hand.group.indexOf(old);
            rock.current_x = old.current_x;
            rock.current_y = old.current_y;
            rock.target_x = old.target_x;
            rock.target_y = old.target_y;
            p.hand.group.remove(old);
            if (idx < 0 || idx > p.hand.group.size()) {
                idx = p.hand.group.size();
            }
            p.hand.group.add(idx, rock);
            rock.applyPowers();
            rock.initializeDescription();
        }
        p.hand.refreshHandLayout();
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            this.upgradeName();
            this.rawDescription = cardStrings.UPGRADE_DESCRIPTION;
            this.initializeDescription();
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new PrimalForceCard();
    }
}
