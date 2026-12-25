package chiya.sts2port.relic;

import com.badlogic.gdx.math.MathUtils;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.RelicLibrary;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rooms.TreasureRoomBoss;

import java.util.ArrayList;

/**
 * 先古遗物按尖塔2 规则只在对应幕数的 Boss 宝箱出现：
 * - 一进二（actNum == 1）：第二幕先古事件遗物（Orobas / Pael / Tezcatara）；
 * - 二进三（actNum == 2）：第三幕先古事件遗物（Nonupeipe / Tanx / Vakuu）；
 * - 共享先古事件（Darv）遗物任意幕都可出现；
 * - 涅奥互换初始遗物等非 Boss 宝箱场合不出现先古遗物。
 * 未到对应幕的先古遗物不消耗（留在池中供后续幕使用）。
 */
@SpirePatch(clz = AbstractDungeon.class, method = "returnRandomRelic", paramtypez = {AbstractRelic.RelicTier.class})
public class AncientRelicActPatch {
    @SpirePrefixPatch
    public static SpireReturn<AbstractRelic> Prefix(AbstractRelic.RelicTier tier) {
        if (tier != AbstractRelic.RelicTier.BOSS) {
            return SpireReturn.Continue();
        }
        if (AbstractDungeon.player == null || AbstractDungeon.bossRelicPool == null
                || AbstractDungeon.bossRelicPool.isEmpty()) {
            return SpireReturn.Continue();
        }
        boolean bossChest = AbstractDungeon.getCurrRoom() instanceof TreasureRoomBoss;
        int act = AbstractDungeon.actNum;
        ArrayList<String> eligible = new ArrayList<String>();
        for (String key : AbstractDungeon.bossRelicPool) {
            AbstractRelic proto = RelicLibrary.getRelic(key);
            if (proto == null) {
                continue;
            }
            if (AncientRelicActs.isAncientAny(key) && (!bossChest || !AncientRelicActs.isAllowedAny(key, act))) {
                continue;
            }
            if (AbstractDungeon.player.hasRelic(key)) {
                continue;
            }
            if (!proto.canSpawn()) {
                continue;
            }
            eligible.add(key);
        }
        if (eligible.isEmpty()) {
            return SpireReturn.Continue();
        }
        int idx;
        if (eligible.size() <= 1) {
            idx = 0;
        } else if (AbstractDungeon.relicRng != null) {
            idx = AbstractDungeon.relicRng.random(eligible.size() - 1);
        } else {
            idx = MathUtils.random(eligible.size() - 1);
        }
        String pick = eligible.get(idx);
        AbstractDungeon.bossRelicPool.remove(pick);
        return SpireReturn.Return(RelicLibrary.getRelic(pick).makeCopy());
    }
}
