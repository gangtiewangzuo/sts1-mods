package chiya.sts2port.card;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.screens.SingleCardViewPopup;

import java.lang.reflect.Method;

/**
 * 尖塔2 风格无色卡（非职业卡）公共基类：按尖塔2 无色卡框 + 稀有度立绘边框 + 稀有度标题横幅绘制，
 * 并保留尖塔1 的标题/类型/描述/费用渲染。
 */
public abstract class Sts2ColorlessCard extends Sts2Card {
    private static Texture[] frames = new Texture[3];
    private static Texture[] borders = new Texture[12];
    private static Texture[] banners = new Texture[4];
    private static Method mTitle;
    private static Method mType;
    private static Method mDescCN;
    private static Method mDesc;
    private static Method mEnergy;
    private static boolean loaded = false;
    private static final String BASE = "images/cards/sts2port/frame/";
    private static final String[] TYPES = {"attack", "skill", "power"};
    private static final String[] RARITIES = {"common", "uncommon", "rare", "event"};

    protected Sts2ColorlessCard(String id, String name, String img, int cost, String rawDescription,
                                CardType type, CardColor color, CardRarity rarity, CardTarget target) {
        super(id, name, img, cost, rawDescription, type, color, rarity, target);
    }

    private static Texture loadTex(String path) {
        Texture t = ImageMaster.loadImage(path);
        if (t == null) {
            try {
                t = new Texture(path);
            } catch (Throwable ignored) {
            }
        }
        return t;
    }

    private static void ensureLoaded() {
        if (loaded) {
            return;
        }
        loaded = true;
        try {
            for (int t = 0; t < TYPES.length; t++) {
                frames[t] = loadTex(BASE + "frame_" + TYPES[t] + ".png");
                for (int r = 0; r < RARITIES.length; r++) {
                    borders[t * 4 + r] = loadTex(BASE + "border_" + TYPES[t] + "_" + RARITIES[r] + ".png");
                }
            }
            for (int r = 0; r < RARITIES.length; r++) {
                banners[r] = loadTex(BASE + "banner_" + RARITIES[r] + ".png");
            }
            mTitle = AbstractCard.class.getDeclaredMethod("renderTitle", SpriteBatch.class);
            mType = AbstractCard.class.getDeclaredMethod("renderType", SpriteBatch.class);
            mDescCN = AbstractCard.class.getDeclaredMethod("renderDescriptionCN", SpriteBatch.class);
            mDesc = AbstractCard.class.getDeclaredMethod("renderDescription", SpriteBatch.class);
            mEnergy = AbstractCard.class.getDeclaredMethod("renderEnergy", SpriteBatch.class);
            mTitle.setAccessible(true);
            mType.setAccessible(true);
            mDescCN.setAccessible(true);
            mDesc.setAccessible(true);
            mEnergy.setAccessible(true);
        } catch (Throwable t) {
            // 资源或反射失败时退回标准渲染
        }
    }

    private int typeIndex() {
        if (this.type == CardType.ATTACK) {
            return 0;
        }
        if (this.type == CardType.POWER) {
            return 2;
        }
        return 1;
    }

    private int rarityIndex() {
        if (this.rarity == CardRarity.UNCOMMON) {
            return 1;
        }
        if (this.rarity == CardRarity.RARE) {
            return 2;
        }
        return 0;
    }

    private boolean visibleOnScreen() {
        return !(this.current_y < -200.0f * Settings.scale) && !(this.current_y > (float) Settings.HEIGHT + 200.0f * Settings.scale);
    }

    private void drawLayer(SpriteBatch sb, Texture tex, float relX, float relY, float w, float h, float scale) {
        if (tex == null) {
            return;
        }
        float x = this.current_x + relX;
        float y = this.current_y + relY;
        sb.draw(tex, x, y, -relX, -relY, w, h, scale, scale, this.angle, 0, 0, tex.getWidth(), tex.getHeight(), false, false);
    }

    protected void renderSts2Colorless(SpriteBatch sb, boolean hovered, boolean selected) {
        ensureLoaded();
        if (frames[1] == null || mTitle == null) {
            super.render(sb, selected);
            return;
        }
        float s = this.drawScale * Settings.scale;
        float a = this.transparency;
        int ti = this.typeIndex();
        int ri = this.rarityIndex();
        Texture frame = frames[ti];
        Texture border = borders[ti * 4 + ri];
        Texture banner = banners[ri];

        // 选中高亮底
        if (selected) {
            sb.setColor(new Color(0.55f, 0.8f, 1.0f, 0.45f * a));
            drawLayer(sb, frame, -154.0f, -217.0f, 309.0f, 434.0f, s);
        }
        // 阴影
        sb.setColor(new Color(0f, 0f, 0f, 0.35f * a));
        drawLayer(sb, frame, -150.0f, -216.0f, 300.0f, 422.0f, s);

        // 卡图（尖塔1 立绘位置 -125..125, -23..167，与尖塔2 立绘窗口一致）
        if (this.portrait != null && !this.isLocked) {
            sb.setColor(1f, 1f, 1f, a);
            sb.draw(this.portrait, this.current_x - 125.0f, this.current_y - 23.0f, 125.0f, 23.0f,
                    250.0f, 190.0f, s, s, this.angle);
        }

        // 尖塔2 无色卡框（中间立绘窗口透明，下方为文本底）
        sb.setColor(1f, 1f, 1f, a);
        drawLayer(sb, frame, -150.0f, -211.0f, 300.0f, 422.0f, s);

        // 立绘边框（按稀有度着色）
        sb.setColor(1f, 1f, 1f, a);
        drawLayer(sb, border, -137.5f, -46.0f, 275.0f, 210.0f, s);

        // 标题横幅（按稀有度着色）
        sb.setColor(1f, 1f, 1f, a);
        drawLayer(sb, banner, -163.0f, 124.0f, 327.0f, 83.0f, s);

        // 标题 / 类型 / 描述 / 费用
        try {
            mTitle.invoke(this, sb);
            mType.invoke(this, sb);
            if (Settings.lineBreakViaCharacter) {
                mDescCN.invoke(this, sb);
            } else {
                mDesc.invoke(this, sb);
            }
            mEnergy.invoke(this, sb);
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void render(SpriteBatch sb, boolean selected) {
        if (!Settings.hideCards) {
            if (this.flashVfx != null) {
                this.flashVfx.render(sb);
            }
            renderSts2Colorless(sb, false, selected);
            this.hb.render(sb);
        }
    }

    @Override
    public void renderWithSelections(SpriteBatch sb) {
        renderSts2Colorless(sb, false, true);
    }

    @Override
    public void renderInLibrary(SpriteBatch sb) {
        if (!visibleOnScreen()) {
            return;
        }
        if (SingleCardViewPopup.isViewingUpgrade && this.isSeen && !this.isLocked) {
            AbstractCard copy = this.makeCopy();
            copy.current_x = this.current_x;
            copy.current_y = this.current_y;
            copy.drawScale = this.drawScale;
            copy.upgrade();
            copy.displayUpgrades();
            copy.render(sb);
        } else {
            renderSts2Colorless(sb, false, false);
        }
    }

    @Override
    public void renderUpgradePreview(SpriteBatch sb) {
        this.upgraded = true;
        this.name = this.originalName + "+";
        this.initializeTitle();
        renderSts2Colorless(sb, false, false);
        this.name = this.originalName;
        this.initializeTitle();
        this.upgraded = false;
        this.resetAttributes();
    }
}
