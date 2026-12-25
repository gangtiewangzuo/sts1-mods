package chiya.sts2port.relic;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndAddToHandEffect;
import com.megacrit.cardcrawl.cards.blue.Defend_Blue;
import com.megacrit.cardcrawl.cards.blue.Strike_Blue;
import com.megacrit.cardcrawl.cards.green.Defend_Green;
import com.megacrit.cardcrawl.cards.green.Strike_Green;
import com.megacrit.cardcrawl.cards.purple.Defend_Watcher;
import com.megacrit.cardcrawl.cards.purple.Strike_Purple;
import com.megacrit.cardcrawl.cards.red.Defend_Red;
import com.megacrit.cardcrawl.cards.red.Strike_Red;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.potions.AbstractPotion;
import com.megacrit.cardcrawl.potions.PotionSlot;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndObtainEffect;

import java.util.ArrayList;
import java.util.HashSet;

/** 阶段4 遗物公共工具方法。 */
public final class Sts2RelicUtil {
    private Sts2RelicUtil() {
    }

    public static AbstractPlayer p() {
        return AbstractDungeon.player;
    }

    public static void obtainCard(AbstractCard card) {
        if (card == null) {
            return;
        }
        AbstractDungeon.topLevelEffects.add(new ShowCardAndObtainEffect(card, Settings.WIDTH / 2.0f, Settings.HEIGHT / 2.0f));
    }

    public static void obtainRelic(AbstractRelic relic) {
        if (relic == null) {
            return;
        }
        AbstractDungeon.getCurrRoom().spawnRelicAndObtain(Settings.WIDTH / 2.0f, Settings.HEIGHT / 2.0f, relic);
    }

    public static AbstractRelic randomRelic() {
        return AbstractDungeon.returnRandomRelic(AbstractDungeon.returnRandomRelicTier());
    }

    public static void addPotionSlots(int n) {
        AbstractPlayer p = p();
        for (int i = 0; i < n; i++) {
            p.potionSlots++;
            p.potions.add(new PotionSlot(p.potionSlots - 1));
        }
    }

    public static void gainRandomPotions(int n) {
        AbstractPlayer p = p();
        for (int i = 0; i < n; i++) {
            AbstractPotion pot = AbstractDungeon.returnRandomPotion();
            if (pot != null) {
                p.obtainPotion(pot);
            }
        }
    }

    public static void fillEmptyPotionSlots() {
        AbstractPlayer p = p();
        int guard = 0;
        while (guard < 10) {
            guard++;
            boolean hasEmpty = false;
            for (int i = 0; i < p.potions.size(); i++) {
                if (p.potions.get(i) instanceof PotionSlot) {
                    hasEmpty = true;
                    break;
                }
            }
            if (!hasEmpty) {
                break;
            }
            AbstractPotion pot = AbstractDungeon.returnRandomPotion();
            if (pot == null || !p.obtainPotion(pot)) {
                break;
            }
        }
    }

    public static void gainMaxHp(int n) {
        p().increaseMaxHp(n, true);
    }

    public static void loseMaxHp(int n) {
        p().decreaseMaxHealth(n);
    }

    public static void loseHp(int n) {
        AbstractPlayer p = p();
        p.currentHealth = Math.max(1, p.currentHealth - n);
        p.healthBarUpdatedEvent();
    }

    public static ArrayList<AbstractCard> upgradableCards() {
        ArrayList<AbstractCard> list = new ArrayList<AbstractCard>();
        for (AbstractCard c : p().masterDeck.group) {
            if (c != null && c.canUpgrade()) {
                list.add(c);
            }
        }
        return list;
    }

    public static void upgradeRandomCards(int n) {
        ArrayList<AbstractCard> pool = upgradableCards();
        for (int i = 0; i < n && !pool.isEmpty(); i++) {
            int idx = AbstractDungeon.cardRandomRng.random(pool.size() - 1);
            AbstractCard c = pool.remove(idx);
            c.upgrade();
        }
    }

    public static void upgradeLastStrikeAndDefend() {
        AbstractCard strike = null;
        AbstractCard defend = null;
        for (int i = p().masterDeck.group.size() - 1; i >= 0; i--) {
            AbstractCard c = p().masterDeck.group.get(i);
            if (c == null || !c.canUpgrade()) {
                continue;
            }
            if (strike == null && c.hasTag(AbstractCard.CardTags.STRIKE)) {
                strike = c;
            }
            if (defend == null && c.hasTag(AbstractCard.CardTags.STARTER_DEFEND)) {
                defend = c;
            }
            if (strike != null && defend != null) {
                break;
            }
        }
        if (strike != null) {
            strike.upgrade();
        }
        if (defend != null) {
            defend.upgrade();
        }
    }

    public static void removeFromDeck(AbstractCard c) {
        if (c != null) {
            p().masterDeck.removeCard(c);
        }
    }

    public static CardGroup deckGroupCopy() {
        CardGroup g = new CardGroup(CardGroup.CardGroupType.UNSPECIFIED);
        for (AbstractCard c : p().masterDeck.group) {
            g.addToTop(c);
        }
        return g;
    }

    public static CardGroup upgradableGroup() {
        CardGroup g = new CardGroup(CardGroup.CardGroupType.UNSPECIFIED);
        for (AbstractCard c : upgradableCards()) {
            g.addToTop(c);
        }
        return g;
    }

    public static AbstractCard transform(AbstractCard c) {
        AbstractDungeon.transformCard(c, true, AbstractDungeon.cardRandomRng);
        return AbstractDungeon.transformedCard;
    }

    public static AbstractCard basicCard(boolean strike) {
        AbstractPlayer.PlayerClass cls = p().chosenClass;
        if (cls == AbstractPlayer.PlayerClass.THE_SILENT) {
            return strike ? new Strike_Green() : new Defend_Green();
        }
        if (cls == AbstractPlayer.PlayerClass.DEFECT) {
            return strike ? new Strike_Blue() : new Defend_Blue();
        }
        if (cls == AbstractPlayer.PlayerClass.WATCHER) {
            return strike ? new Strike_Purple() : new Defend_Watcher();
        }
        return strike ? new Strike_Red() : new Defend_Red();
    }

    /** 生成 n 张不重复的当前职业指定稀有度卡牌（用于卡牌奖励）。 */
    public static ArrayList<AbstractCard> rewardCards(int n, AbstractCard.CardRarity rarity) {
        ArrayList<AbstractCard> out = new ArrayList<AbstractCard>();
        int guard = 0;
        while (out.size() < n && guard < 80) {
            guard++;
            AbstractCard c = AbstractDungeon.getCard(rarity).makeCopy();
            boolean dupe = false;
            for (AbstractCard o : out) {
                if (o.cardID.equals(c.cardID)) {
                    dupe = true;
                    break;
                }
            }
            if (!dupe) {
                out.add(c);
            }
        }
        return out;
    }

    /** 生成 n 张不重复的随机稀有度卡牌（用于卡牌奖励）。 */
    public static ArrayList<AbstractCard> rewardCardsRandomRarity(int n) {
        ArrayList<AbstractCard> out = new ArrayList<AbstractCard>();
        int guard = 0;
        while (out.size() < n && guard < 80) {
            guard++;
            AbstractCard c = AbstractDungeon.returnTrulyRandomCardInCombat().makeCopy();
            boolean dupe = false;
            for (AbstractCard o : out) {
                if (o.cardID.equals(c.cardID)) {
                    dupe = true;
                    break;
                }
            }
            if (!dupe) {
                out.add(c);
            }
        }
        return out;
    }

    public static ArrayList<AbstractCard> colorlessChoices(int n) {
        ArrayList<AbstractCard> out = new ArrayList<AbstractCard>();
        int guard = 0;
        while (out.size() < n && guard < 80) {
            guard++;
            AbstractCard c = AbstractDungeon.returnColorlessCard().makeCopy();
            if (c.rarity == AbstractCard.CardRarity.SPECIAL) {
                continue;
            }
            boolean dupe = false;
            for (AbstractCard o : out) {
                if (o.cardID.equals(c.cardID)) {
                    dupe = true;
                    break;
                }
            }
            if (!dupe) {
                out.add(c);
            }
        }
        return out;
    }

    /** 其他角色颜色（非当前职业）的随机卡牌。 */
    public static ArrayList<AbstractCard> otherColorChoices(int n) {
        ArrayList<AbstractCard> out = new ArrayList<AbstractCard>();
        AbstractCard.CardColor own = colorOf(p().chosenClass);
        HashSet<String> used = new HashSet<String>();
        ArrayList<AbstractCard> pool = new ArrayList<AbstractCard>();
        for (AbstractCard c : CardLibrary.cards.values()) {
            if (c == null || c.color == own || c.color == AbstractCard.CardColor.COLORLESS
                    || c.color == AbstractCard.CardColor.CURSE) {
                continue;
            }
            if (c.rarity != AbstractCard.CardRarity.COMMON && c.rarity != AbstractCard.CardRarity.UNCOMMON
                    && c.rarity != AbstractCard.CardRarity.RARE) {
                continue;
            }
            pool.add(c);
        }
        int guard = 0;
        while (out.size() < n && !pool.isEmpty() && guard < 120) {
            guard++;
            AbstractCard c = pool.get(AbstractDungeon.cardRandomRng.random(pool.size() - 1));
            if (used.contains(c.cardID)) {
                continue;
            }
            used.add(c.cardID);
            out.add(c.makeCopy());
        }
        return out;
    }

    public static AbstractCard.CardColor colorOf(AbstractPlayer.PlayerClass cls) {
        if (cls == AbstractPlayer.PlayerClass.THE_SILENT) {
            return AbstractCard.CardColor.GREEN;
        }
        if (cls == AbstractPlayer.PlayerClass.DEFECT) {
            return AbstractCard.CardColor.BLUE;
        }
        if (cls == AbstractPlayer.PlayerClass.WATCHER) {
            return AbstractCard.CardColor.PURPLE;
        }
        return AbstractCard.CardColor.RED;
    }

    /** 在当前回合抽牌结算后再把一张新牌加入手牌（可在加入时设为免费）。 */
    public static void addToHandAfterDraw(final AbstractCard c, final boolean freeThisTurn, final boolean freeThisCombat) {
        if (c == null) {
            return;
        }
        AbstractDungeon.actionManager.addToBottom(new AbstractGameAction() {
            @Override
            public void update() {
                if (AbstractDungeon.player != null && AbstractDungeon.player.hand.size() < 10) {
                    if (freeThisTurn || freeThisCombat) {
                        c.setCostForTurn(0);
                        c.freeToPlayOnce = true;
                    }
                    AbstractDungeon.effectsQueue.add(new ShowCardAndAddToHandEffect(c,
                            Settings.WIDTH / 2.0f, Settings.HEIGHT / 2.0f));
                }
                this.isDone = true;
            }
        });
    }

    /** 从当前职业卡池随机一张指定类型的牌（不含状态/诅咒/特殊牌）。 */
    public static AbstractCard randomClassCard(AbstractCard.CardType type) {
        AbstractCard.CardColor own = colorOf(p().chosenClass);
        ArrayList<AbstractCard> pool = new ArrayList<AbstractCard>();
        for (AbstractCard c : CardLibrary.cards.values()) {
            if (c == null || c.color != own || c.type != type) {
                continue;
            }
            if (c.rarity != AbstractCard.CardRarity.COMMON && c.rarity != AbstractCard.CardRarity.UNCOMMON
                    && c.rarity != AbstractCard.CardRarity.RARE) {
                continue;
            }
            pool.add(c);
        }
        if (pool.isEmpty()) {
            return null;
        }
        return pool.get(AbstractDungeon.cardRandomRng.random(pool.size() - 1)).makeCopy();
    }

    /** 从所有颜色中随机一张指定稀有度卡牌（不含重复）。 */
    public static AbstractCard anyColorCard(AbstractCard.CardRarity rarity, HashSet<String> used) {
        ArrayList<AbstractCard> pool = new ArrayList<AbstractCard>();
        for (AbstractCard c : CardLibrary.cards.values()) {
            if (c == null || c.rarity != rarity) {
                continue;
            }
            if (c.color != AbstractCard.CardColor.RED && c.color != AbstractCard.CardColor.GREEN
                    && c.color != AbstractCard.CardColor.BLUE && c.color != AbstractCard.CardColor.PURPLE) {
                continue;
            }
            if (c.cardID != null && c.cardID.startsWith("Sts2Port:")) {
                continue;
            }
            pool.add(c);
        }
        int guard = 0;
        while (!pool.isEmpty() && guard < 60) {
            guard++;
            AbstractCard c = pool.get(AbstractDungeon.cardRandomRng.random(pool.size() - 1));
            if (used != null && used.contains(c.cardID)) {
                continue;
            }
            if (used != null) {
                used.add(c.cardID);
            }
            return c.makeCopy();
        }
        return null;
    }
}
