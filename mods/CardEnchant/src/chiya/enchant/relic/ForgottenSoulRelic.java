package chiya.enchant.relic;

import chiya.enchant.EnchantRelic;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rooms.AbstractRoom;

/** 遗忘之魂（事件遗物）：每当你消耗一张牌，随机对一名敌人造成 1 点伤害。 */
public class ForgottenSoulRelic extends EnchantRelic {
    public static final String ID = "CardEnchant:ForgottenSoul";

    public ForgottenSoulRelic() {
        super(ID, "card_enchant/forgotten_soul.png", RelicTier.SPECIAL, LandingSound.MAGICAL);
    }

    @Override
    public String getUpdatedDescription() {
        return DESCRIPTIONS[0];
    }

    @Override
    public void onExhaust(AbstractCard card) {
        if (AbstractDungeon.player == null || AbstractDungeon.actionManager == null) {
            return;
        }
        try {
            AbstractRoom room = AbstractDungeon.getCurrRoom();
            if (room == null || room.phase != AbstractRoom.RoomPhase.COMBAT || room.monsters == null) {
                return;
            }
            AbstractMonster m = AbstractDungeon.getMonsters().getRandomMonster(null, true, AbstractDungeon.cardRandomRng);
            if (m == null) {
                return;
            }
            flash();
            AbstractDungeon.actionManager.addToBottom(new DamageAction(m,
                    new DamageInfo(AbstractDungeon.player, 1, DamageInfo.DamageType.THORNS),
                    AbstractGameAction.AttackEffect.BLUNT_LIGHT));
        } catch (Throwable ignored) {
        }
    }

    @Override
    public AbstractRelic makeCopy() {
        return new ForgottenSoulRelic();
    }
}
