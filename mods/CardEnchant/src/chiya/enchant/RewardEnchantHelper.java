package chiya.enchant;

import chiya.enchant.relic.FresnelLensRelic;
import chiya.enchant.relic.GlitterRelic;
import chiya.enchant.relic.SilkenTressRelic;
import chiya.enchant.relic.WingCharmRelic;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;

import java.util.ArrayList;

/**
 * 卡牌奖励 / 商店卡牌上的附魔处理（阶段 B 遗物）。
 */
public final class RewardEnchantHelper {
    private RewardEnchantHelper() {
    }

    public static void applyToRewardCards(ArrayList<AbstractCard> cards) {
        if (cards == null || cards.isEmpty() || AbstractDungeon.player == null) {
            return;
        }
        // 华美发束：只有第一次卡牌奖励生效
        if (AbstractDungeon.player.hasRelic(SilkenTressRelic.ID)) {
            AbstractRelic r = AbstractDungeon.player.getRelic(SilkenTressRelic.ID);
            if (r instanceof SilkenTressRelic && !((SilkenTressRelic) r).isUsed()) {
                for (AbstractCard c : cards) {
                    EnchantUtil.enchant(c, new GlamEnchant(), 1);
                }
                ((SilkenTressRelic) r).markUsed();
            }
        }
        // 亮片：之后的所有卡牌奖励
        if (AbstractDungeon.player.hasRelic(GlitterRelic.ID)) {
            for (AbstractCard c : cards) {
                EnchantUtil.enchant(c, new GlamEnchant(), 1);
            }
        }
        // 羽翼护符：每次卡牌奖励随机一张可附魔牌
        if (AbstractDungeon.player.hasRelic(WingCharmRelic.ID)) {
            ArrayList<AbstractCard> eligible = new ArrayList<>();
            for (AbstractCard c : cards) {
                if (new SwiftEnchant().shouldApply(c)) {
                    eligible.add(c);
                }
            }
            if (!eligible.isEmpty()) {
                int idx = AbstractDungeon.cardRandomRng != null
                        ? AbstractDungeon.cardRandomRng.random(eligible.size() - 1) : 0;
                EnchantUtil.enchant(eligible.get(idx), new SwiftEnchant(), 1);
            }
        }
        // 菲涅耳透镜：带有格挡的奖励牌
        if (AbstractDungeon.player.hasRelic(FresnelLensRelic.ID)) {
            for (AbstractCard c : cards) {
                EnchantUtil.enchant(c, new NimbleEnchant(), 2);
            }
        }
    }

    public static void applyToShopCards(ArrayList<AbstractCard> colored, ArrayList<AbstractCard> colorless) {
        if (AbstractDungeon.player == null || !AbstractDungeon.player.hasRelic(FresnelLensRelic.ID)) {
            return;
        }
        applyNimble(colored);
        applyNimble(colorless);
    }

    private static void applyNimble(ArrayList<AbstractCard> cards) {
        if (cards == null) {
            return;
        }
        for (AbstractCard c : cards) {
            EnchantUtil.enchant(c, new NimbleEnchant(), 2);
        }
    }
}
