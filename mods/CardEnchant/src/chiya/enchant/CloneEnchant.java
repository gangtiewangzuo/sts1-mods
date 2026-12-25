package chiya.enchant;

/**
 * 克隆：本身没有战斗效果，只作为标记，让「佩尔的增生组织」提供的营火选项「克隆」能找到可复制的牌。
 */
public class CloneEnchant extends AbstractEnchantmentModifier {
    public static final String ID = PREFIX + "clone";

    public CloneEnchant() {
    }

    @Override
    public String key() {
        return "clone";
    }

    @Override
    public String displayName() {
        return EnchantText.t("克隆", "Clone");
    }

    @Override
    public String effectText(int stacks) {
        return EnchantText.t("这张牌能在休息处被复制", "This card can be cloned at a Rest Site");
    }

    @Override
    public boolean stackable() {
        return true;
    }
}
