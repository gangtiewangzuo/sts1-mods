package chiya.enchant;

import com.megacrit.cardcrawl.core.Settings;

public final class EnchantText {
    private EnchantText() {
    }

    public static boolean zh() {
        return Settings.language != null && Settings.language.name().startsWith("ZH");
    }

    public static String t(String zh, String en) {
        return zh() ? zh : en;
    }
}
