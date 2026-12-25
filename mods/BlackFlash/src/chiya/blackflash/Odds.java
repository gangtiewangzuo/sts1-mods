package chiya.blackflash;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** 概率公式与确定性随机采样，对应原作 Odds。 */
public final class Odds {
    private Odds() {
    }

    public static double percent(int damage, int count) {
        double num = Math.max(0, damage - 10) / 16.0;
        return Math.min(Balance.active.cap(), 1.5 + num * num + count);
    }

    public static double sample(String seed, int floor, int combat, int attempt) {
        String text = "chiya.blackflash.1/" + seed + "/" + floor + "/" + combat + "/" + attempt;
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            long u = (hash[0] & 0xFFL) | ((hash[1] & 0xFFL) << 8) | ((hash[2] & 0xFFL) << 16) | ((hash[3] & 0xFFL) << 24);
            return (double) u * 100.0 / 4294967296.0;
        } catch (Exception e) {
            return 100.0;
        }
    }
}
