package chiya.enchant;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

import java.util.ArrayList;

public class PerfectFitEnchant extends AbstractEnchantmentModifier {
    public static final String ID = PREFIX + "perfect_fit";

    public PerfectFitEnchant() {
    }

    @Override
    public String key() {
        return "perfect_fit";
    }

    @Override
    public String displayName() {
        return EnchantText.t("完美契合", "Perfect Fit");
    }

    @Override
    public String effectText(int stacks) {
        return EnchantText.t("洗牌时置于抽牌堆顶部（战斗开始除外）",
                "Placed on top of draw pile when shuffling (except combat start)");
    }

    /** 由洗牌补丁调用；把该牌堆中带完美契合的牌移到牌堆末尾（即抽牌堆顶部）。 */
    public static void moveToTop(CardGroup group) {
        if (group == null || group.group == null) {
            return;
        }
        ArrayList<AbstractCard> list = new ArrayList<>();
        for (AbstractCard c : group.group) {
            if (c != null && EnchantState.hasModifier(c, PerfectFitEnchant.class)) {
                list.add(c);
            }
        }
        for (AbstractCard c : list) {
            group.group.remove(c);
            group.group.add(c);
        }
    }

    public static void onShuffled(CardGroup group) {
        if (group == null || AbstractDungeon.player == null) {
            return;
        }
        if (group != AbstractDungeon.player.drawPile && group != AbstractDungeon.player.discardPile) {
            return;
        }
        moveToTop(group);
    }
}
