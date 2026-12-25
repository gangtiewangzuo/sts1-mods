package chiya.blackflash;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.helpers.ScreenShake;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** 黑闪画面与音效（使用原作提取的电弧帧与音效）。 */
public final class BlackFlashVfx {
    public static final String KEY_NORMAL = "blackflash:discharge";
    public static final String KEY_SLOW = "blackflash:discharge_slow";
    public static final String KEY_DETAIL = "blackflash:discharge_detail";

    static final Texture[] frames = new Texture[26];
    static boolean loaded = false;
    static boolean failed = false;
    private static long startNanos = System.nanoTime();
    static BlackFlashEffect current = null;
    /** 黑闪抖动持续到的系统时间（毫秒）；期间即使游戏设置关闭了屏幕震动也按本 mod 的抖动开关执行。 */
    private static long shakeUntilMs = 0L;

    /** 是否处于黑闪的屏幕抖动窗口内（供 ScreenShake 补丁临时放开 Settings.SCREEN_SHAKE）。 */
    public static boolean forcedShakeActive() {
        return System.currentTimeMillis() < shakeUntilMs;
    }

    /** 触发一次屏幕抖动（对应原作着色器中的 jolt：横/纵向衰减震动 + 回响）。 */
    static void requestShake(ScreenShake.ShakeIntensity intensity, ScreenShake.ShakeDur dur, boolean vertical) {
        try {
            long ms;
            switch (dur) {
                case MED:
                    ms = 560L;
                    break;
                case LONG:
                    ms = 1060L;
                    break;
                case XLONG:
                    ms = 3060L;
                    break;
                default:
                    ms = 360L;
                    break;
            }
            shakeUntilMs = Math.max(shakeUntilMs, System.currentTimeMillis() + ms);
            CardCrawlGame.screenShake.shake(intensity, dur, vertical);
        } catch (Throwable ignored) {
        }
    }

    private BlackFlashVfx() {
    }

    public static void registerAudio() {
        try {
            basemod.BaseMod.addAudio(KEY_NORMAL, "blackflashResources/audio/discharge.wav");
            basemod.BaseMod.addAudio(KEY_SLOW, "blackflashResources/audio/discharge_slow.wav");
            basemod.BaseMod.addAudio(KEY_DETAIL, "blackflashResources/audio/discharge_detail.wav");
        } catch (Throwable ignored) {
        }
    }

    public static void warm() {
        if (loaded || failed) {
            return;
        }
        try {
            for (int i = 0; i < 26; i++) {
                String name = String.format(Locale.ROOT, "blackflashResources/images/arc_%02d.png", i);
                Texture t = new Texture(Gdx.files.internal(name));
                t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
                frames[i] = t;
            }
            loaded = true;
        } catch (Throwable t) {
            failed = true;
        }
    }

    public static void play(BlackFlashState.Strike strike, AbstractCreature target) {
        if (!Config.visual || !BlackFlashState.inCombat() || target == null) {
            return;
        }
        if (target.isDying || target.isDead || target.halfDead) {
            return;
        }
        warm();
        if (!loaded) {
            return;
        }
        float x = target.hb.cX;
        float y = target.hb.cY;
        float num = target.hb.width / Math.min(Settings.WIDTH, Settings.HEIGHT * 16f / 9f);
        float span = 0.275f + num * 0.79f;
        if (span < 0.34f) {
            span = 0.34f;
        } else if (span > 0.54f) {
            span = 0.54f;
        }
        BlackFlashEffect cur = current;
        if (cur != null && !cur.isDone && cur.source == strike) {
            cur.addSite(x, y, span);
            return;
        }
        cur = new BlackFlashEffect(strike, x, y, span, Config.style, Config.motion, Config.gentle, strike.isInstant());
        current = cur;
        AbstractDungeon.topLevelEffects.add(cur);
        if (Config.sound) {
            playSound(Config.motion);
        }
    }

    private static void playSound(int motion) {
        String key = motion == 1 ? KEY_SLOW : (motion == 2 ? KEY_DETAIL : KEY_NORMAL);
        try {
            CardCrawlGame.sound.playV(key, 0.7f);
        } catch (Throwable ignored) {
        }
    }

    /** 绘制带电敌人攻击意图周围的电弧。 */
    public static void renderIntentMarks(SpriteBatch sb) {
        if (!BlackFlashState.inCombat() || !EnemyFlash.active() || AbstractDungeon.getMonsters() == null) {
            return;
        }
        warm();
        if (!loaded) {
            return;
        }
        float t = (System.nanoTime() - startNanos) / 1000000000f;
        for (AbstractMonster m : AbstractDungeon.getMonsters().monsters) {
            if (m == null || m.isDeadOrEscaped() || m.isDying || !EnemyFlash.marked(m)) {
                continue;
            }
            int idx = 2 + (int) ((t * 14f + (Math.abs(m.hashCode()) % 7)) % 9f);
            if (idx > 25) {
                idx = 25;
            }
            float size = 150f * Settings.scale;
            float cx = m.intentHb != null ? m.intentHb.cX : m.hb.cX;
            float cy = m.intentHb != null ? m.intentHb.cY : m.hb.cY + 100f * Settings.scale;
            float pulse = 0.55f + 0.35f * (float) Math.sin(t * 12f + m.hashCode() * 0.01f);
            if (pulse < 0f) {
                pulse = 0f;
            } else if (pulse > 1f) {
                pulse = 1f;
            }
            sb.setBlendFunction(770, 1);
            sb.setColor(1f, 0.55f, 0.42f, pulse);
            sb.draw(frames[idx], cx - size / 2f, cy - size / 2f, size, size * 0.625f);
            sb.setBlendFunction(770, 771);
            sb.setColor(Color.WHITE);
        }
    }

    /** 绘制“显示概率”状态文字。 */
    public static void renderStatus(SpriteBatch sb) {
        if (!Config.indicator || !BlackFlashState.inCombat() || AbstractDungeon.isScreenUp) {
            return;
        }
        if (current != null && !current.isDone) {
            return;
        }
        double chance = Balance.active.sources == 0 ? 0.0
                : Odds.percent(BlackFlashState.turnDamage, BlackFlashState.combatFlashes);
        String text = UiText.statusLabel0()
                + String.format(Locale.ROOT, "%.1f", chance)
                + UiText.statusLabel1()
                + BlackFlashState.turnDamage
                + UiText.statusLabel2()
                + RunState.totalCount
                + UiText.statusLabel3();
        float y = Settings.HEIGHT - 160f * Settings.scale;
        FontHelper.renderFontCentered(sb, FontHelper.charDescFont, text, Settings.WIDTH / 2f, y, Settings.CREAM_COLOR);
    }

    static float smooth(float a, float b, float x) {
        if (a == b) {
            return x < a ? 0f : 1f;
        }
        float t = (x - a) / (b - a);
        if (t < 0f) {
            t = 0f;
        } else if (t > 1f) {
            t = 1f;
        }
        return t * t * (3f - 2f * t);
    }

    static float step(float edge, float x) {
        return x >= edge ? 1f : 0f;
    }

    /** 一次黑闪的全屏演出。 */
    public static final class BlackFlashEffect extends AbstractGameEffect {
        private final BlackFlashState.Strike source;
        private final float x;
        private final float y;
        private final float span;
        private final int style;
        private final int motion;
        private final boolean gentle;
        private final boolean instant;
        private float elapsed = 0f;
        private boolean impact = false;
        private boolean joltVertical = false;
        private boolean joltDecay = false;
        private boolean echoJolt = false;
        private final List<float[]> sites = new ArrayList<>();

        BlackFlashEffect(BlackFlashState.Strike source, float x, float y, float span,
                         int style, int motion, boolean gentle, boolean instant) {
            this.source = source;
            this.x = x;
            this.y = y;
            this.span = span;
            this.style = style;
            this.motion = motion;
            this.gentle = gentle;
            this.instant = instant;
            this.duration = 1f;
            this.startingDuration = 1f;
            this.color = new Color(1f, 1f, 1f, 1f);
            this.isDone = false;
        }

        void addSite(float sx, float sy, float sspan) {
            float wall = (instant ? 12f : 0f) + elapsed * 60f;
            float beat = Timing.beat(wall, motion);
            if (sites.size() < 7 && beat < 51f) {
                sites.add(new float[]{sx, sy, Math.max(0.18f, Math.min(0.76f, sspan))});
            }
        }

        @Override
        public void update() {
            elapsed += Gdx.graphics.getDeltaTime();
            float wall = (instant ? 12f : 0f) + elapsed * 60f;
            float beat = Timing.beat(wall, motion);
            if (!impact && beat >= 12f) {
                impact = true;
                if (!gentle && Config.shake) {
                    // 命中瞬间：横向强震（衰减）
                    requestShake(ScreenShake.ShakeIntensity.HIGH, ScreenShake.ShakeDur.MED, false);
                }
            }
            if (impact && !joltVertical && beat >= 21f) {
                joltVertical = true;
                if (!gentle && Config.shake) {
                    // 纵向余震
                    requestShake(ScreenShake.ShakeIntensity.MED, ScreenShake.ShakeDur.SHORT, true);
                }
            }
            if (impact && !joltDecay && beat >= 28f) {
                joltDecay = true;
                if (!gentle && Config.shake) {
                    // 横向衰减余震
                    requestShake(ScreenShake.ShakeIntensity.LOW, ScreenShake.ShakeDur.SHORT, false);
                }
            }
            if (impact && !echoJolt && beat >= 31.4f) {
                echoJolt = true;
                if (!gentle && Config.shake) {
                    // 回响脉冲（对应原作着色器的 echo jolt）
                    requestShake(ScreenShake.ShakeIntensity.LOW, ScreenShake.ShakeDur.SHORT, true);
                }
            }
            if (beat >= Timing.END) {
                isDone = true;
                if (current == this) {
                    current = null;
                }
            }
        }

        @Override
        public void render(SpriteBatch sb) {
            if (!loaded) {
                return;
            }
            float wall = (instant ? 12f : 0f) + elapsed * 60f;
            float beat = Timing.beat(wall, motion);
            float strong = style == 1 ? 1f : 0f;
            float power = 0.78f + 0.22f * strong;
            float onset = smooth(0f, 2.5f, beat);
            float quiet = onset * (1f - step(12f, beat));
            float grow = smooth(11.4f, 15f, beat);
            float bang = (float) Math.exp(-Math.pow((beat - 15f) / 3.3f, 2));
            float echo = (float) Math.exp(-Math.pow((beat - 31.4f) / 2.0f, 2));
            float hold = 1f - smooth(24f + strong * 2f, 48f + strong * 2f, beat);
            float peak = step(12f, beat) * (1f - smooth(22f, 34f, beat));
            float shade = step(12f, beat) * hold;
            float afterglow = 1f - smooth(33f, 59f, beat);

            // 1) 压光/红黑全屏叠层
            if (beat < 12f) {
                float focus = smooth(0f, 11.99f, beat);
                float a = (0.44f + 0.56f * quiet) * (gentle ? 0.45f : 1f);
                drawFull(sb, new Color(0.012f, 0.012f, 0.024f, 0.56f * a));
                if (!gentle) {
                    // 命中点横向红光
                    float flare = 0.14f + 0.34f * focus;
                    sb.setBlendFunction(770, 1);
                    sb.setColor(1f, 0.25f, 0.13f, 0.35f * flare * quiet);
                    float fw = span * Settings.WIDTH * (0.55f + 0.3f * focus);
                    float fh = 4f * Settings.scale;
                    sb.draw(ImageMaster.WHITE_SQUARE_IMG, x - fw / 2f, y - fh / 2f, fw, fh);
                    sb.setBlendFunction(770, 771);
                    sb.setColor(Color.WHITE);
                }
            } else {
                // 命中后的压暗（红黑风格 / 压光风格）
                if (style == 1) {
                    drawFull(sb, new Color(0.07f, 0.01f, 0.02f, 0.42f * shade * (gentle ? 0.6f : 1f)));
                    drawFull(sb, new Color(0.5f, 0.04f, 0.02f, 0.16f * shade * afterglow));
                } else {
                    drawFull(sb, new Color(0.01f, 0.01f, 0.02f, 0.52f * shade * (gentle ? 0.6f : 1f)));
                }
            }

            // 2) 命中瞬间的高反差闪帧（12..15）
            if (beat >= 12f && beat < 15f) {
                float t = (beat - 12f) / 3f;
                float a = (1f - t) * (gentle ? 0.28f : 0.62f);
                drawFull(sb, new Color(1f, 0.92f, 0.78f, a));
                drawFull(sb, new Color(0.92f, 0.03f, 0.02f, a * 0.35f));
            }

            // 3) 电弧帧
            float zoom = 1f + (0.047f * smooth(0f, 11.5f, beat) + 0.055f * grow) * (1f - smooth(19f, 46f, beat))
                    + 0.032f * bang + 0.019f * echo;
            float widthPulse = 1f + 0.11f * bang + 0.05f * echo + 0.054f * smooth(16f, 26f, beat);
            float cue = beat < 12f ? 0.71f + 0.21f * smooth(0f, 10f, beat) : 1f;
            int fi = (int) Timing.drawing(beat);
            if (fi < 0) {
                fi = 0;
            } else if (fi > 25) {
                fi = 25;
            }
            Texture tex = frames[fi];
            if (tex != null) {
                float alpha = 1f;
                if (beat > 58f) {
                    alpha = 1f - smooth(58f, 65f, beat);
                }
                float w = span * Settings.WIDTH * widthPulse * zoom * cue;
                float h = w * 0.625f;
                sb.setColor(1f, 1f, 1f, Math.max(0f, Math.min(1f, alpha)));
                sb.draw(tex, x - w / 2f, y - h / 2f, w, h);

                // 4) 群体/多目标附加电弧
                if (beat >= 12f) {
                    for (int i = 0; i < sites.size(); i++) {
                        float[] s = sites.get(i);
                        float sw = s[2] * Settings.WIDTH * 0.68f * widthPulse * zoom;
                        float sh = sw * 0.625f;
                        boolean flipX = (i % 2 == 0);
                        boolean flipY = (i % 3 == 1);
                        sb.draw(tex, s[0] - sw / 2f, s[1] - sh / 2f, sw / 2f, sh / 2f, sw, sh, 1f, 1f, 0f,
                                0, 0, tex.getWidth(), tex.getHeight(), flipX, flipY);
                    }
                }
                sb.setColor(Color.WHITE);
            }
            // 命中点暖色光晕
            if (peak > 0.001f && !gentle) {
                sb.setBlendFunction(770, 1);
                sb.setColor(1f, 0.45f, 0.2f, 0.22f * peak * power);
                float gw = 160f * Settings.scale * (1f + 0.4f * bang);
                sb.draw(ImageMaster.WHITE_SQUARE_IMG, x - gw / 2f, y - gw / 2f, gw, gw);
                sb.setBlendFunction(770, 771);
                sb.setColor(Color.WHITE);
            }
            sb.setColor(Color.WHITE);
            sb.setBlendFunction(770, 771);
        }

        private static void drawFull(SpriteBatch sb, Color c) {
            sb.setColor(c);
            sb.draw(ImageMaster.WHITE_SQUARE_IMG, 0f, 0f, Settings.WIDTH, Settings.HEIGHT);
            sb.setColor(Color.WHITE);
        }

        @Override
        public void dispose() {
        }
    }
}
