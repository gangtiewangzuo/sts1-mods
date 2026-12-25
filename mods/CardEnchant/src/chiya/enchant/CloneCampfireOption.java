package chiya.enchant;

import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.ui.campfire.AbstractCampfireOption;

/**
 * 营火选项「克隆」：将所有带有克隆附魔的牌复制一次（由佩尔的增生组织添加）。
 */
public class CloneCampfireOption extends AbstractCampfireOption {
    private static final String IMG = "images/ui/campfire/card_enchant_clone.png";

    public CloneCampfireOption() {
        this.label = EnchantText.t("克隆", "Clone");
        this.description = EnchantText.t("将所有带有克隆附魔的牌复制一次。", "Duplicate all cards with Clone once.");
        this.usable = true;
        this.img = ImageMaster.loadImage(IMG);
    }

    @Override
    public void useOption() {
        if (this.usable) {
            AbstractDungeon.effectList.add(new CloneCampfireEffect());
        }
    }
}
