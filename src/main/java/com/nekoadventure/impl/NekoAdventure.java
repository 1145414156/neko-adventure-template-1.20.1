package com.nekoadventure.impl;

import com.nekoadventure.api.tool.NekoAdventureConstants;
import com.nekoadventure.impl.block.ModBlocks;
import com.nekoadventure.impl.block.blockentity.ModBlockEntityTypes;
import com.nekoadventure.impl.effect.ModStatusEffects;
import com.nekoadventure.impl.entity.ModEntities;
import com.nekoadventure.impl.entity.missile.MissileHooksRegistrar;
import com.nekoadventure.impl.event.ModEvents;
import com.nekoadventure.impl.item.ModItems;
import com.nekoadventure.impl.item.itemGroup.ModItemGroups;
import com.nekoadventure.impl.network.item.NekoPackageDataNetworking;
import com.nekoadventure.impl.network.maze.SpawnMobBlockIdInputNetworking;
import com.nekoadventure.impl.network.maze.StoredMobBlockNetworking;
import com.nekoadventure.impl.particle.ModParticleTypes;
import com.nekoadventure.impl.sound.ModSoundEvents;
import com.nekoadventure.impl.villager.ModTrades;
import net.fabricmc.api.ModInitializer;

/**
 * 放一只小猫在这里
 * 如果说看代码累了（包括我）可以来摸摸这只可爱的小猫qwq
 *   /\     /\
 * (≽^ ⦁ ⩊ ⦁ ^≼)
 **/
public class NekoAdventure implements ModInitializer {
	@Override
	public void onInitialize() {
		ModItems.initialize();
		ModTrades.registerTrades();
		ModBlocks.initialize();
		ModStatusEffects.initialize();
		ModBlockEntityTypes.initialize();
		ModSoundEvents.initialize();
		ModItemGroups.registerGroups();
		ModEvents.initialize();
		NekoPackageDataNetworking.registerServerReceivers();
		SpawnMobBlockIdInputNetworking.registerServerReceivers();
		StoredMobBlockNetworking.registerServerReceivers();
		ModParticleTypes.initialize();

		ModEntities.initialize();
		MissileHooksRegistrar.ensureRegistered();

		NekoAdventureConstants.LOGGER.info("create by Inf;version:0.1.3.pre");
	}
}