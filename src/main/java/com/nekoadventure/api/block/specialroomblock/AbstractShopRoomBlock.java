package com.nekoadventure.api.block.specialroomblock;

import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.List;
import java.util.Random;

public abstract class AbstractShopRoomBlock extends AbstractRoomBlock {
    public AbstractShopRoomBlock(Settings settings) {
        super(settings);
        setItemProbabilities(40, 35, 17, 8);
    }

    /** 判断物品堆是否为道具（nekoItem） */
    protected abstract boolean isNekoItem(ItemStack stack);

    /** 在指定物品底座上生成并保存一个道具 */
    protected abstract void generateItemForBase(ServerWorld world, BlockPos basePos,
                                                int common, int uncommon, int rare, int epic);

    /** 读取指定物品底座上储存的物品 */
    protected abstract ItemStack getItemForBase(World world, BlockPos basePos);

    /** 设置指定物品底座上储存的物品 */
    protected abstract void setItemForBase(World world, BlockPos basePos, ItemStack stack);

    /** 设置指定物品底座所需金币数 */
    protected abstract void setRequiredCoinsForBase(World world, BlockPos basePos, int coins);

    /** 随机生成一个魂石堆 */
    protected abstract ItemStack summonRandomSoulItem(World world);

    /** 创建缠魂物质堆 */
    protected abstract ItemStack createBindingSoulSubstanceStack();

    @Override
    public void placeOn(BlockPos pos, LivingEntity player) {
        World world=player.getWorld();
        if (!world.isClient) {
            putPriceOnWhichItemBaseCount(world, pos);
        }
    }

    private void putPriceOnWhichItemBaseCount(World world, BlockPos pos){
        List<BlockPos> itemBases=scanItemBase(world,pos);
        int itemBaseCount=itemBases.size();
        if (itemBaseCount!=0){
            putNekoItem(itemBases,world);
            putOtherItem(itemBases,world);
        }
        for (BlockPos base : itemBases) {
            if (isNekoItem(getItemForBase(world, base))) {
                setRequiredCoinsForBase(world, base, world.getRandom().nextInt(10)+7);
            } else {
                setRequiredCoinsForBase(world, base, 3);
            }
        }
    }

    private void putNekoItem(List<BlockPos> itemBases,World world){
        int[] probabilities = getItemProbabilities();
        if (itemBases.size()<=3){
            generateItemForBase(world, itemBases.get(0), probabilities);
        }
        else {
            for (int i=0;i<=(Math.min(itemBases.size()-2,3));i++){
                generateItemForBase(world, itemBases.get(i), probabilities);
            }
        }
    }

    private void putOtherItem(List<BlockPos> itemBases,World world){
        for (BlockPos base : itemBases) {
            if (!isNekoItem(getItemForBase(world, base))) {
                Random rand = new Random();
                switch (rand.nextInt(3)) {
                    case 0 -> setItemForBase(world, base, summonRandomSoulItem(world));
                    case 1 -> setItemForBase(world, base, giveRandomOreItem(world));
                    case 2 -> setItemForBase(world, base, createBindingSoulSubstanceStack());
                }
            }
        }
    }

    private void generateItemForBase(World world, BlockPos basePos, int[] probabilities) {
        if (world instanceof ServerWorld serverWorld) {
            generateItemForBase(serverWorld, basePos,
                    probabilities[0], probabilities[1], probabilities[2], probabilities[3]);
        }
    }

    private ItemStack giveRandomOreItem(World world) {
        List<Item> oreItems = List.of(
                Items.COAL,
                Items.IRON_INGOT,
                Items.GOLD_INGOT,
                Items.COPPER_INGOT,
                Items.LAPIS_LAZULI,
                Items.REDSTONE,
                Items.EMERALD,
                Items.DIAMOND,
                Items.NETHERITE_SCRAP
        );
        return new ItemStack(oreItems.get(world.getRandom().nextInt(oreItems.size())));
    }
}
