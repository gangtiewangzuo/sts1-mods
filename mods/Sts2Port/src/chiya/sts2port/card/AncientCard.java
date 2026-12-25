package chiya.sts2port.card;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.screens.SingleCardViewPopup;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * 先古卡（Ancient）公共基类：按尖塔2 先古卡样式绘制。
 * 尖塔2 先古卡为全卡图 + 暖白发光边框 + 半透明黑色文本底板 + 顶部幻彩横幅（带火焰），
 * 标题为暖白色。卡图使用全卡尺寸（302x419，圆角透明）；若卡图仍为 250x190 则退回
 * 尖塔1 卡图窗口布局。卡底仍先绘制原版卡底，兼容替换卡面底色的背景 mod。
 */
public abstract class AncientCard extends Sts2Card {
    private static Texture borderTex;
    private static Texture bannerTex;
    private static Texture baseTex;
    private static Texture textAttackTex;
    private static Texture textSkillTex;
    private static Texture textPowerTex;
    private static Texture flameTex;
    private static Method mTitle;
    private static Method mType;
    private static Method mDescCN;
    private static Method mDesc;
    private static Method mEnergy;
    private static Method mCardBg;
    private static Field fRenderColor;
    private static Method mEnchantTitleColor;
    private static Method mEnchantRenderTab;
    private static boolean enchantLookupDone = false;
    private static boolean loaded = false;
    private static final String BASE = "images/cards/sts2port/ancient/";
    private static final int FLAME_FRAMES = 10;
    private static final int FLAME_CELL_W = 50;
    private static final int FLAME_CELL_H = 70;

    protected AncientCard(String id, String name, String img, int cost, String rawDescription,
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
            borderTex = loadTex(BASE + "ancient_card_border.png");
            bannerTex = loadTex(BASE + "ancient_banner.png");
            baseTex = loadTex(BASE + "ancient_base.png");
            textAttackTex = loadTex(BASE + "ancient_text_bg_attack.png");
            textSkillTex = loadTex(BASE + "ancient_text_bg_skill.png");
            textPowerTex = loadTex(BASE + "ancient_text_bg_power.png");
            flameTex = loadTex(BASE + "ancient_flame.png");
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
            try {
                mCardBg = AbstractCard.class.getDeclaredMethod("renderCardBg", SpriteBatch.class, float.class, float.class);
                mCardBg.setAccessible(true);
            } catch (Throwable ignored) {
            }
            try {
                fRenderColor = AbstractCard.class.getDeclaredField("renderColor");
                fRenderColor.setAccessible(true);
            } catch (Throwable ignored) {
            }
        } catch (Throwable t) {
            // 资源或反射失败时退回标准渲染
        }
    }

    /** 若同时加载了卡牌附魔 mod，则复用其附魔标题颜色与左侧附魔页签（反射调用，未加载时无效果）。 */
    private static void ensureEnchantLookup() {
        if (enchantLookupDone) {
            return;
        }
        enchantLookupDone = true;
        try {
            Class<?> cls = Class.forName("chiya.enchant.EnchantVisuals");
            try {
                mEnchantTitleColor = cls.getMethod("titleColor", AbstractCard.class);
            } catch (Throwable ignored) {
            }
            try {
                mEnchantRenderTab = cls.getMethod("renderTab", AbstractCard.class, SpriteBatch.class);
            } catch (Throwable ignored) {
            }
        } catch (Throwable ignored) {
        }
    }

    private Color enchantTitleColor() {
        ensureEnchantLookup();
        if (mEnchantTitleColor == null) {
            return null;
        }
        try {
            Object o = mEnchantTitleColor.invoke(null, this);
            return o instanceof Color ? (Color) o : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private void renderEnchantTab(SpriteBatch sb) {
        ensureEnchantLookup();
        if (mEnchantRenderTab == null) {
            return;
        }
        try {
            mEnchantRenderTab.invoke(null, this, sb);
        } catch (Throwable ignored) {
        }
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

    private void drawFlame(SpriteBatch sb, float scale, float alpha) {
        if (flameTex == null) {
            return;
        }
        int frame = (int) ((System.currentTimeMillis() / 150L) % FLAME_FRAMES);
        if (frame < 0) {
            frame = 0;
        }
        float relX = -13.4f;
        float relY = 197.8f;
        float w = 28.8f;
        float h = 38.4f;
        sb.setColor(1f, 1f, 1f, alpha);
        sb.draw(flameTex, this.current_x + relX, this.current_y + relY, -relX, -relY, w, h, scale, scale, this.angle,
                frame * FLAME_CELL_W, 0, FLAME_CELL_W, FLAME_CELL_H, false, false);
    }

    private void drawAtlas(SpriteBatch sb, TextureAtlas.AtlasRegion img, Color color, float x, float y, float scale) {
        if (img == null) {
            return;
        }
        sb.setColor(color);
        sb.draw(img, x + img.offsetX - (float) img.originalWidth / 2.0f, y + img.offsetY - (float) img.originalHeight / 2.0f,
                (float) img.originalWidth / 2.0f - img.offsetX, (float) img.originalHeight / 2.0f - img.offsetY,
                img.packedWidth, img.packedHeight, scale, scale, this.angle);
    }

    private TextureAtlas.AtlasRegion bgRegion() {
        boolean atk = this.type == CardType.ATTACK;
        boolean pow = this.type == CardType.POWER;
        switch (this.color) {
            case RED:
                return atk ? ImageMaster.CARD_ATTACK_BG_RED : (pow ? ImageMaster.CARD_POWER_BG_RED : ImageMaster.CARD_SKILL_BG_RED);
            case GREEN:
                return atk ? ImageMaster.CARD_ATTACK_BG_GREEN : (pow ? ImageMaster.CARD_POWER_BG_GREEN : ImageMaster.CARD_SKILL_BG_GREEN);
            case BLUE:
                return atk ? ImageMaster.CARD_ATTACK_BG_BLUE : (pow ? ImageMaster.CARD_POWER_BG_BLUE : ImageMaster.CARD_SKILL_BG_BLUE);
            case PURPLE:
                return atk ? ImageMaster.CARD_ATTACK_BG_PURPLE : (pow ? ImageMaster.CARD_POWER_BG_PURPLE : ImageMaster.CARD_SKILL_BG_PURPLE);
            case COLORLESS:
                return atk ? ImageMaster.CARD_ATTACK_BG_GRAY : (pow ? ImageMaster.CARD_POWER_BG_GRAY : ImageMaster.CARD_SKILL_BG_GRAY);
            default:
                return atk ? ImageMaster.CARD_ATTACK_BG_SILHOUETTE : ImageMaster.CARD_SKILL_BG_SILHOUETTE;
        }
    }

    /** 卡图为全卡尺寸（302x419 或材质包替换的全卡图）时返回 true。 */
    private boolean hasFullArt() {
        return this.portrait != null && this.portrait.packedHeight > 220;
    }

    protected void renderAncient(SpriteBatch sb, boolean hovered, boolean selected) {
        ensureLoaded();
        if (borderTex == null || mTitle == null) {
            super.render(sb, selected);
            return;
        }
        float s = this.drawScale * Settings.scale;
        float a = this.transparency;

        // 选中高亮与阴影
        TextureAtlas.AtlasRegion sil = this.getCardBgAtlas();
        if (sil != null) {
            if (selected) {
                drawAtlas(sb, sil, new Color(0.55f, 0.8f, 1.0f, 0.45f * a), this.current_x, this.current_y, s * 1.03f);
            }
            drawAtlas(sb, sil, new Color(0f, 0f, 0f, 0.35f * a),
                    this.current_x + 6.0f * s, this.current_y - 8.0f * s, s);
        }

        // 卡底：先绘制原版卡底，兼容替换卡面底色的背景 mod（全卡图圆角外也会露出）
        boolean drewBg = false;
        if (mCardBg != null) {
            try {
                mCardBg.invoke(this, sb, this.current_x, this.current_y);
                drewBg = true;
            } catch (Throwable ignored) {
            }
        }
        if (!drewBg) {
            TextureAtlas.AtlasRegion bg = bgRegion();
            if (bg != null) {
                drawAtlas(sb, bg, new Color(1f, 1f, 1f, a), this.current_x, this.current_y, s);
            }
        }

        if (hasFullArt()) {
            // 全卡图：与尖塔2 先古卡一致，卡图覆盖整张卡面
            sb.setColor(1f, 1f, 1f, a);
            sb.draw(this.portrait, this.current_x - 151.0f, this.current_y - 209.5f, 151.0f, 209.5f,
                    302.0f, 419.0f, s, s, this.angle);
        } else {
            // 旧版 250x190 卡图回退：半透明深色底板 + 尖塔1 卡图窗口
            if (baseTex != null) {
                sb.setColor(1f, 1f, 1f, 0.35f * a);
                drawLayer(sb, baseTex, -150.0f, -210.0f, 302.0f, 419.0f, s);
            }
            if (this.portrait != null && !this.isLocked) {
                sb.setColor(1f, 1f, 1f, a);
                sb.draw(this.portrait, this.current_x - 125.0f, this.current_y - 23.0f, 125.0f, 23.0f,
                        250.0f, 190.0f, s, s, this.angle);
            }
        }

        // 先古文本底板：尖塔2 以黑色 66% 透明度覆盖下半部
        Texture tbg = this.type == CardType.ATTACK ? textAttackTex
                : (this.type == CardType.POWER ? textPowerTex : textSkillTex);
        if (tbg != null) {
            sb.setColor(0f, 0f, 0f, 0.66f * a);
            drawLayer(sb, tbg, -132.0f, -181.0f, 264.0f, 203.0f, s);
        }

        // 先古发光边框：叠加（ADD）暖白辉光，与尖塔2 modulate(1, 0.978, 0.906, 0.5) + Add 一致
        sb.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
        sb.setColor(1f, 0.978f, 0.906f, 0.5f * a);
        drawLayer(sb, borderTex, -153.0f, -220.0f, 306.0f, 440.0f, s);
        sb.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        // 先古幻彩横幅与顶部火焰
        sb.setColor(1f, 1f, 1f, a);
        drawLayer(sb, bannerTex, -163.0f, 124.0f, 327.0f, 83.0f, s);
        drawFlame(sb, s, a);

        // 标题（尖塔2 先古卡暖白标题，升级仍为绿色）/ 类型 / 描述 / 费用
        try {
            Color saved = null;
            Color enchColor = enchantTitleColor();
            if ((enchColor != null || !this.upgraded) && fRenderColor != null) {
                try {
                    Color rc = (Color) fRenderColor.get(this);
                    if (rc != null) {
                        saved = rc.cpy();
                        if (enchColor != null) {
                            rc.set(enchColor.r, enchColor.g, enchColor.b, saved.a);
                        } else {
                            rc.set(1f, 0.965f, 0.886f, saved.a);
                        }
                    }
                } catch (Throwable ignored) {
                    saved = null;
                }
            }
            mTitle.invoke(this, sb);
            if (saved != null) {
                try {
                    ((Color) fRenderColor.get(this)).set(saved);
                } catch (Throwable ignored) {
                }
            }
            mType.invoke(this, sb);
            if (Settings.lineBreakViaCharacter) {
                mDescCN.invoke(this, sb);
            } else {
                mDesc.invoke(this, sb);
            }
            mEnergy.invoke(this, sb);
        } catch (Throwable ignored) {
        }
        renderEnchantTab(sb);
    }

    @Override
    public void render(SpriteBatch sb, boolean selected) {
        if (!Settings.hideCards) {
            if (this.flashVfx != null) {
                this.flashVfx.render(sb);
            }
            renderAncient(sb, false, selected);
            this.hb.render(sb);
        }
    }

    @Override
    public void renderWithSelections(SpriteBatch sb) {
        renderAncient(sb, false, true);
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
            renderAncient(sb, false, false);
        }
    }

    @Override
    public void renderUpgradePreview(SpriteBatch sb) {
        this.upgraded = true;
        this.name = this.originalName + "+";
        this.initializeTitle();
        renderAncient(sb, false, false);
        this.name = this.originalName;
        this.initializeTitle();
        this.upgraded = false;
        this.resetAttributes();
    }
}
