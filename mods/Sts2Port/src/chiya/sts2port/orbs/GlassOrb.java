package chiya.sts2port.orbs;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.animations.VFXAction;
import com.megacrit.cardcrawl.actions.common.DamageAllEnemiesAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.OrbStrings;
import com.megacrit.cardcrawl.orbs.AbstractOrb;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.vfx.combat.LightningOrbActivateEffect;
import com.megacrit.cardcrawl.vfx.combat.OrbFlareEffect;

/** 尖塔2 玻璃充能球：被动对所有敌人造成伤害并每次减少 1；激发造成 2 倍当前被动伤害。 */
public class GlassOrb extends AbstractOrb {
    public static final String ORB_ID = "Sts2Port:Glass";
    private static final OrbStrings orbString = CardCrawlGame.languagePack.getOrbString(ORB_ID);
    public static final String[] DESC = orbString.DESCRIPTION;
    private static Texture tex;

    public GlassOrb() {
        this.ID = ORB_ID;
        if (tex == null) {
            tex = new Texture("images/orbs/sts2port/glass.png");
        }
        this.img = tex;
        this.name = orbString.NAME;
        this.basePassiveAmount = 4;
        this.baseEvokeAmount = 8;
        this.passiveAmount = 4;
        this.evokeAmount = 8;
        this.updateDescription();
        this.channelAnimTimer = 0.5f;
    }

    @Override
    public void applyFocus() {
        AbstractPower power = AbstractDungeon.player.getPower("Focus");
        int f = power == null ? 0 : power.amount;
        this.passiveAmount = Math.max(0, this.basePassiveAmount + f);
        this.evokeAmount = this.passiveAmount * 2;
    }

    @Override
    public void updateDescription() {
        this.applyFocus();
        this.description = DESC[0] + this.passiveAmount + DESC[1] + this.evokeAmount + DESC[2];
    }

    @Override
    public void onEvoke() {
        this.applyFocus();
        AbstractDungeon.actionManager.addToTop(new DamageAllEnemiesAction(AbstractDungeon.player,
                DamageInfo.createDamageMatrix(this.evokeAmount, true), DamageInfo.DamageType.THORNS,
                AbstractGameAction.AttackEffect.NONE));
    }

    @Override
    public void onEndOfTurn() {
        this.applyFocus();
        float speedTime = 0.2f / Math.max(1, AbstractDungeon.player.orbs.size());
        AbstractDungeon.actionManager.addToBottom(new VFXAction(new OrbFlareEffect(this, OrbFlareEffect.OrbFlareColor.PLASMA), speedTime));
        AbstractDungeon.actionManager.addToBottom(new DamageAllEnemiesAction(AbstractDungeon.player,
                DamageInfo.createDamageMatrix(this.passiveAmount, true), DamageInfo.DamageType.THORNS,
                AbstractGameAction.AttackEffect.NONE));
        this.basePassiveAmount = Math.max(0, this.basePassiveAmount - 1);
        this.updateDescription();
    }

    @Override
    public void triggerEvokeAnimation() {
        CardCrawlGame.sound.play("ORB_LIGHTNING_EVOKE", 0.1f);
        AbstractDungeon.effectsQueue.add(new LightningOrbActivateEffect(this.cX, this.cY));
    }

    @Override
    public void render(SpriteBatch sb) {
        sb.setColor(this.c);
        sb.draw(this.img, this.cX - 48.0f, this.cY - 48.0f + this.bobEffect.y, 48.0f, 48.0f, 96.0f, 96.0f,
                this.scale, this.scale, this.angle, 0, 0, 96, 96, false, false);
        this.shineColor.a = this.c.a / 3.0f;
        sb.setColor(this.shineColor);
        sb.setBlendFunction(770, 1);
        sb.draw(this.img, this.cX - 48.0f, this.cY - 48.0f + this.bobEffect.y, 48.0f, 48.0f, 96.0f, 96.0f,
                this.scale * 1.2f, this.scale * 1.2f, this.angle / 1.2f, 0, 0, 96, 96, false, false);
        sb.setBlendFunction(770, 771);
        this.renderText(sb);
        this.hb.render(sb);
    }

    @Override
    public void playChannelSFX() {
        CardCrawlGame.sound.play("ORB_FROST_CHANNEL", 0.1f);
    }

    @Override
    public AbstractOrb makeCopy() {
        return new GlassOrb();
    }
}
