package chiya.enchant;

import basemod.ReflectionHacks;
import basemod.abstracts.AbstractCardModifier;
import basemod.helpers.CardModifierManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.utils.ScissorStack;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.ImageMaster;

import java.util.HashMap;
import java.util.Map;

/**
 * 附魔在卡面上的视觉呈现（对齐尖塔2 及薄荷尖塔 MintySpire2 的附魔高亮）：
 * - 被附魔的卡牌标题改为附魔紫色 #EE82EE（描边色 #6F1F6F 在尖塔1 位图字体中无法单独着色）；
 * - 若卡牌同时已升级，则标题上方 40% 保留升级绿色（MintySpire2 默认 UpgradeAccentCoverage=40），下方为紫色；
 * - 卡牌左侧边缘绘制附魔页签与对应附魔图标（可叠加附魔显示层数）。
 */
public final class EnchantVisuals {
    private static final Color TITLE_PURPLE = new Color(0xEE82EEFF);
    private static final float UPGRADE_ACCENT_COVERAGE = 0.4f;
    private static final String ICON_DIR = "images/card_enchant/enchant_icons/";
    private static final String TAB_PATH = "images/card_enchant/enchant_tab.png";
    private static Texture tabTex;
    private static final Map<String, Texture> ICONS = new HashMap<>();
    private static boolean tabLoaded = false;

    private EnchantVisuals() {
    }

    public static AbstractEnchantmentModifier firstEnchantment(AbstractCard card) {
        if (card == null) {
            return null;
        }
        try {
            for (AbstractCardModifier m : CardModifierManager.modifiers(card)) {
                if (m instanceof AbstractEnchantmentModifier) {
                    return (AbstractEnchantmentModifier) m;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    public static boolean hasEnchantment(AbstractCard card) {
        return firstEnchantment(card) != null;
    }

    /** 附魔卡牌标题颜色（尖塔2 #EE82EE）；未附魔返回 null。 */
    public static Color titleColor(AbstractCard card) {
        return hasEnchantment(card) ? TITLE_PURPLE.cpy() : null;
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

    private static String iconFileName(String key) {
        if ("tezcatara_ember".equals(key)) {
            return "tezcataras_ember";
        }
        return key;
    }

    private static Texture iconTex(String key) {
        if (key == null) {
            return null;
        }
        if (ICONS.containsKey(key)) {
            return ICONS.get(key);
        }
        Texture t = loadTex(ICON_DIR + iconFileName(key) + ".png");
        ICONS.put(key, t);
        return t;
    }

    private static Texture tabTexture() {
        if (!tabLoaded) {
            tabLoaded = true;
            tabTex = loadTex(TAB_PATH);
        }
        return tabTex;
    }

    /**
     * 以尖塔2 附魔样式绘制标题：整行紫色；若卡牌已升级，则标题上方 40% 叠绘升级绿色
     * （对应 MintySpire2 的 HighlightEnchants + UpgradeAccentCoverage）。
     * 返回 true 表示已接管标题渲染（供 AbstractCard.renderTitle / SingleCardViewPopup.renderTitle 前缀补丁提前返回）。
     */
    public static boolean renderEnchantedTitle(AbstractCard card, SpriteBatch sb) {
        if (card == null || card.isLocked || !card.isSeen || !hasEnchantment(card)) {
            return false;
        }
        try {
            boolean small = Boolean.TRUE.equals(ReflectionHacks.getPrivate(card, AbstractCard.class, "useSmallTitleFont"));
            BitmapFont font = FontHelper.cardTitleFont;
            font.getData().setScale(small ? card.drawScale * 0.85f : card.drawScale);
            Color rc = ReflectionHacks.getPrivate(card, AbstractCard.class, "renderColor");
            float alpha = rc != null ? rc.a : card.transparency;
            renderTitleAt(sb, font, card.name, card.current_x, card.current_y,
                    0.0f, 175.0f * card.drawScale * Settings.scale, card.angle, alpha, card.upgraded);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /** 以当前 font 缩放绘制附魔双色标题（紫色 + 升级时上方绿色强调）。 */
    public static void renderTitleAt(SpriteBatch sb, BitmapFont font, String name, float x, float y,
                                     float offsetX, float offsetY, float angle, float alpha, boolean upgraded) {
        Color purple = TITLE_PURPLE.cpy();
        purple.a = alpha;
        FontHelper.renderRotatedText(sb, font, name, x, y, offsetX, offsetY, angle, false, purple);
        if (!upgraded) {
            return;
        }
        try {
            GlyphLayout gl = new GlyphLayout(font, name);
            float w = gl.width;
            float h = gl.height;
            if (w <= 0f || h <= 0f) {
                return;
            }
            // FontHelper.renderRotatedText 以 layout.height/2 作为文本顶部锚点；
            // 实际字形高度为 capHeight * scaleY（GlyphLayout.height 不含缩放），据此取上方 40% 区域。
            float glyphH = Math.max(1f, font.getData().capHeight * font.getData().scaleY);
            double rad = Math.toRadians(angle);
            float cos = (float) Math.cos(rad);
            float sin = (float) Math.sin(rad);
            float cx = x + offsetX * cos - offsetY * sin;
            float cy = y + offsetX * sin + offsetY * cos;
            float halfW = w / 2f + 4f;
            float topY = h / 2f + 2f;
            float botY = Math.max(h / 2f - glyphH - 2f, h / 2f - glyphH * UPGRADE_ACCENT_COVERAGE - 1f);
            float[] xs = {-halfW, halfW, halfW, -halfW};
            float[] ys = {botY, botY, topY, topY};
            float minX = Float.MAX_VALUE;
            float maxX = -Float.MAX_VALUE;
            float minY = Float.MAX_VALUE;
            float maxY = -Float.MAX_VALUE;
            for (int i = 0; i < 4; i++) {
                float rx = xs[i] * cos - ys[i] * sin + cx;
                float ry = xs[i] * sin + ys[i] * cos + cy;
                minX = Math.min(minX, rx);
                maxX = Math.max(maxX, rx);
                minY = Math.min(minY, ry);
                maxY = Math.max(maxY, ry);
            }
            FitViewport vp = CardCrawlGame.viewport;
            if (vp == null || vp.getCamera() == null) {
                return;
            }
            Rectangle clip = new Rectangle(minX, minY, maxX - minX, maxY - minY);
            Rectangle scissors = new Rectangle();
            // 注意：calculateScissors 的参数顺序是 (..., Rectangle area, Rectangle scissor)，area 是输入裁剪区、scissor 是输出屏幕坐标；
            // 另外 CardCrawlGame.viewport 的 screenWidth/screenHeight 默认为 0（只有屏幕震动时才会 update），
            // 必须用实际窗口尺寸计算，否则裁剪区为 0 导致绿色永远不绘制。
            ScissorStack.calculateScissors(vp.getCamera(), 0f, 0f,
                    Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), new Matrix4(), clip, scissors);
            if (scissors.width < 1f || scissors.height < 1f) {
                return;
            }
            if (!ScissorStack.pushScissors(scissors)) {
                return;
            }
            try {
                Color green = Settings.GREEN_TEXT_COLOR.cpy();
                green.a = alpha;
                FontHelper.renderRotatedText(sb, font, name, x, y, offsetX, offsetY, angle, false, green);
            } finally {
                ScissorStack.popScissors();
            }
        } catch (Throwable ignored) {
        }
    }

    /** 在卡牌左侧绘制尖塔2 风格的附魔页签与图标（及层数）。 */
    public static void renderTab(AbstractCard card, SpriteBatch sb) {
        if (card == null || card.isLocked || !card.isSeen || Settings.hideCards) {
            return;
        }
        AbstractEnchantmentModifier ench = firstEnchantment(card);
        if (ench == null) {
            return;
        }
        Texture tab = tabTexture();
        if (tab == null) {
            return;
        }
        float s = card.drawScale * Settings.scale;
        float a = card.transparency;
        // 尖塔2 页签位置：卡牌左侧边缘 x[-166,-94]、y[+62,+116]（卡面中心为原点）
        float relX = -166.0f;
        float relY = 62.0f;
        float w = 72.0f;
        float h = 54.0f;
        sb.setColor(1f, 1f, 1f, a);
        sb.draw(tab, card.current_x + relX, card.current_y + relY, -relX, -relY, w, h, s, s, card.angle,
                0, 0, tab.getWidth(), tab.getHeight(), false, false);
        Texture icon = iconTex(ench.key());
        if (icon != null) {
            // 图标 35x35，位于页签内 (-152,+72) ~ (-117,+107)
            float ix = -152.0f;
            float iy = 72.0f;
            sb.setColor(1f, 1f, 1f, a);
            sb.draw(icon, card.current_x + ix, card.current_y + iy, -ix, -iy, 35.0f, 35.0f, s, s, card.angle,
                    0, 0, icon.getWidth(), icon.getHeight(), false, false);
        }
        if (ench.stackable()) {
            int stacks = Math.max(1, ench.stacks(card));
            Color lc = new Color(1f, 0.965f, 0.886f, a);
            BitmapFont font = FontHelper.cardDescFont_N;
            float prev = font.getData().scaleX;
            font.getData().setScale(card.drawScale * 0.85f);
            FontHelper.renderRotatedText(sb, font, String.valueOf(stacks), card.current_x, card.current_y,
                    -118.0f * card.drawScale * Settings.scale, 72.0f * card.drawScale * Settings.scale,
                    card.angle, true, lc);
            font.getData().setScale(prev);
        }
    }
}
