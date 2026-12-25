package chiya.sts2port.action;

import chiya.sts2port.Sts2Text;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardAndAddToHandEffect;

import java.util.ArrayList;

/** 飞溅：从 3 张其他角色的攻击牌中选择 1 张加入手牌，本回合耗能变为 0。 */
public class SplashAction extends AbstractGameAction {
    private boolean retrieveCard = false;
    private final boolean upgraded;

    public SplashAction(boolean upgraded) {
        this.upgraded = upgraded;
        this.actionType = ActionType.CARD_MANIPULATION;
        this.duration = Settings.ACTION_DUR_FAST;
    }

    private ArrayList<AbstractCard> generate() {
        ArrayList<AbstractCard> pool = new ArrayList<AbstractCard>();
        AbstractCard.CardColor own = AbstractDungeon.player.getCardColor();
        for (CardLibrary.LibraryType lt : new CardLibrary.LibraryType[]{CardLibrary.LibraryType.RED, CardLibrary.LibraryType.GREEN,
                CardLibrary.LibraryType.BLUE, CardLibrary.LibraryType.PURPLE}) {
            for (AbstractCard c : CardLibrary.getCardList(lt)) {
                if (c.type == AbstractCard.CardType.ATTACK && c.color != own
                        && c.rarity != AbstractCard.CardRarity.SPECIAL && c.rarity != AbstractCard.CardRarity.CURSE) {
                    pool.add(c);
                }
            }
        }
        ArrayList<AbstractCard> res = new ArrayList<AbstractCard>();
        int guard = 0;
        while (res.size() < 3 && !pool.isEmpty() && guard < 200) {
            guard++;
            AbstractCard tmp = pool.get(AbstractDungeon.cardRandomRng.random(pool.size() - 1)).makeCopy();
            boolean dupe = false;
            for (AbstractCard c : res) {
                if (c.cardID.equals(tmp.cardID)) {
                    dupe = true;
                    break;
                }
            }
            if (dupe) {
                continue;
            }
            if (this.upgraded) {
                tmp.upgrade();
            }
            res.add(tmp);
        }
        return res;
    }

    @Override
    public void update() {
        if (this.duration == Settings.ACTION_DUR_FAST) {
            ArrayList<AbstractCard> choices = this.generate();
            if (choices.isEmpty()) {
                this.isDone = true;
                return;
            }
            AbstractDungeon.cardRewardScreen.customCombatOpen(choices, Sts2Text.chooseCard(), true);
            this.tickDuration();
            return;
        }
        if (!this.retrieveCard) {
            if (AbstractDungeon.cardRewardScreen.discoveryCard != null) {
                AbstractCard chosen = AbstractDungeon.cardRewardScreen.discoveryCard.makeStatEquivalentCopy();
                chosen.setCostForTurn(0);
                chosen.current_x = -1000.0f * Settings.xScale;
                if (AbstractDungeon.player.hand.size() < 10) {
                    AbstractDungeon.effectList.add(new ShowCardAndAddToHandEffect(chosen,
                            (float) Settings.WIDTH / 2.0f, (float) Settings.HEIGHT / 2.0f));
                }
                AbstractDungeon.cardRewardScreen.discoveryCard = null;
            }
            this.retrieveCard = true;
        }
        this.tickDuration();
    }
}
