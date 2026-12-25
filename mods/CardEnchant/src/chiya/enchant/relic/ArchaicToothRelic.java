package chiya.enchant.relic;

import chiya.enchant.EnchantRelic;
import chiya.enchant.EnchantUtil;
import chiya.enchant.TezcataraEmberEnchant;
import chiya.enchant.card.BreakCard;
import chiya.enchant.card.CataclysmCard;
import chiya.enchant.card.QuadcastCard;
import chiya.enchant.card.SerenityCard;
import chiya.enchant.card.SuppressCard;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndObtainEffect;

/**
 * 古老牙齿：拾起时，将牌组中第一张初始牌变化为先古版本：
 * 痛击→破击、中和→压制、双重释放→四重释放、暴怒→浩劫、警惕→宁静，保留升级与附魔。
 */
public class ArchaicToothRelic extends EnchantRelic {
    public static final String ID = "CardEnchant:ArchaicTooth";

    public ArchaicToothRelic() {
        super(ID, "card_enchant/archaic_tooth.png", RelicTier.BOSS, LandingSound.HEAVY);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void onEquip() {
        if (AbstractDungeon.player == null || AbstractDungeon.player.masterDeck == null) {
            return;
        }
        AbstractCard old = null;
        AbstractCard replacement = null;
        for (AbstractCard c : AbstractDungeon.player.masterDeck.group) {
            if (c == null || TezcataraEmberEnchant.hasEternal(c)) {
                continue;
            }
            AbstractCard r = ancientVersion(c);
            if (r != null) {
                old = c;
                replacement = r;
                break;
            }
        }
        if (old == null || replacement == null) {
            return;
        }
        EnchantUtil.copyUpgrade(old, replacement);
        EnchantUtil.copyEnchantments(old, replacement);
        AbstractDungeon.player.masterDeck.removeCard(old);
        AbstractDungeon.effectsQueue.add(new ShowCardAndObtainEffect(replacement,
                Settings.WIDTH / 2.0f, Settings.HEIGHT / 2.0f));
        flash();
    }

    private static AbstractCard ancientVersion(AbstractCard c) {
        if ("Bash".equals(c.cardID)) {
            return new BreakCard();
        }
        if ("Neutralize".equals(c.cardID)) {
            return new SuppressCard();
        }
        if ("Dualcast".equals(c.cardID)) {
            return new QuadcastCard();
        }
        if ("Eruption".equals(c.cardID)) {
            return new CataclysmCard();
        }
        if ("Vigilance".equals(c.cardID)) {
            return new SerenityCard();
        }
        return null;
    }

    @Override
    public AbstractRelic makeCopy() {
        return new ArchaicToothRelic();
    }
}
