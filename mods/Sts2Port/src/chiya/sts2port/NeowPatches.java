package chiya.sts2port;

import basemod.ReflectionHacks;
import chiya.sts2port.neow.Sts2NeowOptions;
import chiya.sts2port.neow.Sts2NeowRelicReward;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.neow.NeowEvent;
import com.megacrit.cardcrawl.neow.NeowReward;

import java.lang.reflect.Method;
import java.util.ArrayList;

/** 把尖塔2 捏奥事件的遗物选项加入尖塔1 的捏奥事件。 */
public class NeowPatches {

    private static void appendSts2Options(NeowEvent event) {
        if (event == null) {
            return;
        }
        ArrayList<NeowReward> rewards = ReflectionHacks.getPrivate(event, NeowEvent.class, "rewards");
        if (rewards == null) {
            return;
        }
        for (Sts2NeowRelicReward reward : Sts2NeowOptions.roll()) {
            rewards.add(reward);
            event.roomEventText.addDialogOption(reward.optionLabel, reward.getPreviewRelic());
        }
    }

    @SpirePatch(clz = NeowEvent.class, method = "blessing")
    public static class NeowBlessingPatch {
        @SpirePostfixPatch
        public static void Postfix(NeowEvent __instance) {
            appendSts2Options(__instance);
        }
    }

    @SpirePatch(clz = NeowEvent.class, method = "miniBlessing")
    public static class NeowMiniBlessingPatch {
        @SpirePostfixPatch
        public static void Postfix(NeowEvent __instance) {
            appendSts2Options(__instance);
        }
    }

    @SpirePatch(clz = NeowEvent.class, method = "buttonEffect")
    public static class NeowExtraButtonPatch {
        @SpirePrefixPatch
        public static SpireReturn<Void> Prefix(NeowEvent __instance, int buttonPressed) {
            Integer screenNum = ReflectionHacks.getPrivate(__instance, NeowEvent.class, "screenNum");
            if (screenNum == null || screenNum != 3 || buttonPressed < 4) {
                return SpireReturn.Continue();
            }
            ArrayList<NeowReward> rewards = ReflectionHacks.getPrivate(__instance, NeowEvent.class, "rewards");
            if (rewards == null || buttonPressed >= rewards.size()) {
                return SpireReturn.Continue();
            }
            NeowReward reward = rewards.get(buttonPressed);
            if (!(reward instanceof Sts2NeowRelicReward)) {
                return SpireReturn.Continue();
            }
            ReflectionHacks.setPrivate(__instance, NeowEvent.class, "screenNum", 99);
            try {
                Method dismiss = NeowEvent.class.getDeclaredMethod("dismissBubble");
                dismiss.setAccessible(true);
                dismiss.invoke(__instance);
            } catch (Throwable ignored) {
            }
            reward.activate();
            try {
                Method talk = NeowEvent.class.getDeclaredMethod("talk", String.class);
                talk.setAccessible(true);
                talk.invoke(__instance, NeowEvent.TEXT[8]);
            } catch (Throwable ignored) {
            }
            __instance.roomEventText.updateDialogOption(0, NeowEvent.OPTIONS[3]);
            __instance.roomEventText.clearRemainingOptions();
            NeowEvent.waitingToSave = true;
            return SpireReturn.Return(null);
        }
    }
}
