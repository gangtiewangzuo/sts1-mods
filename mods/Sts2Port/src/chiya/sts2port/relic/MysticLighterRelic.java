package chiya.sts2port.relic;

import basemod.abstracts.CustomRelic;
import chiya.sts2port.*;
import chiya.sts2port.action.*;
import chiya.sts2port.card.*;
import chiya.sts2port.orbs.*;
import chiya.sts2port.power.*;
import chiya.sts2port.potion.PotionShapedRockPotion;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.*;
import com.megacrit.cardcrawl.actions.defect.*;
import com.megacrit.cardcrawl.actions.utility.*;
import com.megacrit.cardcrawl.actions.unique.LoseEnergyAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.cards.tempCards.Shiv;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.*;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.orbs.*;
import com.megacrit.cardcrawl.potions.*;
import com.megacrit.cardcrawl.powers.*;
import com.megacrit.cardcrawl.relics.*;
import com.megacrit.cardcrawl.rewards.RewardItem;
import com.megacrit.cardcrawl.rooms.*;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndAddToHandEffect;

import java.util.ArrayList;

public class MysticLighterRelic extends CustomRelic {
    public static final String ID = "Sts2Port:MysticLighter";

    public MysticLighterRelic() {
        super(ID, "sts2port/mystic_lighter.png", RelicTier.SHOP, LandingSound.FLAT);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    private static boolean isEnchanted(AbstractCard c) {
        try {
            for (basemod.abstracts.AbstractCardModifier m : basemod.helpers.CardModifierManager.modifiers(c)) {
                if (m != null) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    @Override
    public float atDamageModify(float damage, AbstractCard c) {
        if (c != null && c.type == AbstractCard.CardType.ATTACK && isEnchanted(c)) {
            return damage + 9.0f;
        }
        return damage;
    }

    @Override
    public AbstractRelic makeCopy() {
        return new MysticLighterRelic();
    }
}
