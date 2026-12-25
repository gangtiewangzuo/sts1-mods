package chiya.sts2port.potion;

import com.megacrit.cardcrawl.actions.watcher.PressEndTurnButtonAction;
import com.megacrit.cardcrawl.actions.watcher.SkipEnemiesTurnAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.PowerTip;
import com.megacrit.cardcrawl.localization.PotionStrings;
import com.megacrit.cardcrawl.potions.AbstractPotion;
import com.megacrit.cardcrawl.rooms.AbstractRoom;

/** 龙涎香（涅奥的牺牲提供）：回复 50% 最大生命值；战斗中额外进行一个回合。 */
public class AmbergrisPotion extends AbstractPotion {
    public static final String POTION_ID = "Sts2Port:Ambergris";
    private static final PotionStrings potionStrings = CardCrawlGame.languagePack.getPotionString(POTION_ID);

    public AmbergrisPotion() {
        super(potionStrings.NAME, POTION_ID, AbstractPotion.PotionRarity.PLACEHOLDER, AbstractPotion.PotionSize.SPHERE, AbstractPotion.PotionColor.ANCIENT);
        this.isThrown = false;
        this.targetRequired = false;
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
        AbstractDungeon.player.heal((int) (AbstractDungeon.player.maxHealth * this.potency / 100.0f));
        if (AbstractDungeon.getCurrRoom() != null && AbstractDungeon.getCurrRoom().phase == AbstractRoom.RoomPhase.COMBAT) {
            this.addToBot(new SkipEnemiesTurnAction());
            this.addToBot(new PressEndTurnButtonAction());
        }
    }

    @Override
    public int getPotency(int ascensionLevel) {
        return 50;
    }

    @Override
    public AbstractPotion makeCopy() {
        return new AmbergrisPotion();
    }
}
