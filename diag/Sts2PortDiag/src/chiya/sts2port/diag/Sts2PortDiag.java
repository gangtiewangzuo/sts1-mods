package chiya.sts2port.diag;

import basemod.BaseMod;
import basemod.interfaces.PostInitializeSubscriber;
import chiya.sts2port.power.AggressionPower;
import chiya.sts2port.power.PlatingPower;
import chiya.sts2port.power.ViciousPower;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.helpers.RelicLibrary;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.localization.RelicStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;

@SpireInitializer
public class Sts2PortDiag implements PostInitializeSubscriber {
    private static final Logger LOG = LogManager.getLogger("STS2PORT_DIAG");

    public static void initialize() {
        BaseMod.subscribe(new Sts2PortDiag());
    }

    private static void check(String name, boolean ok, Object detail) {
        LOG.info("CHECK " + (ok ? "PASS " : "FAIL ") + name + " :: " + detail);
    }

    private static String descText(AbstractCard card) {
        try {
            Field df = AbstractCard.class.getField("description");
            Object list = df.get(card);
            StringBuilder sb = new StringBuilder();
            if (list instanceof Iterable) {
                for (Object line : (Iterable<?>) list) {
                    Field tf = line.getClass().getField("text");
                    sb.append(tf.get(line)).append(" | ");
                }
            }
            return sb.toString();
        } catch (Throwable t) {
            return "DESC_ERR:" + t;
        }
    }

    private static boolean classReferences(Class<?> cls, String needle) {
        try {
            String res = cls.getName().replace('.', '/') + ".class";
            java.io.InputStream in = cls.getClassLoader().getResourceAsStream(res);
            if (in == null) {
                return false;
            }
            java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) {
                bos.write(buf, 0, n);
            }
            in.close();
            return new String(bos.toByteArray(), "ISO-8859-1").contains(needle);
        } catch (Throwable t) {
            return false;
        }
    }

    @Override
    public void receivePostInitialize() {
        try {
            run();
        } catch (Throwable t) {
            LOG.error("DIAG CRASH", t);
        }
    }

    private void run() throws Exception {
        // ---- phase 1 cards ----
        Object[][] specs = {
                {"Sts2Port:AshenStrike", "灰烬打击", AbstractCard.CardColor.RED, AbstractCard.CardType.ATTACK, AbstractCard.CardRarity.UNCOMMON, 1, 6, -1, 3, "消耗牌堆"},
                {"Sts2Port:BloodWall", "血墙", AbstractCard.CardColor.RED, AbstractCard.CardType.SKILL, AbstractCard.CardRarity.COMMON, 2, -1, 16, -1, "格挡"},
                {"Sts2Port:Breakthrough", "突破", AbstractCard.CardColor.RED, AbstractCard.CardType.ATTACK, AbstractCard.CardRarity.COMMON, 1, 9, -1, -1, "所有敌人"},
                {"Sts2Port:Bully", "欺凌", AbstractCard.CardColor.RED, AbstractCard.CardType.ATTACK, AbstractCard.CardRarity.UNCOMMON, 0, 4, -1, 2, "易伤"},
                {"Sts2Port:Cinder", "余烬", AbstractCard.CardColor.RED, AbstractCard.CardType.ATTACK, AbstractCard.CardRarity.COMMON, 2, 18, -1, -1, "消耗"},
                {"Sts2Port:MoltenFist", "熔融之拳", AbstractCard.CardColor.RED, AbstractCard.CardType.ATTACK, AbstractCard.CardRarity.COMMON, 1, 10, -1, -1, "翻倍"},
                {"Sts2Port:DrumOfBattle", "战鼓", AbstractCard.CardColor.RED, AbstractCard.CardType.SKILL, AbstractCard.CardRarity.UNCOMMON, 1, -1, -1, 2, "能量"},
                {"Sts2Port:EvilEye", "邪眼", AbstractCard.CardColor.RED, AbstractCard.CardType.SKILL, AbstractCard.CardRarity.UNCOMMON, 1, -1, 8, -1, "格挡"},
                {"Sts2Port:Taunt", "挑衅", AbstractCard.CardColor.RED, AbstractCard.CardType.SKILL, AbstractCard.CardRarity.COMMON, 1, -1, 6, 1, "易伤"},
                {"Sts2Port:Aggression", "好勇斗狠", AbstractCard.CardColor.RED, AbstractCard.CardType.POWER, AbstractCard.CardRarity.RARE, 1, -1, -1, -1, "弃牌堆"},
                {"Sts2Port:StoneArmor", "岩石铠甲", AbstractCard.CardColor.RED, AbstractCard.CardType.POWER, AbstractCard.CardRarity.UNCOMMON, 1, -1, -1, 4, "覆甲"},
                {"Sts2Port:Vicious", "凶恶", AbstractCard.CardColor.RED, AbstractCard.CardType.POWER, AbstractCard.CardRarity.UNCOMMON, 1, -1, -1, 1, "易伤"},
                {"Sts2Port:PrimalForce", "原始力量", AbstractCard.CardColor.RED, AbstractCard.CardType.SKILL, AbstractCard.CardRarity.RARE, 0, -1, -1, -1, "巨石"},
                {"Sts2Port:SetupStrike", "预备打击", AbstractCard.CardColor.RED, AbstractCard.CardType.ATTACK, AbstractCard.CardRarity.COMMON, 1, 7, -1, 3, "力量"},
                {"Sts2Port:GiantRock", "巨石", AbstractCard.CardColor.RED, AbstractCard.CardType.ATTACK, AbstractCard.CardRarity.SPECIAL, 1, 20, -1, -1, "伤害"},
                // ---- phase 2 samples ----
                {"Sts2Port:Brand", "烙印", AbstractCard.CardColor.RED, AbstractCard.CardType.SKILL, AbstractCard.CardRarity.RARE, 0, -1, -1, 1, "力量"},
                {"Sts2Port:Midnight", "午夜", AbstractCard.CardColor.RED, AbstractCard.CardType.ATTACK, AbstractCard.CardRarity.RARE, 12, 60, -1, -1, "伤害"},
                {"Sts2Port:FlickFlack", "翻越撑击", AbstractCard.CardColor.GREEN, AbstractCard.CardType.ATTACK, AbstractCard.CardRarity.COMMON, 1, 7, -1, -1, "所有敌人"},
                {"Sts2Port:Glasswork", "玻璃工艺", AbstractCard.CardColor.BLUE, AbstractCard.CardType.SKILL, AbstractCard.CardRarity.UNCOMMON, 1, -1, 5, -1, "玻璃"},
                {"Sts2Port:Fuel", "燃料", AbstractCard.CardColor.COLORLESS, AbstractCard.CardType.SKILL, AbstractCard.CardRarity.SPECIAL, 0, -1, -1, 1, "能量"},
                {"Sts2Port:Volley", "连射", AbstractCard.CardColor.COLORLESS, AbstractCard.CardType.ATTACK, AbstractCard.CardRarity.UNCOMMON, -1, 10, -1, -1, "伤害"},
                {"Sts2Port:TheGambit", "孤注一掷", AbstractCard.CardColor.COLORLESS, AbstractCard.CardType.SKILL, AbstractCard.CardRarity.RARE, 0, -1, 50, -1, "格挡"}
        };
        for (Object[] s : specs) {
            String id = (String) s[0];
            AbstractCard proto = CardLibrary.getCard(id);
            AbstractCard c = proto == null ? null : proto.makeCopy();
            CardStrings cs = CardCrawlGame.languagePack.getCardStrings(id);
            boolean ok = c != null && cs != null && s[1].equals(cs.NAME)
                    && c.color == s[2] && c.type == s[3] && c.rarity == s[4] && c.cost == (Integer) s[5]
                    && ((Integer) s[6] < 0 || c.baseDamage == (Integer) s[6])
                    && ((Integer) s[7] < 0 || c.baseBlock == (Integer) s[7])
                    && ((Integer) s[8] < 0 || c.baseMagicNumber == (Integer) s[8])
                    && c.portrait != null && descText(c).replace(" | ", "").contains((String) s[9]);
            check("card " + id, ok, c == null ? "null" : ("name=" + c.name + " color=" + c.color + " type=" + c.type
                    + " rarity=" + c.rarity + " cost=" + c.cost + " dmg=" + c.baseDamage + " block=" + c.baseBlock
                    + " magic=" + c.baseMagicNumber + " portrait=" + (c.portrait != null) + " desc=" + descText(c)));
        }

        // ---- all cards: registered, localized, portrait, upgrade works ----
        try {
            int total = 0;
            int bad = 0;
            ArrayList<String> badIds = new ArrayList<>();
            for (String id : CardLibrary.cards.keySet()) {
                if (id == null || !id.startsWith("Sts2Port:")) {
                    continue;
                }
                total++;
                AbstractCard proto = CardLibrary.getCard(id);
                AbstractCard c = proto.makeCopy();
                CardStrings cs = CardCrawlGame.languagePack.getCardStrings(id);
                String desc = descText(c);
                boolean ok = cs != null && cs.NAME != null && !cs.NAME.isEmpty()
                        && !cs.NAME.equals(id) && cs.DESCRIPTION != null && !cs.DESCRIPTION.isEmpty()
                        && c.portrait != null && c.name != null && !desc.contains("DESC_ERR")
                        && !cs.DESCRIPTION.contains("{") && !cs.DESCRIPTION.contains("}") && !cs.DESCRIPTION.contains("[gold]");
                try {
                    c.upgrade();
                } catch (Throwable t) {
                    ok = false;
                }
                if (!ok) {
                    bad++;
                    badIds.add(id);
                }
            }
            check("all 167 cards valid", total == 167 && bad == 0, "total=" + total + " bad=" + bad + " " + badIds);
        } catch (Throwable t) {
            check("all 167 cards valid", false, t.toString());
        }

        // ---- upgrades (phase 1 + samples) ----
        try {
            AbstractCard ashen = new chiya.sts2port.card.AshenStrikeCard();
            ashen.upgrade();
            AbstractCard bw = new chiya.sts2port.card.BloodWallCard();
            bw.upgrade();
            AbstractCard bt = new chiya.sts2port.card.BreakthroughCard();
            bt.upgrade();
            AbstractCard bully = new chiya.sts2port.card.BullyCard();
            bully.upgrade();
            AbstractCard cinder = new chiya.sts2port.card.CinderCard();
            cinder.upgrade();
            AbstractCard mf = new chiya.sts2port.card.MoltenFistCard();
            mf.upgrade();
            AbstractCard drum = new chiya.sts2port.card.DrumOfBattleCard();
            drum.upgrade();
            AbstractCard eye = new chiya.sts2port.card.EvilEyeCard();
            eye.upgrade();
            AbstractCard taunt = new chiya.sts2port.card.TauntCard();
            taunt.upgrade();
            AbstractCard aggr = new chiya.sts2port.card.AggressionCard();
            aggr.upgrade();
            AbstractCard sa = new chiya.sts2port.card.StoneArmorCard();
            sa.upgrade();
            AbstractCard vic = new chiya.sts2port.card.ViciousCard();
            vic.upgrade();
            AbstractCard pf = new chiya.sts2port.card.PrimalForceCard();
            pf.upgrade();
            AbstractCard ss = new chiya.sts2port.card.SetupStrikeCard();
            ss.upgrade();
            AbstractCard gr = new chiya.sts2port.card.GiantRockCard();
            gr.upgrade();
            boolean ok = ashen.baseMagicNumber == 4
                    && bw.baseBlock == 20
                    && bt.baseDamage == 13
                    && bully.baseMagicNumber == 3
                    && cinder.baseDamage == 24
                    && mf.baseDamage == 14
                    && drum.baseMagicNumber == 3
                    && eye.baseBlock == 11
                    && taunt.baseBlock == 7 && taunt.baseMagicNumber == 2
                    && aggr.isInnate && descText(aggr).contains("固有")
                    && sa.baseMagicNumber == 6
                    && vic.baseMagicNumber == 2
                    && descText(pf).contains("巨石+")
                    && ss.baseDamage == 9 && ss.baseMagicNumber == 4
                    && gr.baseDamage == 24;
            check("all card upgrades", ok, "ashen=" + ashen.baseMagicNumber + " bw=" + bw.baseBlock
                    + " bt=" + bt.baseDamage + " bully=" + bully.baseMagicNumber + " cinder=" + cinder.baseDamage
                    + " mf=" + mf.baseDamage + " drum=" + drum.baseMagicNumber + " eye=" + eye.baseBlock
                    + " taunt=" + taunt.baseBlock + "/" + taunt.baseMagicNumber + " aggrInnate=" + aggr.isInnate
                    + " sa=" + sa.baseMagicNumber + " vic=" + vic.baseMagicNumber + " pfDesc=" + descText(pf)
                    + " ss=" + ss.baseDamage + "/" + ss.baseMagicNumber + " gr=" + gr.baseDamage);

            AbstractCard cascade = new chiya.sts2port.card.CascadeCard();
            cascade.upgrade();
            AbstractCard mirage = new chiya.sts2port.card.MirageCard();
            mirage.upgrade();
            AbstractCard scrawl = new chiya.sts2port.card.ScrawlCard();
            scrawl.upgrade();
            AbstractCard hotfix = new chiya.sts2port.card.HotfixCard();
            hotfix.upgrade();
            AbstractCard juggle = new chiya.sts2port.card.JugglingCard();
            juggle.upgrade();
            AbstractCard strangle = new chiya.sts2port.card.StrangleCard();
            strangle.upgrade();
            AbstractCard bulk = new chiya.sts2port.card.BulkUpCard();
            bulk.upgrade();
            boolean ok2 = descText(cascade).replace(" | ", "").contains("X+1")
                    && !mirage.exhaust && descText(mirage).contains("格挡")
                    && scrawl.retain && descText(scrawl).contains("保留")
                    && !hotfix.exhaust && descText(hotfix).contains("集中")
                    && juggle.isInnate && descText(juggle).contains("固有")
                    && strangle.baseDamage == 10 && strangle.baseMagicNumber == 3
                    && bulk.baseMagicNumber == 3;
            check("phase 2 upgrade samples", ok2, "cascade=" + descText(cascade) + " mirageExhaust=" + mirage.exhaust
                    + " scrawlRetain=" + scrawl.retain + " hotfixExhaust=" + hotfix.exhaust
                    + " juggleInnate=" + juggle.isInnate + " strangle=" + strangle.baseDamage + "/" + strangle.baseMagicNumber
                    + " bulk=" + bulk.baseMagicNumber);
        } catch (Throwable t) {
            check("all card upgrades", false, t.toString());
        }

        // ---- colorless cards use STS2-style frame base ----
        try {
            int colorless = 0;
            int bad = 0;
            ArrayList<String> badIds = new ArrayList<>();
            for (String id : CardLibrary.cards.keySet()) {
                if (id == null || !id.startsWith("Sts2Port:")) {
                    continue;
                }
                AbstractCard c = CardLibrary.getCard(id).makeCopy();
                boolean isColorless = c.color == AbstractCard.CardColor.COLORLESS;
                boolean usesBase = c instanceof chiya.sts2port.card.Sts2ColorlessCard
                        || c instanceof chiya.sts2port.card.AncientCard;
                if (isColorless) {
                    colorless++;
                    if (!usesBase) {
                        bad++;
                        badIds.add(id);
                    }
                } else if (usesBase) {
                    bad++;
                    badIds.add(id + "(unexpected)");
                }
            }
            check("colorless cards use Sts2ColorlessCard", colorless == 43 && bad == 0,
                    "colorless=" + colorless + " bad=" + bad + " " + badIds);
        } catch (Throwable t) {
            check("colorless cards use Sts2ColorlessCard", false, t.toString());
        }

        // ---- pool exclusion ----
        try {
            String[] poolMethods = {"addRedCards", "addGreenCards", "addBlueCards", "addPurpleCards", "addColorlessCards"};
            int[] expected = {45, 36, 38, 0, 32};
            for (int pi = 0; pi < poolMethods.length; pi++) {
                String mn = poolMethods[pi];
                ArrayList<AbstractCard> pool = new ArrayList<>();
                Method m = CardLibrary.class.getMethod(mn, ArrayList.class);
                m.invoke(null, pool);
                int special = 0;
                int normal = 0;
                for (AbstractCard c : pool) {
                    if (c != null && c.cardID != null && c.cardID.startsWith("Sts2Port:")) {
                        if (c.rarity == AbstractCard.CardRarity.SPECIAL) special++;
                        else normal++;
                    }
                }
                boolean ok = special == 0 && normal == expected[pi];
                check("cardpool " + mn, ok, "size=" + pool.size() + " specialLeak=" + special + " normal=" + normal + " expected=" + expected[pi]);
            }
        } catch (Throwable t) {
            check("cardpool", false, t.toString());
        }

        // ---- relics ----
        Object[][] relics = {
                {"Sts2Port:Gorget", "护喉甲", AbstractRelic.RelicTier.COMMON},
                {"Sts2Port:FestivePopper", "节日拉炮", AbstractRelic.RelicTier.COMMON},
                {"Sts2Port:Pendulum", "摆动球", AbstractRelic.RelicTier.COMMON},
                {"Sts2Port:TuningFork", "音叉", AbstractRelic.RelicTier.UNCOMMON},
                {"Sts2Port:TinyMailbox", "小邮箱", AbstractRelic.RelicTier.UNCOMMON}
        };
        for (Object[] s : relics) {
            String id = (String) s[0];
            AbstractRelic proto = RelicLibrary.getRelic(id);
            AbstractRelic copy = proto == null ? null : proto.makeCopy();
            RelicStrings rs = CardCrawlGame.languagePack.getRelicStrings(id);
            boolean ok = copy != null && rs != null && s[1].equals(rs.NAME) && copy.tier == s[2]
                    && copy.img != null && copy.outlineImg != null
                    && rs.DESCRIPTIONS != null && rs.DESCRIPTIONS.length > 0;
            check("relic " + id, ok, copy == null ? "null" : ("name=" + copy.name + " tier=" + copy.tier
                    + " img=" + (copy.img != null) + " outline=" + (copy.outlineImg != null)
                    + " desc=" + (rs == null ? null : rs.DESCRIPTIONS[0])));
        }

        // ---- phase 3: all 53 relics ----
        try {
            String[] allRelicIds = {
                    "Sts2Port:Gorget", "Sts2Port:FestivePopper", "Sts2Port:Pendulum", "Sts2Port:TuningFork",
                    "Sts2Port:TinyMailbox", "Sts2Port:DemonTongue", "Sts2Port:RuinedHelmet", "Sts2Port:HelicalDart",
                    "Sts2Port:PowerCell", "Sts2Port:Metronome", "Sts2Port:AmethystAubergine", "Sts2Port:BeatingRemnant",
                    "Sts2Port:Bellows", "Sts2Port:BeltBuckle", "Sts2Port:BookOfFiveRings", "Sts2Port:BowlerHat",
                    "Sts2Port:Bread", "Sts2Port:BurningSticks", "Sts2Port:Candelabra", "Sts2Port:Chandelier",
                    "Sts2Port:DingyRug", "Sts2Port:DragonFruit", "Sts2Port:GamePiece", "Sts2Port:GhostSeed",
                    "Sts2Port:IntimidatingHelmet", "Sts2Port:JossPaper", "Sts2Port:Kusarigama", "Sts2Port:LastingCandy",
                    "Sts2Port:LavaLamp", "Sts2Port:LoomingFruit", "Sts2Port:LuckyFysh", "Sts2Port:MiniatureCannon",
                    "Sts2Port:MiniatureTent", "Sts2Port:MysticLighter", "Sts2Port:ParryingShield", "Sts2Port:Permafrost",
                    "Sts2Port:PetrifiedToad", "Sts2Port:Planisphere", "Sts2Port:RainbowRing",
                    "Sts2Port:RazorTooth", "Sts2Port:ReptileTrinket", "Sts2Port:RingingTriangle", "Sts2Port:RippleBasin",
                    "Sts2Port:ScreamingFlagon", "Sts2Port:SparklingRouge", "Sts2Port:StoneCracker", "Sts2Port:SturdyClamp",
                    "Sts2Port:UnsettlingLamp", "Sts2Port:Vambrace", "Sts2Port:VenerableTeaSet", "Sts2Port:VeryHotCocoa",
                    "Sts2Port:VexingPuzzlebox", "Sts2Port:WhiteStar"
            };
            int bad = 0;
            int seenCount = 0;
            ArrayList<String> badIds = new ArrayList<>();
            java.util.HashSet<String> uniq = new java.util.HashSet<>();
            for (String id : allRelicIds) {
                if (!uniq.add(id)) {
                    continue;
                }
                seenCount++;
                AbstractRelic proto = RelicLibrary.getRelic(id);
                AbstractRelic copy = proto == null ? null : proto.makeCopy();
                RelicStrings rs = CardCrawlGame.languagePack.getRelicStrings(id);
                boolean ok = copy != null && rs != null && rs.NAME != null && !rs.NAME.isEmpty()
                        && !rs.NAME.equals(id) && rs.DESCRIPTIONS != null && rs.DESCRIPTIONS.length > 0
                        && !rs.DESCRIPTIONS[0].isEmpty() && copy.img != null && copy.outlineImg != null
                        && proto.isSeen;
                if (!ok) {
                    bad++;
                    badIds.add(id);
                }
            }
            boolean tiersOk = RelicLibrary.getRelic("Sts2Port:LoomingFruit").tier == AbstractRelic.RelicTier.BOSS
                    && RelicLibrary.getRelic("Sts2Port:VeryHotCocoa").tier == AbstractRelic.RelicTier.BOSS
                    && RelicLibrary.getRelic("Sts2Port:DemonTongue").tier == AbstractRelic.RelicTier.RARE
                    && RelicLibrary.getRelic("Sts2Port:BowlerHat").tier == AbstractRelic.RelicTier.UNCOMMON
                    && RelicLibrary.getRelic("Sts2Port:Bread").tier == AbstractRelic.RelicTier.SHOP;
            check("phase3 all 53 relics valid", seenCount == 53 && bad == 0 && tiersOk,
                    "count=" + seenCount + " bad=" + bad + " tiersOk=" + tiersOk + " " + badIds);
        } catch (Throwable t) {
            check("phase3 all 53 relics valid", false, t.toString());
        }


        // ---- phase 4: all 98 relics (76 ancient BOSS + 20 event SPECIAL + 2 starter) ----
        try {
            String[] phase4Ids = {
                    "Sts2Port:AlchemicalCoffer",
                    "Sts2Port:ArcaneScroll",
                    "Sts2Port:BigMushroom",
                    "Sts2Port:BingBong",
                    "Sts2Port:BloodSoakedRose",
                    "Sts2Port:ChosenCheese",
                    "Sts2Port:CursedPearl",
                    "Sts2Port:DowsingRod",
                    "Sts2Port:FishingRod",
                    "Sts2Port:FragrantMushroom",
                    "Sts2Port:GoldenPearl",
                    "Sts2Port:JewelryBox",
                    "Sts2Port:LargeCapsule",
                    "Sts2Port:LeafyPoultice",
                    "Sts2Port:NeowsSacrifice",
                    "Sts2Port:NeowsTalisman",
                    "Sts2Port:NeowsTorment",
                    "Sts2Port:NutritiousOyster",
                    "Sts2Port:PaelsHorn",
                    "Sts2Port:PhialHolster",
                    "Sts2Port:Pomander",
                    "Sts2Port:PrecariousShears",
                    "Sts2Port:PreciseScissors",
                    "Sts2Port:PreservedFog",
                    "Sts2Port:SereTalon",
                    "Sts2Port:SignetRing",
                    "Sts2Port:SmallCapsule",
                    "Sts2Port:Storybook",
                    "Sts2Port:TanxsWhistle",
                    "Sts2Port:YummyCookie",
                    "Sts2Port:SandCastle",
                    "Sts2Port:NewLeaf",
                    "Sts2Port:BlessedAntler",
                    "Sts2Port:BoomingConch",
                    "Sts2Port:BrilliantScarf",
                    "Sts2Port:Crossbow",
                    "Sts2Port:DiamondDiadem",
                    "Sts2Port:Fiddle",
                    "Sts2Port:IronClub",
                    "Sts2Port:JeweledMask",
                    "Sts2Port:PaelsBlood",
                    "Sts2Port:PaelsFlesh",
                    "Sts2Port:PaelsLegion",
                    "Sts2Port:PaelsTears",
                    "Sts2Port:PollinousCore",
                    "Sts2Port:RadiantPearl",
                    "Sts2Port:RingOfTheDrake",
                    "Sts2Port:InfusedCore",
                    "Sts2Port:Sai",
                    "Sts2Port:SealOfGold",
                    "Sts2Port:SpikedGauntlets",
                    "Sts2Port:DaughterOfTheWind",
                    "Sts2Port:EmberTea",
                    "Sts2Port:BoneTea",
                    "Sts2Port:TeaOfDiscourtesy",
                    "Sts2Port:SwordOfJade",
                    "Sts2Port:SwordOfStone",
                    "Sts2Port:HistoryCourse",
                    "Sts2Port:ToastyMittens",
                    "Sts2Port:WhisperingEarring",
                    "Sts2Port:FakeMerchantsRug",
                    "Sts2Port:FakeVenerableTeaSet",
                    "Sts2Port:LostWisp",
                    "Sts2Port:MrStruggles",
                    "Sts2Port:RoyalPoison",
                    "Sts2Port:WongoCustomerAppreciationBadge",
                    "Sts2Port:WongosMysteryTicket",
                    "Sts2Port:LavaRock",
                    "Sts2Port:LostCoffer",
                    "Sts2Port:GlassEye",
                    "Sts2Port:Kaleidoscope",
                    "Sts2Port:HeftyTablet",
                    "Sts2Port:LeadPaperweight",
                    "Sts2Port:DustyTome",
                    "Sts2Port:PaelsEye",
                    "Sts2Port:PaelsTooth",
                    "Sts2Port:NeowsBones",
                    "Sts2Port:BiiigHug",
                    "Sts2Port:ChoicesParadox",
                    "Sts2Port:DelicateFrond",
                    "Sts2Port:DistinguishedCape",
                    "Sts2Port:FurCoat",
                    "Sts2Port:GoldenCompass",
                    "Sts2Port:LordsParasol",
                    "Sts2Port:MeatCleaver",
                    "Sts2Port:MusicBox",
                    "Sts2Port:PaelsWing",
                    "Sts2Port:PrismaticGem",
                    "Sts2Port:PumpkinCandle",
                    "Sts2Port:ScrollBoxes",
                    "Sts2Port:SilverCrucible",
                    "Sts2Port:StoneHumidifier",
                    "Sts2Port:ThrowingAxe",
                    "Sts2Port:TouchOfOrobas",
                    "Sts2Port:ToyBox",
                    "Sts2Port:WarHammer",
                    "Sts2Port:WingedBoots",
                    "Sts2Port:Byrdpip"
            };
            int total = 0;
            int bad = 0;
            int bossCount = 0;
            int specialCount = 0;
            ArrayList<String> badIds = new ArrayList<>();
            java.util.HashSet<String> uniq = new java.util.HashSet<>();
            for (String id : phase4Ids) {
                if (!uniq.add(id)) {
                    continue;
                }
                total++;
                AbstractRelic proto = RelicLibrary.getRelic(id);
                AbstractRelic copy = proto == null ? null : proto.makeCopy();
                RelicStrings rs = CardCrawlGame.languagePack.getRelicStrings(id);
                boolean ok = copy != null && rs != null && rs.NAME != null && !rs.NAME.isEmpty()
                        && !rs.NAME.equals(id) && rs.DESCRIPTIONS != null && rs.DESCRIPTIONS.length > 0
                        && !rs.DESCRIPTIONS[0].isEmpty() && copy.img != null && copy.outlineImg != null
                        && proto.isSeen;
                if (!ok) {
                    bad++;
                    badIds.add(id);
                }
                if (copy != null) {
                    if (copy.tier == AbstractRelic.RelicTier.BOSS) {
                        bossCount++;
                    } else if (copy.tier == AbstractRelic.RelicTier.SPECIAL) {
                        specialCount++;
                    }
                }
            }
            boolean tiersOk = bossCount == 48 && specialCount == 50
                    && RelicLibrary.getRelic("Sts2Port:AlchemicalCoffer").tier == AbstractRelic.RelicTier.BOSS
                    && RelicLibrary.getRelic("Sts2Port:BigMushroom").tier == AbstractRelic.RelicTier.SPECIAL
                    && RelicLibrary.getRelic("Sts2Port:RingOfTheDrake").tier == AbstractRelic.RelicTier.SPECIAL
                    && RelicLibrary.getRelic("Sts2Port:ArcaneScroll").tier == AbstractRelic.RelicTier.SPECIAL
                    && RelicLibrary.getRelic("Sts2Port:SilverCrucible").tier == AbstractRelic.RelicTier.SPECIAL
                    && RelicLibrary.getRelic("Sts2Port:LavaRock").tier == AbstractRelic.RelicTier.SPECIAL
                    && RelicLibrary.getRelic("Sts2Port:WingedBoots").tier == AbstractRelic.RelicTier.SPECIAL
                    && RelicLibrary.getRelic("Sts2Port:Pomander").tier == AbstractRelic.RelicTier.SPECIAL
                    && RelicLibrary.getRelic("Sts2Port:CursedPearl").tier == AbstractRelic.RelicTier.SPECIAL;
            check("phase4 all 98 relics valid", total == 98 && bad == 0 && tiersOk,
                    "count=" + total + " bad=" + bad + " boss=" + bossCount + " special=" + specialCount
                            + " tiersOk=" + tiersOk + " " + badIds);
        } catch (Throwable t) {
            check("phase4 all 98 relics valid", false, t.toString());
        }

        // ---- phase 4 supporting cards ----
        try {
            String[] p4Cards = {
                    "Sts2Port:Soot", "Sts2Port:Enthralled", "Sts2Port:Greed", "Sts2Port:Folly", "Sts2Port:Guilty",
                    "Sts2Port:Dowsing", "Sts2Port:Abundance", "Sts2Port:Relax", "Sts2Port:Wish",
                    "Sts2Port:Luminesce", "Sts2Port:ByrdSwoop", "Sts2Port:NeowsFury",
                    "Sts2Port:BrightestFlame", "Sts2Port:Whistle"
            };
            int bad = 0;
            ArrayList<String> badIds = new ArrayList<>();
            for (String id : p4Cards) {
                AbstractCard proto = CardLibrary.getCard(id);
                AbstractCard c = proto == null ? null : proto.makeCopy();
                CardStrings cs = CardCrawlGame.languagePack.getCardStrings(id);
                boolean ok = c != null && cs != null && cs.NAME != null && !cs.NAME.isEmpty()
                        && !cs.NAME.equals(id) && cs.DESCRIPTION != null && !cs.DESCRIPTION.isEmpty()
                        && c.portrait != null && !descText(c).contains("DESC_ERR");
                if (ok) {
                    try {
                        c.upgrade();
                    } catch (Throwable t) {
                        ok = false;
                    }
                }
                if (!ok) {
                    bad++;
                    badIds.add(id);
                }
            }
            check("phase4 all 14 cards valid", bad == 0, "bad=" + bad + " " + badIds);
        } catch (Throwable t) {
            check("phase4 all 14 cards valid", false, t.toString());
        }

        // ---- potion Ambergris + Stunned power ----
        try {
            chiya.sts2port.potion.AmbergrisPotion pot = new chiya.sts2port.potion.AmbergrisPotion();
            boolean ok = pot.name != null && !pot.name.isEmpty() && !pot.name.equals(pot.ID)
                    && pot.description != null && !pot.description.isEmpty() && pot.getPotency(0) == 50;
            check("potion Ambergris", ok, "name=" + pot.name + " desc=" + pot.description + " potency=" + pot.getPotency(0));
            PowerStrings st = CardCrawlGame.languagePack.getPowerStrings("Sts2Port:Stunned");
            check("power Stunned", st != null && st.NAME != null && !st.NAME.isEmpty()
                    && st.DESCRIPTIONS != null && st.DESCRIPTIONS.length > 0, "name=" + (st == null ? null : st.NAME));
        } catch (Throwable t) {
            check("potion Ambergris", false, t.toString());
        }

        // ---- phase 4 ancient cards use AncientCard ----
        try {
            String[] ancientIds = {"Sts2Port:NeowsFury", "Sts2Port:Whistle", "Sts2Port:BrightestFlame",
                    "Sts2Port:Wish", "Sts2Port:Abundance", "Sts2Port:Relax"};
            int bad = 0;
            StringBuilder artInfo = new StringBuilder();
            for (String id : ancientIds) {
                AbstractCard c = CardLibrary.getCard(id);
                boolean fullArt = c != null && c.portrait != null && c.portrait.packedHeight >= 400;
                if (!(c instanceof chiya.sts2port.card.AncientCard) || !fullArt) {
                    bad++;
                }
                artInfo.append(id.substring(id.indexOf(':') + 1)).append("=")
                        .append(c == null || c.portrait == null ? "null"
                                : (c.portrait.packedWidth + "x" + c.portrait.packedHeight)).append(" ");
            }
            check("phase4 ancient cards use AncientCard", bad == 0, "bad=" + bad + " " + artInfo);
        } catch (Throwable t) {
            check("phase4 ancient cards use AncientCard", false, t.toString());
        }

        // ---- neow sts2 relic options ----
        try {
            ArrayList<chiya.sts2port.neow.Sts2NeowRelicReward> rewards = chiya.sts2port.neow.Sts2NeowOptions.roll();
            boolean ok = rewards.size() == 3;
            StringBuilder sb = new StringBuilder();
            for (chiya.sts2port.neow.Sts2NeowRelicReward rw : rewards) {
                String id = rw.getRelicId();
                AbstractRelic proto = RelicLibrary.getRelic(id);
                String label = rw.optionLabel;
                if (proto == null || proto.tier != AbstractRelic.RelicTier.SPECIAL
                        || label == null || !label.startsWith("#y") || label.contains("[color=")
                        || label.indexOf(' ') < 0) {
                    ok = false;
                }
                sb.append(id).append("[").append(label == null ? "null"
                        : label.substring(0, Math.min(10, label.length()))).append("] ");
            }
            check("neow sts2 relic options", ok, sb.toString());
        } catch (Throwable t) {
            check("neow sts2 relic options", false, t.toString());
        }

        // ---- ancient relic act restriction ----
        try {
            boolean ok = chiya.sts2port.relic.AncientRelicActs.isAncient("Sts2Port:AlchemicalCoffer")
                    && chiya.sts2port.relic.AncientRelicActs.isAllowed("Sts2Port:AlchemicalCoffer", 1)
                    && !chiya.sts2port.relic.AncientRelicActs.isAllowed("Sts2Port:AlchemicalCoffer", 2)
                    && chiya.sts2port.relic.AncientRelicActs.isAncient("Sts2Port:VeryHotCocoa")
                    && chiya.sts2port.relic.AncientRelicActs.isAllowed("Sts2Port:VeryHotCocoa", 1)
                    && !chiya.sts2port.relic.AncientRelicActs.isAllowed("Sts2Port:VeryHotCocoa", 2)
                    && chiya.sts2port.relic.AncientRelicActs.isAncient("Sts2Port:LoomingFruit")
                    && !chiya.sts2port.relic.AncientRelicActs.isAllowed("Sts2Port:LoomingFruit", 1)
                    && chiya.sts2port.relic.AncientRelicActs.isAllowed("Sts2Port:LoomingFruit", 2)
                    && chiya.sts2port.relic.AncientRelicActs.isAncient("Sts2Port:DustyTome")
                    && chiya.sts2port.relic.AncientRelicActs.isAllowed("Sts2Port:DustyTome", 1)
                    && chiya.sts2port.relic.AncientRelicActs.isAllowed("Sts2Port:DustyTome", 2)
                    && chiya.sts2port.relic.AncientRelicActs.isAllowed("Sts2Port:DustyTome", 3)
                    && !chiya.sts2port.relic.AncientRelicActs.isAncient("Sts2Port:WhiteStar")
                    && chiya.sts2port.relic.AncientRelicActs.isAllowed("Sts2Port:WhiteStar", 1)
                    && chiya.sts2port.relic.AncientRelicActs.isAllowed("Sts2Port:WhiteStar", 2)
                    && chiya.sts2port.relic.AncientRelicActs.START_ONLY.size() == 28
                    && chiya.sts2port.relic.AncientRelicActs.isAncient("Sts2Port:ArcaneScroll")
                    && chiya.sts2port.relic.AncientRelicActs.isStartOnly("Sts2Port:ArcaneScroll")
                    && !chiya.sts2port.relic.AncientRelicActs.isAllowed("Sts2Port:ArcaneScroll", 1)
                    && !chiya.sts2port.relic.AncientRelicActs.isAllowed("Sts2Port:ArcaneScroll", 2)
                    && !chiya.sts2port.relic.AncientRelicActs.isAllowed("Sts2Port:ArcaneScroll", 3);
            // cross-mod: CardEnchant ancient relics restricted too
            ok = ok && chiya.sts2port.relic.AncientRelicActs.isAncientAny("CardEnchant:Glitter")
                    && !chiya.sts2port.relic.AncientRelicActs.isAllowedAny("CardEnchant:Glitter", 1)
                    && chiya.sts2port.relic.AncientRelicActs.isAllowedAny("CardEnchant:Glitter", 2)
                    && chiya.sts2port.relic.AncientRelicActs.isAllowedAny("CardEnchant:ElectricShrymp", 1)
                    && !chiya.sts2port.relic.AncientRelicActs.isAllowedAny("CardEnchant:ElectricShrymp", 2)
                    && chiya.sts2port.relic.AncientRelicActs.isAncientAny("CardEnchant:SilkenTress")
                    && !chiya.sts2port.relic.AncientRelicActs.isAllowedAny("CardEnchant:SilkenTress", 1)
                    && !chiya.sts2port.relic.AncientRelicActs.isAllowedAny("CardEnchant:SilkenTress", 2);
            check("ancient relic act restriction", ok,
                    "coffer=" + chiya.sts2port.relic.AncientRelicActs.isAllowed("Sts2Port:AlchemicalCoffer", 1)
                            + "/" + chiya.sts2port.relic.AncientRelicActs.isAllowed("Sts2Port:AlchemicalCoffer", 2)
                            + " fruit=" + chiya.sts2port.relic.AncientRelicActs.isAllowed("Sts2Port:LoomingFruit", 1)
                            + "/" + chiya.sts2port.relic.AncientRelicActs.isAllowed("Sts2Port:LoomingFruit", 2)
                            + " tome=" + chiya.sts2port.relic.AncientRelicActs.isAllowed("Sts2Port:DustyTome", 1)
                            + "/" + chiya.sts2port.relic.AncientRelicActs.isAllowed("Sts2Port:DustyTome", 2)
                            + " glitterAny=" + chiya.sts2port.relic.AncientRelicActs.isAllowedAny("CardEnchant:Glitter", 1)
                            + "/" + chiya.sts2port.relic.AncientRelicActs.isAllowedAny("CardEnchant:Glitter", 2)
                            + " startOnly=" + chiya.sts2port.relic.AncientRelicActs.START_ONLY.size()
                            + " arcane1/2=" + chiya.sts2port.relic.AncientRelicActs.isAllowed("Sts2Port:ArcaneScroll", 1)
                            + "/" + chiya.sts2port.relic.AncientRelicActs.isAllowed("Sts2Port:ArcaneScroll", 2));
        } catch (Throwable t) {
            check("ancient relic act restriction", false, t.toString());
        }

        // ---- white star reward persistence patches ----
        try {
            boolean patches = true;
            try {
                Class.forName("chiya.sts2port.Sts2PortPatches$WhiteStarSavePatch");
                Class.forName("chiya.sts2port.Sts2PortPatches$WhiteStarLoadPatch");
            } catch (Throwable t) {
                patches = false;
            }
            java.lang.reflect.Method m = chiya.sts2port.Sts2PortPatches.class.getDeclaredMethod(
                    "deserializeRewardCards", String.class);
            m.setAccessible(true);
            Object r = m.invoke(null, "Sts2Port:AshenStrike|1;Strike_R|0");
            int n = (r instanceof java.util.List) ? ((java.util.List<?>) r).size() : -1;
            boolean upgraded = false;
            if (r instanceof java.util.List && !((java.util.List<?>) r).isEmpty()) {
                Object c0 = ((java.util.List<?>) r).get(0);
                if (c0 instanceof com.megacrit.cardcrawl.cards.AbstractCard) {
                    upgraded = ((com.megacrit.cardcrawl.cards.AbstractCard) c0).upgraded;
                }
            }
            check("white star reward save/load", patches && n == 2 && upgraded,
                    "patches=" + patches + " cards=" + n + " upgraded=" + upgraded);
        } catch (Throwable t) {
            check("white star reward save/load", false, t.toString());
        }

        // ---- temp focus cards reference FocusPower ----
        try {
            boolean ok = classReferences(chiya.sts2port.card.FocusedStrikeCard.class, "powers/FocusPower")
                    && classReferences(chiya.sts2port.card.HotfixCard.class, "powers/FocusPower")
                    && classReferences(chiya.sts2port.card.SynchronizeCard.class, "powers/FocusPower")
                    && classReferences(chiya.sts2port.card.SetupStrikeCard.class, "powers/StrengthPower")
                    && classReferences(chiya.sts2port.card.AnticipateCard.class, "powers/DexterityPower")
                    && classReferences(chiya.sts2port.relic.HelicalDartRelic.class, "powers/DexterityPower")
                    && classReferences(chiya.sts2port.relic.ReptileTrinketRelic.class, "powers/StrengthPower");
            check("temp stat cards apply positive powers", ok,
                    "focus=" + classReferences(chiya.sts2port.card.FocusedStrikeCard.class, "powers/FocusPower")
                            + "/" + classReferences(chiya.sts2port.card.HotfixCard.class, "powers/FocusPower")
                            + "/" + classReferences(chiya.sts2port.card.SynchronizeCard.class, "powers/FocusPower"));
        } catch (Throwable t) {
            check("temp stat cards apply positive powers", false, t.toString());
        }

        // ---- stampede and speedster magic numbers ----
        try {
            AbstractCard st = CardLibrary.getCard("Sts2Port:Stampede").makeCopy();
            AbstractCard sp = CardLibrary.getCard("Sts2Port:Speedster").makeCopy();
            boolean ok = st.magicNumber == 1 && st.baseMagicNumber == 1
                    && st.rawDescription.contains("!M!")
                    && sp.magicNumber == 2 && sp.baseMagicNumber == 2
                    && sp.rawDescription.contains("!M!");
            check("stampede and speedster magic numbers", ok,
                    "stampede m=" + st.magicNumber + " desc=" + descText(st)
                            + " speedster m=" + sp.magicNumber + " desc=" + descText(sp));
        } catch (Throwable t) {
            check("stampede and speedster magic numbers", false, t.toString());
        }

        // ---- potion ----
        try {
            chiya.sts2port.potion.PotionShapedRockPotion pot = new chiya.sts2port.potion.PotionShapedRockPotion();
            boolean ok = pot.name != null && !pot.name.isEmpty() && !pot.name.equals(pot.ID)
                    && pot.description != null && !pot.description.isEmpty() && pot.getPotency(0) == 15
                    && pot.targetRequired && pot.isThrown;
            check("potion PotionShapedRock", ok, "name=" + pot.name + " desc=" + pot.description
                    + " potency=" + pot.getPotency(0));
        } catch (Throwable t) {
            check("potion PotionShapedRock", false, t.toString());
        }

        // ---- powers ----
        try {
            PowerStrings ps1 = CardCrawlGame.languagePack.getPowerStrings(PlatingPower.POWER_ID);
            PowerStrings ps2 = CardCrawlGame.languagePack.getPowerStrings(AggressionPower.POWER_ID);
            PowerStrings ps3 = CardCrawlGame.languagePack.getPowerStrings(ViciousPower.POWER_ID);
            PlatingPower pp = new PlatingPower(null, 4);
            AggressionPower ap = new AggressionPower(null, 1);
            ViciousPower vp = new ViciousPower(null, 1);
            boolean ok = ps1 != null && "覆甲".equals(ps1.NAME) && ps2 != null && "好勇斗狠".equals(ps2.NAME)
                    && ps3 != null && "凶恶".equals(ps3.NAME)
                    && pp.region48 != null && pp.region128 != null && pp.description.contains("4")
                    && ap.region48 != null && ap.region128 != null && ap.description != null && !ap.description.isEmpty()
                    && vp.region48 != null && vp.region128 != null && vp.description.contains("1");
            check("powers", ok, "plating=" + pp.name + "/" + pp.description + " aggression=" + ap.name
                    + "/" + ap.description + " vicious=" + vp.name + "/" + vp.description);
        } catch (Throwable t) {
            check("powers", false, t.toString());
        }

        // ---- all new powers: strings + icons ----
        try {
            String[] powerClasses = {
                    "ColossusPower", "CrimsonMantlePower", "CrueltyPower", "HellraiserPower", "InfernoPower",
                    "JugglingPower", "OneTwoPunchPower", "PyrePower", "StampedePower", "UnmovablePower",
                    "FreeAttackPower", "AccelerantPower", "CorrosiveWavePower", "FanOfKnivesPower",
                    "MasterPlannerPower", "PhantomBladesPower", "SerpentFormPower", "ShadowmeldPower",
                    "SpeedsterPower", "StranglePower", "TheHuntPower", "TrackingPower", "FreeSkillPower",
                    "FreePowerPower", "ConsumingShadowPower", "CoolantPower", "FeralPower", "TempFocusPower",
                    "HailstormPower", "IterationPower", "LightningRodPower", "SignalBoostPower", "SmokestackPower",
                    "SpinnerPower", "SubroutinePower", "ThunderPower", "TrashToTreasurePower", "AutomationPower",
                    "CalamityPower", "EntropyPower", "FastenPower", "NostalgiaPower", "PrepTimePower",
                    "RollingBoulderPower", "StratagemPower", "TheGambitPower", "VigorPower", "NextTurnReturnPower"
            };
            int bad = 0;
            ArrayList<String> badList = new ArrayList<>();
            for (String pc : powerClasses) {
                try {
                    Class<?> clz = Class.forName("chiya.sts2port.power." + pc);
                    Constructor<?> ctor = clz.getConstructor(com.megacrit.cardcrawl.core.AbstractCreature.class, int.class);
                    AbstractPower pw = (AbstractPower) ctor.newInstance(null, 1);
                    String pid = pw.ID;
                    PowerStrings pstr = CardCrawlGame.languagePack.getPowerStrings(pid);
                    boolean ok = pstr != null && pstr.NAME != null && !pstr.NAME.isEmpty()
                            && pstr.DESCRIPTIONS != null && pstr.DESCRIPTIONS.length > 0
                            && pw.region48 != null && pw.region128 != null
                            && pw.description != null && !pw.description.isEmpty();
                    if (!ok) {
                        bad++;
                        badList.add(pc + ":" + pid);
                    }
                } catch (Throwable t) {
                    bad++;
                    badList.add(pc + "(" + t + ")");
                }
            }
            check("all 48 new powers", bad == 0, "bad=" + bad + " " + badList);
        } catch (Throwable t) {
            check("all 48 new powers", false, t.toString());
        }

        // ---- orb ----
        try {
            com.megacrit.cardcrawl.orbs.AbstractOrb orb = new chiya.sts2port.orbs.GlassOrb();
            boolean ok = orb.name != null && !orb.name.isEmpty() && orb.description != null && !orb.description.isEmpty()
                    && orb.passiveAmount == 4 && orb.evokeAmount == 8;
            check("glass orb", ok, "name=" + orb.name + " passive=" + orb.passiveAmount + " evoke=" + orb.evokeAmount
                    + " desc=" + orb.description);
        } catch (Throwable t) {
            check("glass orb", false, t.toString());
        }

        // ---- ModTheSpire.json ----
        try {
            java.io.File jarFile = null;
            try {
                jarFile = new java.io.File(chiya.sts2port.Sts2PortMod.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            } catch (Throwable ignored) {
            }
            if (jarFile == null || !jarFile.isFile()) {
                jarFile = new java.io.File("mods/Sts2Port.jar");
            }
            java.util.zip.ZipFile zf = new java.util.zip.ZipFile(jarFile);
            java.util.zip.ZipEntry ze = zf.getEntry("ModTheSpire.json");
            String json = "";
            if (ze != null) {
                java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
                java.io.InputStream in = zf.getInputStream(ze);
                byte[] buf = new byte[4096];
                int n;
                while ((n = in.read(buf)) > 0) {
                    bos.write(buf, 0, n);
                }
                in.close();
                json = new String(bos.toByteArray(), "UTF-8");
            }
            zf.close();
            check("ModTheSpire.json 0.4.16", json.contains("\"version\": \"0.4.16\"") && json.contains("\"modid\": \"Sts2Port\""),
                    "jar=" + jarFile.getName() + " len=" + json.length());
        } catch (Throwable t) {
            check("ModTheSpire.json 0.4.16", false, t.toString());
        }

        try {
            boolean ok = com.megacrit.cardcrawl.unlock.UnlockTracker.isCardSeen("Sts2Port:AshenStrike")
                    && CardLibrary.getCard("Sts2Port:AshenStrike").isSeen
                    && com.megacrit.cardcrawl.unlock.UnlockTracker.isCardSeen("Sts2Port:GiantRock")
                    && CardLibrary.getCard("Sts2Port:GiantRock").isSeen
                    && com.megacrit.cardcrawl.unlock.UnlockTracker.isCardSeen("Sts2Port:Brand")
                    && CardLibrary.getCard("Sts2Port:Brand").isSeen
                    && com.megacrit.cardcrawl.unlock.UnlockTracker.isCardSeen("Sts2Port:Volley")
                    && CardLibrary.getCard("Sts2Port:Volley").isSeen
                    && com.megacrit.cardcrawl.unlock.UnlockTracker.isRelicSeen("Sts2Port:Gorget")
                    && RelicLibrary.getRelic("Sts2Port:Gorget").isSeen
                    && com.megacrit.cardcrawl.unlock.UnlockTracker.isRelicSeen("Sts2Port:TinyMailbox")
                    && RelicLibrary.getRelic("Sts2Port:TinyMailbox").isSeen;
            check("all custom cards/relics marked seen", ok, "ashen=" + CardLibrary.getCard("Sts2Port:AshenStrike").isSeen
                    + " brand=" + CardLibrary.getCard("Sts2Port:Brand").isSeen
                    + " volley=" + CardLibrary.getCard("Sts2Port:Volley").isSeen
                    + " gorget=" + RelicLibrary.getRelic("Sts2Port:Gorget").isSeen
                    + " mailbox=" + RelicLibrary.getRelic("Sts2Port:TinyMailbox").isSeen);
        } catch (Throwable t) {
            check("all custom cards/relics marked seen", false, t.toString());
        }

        try {
            com.megacrit.cardcrawl.rewards.RewardItem oldR = com.megacrit.cardcrawl.dungeons.AbstractDungeon.cardRewardScreen.rItem;
            ArrayList<com.megacrit.cardcrawl.rewards.RewardItem> oldRewards = new ArrayList<>(com.megacrit.cardcrawl.dungeons.AbstractDungeon.combatRewardScreen.rewards);
            int before = chiya.sts2port.ui.PaelsWingSacrificeButton.sacrificeTriggers;
            boolean removedProbe = false;
            boolean keptDummy = false;
            boolean inactiveAfter = false;
            int after;
            try {
                com.megacrit.cardcrawl.rewards.RewardItem probe = new com.megacrit.cardcrawl.rewards.RewardItem(null, com.megacrit.cardcrawl.rewards.RewardItem.RewardType.EMERALD_KEY);
                com.megacrit.cardcrawl.rewards.RewardItem keep = new com.megacrit.cardcrawl.rewards.RewardItem(null, com.megacrit.cardcrawl.rewards.RewardItem.RewardType.EMERALD_KEY);
                com.megacrit.cardcrawl.dungeons.AbstractDungeon.combatRewardScreen.rewards.clear();
                com.megacrit.cardcrawl.dungeons.AbstractDungeon.combatRewardScreen.rewards.add(probe);
                com.megacrit.cardcrawl.dungeons.AbstractDungeon.combatRewardScreen.rewards.add(keep);
                com.megacrit.cardcrawl.dungeons.AbstractDungeon.cardRewardScreen.rItem = probe;
                chiya.sts2port.ui.PaelsWingSacrificeButton.sacrificeCurrentReward(false);
                removedProbe = !com.megacrit.cardcrawl.dungeons.AbstractDungeon.combatRewardScreen.rewards.contains(probe);
                keptDummy = com.megacrit.cardcrawl.dungeons.AbstractDungeon.combatRewardScreen.rewards.contains(keep);
                inactiveAfter = !chiya.sts2port.ui.PaelsWingSacrificeButton.isActive();
                after = chiya.sts2port.ui.PaelsWingSacrificeButton.sacrificeTriggers;
            } finally {
                com.megacrit.cardcrawl.dungeons.AbstractDungeon.combatRewardScreen.rewards.clear();
                com.megacrit.cardcrawl.dungeons.AbstractDungeon.combatRewardScreen.rewards.addAll(oldRewards);
                com.megacrit.cardcrawl.dungeons.AbstractDungeon.cardRewardScreen.rItem = oldR;
            }
            check("paels wing sacrifice button",
                    removedProbe && keptDummy && inactiveAfter && after == before + 1,
                    "removed=" + removedProbe + " keptOther=" + keptDummy + " inactive=" + inactiveAfter
                            + " triggers=" + (after - before));
        } catch (Throwable t) {
            check("paels wing sacrifice button", false, t.toString());
        }

        LOG.info("DIAG DONE");
    }
}
