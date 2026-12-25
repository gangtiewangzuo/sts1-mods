package chiya.sts2port.ui;

import chiya.sts2port.relic.PaelsWingRelic;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.Hitbox;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.helpers.input.InputHelper;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rewards.RewardItem;
import com.megacrit.cardcrawl.ui.buttons.SkipCardButton;

/**
 * 卡牌奖励界面的「献祭」按钮（佩尔之翼）。
 * 点击后消耗当前卡牌奖励（从奖励列表移除，避免反复跳过重复计数）并计入一次献祭。
 */
public class PaelsWingSacrificeButton {
    private static final float HITBOX_W = 260.0f * Settings.scale;
    private static final float HITBOX_H = 80.0f * Settings.scale;
    private static final float SLOT_OFFSET = 165.0f * Settings.scale;

    /** 诊断计数：献祭按钮触发次数（供诊断脚本验证）。 */
    public static int sacrificeTriggers = 0;

    private static PaelsWingSacrificeButton instance = null;

    private boolean active = false;
    private boolean isHidden = true;
    private float x = 0.0f;
    private final Color textColor = Color.WHITE.cpy();
    private final Color btnColor = Color.WHITE.cpy();
    public Hitbox hb = new Hitbox(0.0f, 0.0f, HITBOX_W, HITBOX_H);

    public static PaelsWingSacrificeButton get() {
        if (instance == null) {
            instance = new PaelsWingSacrificeButton();
        }
        return instance;
    }

    public static boolean isActive() {
        return get().active;
    }

    /** 打开真实卡牌奖励界面时调用：拥有佩尔之翼才显示，位置避开跳过/颂钵按钮。 */
    public static void onCardRewardOpened() {
        PaelsWingSacrificeButton b = get();
        if (AbstractDungeon.player == null || !AbstractDungeon.player.hasRelic(PaelsWingRelic.ID)) {
            b.deactivate();
            return;
        }
        float centerX = (float) Settings.WIDTH / 2.0f;
        float tx;
        if (AbstractDungeon.player.hasRelic("Singing Bowl")) {
            tx = centerX - SLOT_OFFSET; // 献祭(左) 跳过(中) 颂钵(右)
        } else {
            tx = centerX + SLOT_OFFSET; // 跳过(中) 献祭(右)
        }
        b.active = true;
        b.isHidden = false;
        b.x = tx;
        b.textColor.a = 1.0f;
        b.btnColor.a = 1.0f;
        b.hb.move(tx, SkipCardButton.TAKE_Y);
        b.hb.clicked = false;
        b.hb.clickStarted = false;
        b.hb.hovered = false;
    }

    public static void deactivate() {
        PaelsWingSacrificeButton b = get();
        b.active = false;
        b.isHidden = true;
        b.hb.clicked = false;
        b.hb.clickStarted = false;
        b.hb.hovered = false;
    }

    public void update() {
        if (!this.active || this.isHidden) {
            return;
        }
        this.hb.update();
        if (this.hb.justHovered) {
            CardCrawlGame.sound.play("UI_HOVER");
        }
        if (this.hb.hovered && InputHelper.justClickedLeft) {
            this.hb.clickStarted = true;
            CardCrawlGame.sound.play("UI_CLICK_1");
        }
        if (this.hb.clicked) {
            this.hb.clicked = false;
            this.hb.clickStarted = false;
            this.onClick();
        }
    }

    private void onClick() {
        if (AbstractDungeon.player == null) {
            return;
        }
        AbstractRelic r = AbstractDungeon.player.getRelic(PaelsWingRelic.ID);
        if (r != null) {
            r.flash();
        }
        CardCrawlGame.sound.play("UI_CLICK_1");
        sacrificeCurrentReward(true);
    }

    /** 消耗当前卡牌奖励并计入献祭；closeScreen 为 true 时关闭卡牌奖励界面。 */
    public static void sacrificeCurrentReward(boolean closeScreen) {
        RewardItem item = AbstractDungeon.cardRewardScreen == null ? null : AbstractDungeon.cardRewardScreen.rItem;
        if (item != null && AbstractDungeon.combatRewardScreen != null
                && AbstractDungeon.combatRewardScreen.rewards != null
                && AbstractDungeon.combatRewardScreen.rewards.remove(item)) {
            AbstractDungeon.combatRewardScreen.positionRewards();
            if (AbstractDungeon.combatRewardScreen.rewards.isEmpty()) {
                AbstractDungeon.combatRewardScreen.hasTakenAll = true;
                AbstractDungeon.overlayMenu.proceedButton.show();
            }
        }
        deactivate();
        sacrificeTriggers++;
        PaelsWingRelic.onCardRewardSkipped("sacrifice");
        if (closeScreen) {
            AbstractDungeon.closeCurrentScreen();
        }
    }

    public void render(SpriteBatch sb) {
        if (!this.active || this.isHidden) {
            return;
        }
        sb.setColor(this.btnColor);
        sb.draw(ImageMaster.REWARD_SCREEN_TAKE_BUTTON, this.x - 256.0f, SkipCardButton.TAKE_Y - 128.0f, 256.0f, 128.0f,
                512.0f, 256.0f, Settings.scale, Settings.scale, 0.0f, 0, 0, 512, 256, false, false);
        if (this.hb.hovered && !this.hb.clickStarted) {
            sb.setBlendFunction(770, 1);
            sb.setColor(new Color(1.0f, 1.0f, 1.0f, 0.3f));
            sb.draw(ImageMaster.REWARD_SCREEN_TAKE_BUTTON, this.x - 256.0f, SkipCardButton.TAKE_Y - 128.0f, 256.0f, 128.0f,
                    512.0f, 256.0f, Settings.scale, Settings.scale, 0.0f, 0, 0, 512, 256, false, false);
            sb.setBlendFunction(770, 771);
        }
        FontHelper.renderFontCentered(sb, FontHelper.buttonLabelFont, label(), this.x, SkipCardButton.TAKE_Y, this.textColor);
    }

    private static String label() {
        return Settings.language == Settings.GameLanguage.ENG ? "Sacrifice" : "献祭";
    }
}
