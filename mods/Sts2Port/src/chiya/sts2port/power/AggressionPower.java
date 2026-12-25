package chiya.sts2port.power;

import chiya.sts2port.action.AttackFromDiscardToHandAction;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;

import java.util.ArrayList;
import java.util.Collections;

/** 好勇斗狠：回合开始时，将弃牌堆中随机攻击牌放入手牌并升级。 */
public class AggressionPower extends AbstractPower {
    public static final String POWER_ID = "Sts2Port:Aggression";
    private static final PowerStrings strings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    private static TextureAtlas.AtlasRegion icon48;
    private static TextureAtlas.AtlasRegion icon128;

    public AggressionPower(AbstractCreature owner, int amount) {
        this.owner = owner;
        this.amount = amount;
        this.type = PowerType.BUFF;
        this.name = strings.NAME;
        this.ID = POWER_ID;
        this.region48 = region48();
        this.region128 = region128();
        this.updateDescription();
    }

    private static TextureAtlas.AtlasRegion region48() {
        if (icon48 == null) {
            icon48 = PowerIcons.load("images/powers/sts2port/aggression48.png");
        }
        return icon48;
    }

    private static TextureAtlas.AtlasRegion region128() {
        if (icon128 == null) {
            icon128 = PowerIcons.load("images/powers/sts2port/aggression128.png");
        }
        return icon128;
    }

    @Override
    public void updateDescription() {
        this.description = strings.DESCRIPTIONS[0];
    }

    @Override
    public void atStartOfTurn() {
        if (AbstractDungeon.player == null || AbstractDungeon.player.discardPile == null) {
            return;
        }
        ArrayList<AbstractCard> attacks = new ArrayList<>();
        for (AbstractCard c : AbstractDungeon.player.discardPile.group) {
            if (c != null && c.type == AbstractCard.CardType.ATTACK) {
                attacks.add(c);
            }
        }
        if (attacks.isEmpty()) {
            return;
        }
        long seed = AbstractDungeon.cardRandomRng != null ? AbstractDungeon.cardRandomRng.randomLong() : System.nanoTime();
        Collections.shuffle(attacks, new java.util.Random(seed));
        int n = Math.min(Math.max(1, this.amount), attacks.size());
        for (int i = 0; i < n; i++) {
            this.flash();
            this.addToBot(new AttackFromDiscardToHandAction(attacks.get(i)));
        }
    }
}
