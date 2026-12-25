package chiya.sts2port.card;

import basemod.abstracts.CustomCard;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.actions.defect.ChannelAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardQueueItem;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.cards.tempCards.Shiv;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.orbs.AbstractOrb;
import com.megacrit.cardcrawl.orbs.EmptyOrbSlot;
import com.megacrit.cardcrawl.powers.AbstractPower;

import java.util.HashSet;

/** 尖塔2移植卡牌公共基类：提供常用动作封装。 */
public abstract class Sts2Card extends CustomCard {
    /** 是否具有「奇巧」（被弃时本回合免费打出）。 */
    public boolean slyKeyword = false;

    protected Sts2Card(String id, String name, String img, int cost, String rawDescription,
                       CardType type, CardColor color, CardRarity rarity, CardTarget target) {
        super(id, name, img, cost, rawDescription, type, color, rarity, target);
    }

    protected void dmg(AbstractMonster m, int times, AbstractGameAction.AttackEffect fx) {
        for (int i = 0; i < times; i++) {
            this.addToBot(new DamageAction(m, new DamageInfo(AbstractDungeon.player, this.damage, this.damageTypeForTurn), fx));
        }
    }

    protected void dmgAll(int times, AbstractGameAction.AttackEffect fx) {
        for (int i = 0; i < times; i++) {
            this.addToBot(new DamageAllEnemiesAction(AbstractDungeon.player, this.multiDamage, this.damageTypeForTurn, fx));
        }
    }

    protected void dmgRandom(int times, AbstractGameAction.AttackEffect fx) {
        for (int i = 0; i < times; i++) {
            this.addToBot(new DamageRandomEnemyAction(new DamageInfo(AbstractDungeon.player, this.damage, this.damageTypeForTurn), fx));
        }
    }

    protected void block(int amount) {
        this.addToBot(new GainBlockAction(AbstractDungeon.player, AbstractDungeon.player, amount));
    }

    protected void applyPower(AbstractCreature target, AbstractPower power) {
        this.addToBot(new ApplyPowerAction(target, AbstractDungeon.player, power, power.amount));
    }

    protected void applyPowerAmount(AbstractCreature target, AbstractPower power, int amount) {
        this.addToBot(new ApplyPowerAction(target, AbstractDungeon.player, power, amount));
    }

    protected void drawCards(int n) {
        this.addToBot(new DrawCardAction(AbstractDungeon.player, n));
    }

    protected void gainEnergy(int n) {
        this.addToBot(new GainEnergyAction(n));
    }

    protected void loseHp(int n) {
        this.addToBot(new LoseHPAction(AbstractDungeon.player, AbstractDungeon.player, n));
    }

    protected void channelOrb(AbstractOrb orb, int times) {
        for (int i = 0; i < times; i++) {
            this.addToBot(new ChannelAction(orb));
        }
    }

    protected void addShivs(int n, boolean upgraded) {
        for (int i = 0; i < n; i++) {
            AbstractCard s = new Shiv();
            if (upgraded) {
                s.upgrade();
            }
            this.addToBot(new MakeTempCardInHandAction(s));
        }
    }

    protected int strength() {
        AbstractPower pw = AbstractDungeon.player.getPower("Strength");
        return pw == null ? 0 : pw.amount;
    }

    protected int distinctOrbTypes() {
        HashSet<String> ids = new HashSet<String>();
        for (AbstractOrb o : AbstractDungeon.player.orbs) {
            if (o != null && !(o instanceof EmptyOrbSlot)) {
                ids.add(o.ID);
            }
        }
        return ids.size();
    }

    protected void queuePlay(AbstractCard card, AbstractMonster target, boolean free) {
        if (free) {
            card.freeToPlayOnce = true;
        }
        AbstractDungeon.actionManager.addCardQueueItem(new CardQueueItem(card, target, 0, true, true), true);
    }
}
