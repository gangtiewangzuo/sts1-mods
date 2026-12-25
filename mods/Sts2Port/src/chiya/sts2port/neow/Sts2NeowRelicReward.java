package chiya.sts2port.neow;

import chiya.sts2port.Sts2Text;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.RelicLibrary;
import com.megacrit.cardcrawl.neow.NeowReward;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/** 捏奥事件里的尖塔2 遗物选项：选择后直接获得对应遗物。 */
public class Sts2NeowRelicReward extends NeowReward {
    private final String relicId;
    private boolean activatedOnce = false;

    public Sts2NeowRelicReward(String relicId) {
        super(true);
        this.relicId = relicId;
        AbstractRelic proto = RelicLibrary.getRelic(relicId);
        String name = proto != null ? proto.name : relicId;
        String desc = proto != null ? proto.description : "";
        // 尖塔1 事件选项只支持按空格分词的 #y 颜色码（FontHelper.renderSmartText），逐词给遗物名上金色
        StringBuilder label = new StringBuilder();
        for (String word : name.split(" ")) {
            if (word.isEmpty()) {
                continue;
            }
            if (label.length() > 0) {
                label.append(' ');
            }
            label.append("#y").append(word);
        }
        this.optionLabel = label + Sts2Text.t("： ", ": ") + desc;
    }

    public String getRelicId() {
        return relicId;
    }

    public AbstractRelic getPreviewRelic() {
        return RelicLibrary.getRelic(relicId);
    }

    @Override
    public void activate() {
        if (this.activatedOnce) {
            return;
        }
        this.activatedOnce = true;
        AbstractRelic proto = RelicLibrary.getRelic(relicId);
        if (proto == null) {
            return;
        }
        AbstractRelic relic = proto.makeCopy();
        AbstractDungeon.getCurrRoom().spawnRelicAndObtain(Settings.WIDTH / 2.0f, Settings.HEIGHT / 2.0f, relic);
    }

    @Override
    public void update() {
        // 遗物的后续效果由遗物自身的 onEquip / update 处理，这里不需要原版 NeowReward 的网格选择逻辑。
    }
}
