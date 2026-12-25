package chiya.enchant;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Interpolation;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.rooms.CampfireUI;
import com.megacrit.cardcrawl.rooms.RestRoom;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndObtainEffect;

import java.util.ArrayList;

/**
 * 营火「克隆」选项的演出效果：淡入黑屏，复制所有带克隆附魔的牌，然后结束营火房间。
 * 流程仿照原版 CampfireTokeEffect。
 */
public class CloneCampfireEffect extends AbstractGameEffect {
    private static final float DUR = 1.5f;
    private boolean cloned = false;
    private final Color screenColor;

    public CloneCampfireEffect() {
        this.duration = DUR;
        this.screenColor = AbstractDungeon.fadeColor.cpy();
        this.screenColor.a = 0.0f;
        AbstractDungeon.overlayMenu.proceedButton.hide();
    }

    @Override
    public void update() {
        if (!AbstractDungeon.isScreenUp) {
            this.duration -= Gdx.graphics.getDeltaTime();
            this.updateBlackScreenColor();
        }
        if (this.duration < 1.0f && !this.cloned) {
            this.cloned = true;
            this.cloneCards();
        }
        if (this.duration < 0.0f) {
            this.isDone = true;
            if (CampfireUI.hidden) {
                AbstractRoom.waitTimer = 0.0f;
                AbstractDungeon.getCurrRoom().phase = AbstractRoom.RoomPhase.COMPLETE;
                ((RestRoom) AbstractDungeon.getCurrRoom()).cutFireSound();
            }
        }
    }

    private void cloneCards() {
        if (AbstractDungeon.player == null || AbstractDungeon.player.masterDeck == null) {
            return;
        }
        ArrayList<AbstractCard> targets = new ArrayList<>();
        for (AbstractCard c : AbstractDungeon.player.masterDeck.group) {
            if (c != null && EnchantState.hasModifier(c, CloneEnchant.class)) {
                targets.add(c);
            }
        }
        int n = targets.size();
        for (int i = 0; i < n; i++) {
            AbstractCard copy = targets.get(i).makeStatEquivalentCopy();
            float x = Settings.WIDTH / 2.0f + (i - (n - 1) / 2.0f) * 120.0f * Settings.scale;
            float y = Settings.HEIGHT / 2.0f;
            AbstractDungeon.effectsQueue.add(new ShowCardAndObtainEffect(copy, x, y));
        }
    }

    private void updateBlackScreenColor() {
        this.screenColor.a = this.duration > 1.0f
                ? Interpolation.fade.apply(1.0f, 0.0f, (this.duration - 1.0f) * 2.0f)
                : Interpolation.fade.apply(0.0f, 1.0f, this.duration / 1.5f);
    }

    @Override
    public void render(SpriteBatch sb) {
        sb.setColor(this.screenColor);
        sb.draw(ImageMaster.WHITE_SQUARE_IMG, 0.0f, 0.0f, Settings.WIDTH, Settings.HEIGHT);
    }

    @Override
    public void dispose() {
    }
}
