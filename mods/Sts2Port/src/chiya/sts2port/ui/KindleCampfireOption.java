package chiya.sts2port.ui;

import chiya.sts2port.relic.PumpkinCandleRelic;
import chiya.sts2port.vfx.Sts2FinishCampfireEffect;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.ui.campfire.AbstractCampfireOption;

/** 营火选项「添火」：为南瓜蜡烛补充 5 次战斗（南瓜蜡烛提供）。 */
public class KindleCampfireOption extends AbstractCampfireOption {
    private static boolean zh() {
        return Settings.language != null && Settings.language.name().startsWith("ZH");
    }

    public KindleCampfireOption() {
        this.label = zh() ? "添火" : "Kindle";
        this.description = zh() ? "为南瓜蜡烛补充 5 次战斗的燃烧时间。"
                : "Add 5 more combats to your Pumpkin Candle.";
        this.usable = true;
        this.img = ImageMaster.CAMPFIRE_TOKE_BUTTON;
    }

    @Override
    public void useOption() {
        if (!this.usable || AbstractDungeon.player == null) {
            return;
        }
        AbstractRelic r = AbstractDungeon.player.getRelic(PumpkinCandleRelic.ID);
        if (r instanceof PumpkinCandleRelic) {
            ((PumpkinCandleRelic) r).rekindle();
        }
        AbstractDungeon.effectList.add(new Sts2FinishCampfireEffect());
    }
}
