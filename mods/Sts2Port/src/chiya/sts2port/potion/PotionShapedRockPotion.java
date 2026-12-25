package chiya.sts2port.potion;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.PowerTip;
import com.megacrit.cardcrawl.localization.PotionStrings;
import com.megacrit.cardcrawl.potions.AbstractPotion;

/** 药水形状的石头（石化蟾蜍生成）：对一名敌人造成 15 点伤害。 */
public class PotionShapedRockPotion extends AbstractPotion {
    public static final String POTION_ID = "Sts2Port:PotionShapedRock";
    private static final PotionStrings potionStrings = CardCrawlGame.languagePack.getPotionString(POTION_ID);

    public PotionShapedRockPotion() {
        super(potionStrings.NAME, POTION_ID, AbstractPotion.PotionRarity.PLACEHOLDER, AbstractPotion.PotionSize.SPHERE, AbstractPotion.PotionColor.ANCIENT);
        this.isThrown = true;
        this.targetRequired = true;
    }

    @Override
    public void initializeData() {
        this.potency = this.getPotency();
        this.description = potionStrings.DESCRIPTIONS[0] + this.potency + potionStrings.DESCRIPTIONS[1];
        this.tips.clear();
        this.tips.add(new PowerTip(this.name, this.description));
    }

    @Override
    public void use(AbstractCreature target) {
        DamageInfo info = new DamageInfo(AbstractDungeon.player, this.potency, DamageInfo.DamageType.THORNS);
        info.applyEnemyPowersOnly(target);
        this.addToBot(new DamageAction(target, info, AbstractGameAction.AttackEffect.BLUNT_HEAVY));
    }

    @Override
    public int getPotency(int ascensionLevel) {
        return 15;
    }

    @Override
    public AbstractPotion makeCopy() {
        return new PotionShapedRockPotion();
    }
}
