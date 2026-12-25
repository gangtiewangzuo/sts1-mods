package chiya.enchant.diag;

import basemod.BaseMod;
import basemod.abstracts.AbstractCardModifier;
import basemod.helpers.CardModifierManager;
import basemod.interfaces.PostInitializeSubscriber;
import basemod.interfaces.PostRenderSubscriber;
import chiya.enchant.*;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.cards.red.Bash;
import com.megacrit.cardcrawl.cards.red.Defend_Red;
import com.megacrit.cardcrawl.cards.red.Offering;
import com.megacrit.cardcrawl.cards.red.Strike_Red;
import com.megacrit.cardcrawl.cards.red.Whirlwind;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.helpers.RelicLibrary;
import chiya.enchant.card.BladeOfInk;
import chiya.enchant.relic.PaelsGrowthRelic;
import com.megacrit.cardcrawl.random.Random;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@SpireInitializer
public class EnchantDiag implements PostInitializeSubscriber, PostRenderSubscriber {
    private static final Logger LOG = LogManager.getLogger("ENCHANT_DIAG");
    private static int shotFrames = 0;
    private static boolean shotDone = false;

    public static void initialize() {
        BaseMod.subscribe(new EnchantDiag());
    }

    @Override
    public void receivePostRender(SpriteBatch sb) {
        try {
            if (shotDone) {
                return;
            }
            if (CardCrawlGame.mode != CardCrawlGame.GameMode.CHAR_SELECT) {
                return;
            }
            if (++shotFrames < 60) {
                return;
            }
            shotDone = true;
            BitmapFont font = FontHelper.cardTitleFont;
            font.getData().setScale(1.0f);
            EnchantVisuals.renderTitleAt(sb, font, "Upgraded+Title+测试", 960f, 210f, 0f, 0f, 0f, 1f, true);
            font.getData().setScale(1.0f);
            EnchantVisuals.renderTitleAt(sb, font, "Plain+Title+测试", 960f, 280f, 0f, 0f, 0f, 1f, false);
            font.getData().setScale(1.0f);
            EnchantVisuals.renderTitleAt(sb, font, "Small+Upgrade+测试", 960f, 350f, 0f, 0f, 0f, 1f, true);
            try {
                AbstractCard card = CardLibrary.getCard("Strike_R").makeCopy();
                card.isSeen = true;
                card.upgrade();
                CardModifierManager.addModifier(card, new SharpEnchant());
                card.current_x = 960f;
                card.current_y = 720f;
                card.drawScale = 1.0f;
                card.targetDrawScale = 1.0f;
                card.render(sb);
                LOG.info("TITLE TEST card name=" + card.name + " upgraded=" + card.upgraded
                        + " hasEnchant=" + EnchantVisuals.hasEnchantment(card));
            } catch (Throwable t) {
                LOG.error("TITLE TEST card render err", t);
            }
            int w = Gdx.graphics.getWidth();
            int h = Gdx.graphics.getHeight();
            Pixmap src = ScreenUtils.getFrameBufferPixmap(0, 0, w, h);
            Pixmap dst = new Pixmap(w, h, Pixmap.Format.RGBA8888);
            java.nio.ByteBuffer s = src.getPixels();
            java.nio.ByteBuffer d = dst.getPixels();
            int rowBytes = w * 4;
            for (int y = 0; y < h; y++) {
                s.position((h - 1 - y) * rowBytes);
                d.position(y * rowBytes);
                for (int i = 0; i < rowBytes; i++) {
                    d.put(s.get());
                }
            }
            FileHandle fh = new FileHandle(new java.io.File("C:/Users/PC/AppData/Local/Temp/enchant_title_test.png"));
            PixmapIO.writePNG(fh, dst);
            src.dispose();
            dst.dispose();
            LOG.info("TITLE TEST SHOT SAVED w=" + w + " h=" + h);
        } catch (Throwable t) {
            LOG.error("TITLE TEST ERR", t);
        }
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

    @Override
    public void receivePostInitialize() {
        try {
            run();
        } catch (Throwable t) {
            LOG.error("DIAG CRASH", t);
        }
    }

    private void run() throws Exception {
        // 1. Loadout discovery
        Class<?> lm = Class.forName("loadout.LoadoutMod");
        Map<?, ?> map = (Map<?, ?>) lm.getField("cardModMap").get(null);
        List<String> found = new ArrayList<>();
        for (Object k : map.keySet()) {
            if (k != null && k.toString().startsWith("chiya.enchant.")) {
                found.add(k.toString());
            }
        }
        check("loadout.cardModMap", found.size() == 22, found.size() + " " + found);
        Map<?, ?> idMap = (Map<?, ?>) lm.getField("cardModIDMap").get(null);
        long idCount = idMap.keySet().stream().filter(k -> k.toString().startsWith("enchant:")).count();
        check("loadout.cardModIDMap enchant ids", idCount == 22, idCount);
        Class<?> ml = Class.forName("loadout.helper.ModifierLibrary");
        Method getMod = ml.getMethod("getModifier", String.class);
        for (String id : new String[]{"enchant:glam", "enchant:spiral", "enchant:imbued", "enchant:perfect_fit",
                "enchant:slither", "enchant:slumbering_essence", "enchant:tezcatara_ember", "enchant:goopy"}) {
            Object m = getMod.invoke(null, id);
            check("ModifierLibrary.getModifier(" + id + ")", m != null, m == null ? "null" : m.getClass().getName());
        }

        // ---- Phase 1 regression ----
        Strike_Red strike = new Strike_Red();
        SharpEnchant sharp = new SharpEnchant();
        CardModifierManager.addModifier(strike, sharp);
        check("sharp +1", Math.abs(CardModifierManager.onModifyDamage(6f, strike, null) - 7f) < 0.001f, descText(strike));
        CardModifierManager.removeModifiersById(strike, "enchant:sharp", true);

        // ---- Phase 2 ----
        // Spiral
        SpiralEnchant spiral = new SpiralEnchant();
        Strike_Red sSpiral = new Strike_Red();
        Defend_Red dSpiral = new Defend_Red();
        Bash bash = new Bash();
        check("starter tags", sSpiral.isStarterStrike() && dSpiral.isStarterDefend(),
                "strikeTags=" + sSpiral.tags + " defendTags=" + dSpiral.tags);
        check("spiral strike/defend ok, bash rejected",
                spiral.shouldApply(sSpiral) && spiral.shouldApply(dSpiral) && !spiral.shouldApply(bash),
                "strike=" + spiral.shouldApply(sSpiral) + " defend=" + spiral.shouldApply(dSpiral) + " bash=" + spiral.shouldApply(bash));
        CardModifierManager.addModifier(sSpiral, spiral);
        check("spiral description", descText(sSpiral).contains("涡旋"), descText(sSpiral));
        CardModifierManager.removeModifiersById(sSpiral, "enchant:spiral", true);

        // Imbued
        ImbuedEnchant imbued = new ImbuedEnchant();
        check("imbued skill ok, attack rejected", imbued.shouldApply(new Defend_Red()) && !imbued.shouldApply(new Strike_Red()), "imbued");
        Defend_Red dImbued = new Defend_Red();
        CardModifierManager.addModifier(dImbued, imbued);
        check("imbued description", descText(dImbued).contains("注能"), descText(dImbued));

        // PerfectFit
        PerfectFitEnchant fit = new PerfectFitEnchant();
        CardGroup draw = new CardGroup(CardGroup.CardGroupType.DRAW_PILE);
        Strike_Red sFit = new Strike_Red();
        Defend_Red dFit = new Defend_Red();
        draw.group.add(dFit);
        draw.group.add(sFit);
        CardModifierManager.addModifier(sFit, fit);
        PerfectFitEnchant.moveToTop(draw);
        check("perfect fit moved to top", draw.group.get(draw.group.size() - 1) == sFit, "size=" + draw.group.size());

        // Slither
        SlitherEnchant slither = new SlitherEnchant();
        Strike_Red sSlither = new Strike_Red();
        Whirlwind whirlwind = new Whirlwind();
        check("slither normal ok, X rejected", slither.shouldApply(sSlither) && !slither.shouldApply(whirlwind),
                "strike=" + slither.shouldApply(sSlither) + " whirlwind=" + slither.shouldApply(whirlwind));
        CardModifierManager.addModifier(sSlither, slither);
        int beforeCost = sSlither.costForTurn;
        slither.onDrawn(sSlither);
        check("slither random cost 0-3", sSlither.costForTurn >= 0 && sSlither.costForTurn <= 3,
                "before=" + beforeCost + " after=" + sSlither.costForTurn + " modified=" + sSlither.isCostModifiedForTurn + " desc=" + descText(sSlither));

        // SlumberingEssence
        SlumberingEssenceEnchant slumber = new SlumberingEssenceEnchant();
        Bash sSlumber = new Bash();
        CardGroup hand = new CardGroup(CardGroup.CardGroupType.HAND);
        CardModifierManager.addModifier(sSlumber, slumber);
        int c0 = sSlumber.cost;
        slumber.atEndOfTurn(sSlumber, hand);
        int c1 = sSlumber.cost;
        slumber.atEndOfTurn(sSlumber, hand);
        int c2 = sSlumber.cost;
        slumber.onUse(sSlumber, null, null);
        int c3 = sSlumber.cost;
        check("slumber cost -1 per turn until played", c0 == 2 && c1 == 1 && c2 == 0 && c3 == 2,
                "costs " + c0 + "->" + c1 + "->" + c2 + "->" + c3 + " desc=" + descText(sSlumber));

        // Tezcatara's Ember + Eternal removal block
        TezcataraEmberEnchant ember = new TezcataraEmberEnchant();
        check("ember normal ok, X rejected", ember.shouldApply(new Strike_Red()) && !ember.shouldApply(new Whirlwind()),
                "strike/whirlwind");
        Strike_Red sEmber = new Strike_Red();
        CardModifierManager.addModifier(sEmber, ember);
        float emberDmg = CardModifierManager.onModifyDamage(6f, sEmber, null);
        check("ember cost 0 + damage +3", sEmber.cost == 0 && sEmber.costForTurn == 0 && Math.abs(emberDmg - 9f) < 0.001f,
                "cost=" + sEmber.cost + "/" + sEmber.costForTurn + " dmg=" + emberDmg + " desc=" + descText(sEmber));
        CardGroup master = new CardGroup(CardGroup.CardGroupType.MASTER_DECK);
        master.group.add(sEmber);
        master.removeCard(sEmber);
        boolean blocked = master.group.size() == 1;
        AbstractCard transformed = null;
        try {
            AbstractDungeon.transformedCard = null;
            AbstractDungeon.transformCard(sEmber, false, new Random());
            transformed = AbstractDungeon.transformedCard;
        } catch (Throwable t) {
            LOG.warn("transformCard test error: " + t);
        }
        check("eternal blocks masterDeck removal & transform", blocked && transformed == sEmber,
                "blocked=" + blocked + " transformedSame=" + (transformed == sEmber));
        CardModifierManager.removeModifiersById(sEmber, "enchant:tezcatara_ember", true);
        master.removeCard(sEmber);
        check("ember remove restores cost & removal", sEmber.cost == 1 && master.group.isEmpty(),
                "cost=" + sEmber.cost + " masterSize=" + master.group.size());

        // Goopy
        GoopyEnchant goopy = new GoopyEnchant();
        Defend_Red dGoopy = new Defend_Red();
        check("goopy defend ok, strike rejected", goopy.shouldApply(dGoopy) && !goopy.shouldApply(new Strike_Red()), "goopy");
        CardModifierManager.addModifier(dGoopy, new GoopyEnchant());
        boolean exhaustOn = dGoopy.exhaust;
        float b1g = CardModifierManager.onModifyBlock(5f, dGoopy);
        CardModifierManager.addModifier(dGoopy, new GoopyEnchant());
        float b2g = CardModifierManager.onModifyBlock(5f, dGoopy);
        check("goopy grows block", exhaustOn && Math.abs(b1g - 5f) < 0.001f && Math.abs(b2g - 6f) < 0.001f,
                "exhaust=" + exhaustOn + " block=" + b1g + " -> " + b2g + " desc=" + descText(dGoopy));
        CardModifierManager.removeModifiersById(dGoopy, "enchant:goopy", true);
        check("goopy remove restores exhaust", !dGoopy.exhaust && Math.abs(CardModifierManager.onModifyBlock(5f, dGoopy) - 5f) < 0.001f,
                "exhaust=" + dGoopy.exhaust);

        // Glam description / guard safety
        GlamEnchant glam = new GlamEnchant();
        Strike_Red sGlam = new Strike_Red();
        CardModifierManager.addModifier(sGlam, glam);
        glam.onUse(sGlam, null, null);
        check("glam description + safe onUse without player", descText(sGlam).contains("华彩"), descText(sGlam));

        // Loadout roundtrip with a phase 2 modifier
        boolean libReady = com.megacrit.cardcrawl.helpers.CardLibrary.isACard("Strike_R");
        if (libReady) {
            try {
                Class<?> scCls = Class.forName("loadout.savables.SerializableCard");
                Method toSc = scCls.getMethod("toSerializableCard", AbstractCard.class);
                Method toCard = scCls.getMethod("toAbstractCard", scCls);
                Strike_Red s8 = new Strike_Red();
                CardModifierManager.addModifier(s8, new TezcataraEmberEnchant());
                Object sc = toSc.invoke(null, s8);
                AbstractCard restored = (AbstractCard) toCard.invoke(null, sc);
                float dr = CardModifierManager.onModifyDamage(6f, restored, null);
                check("loadout roundtrip ember", restored.cost == 0 && Math.abs(dr - 9f) < 0.001f && TezcataraEmberEnchant.hasEternal(restored),
                        "cost=" + restored.cost + " dmg=" + dr + " eternal=" + TezcataraEmberEnchant.hasEternal(restored) + " desc=" + descText(restored));
            } catch (Throwable t) {
                LOG.error("phase2 roundtrip failed", t);
            }
        }
        // ---- Phase 3: relics & events ----
        String[] relicIds = {
                "CardEnchant:BeautifulBracelet", "CardEnchant:ElectricShrymp", "CardEnchant:GnarledHammer",
                "CardEnchant:Kifuda", "CardEnchant:NutritiousSoup", "CardEnchant:PaelsClaw",
                "CardEnchant:PunchDagger", "CardEnchant:RoyalStamp", "CardEnchant:TriBoomerang",
                "CardEnchant:FresnelLens", "CardEnchant:Glitter", "CardEnchant:WingCharm",
                "CardEnchant:SilkenTress", "CardEnchant:ForgottenSoul"
        };
        for (String id : relicIds) {
            try {
                com.megacrit.cardcrawl.relics.AbstractRelic proto = RelicLibrary.getRelic(id);
                com.megacrit.cardcrawl.relics.AbstractRelic copy = proto == null ? null : proto.makeCopy();
                com.megacrit.cardcrawl.localization.RelicStrings rs = CardCrawlGame.languagePack.getRelicStrings(id);
                boolean ok = proto != null && copy != null && rs != null && rs.NAME != null && !rs.NAME.isEmpty()
                        && copy.img != null && copy.outlineImg != null && !copy.name.contains("MISSING");
                check("relic " + id, ok, copy == null ? "null" : ("name=" + copy.name + " tier=" + copy.tier + " img=" + (copy.img != null) + " outline=" + (copy.outlineImg != null)));
            } catch (Throwable t) {
                check("relic " + id, false, t.toString());
            }
        }

        String[] eventClasses = {
                "chiya.enchant.event.FieldOfManSizedHolesEvent", "chiya.enchant.event.GraveOfTheForgottenEvent",
                "chiya.enchant.event.SapphireSeedEvent", "chiya.enchant.event.SelfHelpBookEvent",
                "chiya.enchant.event.SpiralingWhirlpoolEvent", "chiya.enchant.event.StoneOfAllTimeEvent",
                "chiya.enchant.event.SymbioteEvent", "chiya.enchant.event.WaterloggedScriptoriumEvent",
                "chiya.enchant.event.WoodCarvingsEvent"
        };
        for (String cn : eventClasses) {
            try {
                Class<?> cls = Class.forName(cn);
                Object ev = cls.getDeclaredConstructor().newInstance();
                Field df = EnchantEvent.class.getDeclaredField("desc");
                Field of = EnchantEvent.class.getDeclaredField("opt");
                df.setAccessible(true);
                of.setAccessible(true);
                String[] d = (String[]) df.get(ev);
                String[] o = (String[]) of.get(ev);
                Field imgField = com.megacrit.cardcrawl.events.GenericEventDialog.class.getDeclaredField("img");
                imgField.setAccessible(true);
                Object img = imgField.get(((com.megacrit.cardcrawl.events.AbstractEvent) ev).imageEventText);
                boolean registered = basemod.eventUtil.EventUtils.normalEvents.containsKey(cn.replace("chiya.enchant.event.", "CardEnchant:").replace("Event", ""));
                check("event " + cn, d != null && d.length >= 2 && o != null && o.length >= 2 && img != null && registered,
                        "desc=" + (d == null ? 0 : d.length) + " opt=" + (o == null ? 0 : o.length) + " img=" + (img != null) + " registered=" + registered);
            } catch (Throwable t) {
                check("event " + cn, false, t.toString());
            }
        }

        // transform preserve enchantments
        try {
            Strike_Red src = new Strike_Red();
            EnchantUtil.enchant(src, new SharpEnchant(), 3);
            Bash dst = new Bash();
            EnchantUtil.copyEnchantments(src, dst);
            float dmg = CardModifierManager.onModifyDamage(8f, dst, null);
            check("copyEnchantments sharp 3", Math.abs(dmg - 11f) < 0.001f, "dmg=" + dmg + " desc=" + descText(dst));
            Defend_Red dstDef = new Defend_Red();
            EnchantUtil.copyEnchantments(src, dstDef);
            check("copyEnchantments rejects incompatible", CardModifierManager.modifiers(dstDef).isEmpty(), "mods=" + CardModifierManager.modifiers(dstDef).size());
        } catch (Throwable t) {
            check("copyEnchantments", false, t.toString());
        }

        // official Royally Approved: attack or skill
        try {
            RoyallyApprovedEnchant royal = new RoyallyApprovedEnchant();
            Strike_Red atk = new Strike_Red();
            Defend_Red skl = new Defend_Red();
            Bash pw = new Bash();
            boolean ok = royal.shouldApply(atk) && royal.shouldApply(skl) && !royal.shouldApply(new com.megacrit.cardcrawl.cards.red.Inflame());
            EnchantUtil.enchant(atk, new RoyallyApprovedEnchant(), 1);
            check("royally approved attack/skill", ok && atk.isInnate && atk.selfRetain,
                    "atk=" + royal.shouldApply(atk) + " innate=" + atk.isInnate + " retain=" + atk.selfRetain + " desc=" + descText(atk));
        } catch (Throwable t) {
            check("royally approved", false, t.toString());
        }

        // reward helper empty-safety
        try {
            chiya.enchant.RewardEnchantHelper.applyToRewardCards(new ArrayList<AbstractCard>());
            chiya.enchant.RewardEnchantHelper.applyToShopCards(null, null);
            check("reward helper null-safe", true, "ok");
        } catch (Throwable t) {
            check("reward helper null-safe", false, t.toString());
        }

        // ---- Stage C: Clone / PaelsGrowth / BladeOfInk ----
        try {
            Strike_Red cs = new Strike_Red();
            boolean applied = EnchantUtil.enchant(cs, new CloneEnchant(), 4);
            int stacks = EnchantState.countStacks(cs, new CloneEnchant().identifier(cs));
            check("clone enchant 4 stacks", applied && stacks == 4 && descText(cs).contains("克隆"),
                    "stacks=" + stacks + " desc=" + descText(cs));
            com.megacrit.cardcrawl.cards.AbstractCard csCopy = cs.makeStatEquivalentCopy();
            int copyStacks = EnchantState.countStacks(csCopy, new CloneEnchant().identifier(csCopy));
            check("clone copied by makeStatEquivalentCopy", copyStacks == 4, "copyStacks=" + copyStacks);
        } catch (Throwable t) {
            check("clone enchant", false, t.toString());
        }

        try {
            com.megacrit.cardcrawl.relics.AbstractRelic pg = RelicLibrary.getRelic(PaelsGrowthRelic.ID);
            com.megacrit.cardcrawl.relics.AbstractRelic pgCopy = pg == null ? null : pg.makeCopy();
            com.megacrit.cardcrawl.localization.RelicStrings prs = CardCrawlGame.languagePack.getRelicStrings(PaelsGrowthRelic.ID);
            boolean ok = pgCopy != null && prs != null && "佩尔的增生组织".equals(prs.NAME)
                    && pgCopy.img != null && pgCopy.outlineImg != null && pgCopy.tier == com.megacrit.cardcrawl.relics.AbstractRelic.RelicTier.BOSS;
            check("relic PaelsGrowth", ok, pgCopy == null ? "null" : ("name=" + pgCopy.name + " img=" + (pgCopy.img != null) + " outline=" + (pgCopy.outlineImg != null) + " tier=" + pgCopy.tier));
            if (pgCopy != null) {
                ArrayList<com.megacrit.cardcrawl.ui.campfire.AbstractCampfireOption> opts = new ArrayList<>();
                pgCopy.addCampfireOption(opts);
                boolean optOk = opts.size() == 1 && opts.get(0) instanceof CloneCampfireOption;
                com.megacrit.cardcrawl.ui.campfire.AbstractCampfireOption opt = opts.isEmpty() ? null : opts.get(0);
                Field imgF = com.megacrit.cardcrawl.ui.campfire.AbstractCampfireOption.class.getDeclaredField("img");
                imgF.setAccessible(true);
                Field labelF = com.megacrit.cardcrawl.ui.campfire.AbstractCampfireOption.class.getDeclaredField("label");
                labelF.setAccessible(true);
                Object optImg = opt == null ? null : imgF.get(opt);
                Object optLabel = opt == null ? null : labelF.get(opt);
                check("campfire clone option", optOk && opt != null && opt.usable && optImg != null,
                        "size=" + opts.size() + " label=" + optLabel + " img=" + (optImg != null));
            }
        } catch (Throwable t) {
            check("relic PaelsGrowth", false, t.toString());
        }

        try {
            com.megacrit.cardcrawl.cards.AbstractCard boi = com.megacrit.cardcrawl.helpers.CardLibrary.getCard(chiya.enchant.card.BladeOfInk.ID);
            com.megacrit.cardcrawl.cards.AbstractCard boiCopy = boi == null ? null : boi.makeCopy();
            com.megacrit.cardcrawl.localization.CardStrings bcs = CardCrawlGame.languagePack.getCardStrings(chiya.enchant.card.BladeOfInk.ID);
            boolean ok = boiCopy != null && bcs != null && "墨之刃".equals(bcs.NAME)
                    && boiCopy.color == com.megacrit.cardcrawl.cards.AbstractCard.CardColor.GREEN
                    && boiCopy.rarity == com.megacrit.cardcrawl.cards.AbstractCard.CardRarity.RARE
                    && boiCopy.type == com.megacrit.cardcrawl.cards.AbstractCard.CardType.SKILL
                    && boiCopy.cost == 1 && boiCopy.magicNumber == 2
                    && boiCopy.portrait != null;
            check("card BladeOfInk", ok, boiCopy == null ? "null" : ("name=" + boiCopy.name + " color=" + boiCopy.color + " rarity=" + boiCopy.rarity + " cost=" + boiCopy.cost + " magic=" + boiCopy.magicNumber + " portrait=" + (boiCopy.portrait != null) + " desc=" + descText(boiCopy)));
            if (boiCopy != null) {
                boiCopy.upgrade();
                check("BladeOfInk upgrade", boiCopy.magicNumber == 3 && boiCopy.baseMagicNumber == 3, "magic=" + boiCopy.magicNumber + " desc=" + descText(boiCopy));
            }
        } catch (Throwable t) {
            check("card BladeOfInk", false, t.toString());
        }

        try {
            com.megacrit.cardcrawl.cards.tempCards.Shiv shiv = new com.megacrit.cardcrawl.cards.tempCards.Shiv();
            boolean inky = EnchantUtil.enchant(shiv, new InkyEnchant(), 1);
            com.megacrit.cardcrawl.cards.AbstractCard shivCopy = shiv.makeStatEquivalentCopy();
            boolean hasInkyCopy = EnchantState.hasModifier(shivCopy, InkyEnchant.class);
            check("shiv inky enchant + copy", inky && hasInkyCopy && descText(shivCopy).contains("墨影"),
                    "inky=" + inky + " copyHasInky=" + hasInkyCopy + " desc=" + descText(shivCopy));
        } catch (Throwable t) {
            check("shiv inky enchant", false, t.toString());
        }

        // ---- Stage D: ArchaicTooth / Claws / ancient cards ----
        try {
            Object[][] cardSpecs = {
                    {"CardEnchant:Break", "破击", com.megacrit.cardcrawl.cards.AbstractCard.CardColor.RED,
                            com.megacrit.cardcrawl.cards.AbstractCard.CardType.ATTACK, 1, 20, 5, "易伤"},
                    {"CardEnchant:Suppress", "压制", com.megacrit.cardcrawl.cards.AbstractCard.CardColor.GREEN,
                            com.megacrit.cardcrawl.cards.AbstractCard.CardType.ATTACK, 0, 11, 3, "虚弱"},
                    {"CardEnchant:Quadcast", "四重释放", com.megacrit.cardcrawl.cards.AbstractCard.CardColor.BLUE,
                            com.megacrit.cardcrawl.cards.AbstractCard.CardType.SKILL, 1, -1, 4, "激发"},
                    {"CardEnchant:Cataclysm", "浩劫", com.megacrit.cardcrawl.cards.AbstractCard.CardColor.PURPLE,
                            com.megacrit.cardcrawl.cards.AbstractCard.CardType.ATTACK, 2, 8, 2, "愤怒"},
                    {"CardEnchant:Serenity", "宁静", com.megacrit.cardcrawl.cards.AbstractCard.CardColor.PURPLE,
                            com.megacrit.cardcrawl.cards.AbstractCard.CardType.SKILL, 2, -1, -1, "格挡"},
                    {"CardEnchant:Maul", "撕咬", com.megacrit.cardcrawl.cards.AbstractCard.CardColor.COLORLESS,
                            com.megacrit.cardcrawl.cards.AbstractCard.CardType.ATTACK, 1, 5, 2, "撕咬"}
            };
            for (Object[] spec : cardSpecs) {
                String id = (String) spec[0];
                com.megacrit.cardcrawl.cards.AbstractCard proto = CardLibrary.getCard(id);
                com.megacrit.cardcrawl.cards.AbstractCard copy = proto == null ? null : proto.makeCopy();
                com.megacrit.cardcrawl.localization.CardStrings cs = CardCrawlGame.languagePack.getCardStrings(id);
                int expectDmg = (Integer) spec[5];
                boolean ok = copy != null && cs != null && spec[1].equals(cs.NAME)
                        && copy.color == spec[2] && copy.type == spec[3]
                        && copy.rarity == com.megacrit.cardcrawl.cards.AbstractCard.CardRarity.SPECIAL
                        && copy.cost == (Integer) spec[4]
                        && (expectDmg < 0 || copy.baseDamage == expectDmg)
                        && copy.baseMagicNumber == (Integer) spec[6]
                        && copy.portrait != null
                        && descText(copy).contains((String) spec[7]);
                check("card " + id, ok, copy == null ? "null" : ("name=" + copy.name + " color=" + copy.color + " type=" + copy.type
                        + " rarity=" + copy.rarity + " cost=" + copy.cost + " dmg=" + copy.baseDamage + " magic=" + copy.baseMagicNumber
                        + " portrait=" + (copy.portrait != null) + " desc=" + descText(copy)));
            }
            com.megacrit.cardcrawl.cards.AbstractCard serenity = new chiya.enchant.card.SerenityCard();
            check("Serenity block/target", serenity.baseBlock == 12
                            && serenity.target == com.megacrit.cardcrawl.cards.AbstractCard.CardTarget.SELF,
                    "block=" + serenity.baseBlock + " target=" + serenity.target);
        } catch (Throwable t) {
            check("stageD cards", false, t.toString());
        }

        try {
            com.megacrit.cardcrawl.cards.AbstractCard br = new chiya.enchant.card.BreakCard();
            br.upgrade();
            com.megacrit.cardcrawl.cards.AbstractCard su = new chiya.enchant.card.SuppressCard();
            boolean suInnate = su.isInnate;
            su.upgrade();
            com.megacrit.cardcrawl.cards.AbstractCard qu = new chiya.enchant.card.QuadcastCard();
            qu.upgrade();
            com.megacrit.cardcrawl.cards.AbstractCard ca = new chiya.enchant.card.CataclysmCard();
            ca.upgrade();
            com.megacrit.cardcrawl.cards.AbstractCard se = new chiya.enchant.card.SerenityCard();
            se.upgrade();
            com.megacrit.cardcrawl.cards.AbstractCard ma = new chiya.enchant.card.MaulCard();
            ma.upgrade();
            boolean ok = br.baseDamage == 30 && br.baseMagicNumber == 7
                    && suInnate && su.baseDamage == 17 && su.baseMagicNumber == 5
                    && qu.cost == 0 && qu.baseMagicNumber == 4
                    && ca.cost == 1 && ca.baseDamage == 10 && ca.baseMagicNumber == 2
                    && se.baseBlock == 16 && se.selfRetain && descText(se).contains("保留")
                    && ma.baseDamage == 6 && ma.baseMagicNumber == 3;
            check("stageD card upgrades", ok, "break=" + br.baseDamage + "/" + br.baseMagicNumber
                    + " suppress=" + suInnate + "/" + su.baseDamage + "/" + su.baseMagicNumber
                    + " quadcastCost=" + qu.cost + " cataclysm=" + ca.cost + "/" + ca.baseDamage + "/" + ca.baseMagicNumber
                    + " serenity=" + se.baseBlock + "/retain=" + se.selfRetain + "/" + descText(se)
                    + " maul=" + ma.baseDamage + "/" + ma.baseMagicNumber);
        } catch (Throwable t) {
            check("stageD card upgrades", false, t.toString());
        }

        try {
            Bash upBash = new Bash();
            upBash.upgrade();
            com.megacrit.cardcrawl.cards.AbstractCard newBreak = new chiya.enchant.card.BreakCard();
            EnchantUtil.copyUpgrade(upBash, newBreak);
            com.megacrit.cardcrawl.cards.AbstractCard plainBreak = new chiya.enchant.card.BreakCard();
            EnchantUtil.copyUpgrade(new Bash(), plainBreak);
            com.megacrit.cardcrawl.cards.red.SearingBlow sb = new com.megacrit.cardcrawl.cards.red.SearingBlow(0);
            sb.upgrade();
            sb.upgrade();
            sb.upgrade();
            com.megacrit.cardcrawl.cards.red.SearingBlow sb2 = new com.megacrit.cardcrawl.cards.red.SearingBlow(0);
            EnchantUtil.copyUpgrade(sb, sb2);
            boolean ok = newBreak.upgraded && newBreak.timesUpgraded == 1 && newBreak.baseDamage == 30
                    && !plainBreak.upgraded && plainBreak.baseDamage == 20
                    && sb2.upgraded && sb2.timesUpgraded == 3 && sb2.baseDamage == sb.baseDamage;
            check("copyUpgrade", ok, "break=" + newBreak.upgraded + "/" + newBreak.timesUpgraded + "/" + newBreak.baseDamage
                    + " plain=" + plainBreak.upgraded + " searing=" + sb2.timesUpgraded + "/" + sb2.baseDamage + " vs " + sb.baseDamage);
        } catch (Throwable t) {
            check("copyUpgrade", false, t.toString());
        }

        try {
            String[] poolMethods = {"addRedCards", "addGreenCards", "addBlueCards", "addPurpleCards", "addColorlessCards"};
            for (String mn : poolMethods) {
                ArrayList<AbstractCard> pool = new ArrayList<>();
                Method m = CardLibrary.class.getMethod(mn, ArrayList.class);
                m.invoke(null, pool);
                int leak = 0;
                for (AbstractCard c : pool) {
                    if (c != null && c.cardID != null && c.cardID.startsWith("CardEnchant:")
                            && c.rarity == com.megacrit.cardcrawl.cards.AbstractCard.CardRarity.SPECIAL) {
                        leak++;
                    }
                }
                check("cardpool exclude " + mn, leak == 0 && !pool.isEmpty(), "size=" + pool.size() + " leak=" + leak);
            }
        } catch (Throwable t) {
            check("cardpool exclude", false, t.toString());
        }

        try {
            com.megacrit.cardcrawl.cards.AbstractCard maul2 = new chiya.enchant.card.MaulCard();
            Strike_Red srcAtk = new Strike_Red();
            srcAtk.upgrade();
            EnchantUtil.enchant(srcAtk, new SharpEnchant(), 3);
            EnchantUtil.copyUpgrade(srcAtk, maul2);
            EnchantUtil.copyEnchantments(srcAtk, maul2);
            float maulMod = CardModifierManager.onModifyDamage(maul2.baseDamage, maul2, null);
            Defend_Red srcDef = new Defend_Red();
            EnchantUtil.enchant(srcDef, new GoopyEnchant(), 1);
            com.megacrit.cardcrawl.cards.AbstractCard maul3 = new chiya.enchant.card.MaulCard();
            EnchantUtil.copyEnchantments(srcDef, maul3);
            boolean ok = maul2.upgraded && maul2.baseDamage == 6 && maul2.magicNumber == 3
                    && Math.abs(maulMod - 9f) < 0.001f
                    && CardModifierManager.modifiers(maul3).isEmpty();
            check("maul keeps upgrade + compatible enchant only", ok, "upgraded=" + maul2.upgraded
                    + " dmg=" + maul2.baseDamage + " modDmg=" + maulMod
                    + " incompatible=" + CardModifierManager.modifiers(maul3).size());
        } catch (Throwable t) {
            check("maul copy rules", false, t.toString());
        }

        try {
            Method av = chiya.enchant.relic.ArchaicToothRelic.class.getDeclaredMethod("ancientVersion", AbstractCard.class);
            av.setAccessible(true);
            Object b1 = av.invoke(null, new Bash());
            Object b2 = av.invoke(null, new com.megacrit.cardcrawl.cards.green.Neutralize());
            Object b3 = av.invoke(null, new com.megacrit.cardcrawl.cards.blue.Dualcast());
            Object b4 = av.invoke(null, new com.megacrit.cardcrawl.cards.purple.Eruption());
            Object b5 = av.invoke(null, new Strike_Red());
            Object b6 = av.invoke(null, new com.megacrit.cardcrawl.cards.purple.Vigilance());
            boolean ok = b1 instanceof chiya.enchant.card.BreakCard
                    && b2 instanceof chiya.enchant.card.SuppressCard
                    && b3 instanceof chiya.enchant.card.QuadcastCard
                    && b4 instanceof chiya.enchant.card.CataclysmCard
                    && b5 == null
                    && b6 instanceof chiya.enchant.card.SerenityCard;
            check("ArchaicTooth mapping", ok, b1 + "," + b2 + "," + b3 + "," + b4 + "," + b5 + "," + b6);
        } catch (Throwable t) {
            check("ArchaicTooth mapping", false, t.toString());
        }

        try {
            com.megacrit.cardcrawl.relics.AbstractRelic at = RelicLibrary.getRelic(chiya.enchant.relic.ArchaicToothRelic.ID);
            com.megacrit.cardcrawl.relics.AbstractRelic cl = RelicLibrary.getRelic(chiya.enchant.relic.ClawsRelic.ID);
            com.megacrit.cardcrawl.localization.RelicStrings ats = CardCrawlGame.languagePack.getRelicStrings(chiya.enchant.relic.ArchaicToothRelic.ID);
            com.megacrit.cardcrawl.localization.RelicStrings cls = CardCrawlGame.languagePack.getRelicStrings(chiya.enchant.relic.ClawsRelic.ID);
            boolean ok = at != null && cl != null && ats != null && cls != null
                    && "古老牙齿".equals(ats.NAME) && "利爪".equals(cls.NAME)
                    && at.tier == com.megacrit.cardcrawl.relics.AbstractRelic.RelicTier.BOSS
                    && cl.tier == com.megacrit.cardcrawl.relics.AbstractRelic.RelicTier.BOSS
                    && at.img != null && at.outlineImg != null && cl.img != null && cl.outlineImg != null
                    && ats.DESCRIPTIONS[0].contains("破击") && cls.DESCRIPTIONS[0].contains("撕咬");
            check("relic ArchaicTooth + Claws", ok, "at=" + (ats == null ? null : ats.NAME)
                    + " cl=" + (cls == null ? null : cls.NAME)
                    + " atImg=" + (at != null && at.img != null) + " clImg=" + (cl != null && cl.img != null));
        } catch (Throwable t) {
            check("relic ArchaicTooth + Claws", false, t.toString());
        }

        try {
            boolean ok = new chiya.enchant.card.BreakCard() instanceof chiya.enchant.card.AncientCard
                    && new chiya.enchant.card.SuppressCard() instanceof chiya.enchant.card.AncientCard
                    && new chiya.enchant.card.QuadcastCard() instanceof chiya.enchant.card.AncientCard
                    && new chiya.enchant.card.CataclysmCard() instanceof chiya.enchant.card.AncientCard
                    && new chiya.enchant.card.SerenityCard() instanceof chiya.enchant.card.AncientCard
                    && chiya.enchant.card.AncientCard.class.isAssignableFrom(chiya.enchant.card.BreakCard.class);
            check("ancient cards use AncientCard", ok, "5 ancient cards");
        } catch (Throwable t) {
            check("ancient cards use AncientCard", false, t.toString());
        }

        try {
            boolean ok = new chiya.enchant.card.MaulCard() instanceof chiya.enchant.card.Sts2ColorlessCard
                    && chiya.enchant.card.Sts2ColorlessCard.class.isAssignableFrom(chiya.enchant.card.MaulCard.class);
            check("colorless cards use Sts2ColorlessCard", ok, "Maul");
        } catch (Throwable t) {
            check("colorless cards use Sts2ColorlessCard", false, t.toString());
        }

        try {
            String[] bossAncientRelics = {"CardEnchant:ArchaicTooth", "CardEnchant:Claws", "CardEnchant:BeautifulBracelet",
                    "CardEnchant:ElectricShrymp", "CardEnchant:Glitter", "CardEnchant:NutritiousSoup",
                    "CardEnchant:PaelsClaw", "CardEnchant:PaelsGrowth", "CardEnchant:TriBoomerang"};
            int bad = 0;
            StringBuilder sb = new StringBuilder();
            for (String id : bossAncientRelics) {
                com.megacrit.cardcrawl.relics.AbstractRelic r = RelicLibrary.getRelic(id);
                if (r == null || r.tier != com.megacrit.cardcrawl.relics.AbstractRelic.RelicTier.BOSS) {
                    bad++;
                    sb.append(id).append("=").append(r == null ? "null" : r.tier).append(" ");
                }
            }
            com.megacrit.cardcrawl.relics.AbstractRelic st = RelicLibrary.getRelic("CardEnchant:SilkenTress");
            boolean silkenOk = st != null && st.tier == com.megacrit.cardcrawl.relics.AbstractRelic.RelicTier.SPECIAL;
            check("9 ancient relics BOSS tier + SilkenTress SPECIAL", bad == 0 && silkenOk,
                    "bad=" + bad + " silken=" + (st == null ? "null" : st.tier) + " " + sb);
        } catch (Throwable t) {
            check("9 ancient relics BOSS tier + SilkenTress SPECIAL", false, t.toString());
        }

        try {
            boolean ok = chiya.enchant.relic.AncientRelicActs.isAncient("CardEnchant:Glitter")
                    && chiya.enchant.relic.AncientRelicActs.isAllowed("CardEnchant:Glitter", 1) == false
                    && chiya.enchant.relic.AncientRelicActs.isAllowed("CardEnchant:Glitter", 2)
                    && chiya.enchant.relic.AncientRelicActs.isAncient("CardEnchant:ElectricShrymp")
                    && chiya.enchant.relic.AncientRelicActs.isAllowed("CardEnchant:ElectricShrymp", 1)
                    && chiya.enchant.relic.AncientRelicActs.isAllowed("CardEnchant:ElectricShrymp", 2) == false
                    && chiya.enchant.relic.AncientRelicActs.isAllowed("CardEnchant:ForgottenSoul", 1)
                    && !chiya.enchant.relic.AncientRelicActs.isAncient("CardEnchant:ForgottenSoul")
                    && chiya.enchant.relic.AncientRelicActs.isAncient("CardEnchant:SilkenTress")
                    && chiya.enchant.relic.AncientRelicActs.isStartOnly("CardEnchant:SilkenTress")
                    && !chiya.enchant.relic.AncientRelicActs.isAllowed("CardEnchant:SilkenTress", 1)
                    && !chiya.enchant.relic.AncientRelicActs.isAllowed("CardEnchant:SilkenTress", 2);
            check("ancient relic act restriction", ok,
                    "glitter1=" + chiya.enchant.relic.AncientRelicActs.isAllowed("CardEnchant:Glitter", 1)
                            + " glitter2=" + chiya.enchant.relic.AncientRelicActs.isAllowed("CardEnchant:Glitter", 2)
                            + " shrymp1=" + chiya.enchant.relic.AncientRelicActs.isAllowed("CardEnchant:ElectricShrymp", 1)
                            + " shrymp2=" + chiya.enchant.relic.AncientRelicActs.isAllowed("CardEnchant:ElectricShrymp", 2));
        } catch (Throwable t) {
            check("ancient relic act restriction", false, t.toString());
        }

        try {
            java.io.File jarFile = null;
            try {
                jarFile = new java.io.File(chiya.enchant.CardEnchantMod.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            } catch (Throwable ignored) {
            }
            if (jarFile == null || !jarFile.isFile()) {
                jarFile = new java.io.File("mods/CardEnchant.jar");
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
            check("ModTheSpire.json 3.2.12", json.contains("\"version\": \"3.2.12\""), "jar=" + jarFile.getName() + " len=" + json.length());
        } catch (Throwable t) {
            check("ModTheSpire.json 3.2.12", false, t.toString());
        }

        try {
            boolean ok = com.megacrit.cardcrawl.unlock.UnlockTracker.isCardSeen("CardEnchant:BladeOfInk")
                    && com.megacrit.cardcrawl.helpers.CardLibrary.getCard("CardEnchant:BladeOfInk").isSeen
                    && com.megacrit.cardcrawl.unlock.UnlockTracker.isCardSeen("CardEnchant:Cataclysm")
                    && com.megacrit.cardcrawl.helpers.CardLibrary.getCard("CardEnchant:Cataclysm").isSeen
                    && com.megacrit.cardcrawl.unlock.UnlockTracker.isRelicSeen("CardEnchant:ArchaicTooth")
                    && com.megacrit.cardcrawl.helpers.RelicLibrary.getRelic("CardEnchant:ArchaicTooth").isSeen
                    && com.megacrit.cardcrawl.unlock.UnlockTracker.isRelicSeen("CardEnchant:PaelsGrowth")
                    && com.megacrit.cardcrawl.helpers.RelicLibrary.getRelic("CardEnchant:PaelsGrowth").isSeen;
            check("all custom cards/relics marked seen", ok, "blade=" + com.megacrit.cardcrawl.helpers.CardLibrary.getCard("CardEnchant:BladeOfInk").isSeen
                    + " cataclysm=" + com.megacrit.cardcrawl.helpers.CardLibrary.getCard("CardEnchant:Cataclysm").isSeen
                    + " tooth=" + com.megacrit.cardcrawl.helpers.RelicLibrary.getRelic("CardEnchant:ArchaicTooth").isSeen
                    + " growth=" + com.megacrit.cardcrawl.helpers.RelicLibrary.getRelic("CardEnchant:PaelsGrowth").isSeen);
        } catch (Throwable t) {
            check("all custom cards/relics marked seen", false, t.toString());
        }

        try {
            com.megacrit.cardcrawl.localization.PowerStrings ps = CardCrawlGame.languagePack.getPowerStrings("CardEnchant:Restful");
            chiya.enchant.power.RestfulPower rp = new chiya.enchant.power.RestfulPower(null);
            float dmg = rp.atDamageReceive(10f, com.megacrit.cardcrawl.cards.DamageInfo.DamageType.NORMAL);
            boolean ok = ps != null && "休闲".equals(ps.NAME) && ps.DESCRIPTIONS != null && ps.DESCRIPTIONS.length > 0
                    && rp.region48 != null && rp.region128 != null
                    && "休闲".equals(rp.name) && rp.description != null && !rp.description.isEmpty()
                    && Math.abs(dmg - 10f) < 0.001f;
            check("power Restful", ok, "name=" + (ps == null ? null : ps.NAME) + " powerName=" + rp.name
                    + " r48=" + (rp.region48 != null) + " r128=" + (rp.region128 != null)
                    + " desc=" + rp.description + " dmg=" + dmg);
        } catch (Throwable t) {
            check("power Restful", false, t.toString());
        }

        // ---- enchant visuals: purple title + left tab icon ----
        try {
            Strike_Red visCard = new Strike_Red();
            boolean before = !chiya.enchant.EnchantVisuals.hasEnchantment(visCard)
                    && chiya.enchant.EnchantVisuals.titleColor(visCard) == null;
            CardModifierManager.addModifier(visCard, new SharpEnchant());
            com.badlogic.gdx.graphics.Color tc = chiya.enchant.EnchantVisuals.titleColor(visCard);
            boolean purple = tc != null && Math.abs(tc.r - 0xEE / 255f) < 0.01f
                    && Math.abs(tc.g - 0x82 / 255f) < 0.01f && Math.abs(tc.b - 0xEE / 255f) < 0.01f;
            boolean firstOk = chiya.enchant.EnchantVisuals.firstEnchantment(visCard) instanceof SharpEnchant;
            check("enchant visuals purple title", before && purple && firstOk,
                    "before=" + before + " color=" + tc + " first=" + chiya.enchant.EnchantVisuals.firstEnchantment(visCard));
        } catch (Throwable t) {
            check("enchant visuals purple title", false, t.toString());
        }

        try {
            String[] iconKeys = {"adroit", "clone", "corrupted", "glam", "goopy", "imbued", "inky", "instinct",
                    "momentum", "nimble", "perfect_fit", "royally_approved", "sharp", "slither",
                    "slumbering_essence", "souls_power", "sown", "spiral", "steady", "swift",
                    "tezcataras_ember", "vigorous"};
            int bad = 0;
            StringBuilder sb = new StringBuilder();
            for (String k : iconKeys) {
                com.badlogic.gdx.graphics.Texture t = com.megacrit.cardcrawl.helpers.ImageMaster.loadImage(
                        "images/card_enchant/enchant_icons/" + k + ".png");
                if (t == null) {
                    bad++;
                    sb.append(k).append(" ");
                }
            }
            com.badlogic.gdx.graphics.Texture tab = com.megacrit.cardcrawl.helpers.ImageMaster.loadImage(
                    "images/card_enchant/enchant_tab.png");
            check("enchant tab and 22 icons", bad == 0 && tab != null, "bad=" + bad + " tab=" + (tab != null) + " " + sb);
        } catch (Throwable t) {
            check("enchant tab and 22 icons", false, t.toString());
        }

        try {
            chiya.enchant.card.BreakCard bc = new chiya.enchant.card.BreakCard();
            chiya.enchant.card.SuppressCard sc = new chiya.enchant.card.SuppressCard();
            chiya.enchant.card.QuadcastCard qc = new chiya.enchant.card.QuadcastCard();
            chiya.enchant.card.CataclysmCard cc = new chiya.enchant.card.CataclysmCard();
            chiya.enchant.card.SerenityCard sec = new chiya.enchant.card.SerenityCard();
            boolean ok = bc.portrait != null && bc.portrait.packedHeight >= 400
                    && sc.portrait != null && sc.portrait.packedHeight >= 400
                    && qc.portrait != null && qc.portrait.packedHeight >= 400
                    && cc.portrait != null && cc.portrait.packedHeight >= 400
                    && sec.portrait != null && sec.portrait.packedHeight >= 400;
            check("ancient cards full-card art", ok, "break=" + (bc.portrait == null ? null : bc.portrait.packedWidth + "x" + bc.portrait.packedHeight)
                    + " suppress=" + (sc.portrait == null ? null : sc.portrait.packedHeight)
                    + " quadcast=" + (qc.portrait == null ? null : qc.portrait.packedHeight)
                    + " cataclysm=" + (cc.portrait == null ? null : cc.portrait.packedHeight)
                    + " serenity=" + (sec.portrait == null ? null : sec.portrait.packedHeight));
        } catch (Throwable t) {
            check("ancient cards full-card art", false, t.toString());
        }

        // ---- two-tone title (upgraded + enchanted) & popup title patch ----
        try {
            java.lang.reflect.Field cov = chiya.enchant.EnchantVisuals.class.getDeclaredField("UPGRADE_ACCENT_COVERAGE");
            cov.setAccessible(true);
            float v = cov.getFloat(null);
            boolean popupPatch = false;
            try {
                Class.forName("chiya.enchant.EnchantVisualPatches$EnchantedSingleViewTitlePatch");
                popupPatch = true;
            } catch (Throwable ignored) {
            }
            check("enchant two-tone upgrade accent", Math.abs(v - 0.4f) < 0.001f && popupPatch,
                    "coverage=" + v + " popupPatch=" + popupPatch);
        } catch (Throwable t) {
            check("enchant two-tone upgrade accent", false, t.toString());
        }

        LOG.info("DIAG DONE");
    }
}
