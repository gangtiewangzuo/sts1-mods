package chiya.enchant.power;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.stances.CalmStance;

/** 休闲：下回合前，处于平静时，受到的所有伤害降低 25%（降低后的伤害最低为 1）。 */
public class RestfulPower extends AbstractPower {
    public static final String POWER_ID = "CardEnchant:Restful";
    private static final PowerStrings strings = CardCrawlGame.languagePack.getPowerStrings(POWER_ID);
    private static final float REDUCTION = 0.25f;
    private static TextureAtlas.AtlasRegion icon48;
    private static TextureAtlas.AtlasRegion icon128;

    public RestfulPower(AbstractCreature owner) {
        this.owner = owner;
        this.amount = 1;
        this.type = PowerType.BUFF;
        this.name = strings.NAME;
        this.ID = POWER_ID;
        this.region48 = region48();
        this.region128 = region128();
        this.updateDescription();
    }

    private static TextureAtlas.AtlasRegion region48() {
        if (icon48 == null) {
            Texture tex = new Texture("images/powers/card_enchant/restful48.png");
            icon48 = new TextureAtlas.AtlasRegion(tex, 0, 0, tex.getWidth(), tex.getHeight());
        }
        return icon48;
    }

    private static TextureAtlas.AtlasRegion region128() {
        if (icon128 == null) {
            Texture tex = new Texture("images/powers/card_enchant/restful128.png");
            icon128 = new TextureAtlas.AtlasRegion(tex, 0, 0, tex.getWidth(), tex.getHeight());
        }
        return icon128;
    }

    @Override
    public void updateDescription() {
        this.description = strings.DESCRIPTIONS[0];
    }

    @Override
    public void stackPower(int stackAmount) {
        this.fontScale = 8.0f;
        this.amount = 1;
    }

    @Override
    public float atDamageReceive(float damage, DamageInfo.DamageType damageType) {
        if (AbstractDungeon.player != null && AbstractDungeon.player.stance instanceof CalmStance) {
            return Math.max(1.0f, damage * (1.0f - REDUCTION));
        }
        return damage;
    }

    @Override
    public void atStartOfTurn() {
        this.flash();
        this.addToBot(new RemoveSpecificPowerAction(this.owner, this.owner, POWER_ID));
    }
}
