package chiya.blackflash;

/** 黑闪演出时间轴，移植自原作 Timing。 */
public final class Timing {
    public static final int END = 65;

    private static final float[] AT = {
            0f, 6f, 12f, 13f, 14f, 15f, 16f, 21f, 25f, 29f, 31f, 33f, 35f,
            37f, 39f, 41f, 43f, 45f, 47f, 49f, 51f, 53f, 55f, 58f, 60f, 62f
    };

    private Timing() {
    }

    public static float wallEnd(int motion) {
        if (motion == 1) {
            return 89f;
        }
        if (motion == 2) {
            return 129f;
        }
        return 65f;
    }

    public static float beat(float wall, int motion) {
        if (wall <= 15f || motion == 0) {
            return wall;
        }
        float speed = motion == 2 ? 0.2f : 0.4f;
        float hold = motion == 2 ? 70f : 30f;
        float rest = wall - 15f;
        if (rest < 10f) {
            return 15f + rest - (1f - speed) * rest * rest / 20f;
        }
        rest -= 10f;
        float base = 15f + 5f * (1f + speed);
        if (rest < hold) {
            return base + rest * speed;
        }
        rest -= hold;
        if (rest < 10f) {
            return base + hold * speed + rest * speed + (1f - speed) * rest * rest / 20f;
        }
        return wall - (wallEnd(motion) - 65f);
    }

    public static float drawing(float frame) {
        int i = 0;
        while (i < AT.length - 1 && frame >= AT[i + 1]) {
            i++;
        }
        if (i == AT.length - 1) {
            return i;
        }
        float t = (frame - AT[i]) / (AT[i + 1] - AT[i]);
        if (t < 0f) {
            t = 0f;
        } else if (t > 1f) {
            t = 1f;
        }
        return i + t;
    }
}
