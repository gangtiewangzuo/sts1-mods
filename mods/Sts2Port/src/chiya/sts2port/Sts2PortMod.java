package chiya.sts2port;

import basemod.BaseMod;
import basemod.helpers.RelicType;
import basemod.interfaces.EditCardsSubscriber;
import basemod.interfaces.EditRelicsSubscriber;
import basemod.interfaces.EditStringsSubscriber;
import basemod.interfaces.OnStartBattleSubscriber;
import basemod.interfaces.PostInitializeSubscriber;
import basemod.interfaces.PostPotionUseSubscriber;
import basemod.interfaces.PotionGetSubscriber;
import chiya.sts2port.card.*;
import chiya.sts2port.potion.AmbergrisPotion;
import chiya.sts2port.potion.PotionShapedRockPotion;
import chiya.sts2port.power.*;
import chiya.sts2port.relic.*;
import com.badlogic.gdx.graphics.Color;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.helpers.RelicLibrary;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.localization.OrbStrings;
import com.megacrit.cardcrawl.localization.PotionStrings;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.localization.RelicStrings;
import com.megacrit.cardcrawl.potions.AbstractPotion;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.unlock.UnlockTracker;

@SpireInitializer
public class Sts2PortMod implements EditCardsSubscriber, EditRelicsSubscriber, EditStringsSubscriber,
        OnStartBattleSubscriber, PostInitializeSubscriber, PotionGetSubscriber, PostPotionUseSubscriber {
    public static final String MOD_ID = "Sts2Port";
    public static final String PREFIX = MOD_ID + ":";

    public Sts2PortMod() {
        BaseMod.subscribe(this);
    }

    public static void initialize() {
        new Sts2PortMod();
    }

    @Override
    public void receiveEditStrings() {
        String lang = (Settings.language != null && Settings.language.name().startsWith("ZH")) ? "zhs" : "eng";
        BaseMod.loadCustomStringsFile(CardStrings.class, "localization/Sts2Port-cards-" + lang + ".json");
        BaseMod.loadCustomStringsFile(RelicStrings.class, "localization/Sts2Port-relics-" + lang + ".json");
        BaseMod.loadCustomStringsFile(PowerStrings.class, "localization/Sts2Port-powers-" + lang + ".json");
        BaseMod.loadCustomStringsFile(OrbStrings.class, "localization/Sts2Port-orbs-" + lang + ".json");
        BaseMod.loadCustomStringsFile(PotionStrings.class, "localization/Sts2Port-potions-" + lang + ".json");
    }

    @Override
    public void receiveEditCards() {
        BaseMod.addCard(new AshenStrikeCard());
        BaseMod.addCard(new BloodWallCard());
        BaseMod.addCard(new BreakthroughCard());
        BaseMod.addCard(new BullyCard());
        BaseMod.addCard(new CinderCard());
        BaseMod.addCard(new MoltenFistCard());
        BaseMod.addCard(new DrumOfBattleCard());
        BaseMod.addCard(new EvilEyeCard());
        BaseMod.addCard(new TauntCard());
        BaseMod.addCard(new AggressionCard());
        BaseMod.addCard(new StoneArmorCard());
        BaseMod.addCard(new ViciousCard());
        BaseMod.addCard(new PrimalForceCard());
        BaseMod.addCard(new SetupStrikeCard());
        BaseMod.addCard(new GiantRockCard());
        BaseMod.addCard(new BrandCard());
        BaseMod.addCard(new CascadeCard());
        BaseMod.addCard(new ColossusCard());
        BaseMod.addCard(new ConflagrationCard());
        BaseMod.addCard(new CrimsonMantleCard());
        BaseMod.addCard(new CrueltyCard());
        BaseMod.addCard(new DismantleCard());
        BaseMod.addCard(new DominateCard());
        BaseMod.addCard(new ExpectAFightCard());
        BaseMod.addCard(new FightMeCard());
        BaseMod.addCard(new ForgottenRitualCard());
        BaseMod.addCard(new HellraiserCard());
        BaseMod.addCard(new HowlFromBeyondCard());
        BaseMod.addCard(new InfernoCard());
        BaseMod.addCard(new JugglingCard());
        BaseMod.addCard(new MangleCard());
        BaseMod.addCard(new MidnightCard());
        BaseMod.addCard(new NotYetCard());
        BaseMod.addCard(new OneTwoPunchCard());
        BaseMod.addCard(new PactsEndCard());
        BaseMod.addCard(new PillageCard());
        BaseMod.addCard(new PyreCard());
        BaseMod.addCard(new SpiteCard());
        BaseMod.addCard(new StampedeCard());
        BaseMod.addCard(new StokeCard());
        BaseMod.addCard(new StompCard());
        BaseMod.addCard(new TearAsunderCard());
        BaseMod.addCard(new ThrashCard());
        BaseMod.addCard(new TrembleCard());
        BaseMod.addCard(new UnmovableCard());
        BaseMod.addCard(new UnrelentingCard());
        BaseMod.addCard(new AbrasiveCard());
        BaseMod.addCard(new AccelerantCard());
        BaseMod.addCard(new AnticipateCard());
        BaseMod.addCard(new AssassinateCard());
        BaseMod.addCard(new BubbleBubbleCard());
        BaseMod.addCard(new CorrosiveWaveCard());
        BaseMod.addCard(new EchoingSlashCard());
        BaseMod.addCard(new ExposeCard());
        BaseMod.addCard(new FanOfKnivesCard());
        BaseMod.addCard(new FlickFlackCard());
        BaseMod.addCard(new SidestepCard());
        BaseMod.addCard(new HandTrickCard());
        BaseMod.addCard(new HazeCard());
        BaseMod.addCard(new HiddenDaggersCard());
        BaseMod.addCard(new KnifeTrapCard());
        BaseMod.addCard(new LeadingStrikeCard());
        BaseMod.addCard(new MasterPlannerCard());
        BaseMod.addCard(new MementoMoriCard());
        BaseMod.addCard(new MirageCard());
        BaseMod.addCard(new MurderCard());
        BaseMod.addCard(new OutbreakCard());
        BaseMod.addCard(new PhantomBladesCard());
        BaseMod.addCard(new PinpointCard());
        BaseMod.addCard(new PounceCard());
        BaseMod.addCard(new PreciseCutCard());
        BaseMod.addCard(new RicochetCard());
        BaseMod.addCard(new SerpentFormCard());
        BaseMod.addCard(new ShadowStepCard());
        BaseMod.addCard(new ShadowmeldCard());
        BaseMod.addCard(new SnakebiteCard());
        BaseMod.addCard(new SpeedsterCard());
        BaseMod.addCard(new StrangleCard());
        BaseMod.addCard(new TheHuntCard());
        BaseMod.addCard(new TrackingCard());
        BaseMod.addCard(new UntouchableCard());
        BaseMod.addCard(new UpMySleeveCard());
        BaseMod.addCard(new AdaptiveStrikeCard());
        BaseMod.addCard(new BoostAwayCard());
        BaseMod.addCard(new BulkUpCard());
        BaseMod.addCard(new CompactCard());
        BaseMod.addCard(new ConsumingShadowCard());
        BaseMod.addCard(new CoolantCard());
        BaseMod.addCard(new FeralCard());
        BaseMod.addCard(new FightThroughCard());
        BaseMod.addCard(new FlakCannonCard());
        BaseMod.addCard(new FocusedStrikeCard());
        BaseMod.addCard(new GlassworkCard());
        BaseMod.addCard(new GunkUpCard());
        BaseMod.addCard(new HailstormCard());
        BaseMod.addCard(new HelixDrillCard());
        BaseMod.addCard(new HotfixCard());
        BaseMod.addCard(new IceLanceCard());
        BaseMod.addCard(new IterationCard());
        BaseMod.addCard(new LightningRodCard());
        BaseMod.addCard(new ModdedCard());
        BaseMod.addCard(new MomentumStrikeCard());
        BaseMod.addCard(new NullCard());
        BaseMod.addCard(new RefractCard());
        BaseMod.addCard(new RocketPunchCard());
        BaseMod.addCard(new ScavengeCard());
        BaseMod.addCard(new ShadowShieldCard());
        BaseMod.addCard(new ShatterCard());
        BaseMod.addCard(new SignalBoostCard());
        BaseMod.addCard(new SmokestackCard());
        BaseMod.addCard(new SpinnerCard());
        BaseMod.addCard(new SubroutineCard());
        BaseMod.addCard(new SupercriticalCard());
        BaseMod.addCard(new SynchronizeCard());
        BaseMod.addCard(new SynthesisCard());
        BaseMod.addCard(new TeslaCoilCard());
        BaseMod.addCard(new ThunderCard());
        BaseMod.addCard(new TrashToTreasureCard());
        BaseMod.addCard(new UproarCard());
        BaseMod.addCard(new VoltaicCard());
        BaseMod.addCard(new AnointedCard());
        BaseMod.addCard(new AutomationCard());
        BaseMod.addCard(new BeatDownCard());
        BaseMod.addCard(new BolasCard());
        BaseMod.addCard(new CalamityCard());
        BaseMod.addCard(new CatastropheCard());
        BaseMod.addCard(new EntropyCard());
        BaseMod.addCard(new EternalArmorCard());
        BaseMod.addCard(new FastenCard());
        BaseMod.addCard(new FisticuffsCard());
        BaseMod.addCard(new GoldAxeCard());
        BaseMod.addCard(new HiddenGemCard());
        BaseMod.addCard(new JackpotCard());
        BaseMod.addCard(new NostalgiaCard());
        BaseMod.addCard(new OmnisliceCard());
        BaseMod.addCard(new PrepTimeCard());
        BaseMod.addCard(new ProductionCard());
        BaseMod.addCard(new ProlongCard());
        BaseMod.addCard(new ProwessCard());
        BaseMod.addCard(new RendCard());
        BaseMod.addCard(new RestlessnessCard());
        BaseMod.addCard(new RollingBoulderCard());
        BaseMod.addCard(new SalvoCard());
        BaseMod.addCard(new ScrawlCard());
        BaseMod.addCard(new SeekerStrikeCard());
        BaseMod.addCard(new SplashCard());
        BaseMod.addCard(new StratagemCard());
        BaseMod.addCard(new TheGambitCard());
        BaseMod.addCard(new ThrummingHatchetCard());
        BaseMod.addCard(new UltimateDefendCard());
        BaseMod.addCard(new UltimateStrikeCard());
        BaseMod.addCard(new VolleyCard());
        BaseMod.addCard(new FuelCard());
        BaseMod.addCard(new SootCard());
        BaseMod.addCard(new EnthralledCard());
        BaseMod.addCard(new GreedCard());
        BaseMod.addCard(new FollyCard());
        BaseMod.addCard(new GuiltyCard());
        BaseMod.addCard(new DowsingCard());
        BaseMod.addCard(new AbundanceCard());
        BaseMod.addCard(new RelaxCard());
        BaseMod.addCard(new WishCard());
        BaseMod.addCard(new LuminesceCard());
        BaseMod.addCard(new ByrdSwoopCard());
        BaseMod.addCard(new NeowsFuryCard());
        BaseMod.addCard(new BrightestFlameCard());
        BaseMod.addCard(new WhistleCard());
    }

    @Override
    public void receiveEditRelics() {
        BaseMod.addRelic(new GorgetRelic(), RelicType.SHARED);
        BaseMod.addRelic(new FestivePopperRelic(), RelicType.SHARED);
        BaseMod.addRelic(new PendulumRelic(), RelicType.SHARED);
        BaseMod.addRelic(new TuningForkRelic(), RelicType.SHARED);
        BaseMod.addRelic(new TinyMailboxRelic(), RelicType.SHARED);
        BaseMod.addRelic(new AmethystAubergineRelic(), RelicType.SHARED);
        BaseMod.addRelic(new BeatingRemnantRelic(), RelicType.SHARED);
        BaseMod.addRelic(new BellowsRelic(), RelicType.SHARED);
        BaseMod.addRelic(new BeltBuckleRelic(), RelicType.SHARED);
        BaseMod.addRelic(new BookOfFiveRingsRelic(), RelicType.SHARED);
        BaseMod.addRelic(new BowlerHatRelic(), RelicType.SHARED);
        BaseMod.addRelic(new BreadRelic(), RelicType.SHARED);
        BaseMod.addRelic(new BurningSticksRelic(), RelicType.SHARED);
        BaseMod.addRelic(new CandelabraRelic(), RelicType.SHARED);
        BaseMod.addRelic(new ChandelierRelic(), RelicType.SHARED);
        BaseMod.addRelic(new DingyRugRelic(), RelicType.SHARED);
        BaseMod.addRelic(new DragonFruitRelic(), RelicType.SHARED);
        BaseMod.addRelic(new GamePieceRelic(), RelicType.SHARED);
        BaseMod.addRelic(new GhostSeedRelic(), RelicType.SHARED);
        BaseMod.addRelic(new IntimidatingHelmetRelic(), RelicType.SHARED);
        BaseMod.addRelic(new JossPaperRelic(), RelicType.SHARED);
        BaseMod.addRelic(new KusarigamaRelic(), RelicType.SHARED);
        BaseMod.addRelic(new LastingCandyRelic(), RelicType.SHARED);
        BaseMod.addRelic(new LavaLampRelic(), RelicType.SHARED);
        BaseMod.addRelic(new LoomingFruitRelic(), RelicType.SHARED);
        BaseMod.addRelic(new LuckyFyshRelic(), RelicType.SHARED);
        BaseMod.addRelic(new MiniatureCannonRelic(), RelicType.SHARED);
        BaseMod.addRelic(new MiniatureTentRelic(), RelicType.SHARED);
        BaseMod.addRelic(new MysticLighterRelic(), RelicType.SHARED);
        BaseMod.addRelic(new ParryingShieldRelic(), RelicType.SHARED);
        BaseMod.addRelic(new PermafrostRelic(), RelicType.SHARED);
        BaseMod.addRelic(new PetrifiedToadRelic(), RelicType.SHARED);
        BaseMod.addRelic(new PlanisphereRelic(), RelicType.SHARED);
        BaseMod.addRelic(new RainbowRingRelic(), RelicType.SHARED);
        BaseMod.addRelic(new RazorToothRelic(), RelicType.SHARED);
        BaseMod.addRelic(new ReptileTrinketRelic(), RelicType.SHARED);
        BaseMod.addRelic(new RingingTriangleRelic(), RelicType.SHARED);
        BaseMod.addRelic(new RippleBasinRelic(), RelicType.SHARED);
        BaseMod.addRelic(new ScreamingFlagonRelic(), RelicType.SHARED);
        BaseMod.addRelic(new SparklingRougeRelic(), RelicType.SHARED);
        BaseMod.addRelic(new StoneCrackerRelic(), RelicType.SHARED);
        BaseMod.addRelic(new SturdyClampRelic(), RelicType.SHARED);
        BaseMod.addRelic(new UnsettlingLampRelic(), RelicType.SHARED);
        BaseMod.addRelic(new VambraceRelic(), RelicType.SHARED);
        BaseMod.addRelic(new VenerableTeaSetRelic(), RelicType.SHARED);
        BaseMod.addRelic(new VeryHotCocoaRelic(), RelicType.SHARED);
        BaseMod.addRelic(new VexingPuzzleboxRelic(), RelicType.SHARED);
        BaseMod.addRelic(new WhiteStarRelic(), RelicType.SHARED);
        BaseMod.addRelic(new DemonTongueRelic(), RelicType.RED);
        BaseMod.addRelic(new RuinedHelmetRelic(), RelicType.RED);
        BaseMod.addRelic(new HelicalDartRelic(), RelicType.GREEN);
        BaseMod.addRelic(new PowerCellRelic(), RelicType.BLUE);
        BaseMod.addRelic(new MetronomeRelic(), RelicType.BLUE);
        BaseMod.addRelic(new AlchemicalCofferRelic(), RelicType.SHARED);
        BaseMod.addRelic(new ArcaneScrollRelic(), RelicType.SHARED);
        BaseMod.addRelic(new BigMushroomRelic(), RelicType.SHARED);
        BaseMod.addRelic(new BingBongRelic(), RelicType.SHARED);
        BaseMod.addRelic(new BloodSoakedRoseRelic(), RelicType.SHARED);
        BaseMod.addRelic(new ChosenCheeseRelic(), RelicType.SHARED);
        BaseMod.addRelic(new CursedPearlRelic(), RelicType.SHARED);
        BaseMod.addRelic(new DowsingRodRelic(), RelicType.SHARED);
        BaseMod.addRelic(new FishingRodRelic(), RelicType.SHARED);
        BaseMod.addRelic(new FragrantMushroomRelic(), RelicType.SHARED);
        BaseMod.addRelic(new GoldenPearlRelic(), RelicType.SHARED);
        BaseMod.addRelic(new JewelryBoxRelic(), RelicType.SHARED);
        BaseMod.addRelic(new LargeCapsuleRelic(), RelicType.SHARED);
        BaseMod.addRelic(new LeafyPoulticeRelic(), RelicType.SHARED);
        BaseMod.addRelic(new NeowsSacrificeRelic(), RelicType.SHARED);
        BaseMod.addRelic(new NeowsTalismanRelic(), RelicType.SHARED);
        BaseMod.addRelic(new NeowsTormentRelic(), RelicType.SHARED);
        BaseMod.addRelic(new NutritiousOysterRelic(), RelicType.SHARED);
        BaseMod.addRelic(new PaelsHornRelic(), RelicType.SHARED);
        BaseMod.addRelic(new PhialHolsterRelic(), RelicType.SHARED);
        BaseMod.addRelic(new PomanderRelic(), RelicType.SHARED);
        BaseMod.addRelic(new PrecariousShearsRelic(), RelicType.SHARED);
        BaseMod.addRelic(new PreciseScissorsRelic(), RelicType.SHARED);
        BaseMod.addRelic(new PreservedFogRelic(), RelicType.SHARED);
        BaseMod.addRelic(new SereTalonRelic(), RelicType.SHARED);
        BaseMod.addRelic(new SignetRingRelic(), RelicType.SHARED);
        BaseMod.addRelic(new SmallCapsuleRelic(), RelicType.SHARED);
        BaseMod.addRelic(new StorybookRelic(), RelicType.SHARED);
        BaseMod.addRelic(new TanxsWhistleRelic(), RelicType.SHARED);
        BaseMod.addRelic(new YummyCookieRelic(), RelicType.SHARED);
        BaseMod.addRelic(new SandCastleRelic(), RelicType.SHARED);
        BaseMod.addRelic(new NewLeafRelic(), RelicType.SHARED);
        BaseMod.addRelic(new BlessedAntlerRelic(), RelicType.SHARED);
        BaseMod.addRelic(new BoomingConchRelic(), RelicType.SHARED);
        BaseMod.addRelic(new BrilliantScarfRelic(), RelicType.SHARED);
        BaseMod.addRelic(new CrossbowRelic(), RelicType.SHARED);
        BaseMod.addRelic(new DiamondDiademRelic(), RelicType.SHARED);
        BaseMod.addRelic(new FiddleRelic(), RelicType.SHARED);
        BaseMod.addRelic(new IronClubRelic(), RelicType.SHARED);
        BaseMod.addRelic(new JeweledMaskRelic(), RelicType.SHARED);
        BaseMod.addRelic(new PaelsBloodRelic(), RelicType.SHARED);
        BaseMod.addRelic(new PaelsFleshRelic(), RelicType.SHARED);
        BaseMod.addRelic(new PaelsLegionRelic(), RelicType.SHARED);
        BaseMod.addRelic(new PaelsTearsRelic(), RelicType.SHARED);
        BaseMod.addRelic(new PollinousCoreRelic(), RelicType.SHARED);
        BaseMod.addRelic(new RadiantPearlRelic(), RelicType.SHARED);
        BaseMod.addRelic(new RingOfTheDrakeRelic(), RelicType.SHARED);
        BaseMod.addRelic(new InfusedCoreRelic(), RelicType.SHARED);
        BaseMod.addRelic(new SaiRelic(), RelicType.SHARED);
        BaseMod.addRelic(new SealOfGoldRelic(), RelicType.SHARED);
        BaseMod.addRelic(new SpikedGauntletsRelic(), RelicType.SHARED);
        BaseMod.addRelic(new DaughterOfTheWindRelic(), RelicType.SHARED);
        BaseMod.addRelic(new EmberTeaRelic(), RelicType.SHARED);
        BaseMod.addRelic(new BoneTeaRelic(), RelicType.SHARED);
        BaseMod.addRelic(new TeaOfDiscourtesyRelic(), RelicType.SHARED);
        BaseMod.addRelic(new SwordOfJadeRelic(), RelicType.SHARED);
        BaseMod.addRelic(new SwordOfStoneRelic(), RelicType.SHARED);
        BaseMod.addRelic(new HistoryCourseRelic(), RelicType.SHARED);
        BaseMod.addRelic(new ToastyMittensRelic(), RelicType.SHARED);
        BaseMod.addRelic(new WhisperingEarringRelic(), RelicType.SHARED);
        BaseMod.addRelic(new FakeMerchantsRugRelic(), RelicType.SHARED);
        BaseMod.addRelic(new FakeVenerableTeaSetRelic(), RelicType.SHARED);
        BaseMod.addRelic(new LostWispRelic(), RelicType.SHARED);
        BaseMod.addRelic(new MrStrugglesRelic(), RelicType.SHARED);
        BaseMod.addRelic(new RoyalPoisonRelic(), RelicType.SHARED);
        BaseMod.addRelic(new WongoCustomerAppreciationBadgeRelic(), RelicType.SHARED);
        BaseMod.addRelic(new WongosMysteryTicketRelic(), RelicType.SHARED);
        BaseMod.addRelic(new LavaRockRelic(), RelicType.SHARED);
        BaseMod.addRelic(new LostCofferRelic(), RelicType.SHARED);
        BaseMod.addRelic(new GlassEyeRelic(), RelicType.SHARED);
        BaseMod.addRelic(new KaleidoscopeRelic(), RelicType.SHARED);
        BaseMod.addRelic(new HeftyTabletRelic(), RelicType.SHARED);
        BaseMod.addRelic(new LeadPaperweightRelic(), RelicType.SHARED);
        BaseMod.addRelic(new DustyTomeRelic(), RelicType.SHARED);
        BaseMod.addRelic(new PaelsEyeRelic(), RelicType.SHARED);
        BaseMod.addRelic(new PaelsToothRelic(), RelicType.SHARED);
        BaseMod.addRelic(new NeowsBonesRelic(), RelicType.SHARED);
        BaseMod.addRelic(new BiiigHugRelic(), RelicType.SHARED);
        BaseMod.addRelic(new ChoicesParadoxRelic(), RelicType.SHARED);
        BaseMod.addRelic(new DelicateFrondRelic(), RelicType.SHARED);
        BaseMod.addRelic(new DistinguishedCapeRelic(), RelicType.SHARED);
        BaseMod.addRelic(new FurCoatRelic(), RelicType.SHARED);
        BaseMod.addRelic(new GoldenCompassRelic(), RelicType.SHARED);
        BaseMod.addRelic(new LordsParasolRelic(), RelicType.SHARED);
        BaseMod.addRelic(new MeatCleaverRelic(), RelicType.SHARED);
        BaseMod.addRelic(new MusicBoxRelic(), RelicType.SHARED);
        BaseMod.addRelic(new PaelsWingRelic(), RelicType.SHARED);
        BaseMod.addRelic(new PrismaticGemRelic(), RelicType.SHARED);
        BaseMod.addRelic(new PumpkinCandleRelic(), RelicType.SHARED);
        BaseMod.addRelic(new ScrollBoxesRelic(), RelicType.SHARED);
        BaseMod.addRelic(new SilverCrucibleRelic(), RelicType.SHARED);
        BaseMod.addRelic(new StoneHumidifierRelic(), RelicType.SHARED);
        BaseMod.addRelic(new ThrowingAxeRelic(), RelicType.SHARED);
        BaseMod.addRelic(new TouchOfOrobasRelic(), RelicType.SHARED);
        BaseMod.addRelic(new ToyBoxRelic(), RelicType.SHARED);
        BaseMod.addRelic(new WarHammerRelic(), RelicType.SHARED);
        BaseMod.addRelic(new WingedBootsRelic(), RelicType.SHARED);
        BaseMod.addRelic(new ByrdpipRelic(), RelicType.SHARED);
    }

    /** 把本 mod 的卡牌与遗物全部标记为已见，避免在图鉴/Loadout 中显示为未解锁（??? / 剪影）。 */
    private static void markAllSeen() {
        String[] cards = {
                "Sts2Port:AshenStrike",
                "Sts2Port:BloodWall",
                "Sts2Port:Breakthrough",
                "Sts2Port:Bully",
                "Sts2Port:Cinder",
                "Sts2Port:MoltenFist",
                "Sts2Port:DrumOfBattle",
                "Sts2Port:EvilEye",
                "Sts2Port:Taunt",
                "Sts2Port:Aggression",
                "Sts2Port:StoneArmor",
                "Sts2Port:Vicious",
                "Sts2Port:PrimalForce",
                "Sts2Port:SetupStrike",
                "Sts2Port:GiantRock",
                "Sts2Port:Brand",
                "Sts2Port:Cascade",
                "Sts2Port:Colossus",
                "Sts2Port:Conflagration",
                "Sts2Port:CrimsonMantle",
                "Sts2Port:Cruelty",
                "Sts2Port:Dismantle",
                "Sts2Port:Dominate",
                "Sts2Port:ExpectAFight",
                "Sts2Port:FightMe",
                "Sts2Port:ForgottenRitual",
                "Sts2Port:Hellraiser",
                "Sts2Port:HowlFromBeyond",
                "Sts2Port:Inferno",
                "Sts2Port:Juggling",
                "Sts2Port:Mangle",
                "Sts2Port:Midnight",
                "Sts2Port:NotYet",
                "Sts2Port:OneTwoPunch",
                "Sts2Port:PactsEnd",
                "Sts2Port:Pillage",
                "Sts2Port:Pyre",
                "Sts2Port:Spite",
                "Sts2Port:Stampede",
                "Sts2Port:Stoke",
                "Sts2Port:Stomp",
                "Sts2Port:TearAsunder",
                "Sts2Port:Thrash",
                "Sts2Port:Tremble",
                "Sts2Port:Unmovable",
                "Sts2Port:Unrelenting",
                "Sts2Port:Abrasive",
                "Sts2Port:Accelerant",
                "Sts2Port:Anticipate",
                "Sts2Port:Assassinate",
                "Sts2Port:BubbleBubble",
                "Sts2Port:CorrosiveWave",
                "Sts2Port:EchoingSlash",
                "Sts2Port:Expose",
                "Sts2Port:FanOfKnives",
                "Sts2Port:FlickFlack",
                "Sts2Port:Sidestep",
                "Sts2Port:HandTrick",
                "Sts2Port:Haze",
                "Sts2Port:HiddenDaggers",
                "Sts2Port:KnifeTrap",
                "Sts2Port:LeadingStrike",
                "Sts2Port:MasterPlanner",
                "Sts2Port:MementoMori",
                "Sts2Port:Mirage",
                "Sts2Port:Murder",
                "Sts2Port:Outbreak",
                "Sts2Port:PhantomBlades",
                "Sts2Port:Pinpoint",
                "Sts2Port:Pounce",
                "Sts2Port:PreciseCut",
                "Sts2Port:Ricochet",
                "Sts2Port:SerpentForm",
                "Sts2Port:ShadowStep",
                "Sts2Port:Shadowmeld",
                "Sts2Port:Snakebite",
                "Sts2Port:Speedster",
                "Sts2Port:Strangle",
                "Sts2Port:TheHunt",
                "Sts2Port:Tracking",
                "Sts2Port:Untouchable",
                "Sts2Port:UpMySleeve",
                "Sts2Port:AdaptiveStrike",
                "Sts2Port:BoostAway",
                "Sts2Port:BulkUp",
                "Sts2Port:Compact",
                "Sts2Port:ConsumingShadow",
                "Sts2Port:Coolant",
                "Sts2Port:Feral",
                "Sts2Port:FightThrough",
                "Sts2Port:FlakCannon",
                "Sts2Port:FocusedStrike",
                "Sts2Port:Glasswork",
                "Sts2Port:GunkUp",
                "Sts2Port:Hailstorm",
                "Sts2Port:HelixDrill",
                "Sts2Port:Hotfix",
                "Sts2Port:IceLance",
                "Sts2Port:Iteration",
                "Sts2Port:LightningRod",
                "Sts2Port:Modded",
                "Sts2Port:MomentumStrike",
                "Sts2Port:Null",
                "Sts2Port:Refract",
                "Sts2Port:RocketPunch",
                "Sts2Port:Scavenge",
                "Sts2Port:ShadowShield",
                "Sts2Port:Shatter",
                "Sts2Port:SignalBoost",
                "Sts2Port:Smokestack",
                "Sts2Port:Spinner",
                "Sts2Port:Subroutine",
                "Sts2Port:Supercritical",
                "Sts2Port:Synchronize",
                "Sts2Port:Synthesis",
                "Sts2Port:TeslaCoil",
                "Sts2Port:Thunder",
                "Sts2Port:TrashToTreasure",
                "Sts2Port:Uproar",
                "Sts2Port:Voltaic",
                "Sts2Port:Anointed",
                "Sts2Port:Automation",
                "Sts2Port:BeatDown",
                "Sts2Port:Bolas",
                "Sts2Port:Calamity",
                "Sts2Port:Catastrophe",
                "Sts2Port:Entropy",
                "Sts2Port:EternalArmor",
                "Sts2Port:Fasten",
                "Sts2Port:Fisticuffs",
                "Sts2Port:GoldAxe",
                "Sts2Port:HiddenGem",
                "Sts2Port:Jackpot",
                "Sts2Port:Nostalgia",
                "Sts2Port:Omnislice",
                "Sts2Port:PrepTime",
                "Sts2Port:Production",
                "Sts2Port:Prolong",
                "Sts2Port:Prowess",
                "Sts2Port:Rend",
                "Sts2Port:Restlessness",
                "Sts2Port:RollingBoulder",
                "Sts2Port:Salvo",
                "Sts2Port:Scrawl",
                "Sts2Port:SeekerStrike",
                "Sts2Port:Splash",
                "Sts2Port:Stratagem",
                "Sts2Port:TheGambit",
                "Sts2Port:ThrummingHatchet",
                "Sts2Port:UltimateDefend",
                "Sts2Port:UltimateStrike",
                "Sts2Port:Volley",
                "Sts2Port:Fuel",
                "Sts2Port:Soot",
                "Sts2Port:Enthralled",
                "Sts2Port:Greed",
                "Sts2Port:Folly",
                "Sts2Port:Guilty",
                "Sts2Port:Dowsing",
                "Sts2Port:Abundance",
                "Sts2Port:Relax",
                "Sts2Port:Wish",
                "Sts2Port:Luminesce",
                "Sts2Port:ByrdSwoop",
                "Sts2Port:NeowsFury",
                "Sts2Port:BrightestFlame",
                "Sts2Port:Whistle"
        };
        for (String id : cards) {
            UnlockTracker.markCardAsSeen(id);
            AbstractCard c = CardLibrary.getCard(id);
            if (c != null) {
                c.isSeen = true;
            }
        }
        String[] relics = {
                "Sts2Port:Gorget",
                "Sts2Port:FestivePopper",
                "Sts2Port:Pendulum",
                "Sts2Port:TuningFork",
                "Sts2Port:TinyMailbox",
                "Sts2Port:DemonTongue",
                "Sts2Port:RuinedHelmet",
                "Sts2Port:HelicalDart",
                "Sts2Port:PowerCell",
                "Sts2Port:Metronome",
                "Sts2Port:AmethystAubergine",
                "Sts2Port:BeatingRemnant",
                "Sts2Port:Bellows",
                "Sts2Port:BeltBuckle",
                "Sts2Port:BookOfFiveRings",
                "Sts2Port:BowlerHat",
                "Sts2Port:Bread",
                "Sts2Port:BurningSticks",
                "Sts2Port:Candelabra",
                "Sts2Port:Chandelier",
                "Sts2Port:DingyRug",
                "Sts2Port:DragonFruit",
                "Sts2Port:GamePiece",
                "Sts2Port:GhostSeed",
                "Sts2Port:IntimidatingHelmet",
                "Sts2Port:JossPaper",
                "Sts2Port:Kusarigama",
                "Sts2Port:LastingCandy",
                "Sts2Port:LavaLamp",
                "Sts2Port:LoomingFruit",
                "Sts2Port:LuckyFysh",
                "Sts2Port:MiniatureCannon",
                "Sts2Port:MiniatureTent",
                "Sts2Port:MysticLighter",
                "Sts2Port:ParryingShield",
                "Sts2Port:Permafrost",
                "Sts2Port:PetrifiedToad",
                "Sts2Port:Planisphere",
                "Sts2Port:RainbowRing",
                "Sts2Port:RazorTooth",
                "Sts2Port:ReptileTrinket",
                "Sts2Port:RingingTriangle",
                "Sts2Port:RippleBasin",
                "Sts2Port:ScreamingFlagon",
                "Sts2Port:SparklingRouge",
                "Sts2Port:StoneCracker",
                "Sts2Port:SturdyClamp",
                "Sts2Port:UnsettlingLamp",
                "Sts2Port:Vambrace",
                "Sts2Port:VenerableTeaSet",
                "Sts2Port:VeryHotCocoa",
                "Sts2Port:VexingPuzzlebox",
                "Sts2Port:WhiteStar",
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
        BaseMod.addPower(PlatingPower.class, PlatingPower.POWER_ID);
        BaseMod.addPower(AggressionPower.class, AggressionPower.POWER_ID);
        BaseMod.addPower(ViciousPower.class, ViciousPower.POWER_ID);
        BaseMod.addPower(ColossusPower.class, ColossusPower.POWER_ID);
        BaseMod.addPower(CrimsonMantlePower.class, CrimsonMantlePower.POWER_ID);
        BaseMod.addPower(CrueltyPower.class, CrueltyPower.POWER_ID);
        BaseMod.addPower(HellraiserPower.class, HellraiserPower.POWER_ID);
        BaseMod.addPower(InfernoPower.class, InfernoPower.POWER_ID);
        BaseMod.addPower(JugglingPower.class, JugglingPower.POWER_ID);
        BaseMod.addPower(OneTwoPunchPower.class, OneTwoPunchPower.POWER_ID);
        BaseMod.addPower(PyrePower.class, PyrePower.POWER_ID);
        BaseMod.addPower(StampedePower.class, StampedePower.POWER_ID);
        BaseMod.addPower(UnmovablePower.class, UnmovablePower.POWER_ID);
        BaseMod.addPower(FreeAttackPower.class, FreeAttackPower.POWER_ID);
        BaseMod.addPower(AccelerantPower.class, AccelerantPower.POWER_ID);
        BaseMod.addPower(CorrosiveWavePower.class, CorrosiveWavePower.POWER_ID);
        BaseMod.addPower(FanOfKnivesPower.class, FanOfKnivesPower.POWER_ID);
        BaseMod.addPower(MasterPlannerPower.class, MasterPlannerPower.POWER_ID);
        BaseMod.addPower(PhantomBladesPower.class, PhantomBladesPower.POWER_ID);
        BaseMod.addPower(SerpentFormPower.class, SerpentFormPower.POWER_ID);
        BaseMod.addPower(ShadowmeldPower.class, ShadowmeldPower.POWER_ID);
        BaseMod.addPower(SpeedsterPower.class, SpeedsterPower.POWER_ID);
        BaseMod.addPower(StranglePower.class, StranglePower.POWER_ID);
        BaseMod.addPower(TheHuntPower.class, TheHuntPower.POWER_ID);
        BaseMod.addPower(TrackingPower.class, TrackingPower.POWER_ID);
        BaseMod.addPower(FreeSkillPower.class, FreeSkillPower.POWER_ID);
        BaseMod.addPower(FreePowerPower.class, FreePowerPower.POWER_ID);
        BaseMod.addPower(ConsumingShadowPower.class, ConsumingShadowPower.POWER_ID);
        BaseMod.addPower(CoolantPower.class, CoolantPower.POWER_ID);
        BaseMod.addPower(FeralPower.class, FeralPower.POWER_ID);
        BaseMod.addPower(TempFocusPower.class, TempFocusPower.POWER_ID);
        BaseMod.addPower(HailstormPower.class, HailstormPower.POWER_ID);
        BaseMod.addPower(IterationPower.class, IterationPower.POWER_ID);
        BaseMod.addPower(LightningRodPower.class, LightningRodPower.POWER_ID);
        BaseMod.addPower(SignalBoostPower.class, SignalBoostPower.POWER_ID);
        BaseMod.addPower(SmokestackPower.class, SmokestackPower.POWER_ID);
        BaseMod.addPower(SpinnerPower.class, SpinnerPower.POWER_ID);
        BaseMod.addPower(SubroutinePower.class, SubroutinePower.POWER_ID);
        BaseMod.addPower(ThunderPower.class, ThunderPower.POWER_ID);
        BaseMod.addPower(TrashToTreasurePower.class, TrashToTreasurePower.POWER_ID);
        BaseMod.addPower(AutomationPower.class, AutomationPower.POWER_ID);
        BaseMod.addPower(CalamityPower.class, CalamityPower.POWER_ID);
        BaseMod.addPower(EntropyPower.class, EntropyPower.POWER_ID);
        BaseMod.addPower(FastenPower.class, FastenPower.POWER_ID);
        BaseMod.addPower(NostalgiaPower.class, NostalgiaPower.POWER_ID);
        BaseMod.addPower(PrepTimePower.class, PrepTimePower.POWER_ID);
        BaseMod.addPower(RollingBoulderPower.class, RollingBoulderPower.POWER_ID);
        BaseMod.addPower(StratagemPower.class, StratagemPower.POWER_ID);
        BaseMod.addPower(TheGambitPower.class, TheGambitPower.POWER_ID);
        BaseMod.addPower(VigorPower.class, VigorPower.POWER_ID);
        BaseMod.addPower(NextTurnReturnPower.class, NextTurnReturnPower.POWER_ID);
        BaseMod.addPower(StunnedPower.class, StunnedPower.POWER_ID);
        BaseMod.addPotion(PotionShapedRockPotion.class, new Color(0.6f, 0.6f, 0.6f, 1f),
                new Color(0.5f, 0.5f, 0.5f, 1f), new Color(0.4f, 0.4f, 0.4f, 1f), PotionShapedRockPotion.POTION_ID);
        BaseMod.addPotion(AmbergrisPotion.class, new Color(0.9f, 0.7f, 0.3f, 1f),
                new Color(0.8f, 0.6f, 0.2f, 1f), new Color(0.6f, 0.4f, 0.1f, 1f), AmbergrisPotion.POTION_ID);
        markAllSeen();
    }

    @Override
    public void receiveOnBattleStart(AbstractRoom room) {
        ExhaustTracker.reset();
        CombatTracker.resetBattle();
        SlyHelper.resetBattle();
        ReplayHelper.resetBattle();
        NextTurnReturnPower.resetBattle();
    }

    @Override
    public void receivePotionGet(AbstractPotion potion) {
        BeltBuckleRelic.refreshIfOwned();
    }

    @Override
    public void receivePostPotionUse(AbstractPotion potion) {
        BeltBuckleRelic.refreshIfOwned();
        ReptileTrinketRelic.onPotionUsed();
    }
}
