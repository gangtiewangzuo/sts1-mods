package chiya.sts2port;

import com.megacrit.cardcrawl.cards.AbstractCard;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;

/** 「重放」层数管理。 */
public final class ReplayHelper {
    private static final Map<AbstractCard, Integer> replay =
            Collections.synchronizedMap(new IdentityHashMap<AbstractCard, Integer>());

    private ReplayHelper() {
    }

    public static void resetBattle() {
        replay.clear();
    }

    public static int get(AbstractCard c) {
        Integer v = replay.get(c);
        return v == null ? 0 : v.intValue();
    }

    public static void add(AbstractCard c, int n) {
        if (c == null || n <= 0) {
            return;
        }
        replay.put(c, get(c) + n);
    }
}
