package chiya.enchant.relic;

import chiya.enchant.EnchantRelic;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.PowerTip;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/**
 * 华美发束：拾起时，失去所有金币。为第一次卡牌奖励中的所有牌附魔：华彩 1，之后失效。
 * counter 持久化状态：0 = 未触发，1 = 已触发（不显示计数）。
 */
public class SilkenTressRelic extends EnchantRelic {
    public static final String ID = "CardEnchant:SilkenTress";

    public SilkenTressRelic() {
        super(ID, "card_enchant/silken_tress.png", RelicTier.SPECIAL, LandingSound.CLINK);
        this.counter = 0;
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[counter >= 1 ? 1 : 0];
    }

    @Override
    public void updateDescription(AbstractPlayer.PlayerClass c) {
        this.description = getUpdatedDescription();
        this.tips.clear();
        this.tips.add(new PowerTip(this.name, this.description));
        this.initializeTips();
    }

    @Override
    public void onEquip() {
        if (AbstractDungeon.player != null && AbstractDungeon.player.gold > 0) {
            AbstractDungeon.player.loseGold(AbstractDungeon.player.gold);
        }
        flash();
    }

    public boolean isUsed() {
        return counter >= 1;
    }

    public void markUsed() {
        this.counter = 1;
        this.grayscale = true;
        updateDescription(null);
        flash();
    }

    @Override
    public void update() {
        super.update();
        if (counter >= 1 && !grayscale) {
            grayscale = true;
        }
    }

    @Override
    public void renderCounter(SpriteBatch sb, boolean inTopPanel) {
        // counter 仅用于存档状态，不显示数字
    }

    @Override
    public AbstractRelic makeCopy() {
        return new SilkenTressRelic();
    }
}
