package chiya.sts2port.action;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;

import java.util.ArrayList;

/**
 * 阶段4 通用卡牌选择效果：打开卡牌奖励/发现界面，等待玩家选择后回调。
 * standardReward=true 时使用原版卡牌奖励界面（选中的牌自动入手，可跳过）；
 * 否则使用发现界面（通过 onPick/onSkip 自定义处理）。
 */
public class Sts2CardChoiceEffect extends AbstractGameEffect {
    private final ArrayList<AbstractCard> choices;
    private final String prompt;
    private final boolean skippable;
    private final boolean standardReward;
    private boolean opened = false;
    private boolean finished = false;

    public Sts2CardChoiceEffect(ArrayList<AbstractCard> choices, String prompt, boolean skippable, boolean standardReward) {
        this.choices = choices;
        this.prompt = prompt;
        this.skippable = skippable;
        this.standardReward = standardReward;
        this.duration = 0.0f;
    }

    protected void onPick(AbstractCard card) {
    }

    protected void onSkip() {
    }

    protected void onDone() {
    }

    @Override
    public void update() {
        if (!opened) {
            opened = true;
            if (AbstractDungeon.screen != AbstractDungeon.CurrentScreen.NONE
                    && AbstractDungeon.screen != AbstractDungeon.CurrentScreen.CARD_REWARD) {
                AbstractDungeon.previousScreen = AbstractDungeon.screen;
            }
            if (standardReward) {
                AbstractDungeon.cardRewardScreen.open(choices, null, prompt);
            } else {
                AbstractDungeon.cardRewardScreen.customCombatOpen(choices, prompt, skippable);
            }
            return;
        }
        if (AbstractDungeon.screen == AbstractDungeon.CurrentScreen.CARD_REWARD) {
            return;
        }
        if (!finished) {
            finished = true;
            if (standardReward) {
                onDone();
            } else {
                AbstractCard c = AbstractDungeon.cardRewardScreen.discoveryCard;
                AbstractDungeon.cardRewardScreen.discoveryCard = null;
                if (c != null) {
                    onPick(c);
                } else {
                    onSkip();
                }
                onDone();
            }
        }
        this.isDone = true;
    }

    @Override
    public void render(SpriteBatch sb) {
    }

    @Override
    public void dispose() {
    }
}
