package com.nekoadventure.api.item.soulItem;

import com.nekoadventure.api.tool.ShiftKeyHelper;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;


//这个是所有魂石类道具的全部基础类
//魂石具有以下特性：
//1.默认耐久为0，需要充能满才能使用
//2.只能使用一次（除非有特别说明）
//3.通过清理房间完成的时候充能一次（除非有特别说明）
//做个比喻：类似于以撒的结合里面的卡牌+药丸+主动道具的结合体
public abstract class AbstractSoulItem extends Item {
    protected Text text;
    private final int maxCharge;

    public  AbstractSoulItem(Settings settings, int maxCharge) {
        super(settings.maxDamage(maxCharge));
        this.maxCharge = maxCharge;
    }

    // 返回true表示效果已生效，魂石会被消耗
    public abstract boolean onUseEffect(World world, PlayerEntity player, ItemStack stack);
    public boolean isFullyCharged(ItemStack stack) {
        return stack.getDamage() == 0;
    }

    public void addCharged(ItemStack stack, int amount) {
        // 拿原版的耐久系统当充能了
        if (maxCharge == 0) {return;}
        int currentDamage = stack.getDamage();
        int newDamage = Math.max(0, currentDamage - amount);
        stack.setDamage(newDamage);
    }
    public void setCharged(ItemStack stack, int amount) {
        if (maxCharge == 0) {return;}
        stack.setDamage(Math.max(0,amount));
    }
    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        // 只允许主手使用
        if (hand != Hand.MAIN_HAND) {
            return TypedActionResult.fail(player.getStackInHand(hand));
        }

        ItemStack stack = player.getStackInHand(hand);

            if (!world.isClient) {
                // 检查是否满充能（满耐久）
                if (!isFullyCharged(stack)) {
                    return TypedActionResult.fail(stack);
                }

                // 效果未生效时不消耗魂石
                if (!onUseEffect(world, player, stack)) {
                    return TypedActionResult.fail(stack);
                }

                stack.decrement(1);

                player.getWorld().playSound(null, player.getBlockPos(), SoundEvents.BLOCK_GLASS_BREAK, SoundCategory.PLAYERS, 1.0F, 1.0F);

                return TypedActionResult.success(stack);
            }
        return TypedActionResult.fail(stack);
    }
    // 满充能时发光
    @Override
    public boolean hasGlint(ItemStack stack) {
        return isFullyCharged(stack);
    }

    @Override
    public boolean isItemBarVisible(ItemStack stack) {return true;}


    @Override
    public ItemStack getDefaultStack() {
        ItemStack stack = new ItemStack(this);
        if (maxCharge==0){return stack;}
        stack.setDamage(maxCharge);
        return stack;
    }
    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        super.appendTooltip(stack, world, tooltip, context);
        if (!ShiftKeyHelper.isShiftDown()) {
            tooltip.add(Text.of("按住Shift显示描述").copy().formatted(Formatting.GRAY));
            return;
        }
        if (text!=null) {
            tooltip.add(text);
        }
    }
}
