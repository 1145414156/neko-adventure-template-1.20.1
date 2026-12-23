package com.nekoadventure.api.tool.mazeapart;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

import java.util.Random;


//清理房间后的奖励发放
public abstract class ClearRoomIssueRewardManager {
    private final Random random = new Random();

    // ===================== 抽象方法：由 impl 层提供具体物品与奖励逻辑 =====================

    /** 判断物品是否为魂石 */
    protected abstract boolean isSoulItem(ItemStack stack);

    /** 为魂石充能 */
    protected abstract void chargeSoulItem(ItemStack stack, int amount);

    /** 判断玩家副手纸盒是否携带电池 */
    protected abstract boolean hasBatteryInNekoPackage(PlayerEntity player);

    /** 创建缠魂物质堆 */
    protected abstract ItemStack createBindingSoulSubstanceStack();

    /** 创建金币堆 */
    protected abstract ItemStack createCoinStack();

    /** 随机生成一个魂石堆 */
    protected abstract ItemStack summonRandomSoulItem(World world);

    /** 从全部道具池中抽取一次随机道具 */
    protected abstract void rewardRandomAllPoolItem(ServerWorld world, PlayerEntity player);

    public void apply(PlayerEntity player, World world) {

        //魂石充能
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (isSoulItem(stack)) {
                chargeSoulItem(stack, 1);
            }
        }

        //电池的特殊充能
        if (hasBatteryInNekoPackage(player)) {
            for (int i = 0; i < player.getInventory().size(); i++) {
                ItemStack stack = player.getInventory().getStack(i);
                if (isSoulItem(stack) && random.nextBoolean()) {
                    chargeSoulItem(stack, 1);
                }
            }
            if (world instanceof ServerWorld serverWorld) {
                serverWorld.spawnParticles(ParticleTypes.ELECTRIC_SPARK,
                        player.getX(), player.getY()+1, player.getZ(), 10, 0.5, 0.5, 0.5, 0.1);
            }
        }

        int num = random.nextInt(100) + 1;
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.INSTANT_HEALTH,5,10,true,false));
        //10%:回满饱食度
        if (num <=10){
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SATURATION, 10, 10,false, false,false));
        }
        //31%:给予玩家缠魂物质
        else if (num <= 41) {
            player.giveItemStack(createBindingSoulSubstanceStack());
        }
        //34%:给予玩家随机金币(4~9)
        else if (num <= 75) {
            int coinCount = random.nextInt(6) + 4;
            for (int z = 0; z < coinCount; z++) {
                player.giveItemStack(createCoinStack());
            }
        }
        //15%:给予玩家随机魂石
        else if (num <= 90) {
            player.giveItemStack(summonRandomSoulItem(world));
        }
        //5%:给予玩家随机道具(从全部池中抽取)
        else if (num <=95) {
            if (world instanceof ServerWorld serverWorld) {
                rewardRandomAllPoolItem(serverWorld, player);
            }
        }
        //5%:给予玩家随机道具(从全部池中抽取)，和一个魂石
        else {
            player.giveItemStack(summonRandomSoulItem(world));
            if (world instanceof ServerWorld serverWorld) {
                rewardRandomAllPoolItem(serverWorld, player);
            }
        }
    }
}
