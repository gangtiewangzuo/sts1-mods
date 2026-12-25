package chiya.enchant;

import basemod.helpers.CardModifierManager;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

import java.util.WeakHashMap;

public class GoopyEnchant extends AbstractEnchantmentModifier {
    public static final String ID = PREFIX + "goopy";

    /** 记录卡牌附魔前的消耗状态，多个层数实例共享。 */
    private static final WeakHashMap<AbstractCard, Boolean> ORIGINAL_EXHAUST = new WeakHashMap<>();

    public GoopyEnchant() {
    }

    @Override
    public String key() {
        return "goopy";
    }

    @Override
    public String displayName() {
        return EnchantText.t("黏糊", "Goopy");
    }

    @Override
    public String effectText(int stacks) {
        int bonus = Math.max(0, stacks - 1);
        return EnchantText.t("获得消耗。每次打出后此牌格挡 +1（当前 +" + bonus + "）",
                "Gain Exhaust. After each play, this card gains +1 Block (currently +" + bonus + ")");
    }

    @Override
    public boolean stackable() {
        return true;
    }

    @Override
    public boolean canEnchant(AbstractCard card) {
        if (card.isStarterDefend() || card.hasTag(AbstractCard.CardTags.STARTER_DEFEND)) {
            return true;
        }
        String id = card.cardID == null ? "" : card.cardID.toLowerCase();
        String name = card.name == null ? "" : card.name.toLowerCase();
        return id.contains("defend") || name.contains("defend") || name.contains("防御");
    }

    @Override
    public void onInitialApplication(AbstractCard card) {
        if (!ORIGINAL_EXHAUST.containsKey(card)) {
            ORIGINAL_EXHAUST.put(card, card.exhaust);
        }
        card.exhaust = true;
    }

    @Override
    public void onRemove(AbstractCard card) {
        if (EnchantState.rawCount(card, identifier(card)) == 0) {
            Boolean orig = ORIGINAL_EXHAUST.remove(card);
            if (orig != null) {
                card.exhaust = orig;
            }
        }
    }

    @Override
    public float modifyBlock(float block, AbstractCard card) {
        if (EnchantState.isFirstModifier(card, this)) {
            return block + Math.max(0, stacks(card) - 1);
        }
        return block;
    }

    @Override
    public void onUse(AbstractCard card, AbstractCreature target, UseCardAction action) {
        if (card == null || AbstractDungeon.player == null || !EnchantState.isFirstModifier(card, this)) {
            return;
        }
        final AbstractCard combatCard = card;
        final AbstractCard masterCard = findMasterDeckCard(card);
        // 延迟到 onUse 遍历结束后再加层数，避免并发修改修饰器列表
        addToBot(new AbstractGameAction() {
            @Override
            public void update() {
                CardModifierManager.addModifier(combatCard, new GoopyEnchant());
                if (masterCard != null && masterCard != combatCard) {
                    CardModifierManager.addModifier(masterCard, new GoopyEnchant());
                }
                this.isDone = true;
            }
        });
    }

    private static AbstractCard findMasterDeckCard(AbstractCard card) {
        if (card == null || card.uuid == null || AbstractDungeon.player == null || AbstractDungeon.player.masterDeck == null) {
            return null;
        }
        for (AbstractCard mc : AbstractDungeon.player.masterDeck.group) {
            if (mc != null && card.uuid.equals(mc.uuid)) {
                return mc;
            }
        }
        return null;
    }
}
