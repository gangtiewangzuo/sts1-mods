package chiya.sts2port;

import com.megacrit.cardcrawl.core.Settings;

/** 运行时提示文本（随语言切换）。 */
public final class Sts2Text {
    private Sts2Text() {
    }

    private static boolean zh() {
        return Settings.language != null && Settings.language.name().startsWith("ZH");
    }

    /** 根据当前语言返回对应文本。 */
    public static String t(String zhText, String enText) {
        return zh() ? zhText : enText;
    }

    public static String exhaustOne() {
        return zh() ? "选择一张牌消耗" : "Exhaust a card";
    }

    public static String discardCards() {
        return zh() ? "选择要丢弃的牌" : "Discard cards";
    }

    public static String selectSkill() {
        return zh() ? "选择一张技能牌" : "Select a Skill";
    }

    public static String transformCard() {
        return zh() ? "选择一张牌变化" : "Select a card to Transform";
    }

    public static String chooseCard() {
        return zh() ? "选择一张牌" : "Choose a card";
    }

    public static String chooseCardInDrawPile() {
        return zh() ? "从抽牌堆中选择一张牌" : "Choose a card from your draw pile";
    }

    public static String chooseCardFromDrawPileShort() {
        return zh() ? "选择一张牌" : "Choose a card";
    }
}
