package chiya.blackflash;

import basemod.IUIElement;
import basemod.ModLabel;
import basemod.ModLabeledButton;
import basemod.ModLabeledToggleButton;
import basemod.ModMinMaxSlider;
import basemod.ModPanel;
import basemod.ModToggleButton;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.Hitbox;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.helpers.input.InputHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import java.util.function.IntConsumer;

/** 黑闪设置面板（主菜单模组徽章进入）。 */
public class ConfigPanel extends ModPanel {
    private static final class Binding {
        final ModToggleButton toggle;
        final BooleanSupplier getter;

        Binding(ModToggleButton toggle, BooleanSupplier getter) {
            this.toggle = toggle;
            this.getter = getter;
        }
    }

    private final List<Binding> bindings = new ArrayList<>();
    private ModMinMaxSlider enemySlider;
    private ModLabel noteLabel;
    private boolean built = false;

    @Override
    public void onCreate() {
        if (built) {
            return;
        }
        built = true;
        build();
    }

    private void addLabel(String text, float x, float y, Color color, com.badlogic.gdx.graphics.g2d.BitmapFont font) {
        addUIElement(new ModLabel(text, x, y, color, font, this, l -> {
        }));
    }

    private void addToggle(String label, String tip, float x, float y, BooleanSupplier getter, java.util.function.Consumer<Boolean> setter) {
        final BooleanSupplier g = getter;
        final java.util.function.Consumer<Boolean> s = setter;
        ModLabeledToggleButton b = new ModLabeledToggleButton(label, tip, x, y, Settings.CREAM_COLOR,
                FontHelper.charDescFont, g.getAsBoolean(), this, l -> {
        }, btn -> {
            s.accept(btn.enabled);
            Config.save();
            refreshNote();
        });
        bindings.add(new Binding(b.toggle, g));
        addUIElement(b);
    }

    private void addChip(String label, float x, float y, float w, boolean source, int bit) {
        addUIElement(new Chip(label, x, y, w, source, bit));
    }

    private void addCycle(String label, String[] values, float x, float y, float w, IntSupplier getter, IntConsumer setter) {
        addUIElement(new Cycle(label, values, x, y, w, getter, setter));
    }

    private void build() {
        Color titleColor = new Color(1f, 0.94f, 0.86f, 1f);
        Color subColor = new Color(0.78f, 0.72f, 0.72f, 1f);
        Color noteColor = new Color(1f, 0.80f, 0.59f, 1f);
        Color softColor = new Color(0.76f, 0.75f, 0.80f, 1f);

        addLabel(UiText.panelTitle(), 345f, 806f, titleColor, FontHelper.charTitleFont);
        addLabel(UiText.panelSubtitle(), 345f, 778f, subColor, FontHelper.charDescFont);

        // 演出
        addToggle(UiText.enabled(), UiText.enabledTip(), 345f, 738f,
                () -> Config.visual, v -> Config.visual = v);
        addToggle(UiText.indicator(), UiText.indicatorTip(), 1000f, 738f,
                () -> Config.indicator, v -> Config.indicator = v);

        addCycle(UiText.style(), new String[]{UiText.styleA(), UiText.styleB()}, 345f, 694f, 545f,
                () -> Config.style, v -> Config.style = v);
        addCycle(UiText.motion(), new String[]{UiText.motionNormal(), UiText.motionSlow(), UiText.motionDetail()},
                1000f, 694f, 545f, () -> Config.motion, v -> Config.motion = v);

        addToggle(UiText.sound(), UiText.soundTip(), 345f, 654f,
                () -> Config.sound, v -> Config.sound = v);
        addToggle(UiText.hold(), UiText.holdTip(), 1000f, 654f,
                () -> Config.hold, v -> Config.hold = v);

        addToggle(UiText.shake(), UiText.shakeTip(), 345f, 614f,
                () -> Config.shake, v -> Config.shake = v);
        addToggle(UiText.gentle(), UiText.gentleTip(), 1000f, 614f,
                () -> Config.gentle, v -> Config.gentle = v);

        // 触发条件与概率
        addLabel(UiText.sources(), 345f, 576f, titleColor, FontHelper.charDescFont);
        addChip(UiText.sourceAttack(), 345f, 536f, 170f, true, Balance.TRIGGER_ATTACK);
        addChip(UiText.sourceOrb(), 530f, 536f, 190f, true, Balance.TRIGGER_ORB);
        addChip(UiText.sourceRelic(), 735f, 536f, 190f, true, Balance.TRIGGER_RELIC);

        addCycle(UiText.chanceCap(), new String[]{UiText.capLow(), UiText.capMed(), UiText.capHigh()},
                1000f, 576f, 545f, () -> Balance.active.tier, v -> Balance.active.tier = v);
        addCycle(UiText.damageMode(), new String[]{UiText.damageNone(), UiText.damageMultiply(), UiText.damagePower()},
                1000f, 536f, 545f, () -> Balance.active.damage, v -> Balance.active.damage = v);

        noteLabel = new ModLabel("", 345f, 498f, noteColor, FontHelper.charDescFont, this, l -> {
        });
        addUIElement(noteLabel);
        refreshNote();

        // 附带效果
        addLabel(UiText.effects(), 345f, 458f, titleColor, FontHelper.charDescFont);
        addChip(UiText.effectStun(), 345f, 418f, 170f, false, Balance.BONUS_STUN);
        addChip(UiText.effectStrength(), 530f, 418f, 150f, false, Balance.BONUS_STRENGTH);
        addChip(UiText.effectDexterity(), 695f, 418f, 150f, false, Balance.BONUS_DEXTERITY);
        addChip(UiText.effectEnergy(), 860f, 418f, 210f, false, Balance.BONUS_ENERGY);
        addChip(UiText.effectHeal(), 1085f, 418f, 210f, false, Balance.BONUS_HEAL);

        // 敌人黑闪
        addToggle(UiText.enemyFlash(), UiText.enemyFlashTip(), 345f, 370f,
                () -> Balance.active.enemy, v -> Balance.active.enemy = v);

        addLabel(UiText.enemyChance(), 345f, 330f, titleColor, FontHelper.charDescFont);
        enemySlider = new ModMinMaxSlider("", 800f, 330f, 0f, 100f, Balance.active.enemyTenths / 10f, "%.1f%%",
                this, slider -> {
            Balance.active.enemyTenths = Math.max(0, Math.min(1000, Math.round(slider.getValue() * 10f)));
            Config.save();
        });
        addUIElement(enemySlider);

        addLabel(UiText.noteEnemy1(), 345f, 288f, softColor, FontHelper.charDescFont);
        addLabel(UiText.noteEnemy2(), 345f, 262f, softColor, FontHelper.charDescFont);

        // 按钮
        addUIElement(new ModLabeledButton(UiText.resetAll(), 345f, 200f, Settings.CREAM_COLOR, Settings.GREEN_TEXT_COLOR,
                FontHelper.charDescFont, this, b -> {
            Config.resetAll();
            syncControls();
        }));
        addUIElement(new ModLabeledButton(UiText.resetRules(), 620f, 200f, Settings.CREAM_COLOR, Settings.GREEN_TEXT_COLOR,
                FontHelper.charDescFont, this, b -> {
            Config.resetRules();
            syncControls();
        }));
        addLabel(UiText.autoSave(), 900f, 212f, softColor, FontHelper.charDescFont);
    }

    private void refreshNote() {
        if (noteLabel == null) {
            return;
        }
        Balance b = Balance.active;
        if (b.sources == 0) {
            noteLabel.text = UiText.noteNoSource();
        } else {
            int amp = b.amplify(6);
            noteLabel.text = UiText.noteRule() + "  " + String.format(UiText.noteDamage(), String.valueOf(amp));
        }
    }

    private void syncControls() {
        for (Binding b : bindings) {
            b.toggle.enabled = b.getter.getAsBoolean();
        }
        if (enemySlider != null) {
            enemySlider.setValue(Balance.active.enemyTenths / 10f);
        }
        refreshNote();
    }

    /** 循环切换选项的按钮。 */
    private static final class Cycle implements IUIElement {
        private final String label;
        private final String[] values;
        private final float x;
        private final float y;
        private final float w;
        private final float h;
        private final IntSupplier getter;
        private final IntConsumer setter;
        private final Hitbox hb;

        Cycle(String label, String[] values, float x, float y, float w, IntSupplier getter, IntConsumer setter) {
            this.label = label;
            this.values = values;
            this.x = x * Settings.scale;
            this.y = y * Settings.scale;
            this.w = w * Settings.scale;
            this.h = 36f * Settings.scale;
            this.getter = getter;
            this.setter = setter;
            this.hb = new Hitbox(this.x, this.y, this.w, this.h);
        }

        @Override
        public void render(SpriteBatch sb) {
            boolean hovered = hb.hovered;
            sb.setColor(hovered ? new Color(0.24f, 0.20f, 0.24f, 0.92f) : new Color(0.13f, 0.11f, 0.14f, 0.92f));
            sb.draw(ImageMaster.WHITE_SQUARE_IMG, x, y, w, h);
            sb.setColor(Color.WHITE);
            float cy = y + h / 2f;
            FontHelper.renderFontLeft(sb, FontHelper.charDescFont, label, x + 12f * Settings.scale, cy,
                    hovered ? Settings.GREEN_TEXT_COLOR : Settings.CREAM_COLOR);
            int idx = getter.getAsInt();
            if (idx < 0) {
                idx = 0;
            } else if (idx >= values.length) {
                idx = values.length - 1;
            }
            FontHelper.renderFontRightAligned(sb, FontHelper.charDescFont, values[idx] + "  ▸",
                    x + w - 12f * Settings.scale, cy, Settings.BLUE_TEXT_COLOR);
            hb.render(sb);
        }

        @Override
        public void update() {
            hb.update();
            if (hb.justHovered) {
                CardCrawlGame.sound.playV("UI_HOVER", 0.75f);
            }
            if (hb.hovered && InputHelper.justClickedLeft) {
                CardCrawlGame.sound.playA("UI_CLICK_1", -0.1f);
                hb.clickStarted = true;
            }
            if (hb.clicked) {
                hb.clicked = false;
                int idx = getter.getAsInt() + 1;
                if (idx >= values.length) {
                    idx = 0;
                }
                setter.accept(idx);
                Config.save();
                if (ConfigPanelHolder.panel != null) {
                    ConfigPanelHolder.panel.refreshNote();
                }
            }
        }

        @Override
        public int renderLayer() {
            return 1;
        }

        @Override
        public int updateOrder() {
            return 1;
        }
    }

    /** 多选开关。 */
    private static final class Chip implements IUIElement {
        private final String label;
        private final float x;
        private final float y;
        private final float w;
        private final float h;
        private final boolean source;
        private final int bit;
        private final Hitbox hb;

        Chip(String label, float x, float y, float w, boolean source, int bit) {
            this.label = label;
            this.x = x * Settings.scale;
            this.y = y * Settings.scale;
            this.w = w * Settings.scale;
            this.h = 36f * Settings.scale;
            this.source = source;
            this.bit = bit;
            this.hb = new Hitbox(this.x, this.y, this.w, this.h);
        }

        private boolean on() {
            return source ? (Balance.active.sources & bit) != 0 : (Balance.active.effects & bit) != 0;
        }

        @Override
        public void render(SpriteBatch sb) {
            boolean isOn = on();
            boolean hovered = hb.hovered;
            if (isOn) {
                sb.setColor(hovered ? new Color(0.46f, 0.13f, 0.12f, 0.95f) : new Color(0.33f, 0.10f, 0.11f, 0.95f));
            } else {
                sb.setColor(hovered ? new Color(0.22f, 0.20f, 0.25f, 0.92f) : new Color(0.13f, 0.11f, 0.14f, 0.92f));
            }
            sb.draw(ImageMaster.WHITE_SQUARE_IMG, x, y, w, h);
            sb.setColor(Color.WHITE);
            FontHelper.renderFontCentered(sb, FontHelper.charDescFont, (isOn ? "● " : "○ ") + label,
                    x + w / 2f, y + h / 2f, isOn ? new Color(1f, 0.86f, 0.74f, 1f) : Settings.CREAM_COLOR);
            hb.render(sb);
        }

        @Override
        public void update() {
            hb.update();
            if (hb.justHovered) {
                CardCrawlGame.sound.playV("UI_HOVER", 0.75f);
            }
            if (hb.hovered && InputHelper.justClickedLeft) {
                CardCrawlGame.sound.playA("UI_CLICK_1", -0.1f);
                hb.clickStarted = true;
            }
            if (hb.clicked) {
                hb.clicked = false;
                if (source) {
                    Balance.active.sources ^= bit;
                } else {
                    Balance.active.effects ^= bit;
                }
                Config.save();
                if (ConfigPanelHolder.panel != null) {
                    ConfigPanelHolder.panel.refreshNote();
                }
            }
        }

        @Override
        public int renderLayer() {
            return 1;
        }

        @Override
        public int updateOrder() {
            return 1;
        }
    }

    static final class ConfigPanelHolder {
        static ConfigPanel panel;
    }
}
