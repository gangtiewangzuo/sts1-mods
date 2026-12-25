package chiya.sts2port.action;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

import java.util.ArrayList;
import java.util.Collections;

/** 天选：将抽牌堆中的随机稀有牌（最多补满手牌）加入手牌。 */
public class AnointedAction extends AbstractGameAction {
    public AnointedAction() {
        this.actionType = ActionType.CARD_MANIPULATION;
    }

    @Override
    public void update() {
        int slots = 10 - (AbstractDungeon.player.hand.size() - 1);
        if (slots > 0) {
            ArrayList<AbstractCard> rares = new ArrayList<AbstractCard>();
            for (AbstractCard c : AbstractDungeon.player.drawPile.group) {
                if (c.rarity == AbstractCard.CardRarity.RARE) {
                    rares.add(c);
                }
            }
            Collections.shuffle(rares, new java.util.Random(AbstractDungeon.cardRandomRng.randomLong()));
            for (int i = 0; i < rares.size() && i < slots; i++) {
                AbstractDungeon.player.drawPile.moveToHand(rares.get(i), AbstractDungeon.player.drawPile);
            }
        }
        this.isDone = true;
    }
}
