package chiya.enchant;

import basemod.BaseMod;
import basemod.eventUtil.AddEventParams;
import basemod.helpers.RelicType;
import basemod.interfaces.EditCardsSubscriber;
import basemod.interfaces.EditRelicsSubscriber;
import basemod.interfaces.EditStringsSubscriber;
import basemod.interfaces.OnPlayerTurnStartPostDrawSubscriber;
import basemod.interfaces.OnStartBattleSubscriber;
import basemod.interfaces.PostBattleSubscriber;
import basemod.interfaces.PostInitializeSubscriber;
import chiya.enchant.event.FieldOfManSizedHolesEvent;
import chiya.enchant.event.GraveOfTheForgottenEvent;
import chiya.enchant.event.SapphireSeedEvent;
import chiya.enchant.event.SelfHelpBookEvent;
import chiya.enchant.event.SpiralingWhirlpoolEvent;
import chiya.enchant.event.StoneOfAllTimeEvent;
import chiya.enchant.event.SymbioteEvent;
import chiya.enchant.event.WaterloggedScriptoriumEvent;
import chiya.enchant.event.WoodCarvingsEvent;
import chiya.enchant.card.BladeOfInk;
import chiya.enchant.card.BreakCard;
import chiya.enchant.card.CataclysmCard;
import chiya.enchant.card.MaulCard;
import chiya.enchant.card.QuadcastCard;
import chiya.enchant.card.SerenityCard;
import chiya.enchant.card.SuppressCard;
import chiya.enchant.relic.ArchaicToothRelic;
import chiya.enchant.relic.BeautifulBraceletRelic;
import chiya.enchant.relic.ClawsRelic;
import chiya.enchant.relic.ElectricShrympRelic;
import chiya.enchant.relic.ForgottenSoulRelic;
import chiya.enchant.relic.FresnelLensRelic;
import chiya.enchant.relic.GlitterRelic;
import chiya.enchant.relic.GnarledHammerRelic;
import chiya.enchant.relic.KifudaRelic;
import chiya.enchant.relic.NutritiousSoupRelic;
import chiya.enchant.relic.PaelsClawRelic;
import chiya.enchant.relic.PaelsGrowthRelic;
import chiya.enchant.relic.PunchDaggerRelic;
import chiya.enchant.relic.RoyalStampRelic;
import chiya.enchant.relic.SilkenTressRelic;
import chiya.enchant.relic.TriBoomerangRelic;
import chiya.enchant.relic.WingCharmRelic;
import com.evacipated.cardcrawl.modthespire.Loader;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.helpers.RelicLibrary;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.localization.EventStrings;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.localization.RelicStrings;
import com.megacrit.cardcrawl.potions.AbstractPotion;
import com.megacrit.cardcrawl.potions.PotionSlot;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.unlock.UnlockTracker;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Map;

@SpireInitializer
public class CardEnchantMod implements OnStartBattleSubscriber, PostBattleSubscriber,
        PostInitializeSubscriber, OnPlayerTurnStartPostDrawSubscriber,
        EditStringsSubscriber, EditRelicsSubscriber, EditCardsSubscriber {
    public static final String MOD_ID = "CardEnchant";
    private static final Logger LOGGER = LogManager.getLogger(CardEnchantMod.class);

    private static final String[] MAIN_ACTS = {"Exordium", "TheCity", "TheBeyond"};

    private static boolean imbuedAutoPlayed = false;

    public CardEnchantMod() {
        BaseMod.subscribe(this);
    }

    public static void initialize() {
        new CardEnchantMod();
    }

    @Override
    public void receiveEditStrings() {
        String lang = (Settings.language != null && Settings.language.name().startsWith("ZH")) ? "zhs" : "eng";
        BaseMod.loadCustomStringsFile(RelicStrings.class, "localization/CardEnchant-relics-" + lang + ".json");
        BaseMod.loadCustomStringsFile(EventStrings.class, "localization/CardEnchant-events-" + lang + ".json");
        BaseMod.loadCustomStringsFile(CardStrings.class, "localization/CardEnchant-cards-" + lang + ".json");
        BaseMod.loadCustomStringsFile(PowerStrings.class, "localization/CardEnchant-powers-" + lang + ".json");
    }

    @Override
    public void receiveEditCards() {
        BaseMod.addCard(new BladeOfInk());
        BaseMod.addCard(new BreakCard());
        BaseMod.addCard(new SuppressCard());
        BaseMod.addCard(new QuadcastCard());
        BaseMod.addCard(new CataclysmCard());
        BaseMod.addCard(new SerenityCard());
        BaseMod.addCard(new MaulCard());
    }

    @Override
    public void receiveEditRelics() {
        BaseMod.addRelic(new BeautifulBraceletRelic(), RelicType.SHARED);
        BaseMod.addRelic(new ElectricShrympRelic(), RelicType.SHARED);
        BaseMod.addRelic(new GnarledHammerRelic(), RelicType.SHARED);
        BaseMod.addRelic(new KifudaRelic(), RelicType.SHARED);
        BaseMod.addRelic(new NutritiousSoupRelic(), RelicType.SHARED);
        BaseMod.addRelic(new PaelsClawRelic(), RelicType.SHARED);
        BaseMod.addRelic(new PunchDaggerRelic(), RelicType.SHARED);
        BaseMod.addRelic(new RoyalStampRelic(), RelicType.SHARED);
        BaseMod.addRelic(new TriBoomerangRelic(), RelicType.SHARED);

        BaseMod.addRelic(new FresnelLensRelic(), RelicType.SHARED);
        BaseMod.addRelic(new GlitterRelic(), RelicType.SHARED);
        BaseMod.addRelic(new WingCharmRelic(), RelicType.SHARED);
        BaseMod.addRelic(new SilkenTressRelic(), RelicType.SHARED);

        BaseMod.addRelic(new ForgottenSoulRelic(), RelicType.SHARED);
        BaseMod.addRelic(new PaelsGrowthRelic(), RelicType.SHARED);

        BaseMod.addRelic(new ArchaicToothRelic(), RelicType.SHARED);
        BaseMod.addRelic(new ClawsRelic(), RelicType.SHARED);
    }

    @Override
    public void receiveOnBattleStart(AbstractRoom room) {
        EnchantState.clearCombatState();
        imbuedAutoPlayed = false;
        moveImbuedToBottom();
    }

    @Override
    public void receivePostBattle(AbstractRoom room) {
        EnchantState.clearCombatState();
        imbuedAutoPlayed = false;
    }

    @Override
    public void receiveOnPlayerTurnStartPostDraw() {
        if (imbuedAutoPlayed || AbstractDungeon.player == null || AbstractDungeon.actionManager == null) {
            return;
        }
        AbstractRoom room = null;
        try {
            room = AbstractDungeon.getCurrRoom();
        } catch (Throwable ignored) {
        }
        if (room == null || room.phase != AbstractRoom.RoomPhase.COMBAT) {
            return;
        }
        if (AbstractDungeon.actionManager.turn != 1) {
            return;
        }
        if (!hasImbuedCard()) {
            return;
        }
        imbuedAutoPlayed = true;
        AbstractDungeon.actionManager.addToBottom(new ImbuedAutoPlayAction());
    }

    private static boolean hasImbuedCard() {
        if (AbstractDungeon.player == null) {
            return false;
        }
        for (AbstractCard c : AbstractDungeon.player.hand.group) {
            if (c != null && EnchantState.hasModifier(c, ImbuedEnchant.class)) {
                return true;
            }
        }
        for (AbstractCard c : AbstractDungeon.player.drawPile.group) {
            if (c != null && EnchantState.hasModifier(c, ImbuedEnchant.class)) {
                return true;
            }
        }
        return false;
    }

    private static void moveImbuedToBottom() {
        if (AbstractDungeon.player == null || AbstractDungeon.player.drawPile == null) {
            return;
        }
        ArrayList<AbstractCard> cards = new ArrayList<>();
        for (AbstractCard c : AbstractDungeon.player.drawPile.group) {
            if (c != null && EnchantState.hasModifier(c, ImbuedEnchant.class)) {
                cards.add(c);
            }
        }
        for (AbstractCard c : cards) {
            AbstractDungeon.player.drawPile.group.remove(c);
            AbstractDungeon.player.drawPile.group.add(0, c);
        }
    }

    private static boolean hasAnyPotion() {
        if (AbstractDungeon.player == null || AbstractDungeon.player.potions == null) {
            return false;
        }
        for (AbstractPotion p : AbstractDungeon.player.potions) {
            if (p != null && !(p instanceof PotionSlot)) {
                return true;
            }
        }
        return false;
    }

    private static void registerEvent(String id, Class<? extends com.megacrit.cardcrawl.events.AbstractEvent> cls,
                                      String[] dungeonIDs, basemod.eventUtil.util.Condition condition) {
        AddEventParams.Builder builder = new AddEventParams.Builder(id, cls).dungeonIDs(dungeonIDs);
        if (condition != null) {
            builder.spawnCondition(condition);
        }
        BaseMod.addEvent(builder.create());
    }

    private void registerEvents() {
        registerEvent(FieldOfManSizedHolesEvent.ID, FieldOfManSizedHolesEvent.class, MAIN_ACTS,
                () -> EnchantUtil.hasAny(c -> new PerfectFitEnchant().shouldApply(c)));
        registerEvent(GraveOfTheForgottenEvent.ID, GraveOfTheForgottenEvent.class, MAIN_ACTS,
                () -> EnchantUtil.hasAny(c -> new SoulsPowerEnchant().shouldApply(c)));
        registerEvent(SapphireSeedEvent.ID, SapphireSeedEvent.class, MAIN_ACTS, null);
        registerEvent(SelfHelpBookEvent.ID, SelfHelpBookEvent.class, MAIN_ACTS, null);
        registerEvent(SpiralingWhirlpoolEvent.ID, SpiralingWhirlpoolEvent.class, MAIN_ACTS,
                () -> EnchantUtil.hasAny(c -> new SpiralEnchant().shouldApply(c)));
        registerEvent(StoneOfAllTimeEvent.ID, StoneOfAllTimeEvent.class, new String[]{"TheCity"},
                CardEnchantMod::hasAnyPotion);
        registerEvent(SymbioteEvent.ID, SymbioteEvent.class, new String[]{"TheCity", "TheBeyond"}, null);
        registerEvent(WaterloggedScriptoriumEvent.ID, WaterloggedScriptoriumEvent.class, MAIN_ACTS,
                () -> AbstractDungeon.player != null && AbstractDungeon.player.gold >= 55);
        registerEvent(WoodCarvingsEvent.ID, WoodCarvingsEvent.class, MAIN_ACTS,
                () -> EnchantUtil.hasAny(c -> new SlitherEnchant().shouldApply(c)));
    }

    /** 把本 mod 的卡牌与遗物全部标记为已见，避免在图鉴/Loadout 中显示为未解锁（??? / 剪影）。 */
    private static void markAllSeen() {
        String[] cards = {
                "CardEnchant:BladeOfInk", "CardEnchant:Break", "CardEnchant:Suppress",
                "CardEnchant:Quadcast", "CardEnchant:Cataclysm", "CardEnchant:Serenity",
                "CardEnchant:Maul"
        };
        for (String id : cards) {
            UnlockTracker.markCardAsSeen(id);
            AbstractCard c = CardLibrary.getCard(id);
            if (c != null) {
                c.isSeen = true;
            }
        }
        String[] relics = {
                "CardEnchant:BeautifulBracelet", "CardEnchant:ElectricShrymp", "CardEnchant:GnarledHammer",
                "CardEnchant:Kifuda", "CardEnchant:NutritiousSoup", "CardEnchant:PaelsClaw",
                "CardEnchant:PaelsGrowth", "CardEnchant:PunchDagger", "CardEnchant:RoyalStamp",
                "CardEnchant:TriBoomerang", "CardEnchant:FresnelLens", "CardEnchant:Glitter",
                "CardEnchant:WingCharm", "CardEnchant:SilkenTress", "CardEnchant:ForgottenSoul",
                "CardEnchant:ArchaicTooth", "CardEnchant:Claws"
        };
        for (String id : relics) {
            if (!RelicLibrary.isARelic(id)) {
                continue;
            }
            UnlockTracker.markRelicAsSeen(id);
            AbstractRelic r = RelicLibrary.getRelic(id);
            if (r != null) {
                r.isSeen = true;
            }
        }
    }

    @Override
    public void receivePostInitialize() {
        markAllSeen();
        registerEvents();
        if (!Loader.isModLoaded("loadout")) {
            return;
        }
        try {
            Class<?> loadoutMod = Class.forName("loadout.LoadoutMod");
            Field mapField = loadoutMod.getField("cardModMap");
            Object value = mapField.get(null);
            if (value instanceof Map) {
                int count = 0;
                for (Object key : ((Map<?, ?>) value).keySet()) {
                    if (key != null && key.toString().startsWith("chiya.enchant.")) {
                        count++;
                    }
                }
                LOGGER.info("Loadout integration: " + count + " enchantment modifier(s) discovered.");
            }
        } catch (Throwable t) {
            LOGGER.warn("Loadout integration check failed: " + t);
        }
    }
}
