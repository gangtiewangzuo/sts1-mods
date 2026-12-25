package chiya.sts2port.neow;

import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.RelicLibrary;
import com.megacrit.cardcrawl.neow.NeowEvent;
import com.megacrit.cardcrawl.random.Random;

import java.util.ArrayList;

/** 按尖塔2 捏奥事件的规则生成本次出现的 3 个遗物选项（2 个正面 + 1 个带诅咒）。 */
public final class Sts2NeowOptions {
    private static final String PREFIX = "Sts2Port:";
    private static final String[] POSITIVE = {
            "ArcaneScroll", "BoomingConch", "FishingRod", "GoldenPearl", "Kaleidoscope",
            "LeadPaperweight", "LostCoffer", "NeowsTorment", "NewLeaf", "PhialHolster",
            "PreciseScissors", "ScrollBoxes", "WingedBoots"
    };
    private static final String[] CURSE = {
            "CursedPearl", "DowsingRod", "HeftyTablet", "LargeCapsule", "LeafyPoultice",
            "NeowsBones", "NeowsSacrifice", "PrecariousShears", "SilverCrucible"
    };

    private Sts2NeowOptions() {
    }

    public static ArrayList<Sts2NeowRelicReward> roll() {
        ArrayList<Sts2NeowRelicReward> out = new ArrayList<Sts2NeowRelicReward>();
        for (String id : rollIds()) {
            out.add(new Sts2NeowRelicReward(id));
        }
        return out;
    }

    /** 仅生成本次选项的遗物 ID（2 个正面 + 1 个诅咒），不创建奖励对象。 */
    public static ArrayList<String> rollIds() {
        Random rng = NeowEvent.rng;
        if (rng == null) {
            rng = AbstractDungeon.cardRandomRng;
        }
        if (rng == null) {
            rng = new Random(com.megacrit.cardcrawl.core.Settings.seed);
        }
        ArrayList<String> cursePool = new ArrayList<String>();
        for (String c : CURSE) {
            cursePool.add(PREFIX + c);
        }
        if (RelicLibrary.getRelic("CardEnchant:SilkenTress") != null) {
            cursePool.add("CardEnchant:SilkenTress");
        }
        String curse = cursePool.get(rng.random(cursePool.size() - 1));

        ArrayList<String> posPool = new ArrayList<String>();
        for (String c : POSITIVE) {
            posPool.add(PREFIX + c);
        }
        // 与尖塔2 相同的互斥规则
        if (curse.endsWith("CursedPearl")) {
            posPool.remove(PREFIX + "GoldenPearl");
        }
        if (curse.endsWith("HeftyTablet")) {
            posPool.remove(PREFIX + "ArcaneScroll");
        }
        if (curse.endsWith("LeafyPoultice")) {
            posPool.remove(PREFIX + "NewLeaf");
        }
        if (curse.endsWith("PrecariousShears")) {
            posPool.remove(PREFIX + "PreciseScissors");
        }
        if (curse.endsWith("NeowsSacrifice")) {
            posPool.remove(PREFIX + "PhialHolster");
            posPool.remove(PREFIX + "LostCoffer");
        }
        if (!curse.endsWith("LargeCapsule")) {
            posPool.add(PREFIX + (rng.random(1) == 0 ? "LavaRock" : "SmallCapsule"));
        }
        posPool.add(PREFIX + (rng.random(1) == 0 ? "NutritiousOyster" : "StoneHumidifier"));
        posPool.add(PREFIX + (rng.random(1) == 0 ? "NeowsTalisman" : "Pomander"));

        ArrayList<String> out = new ArrayList<String>();
        for (int i = 0; i < 2 && !posPool.isEmpty(); i++) {
            int idx = rng.random(posPool.size() - 1);
            out.add(posPool.remove(idx));
        }
        out.add(curse);
        return out;
    }
}
