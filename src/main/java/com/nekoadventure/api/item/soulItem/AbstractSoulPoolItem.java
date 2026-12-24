package com.nekoadventure.api.item.soulItem;

import com.nekoadventure.api.item.other.AbstractProPrototypeItem;
import com.nekoadventure.api.tool.ShiftKeyHelper;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;

//这个是全部筛选道具池的魂石总类
public abstract class AbstractSoulPoolItem extends AbstractSoulItem {
    public AbstractSoulPoolItem(Settings settings, int maxCharge) {
        super(settings, maxCharge);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (hand == Hand.MAIN_HAND) {
            return TypedActionResult.fail(stack);
        }
        else {
            if (player.getMainHandStack().getItem() instanceof AbstractProPrototypeItem){
                return TypedActionResult.success(stack);
            }
            return TypedActionResult.pass(stack);
        }
    }

    @Override
    public boolean onUseEffect(World world, PlayerEntity player, ItemStack stack) {
        return true;
    }

    public abstract List<Item> getStoragePoolItems(List<Item> inputPools, PlayerEntity player);

    @Override
    public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
        super.appendTooltip(stack, world, tooltip, context);
        if (ShiftKeyHelper.isShiftDown()) {
            tooltip.add(Text.of("用于筛选物品“道具原胚”储存的道具池的魂石，如果使用时按下shift则会反转筛选条件(如果可以)"));
        }
    }
}
