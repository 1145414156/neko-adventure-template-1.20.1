package com.nekoadventure;

import com.nekoadventure.block.ModBlocks;
import com.nekoadventure.block.blockentity.ModBlockEntityTypes;
import com.nekoadventure.effect.ModStatusEffects;
import com.nekoadventure.entity.ModEntities;
import com.nekoadventure.event.ModEvents;
import com.nekoadventure.item.ModItems;
import com.nekoadventure.item.itemGroup.ModItemGroups;
import com.nekoadventure.network.item.NekoPackageDataNetworking;
import com.nekoadventure.network.maze.SpawnMobBlockIdInputNetworking;
import com.nekoadventure.network.maze.StoredMobBlockNetworking;
import com.nekoadventure.particle.ModParticleTypes;
import com.nekoadventure.sound.ModSoundEvents;
import com.nekoadventure.villager.ModTrades;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 放一只小猫在这里
 * 如果说看代码累了（包括我）可以来摸摸这只可爱的小猫qwq
 *   /\     /\
 * (≽^ ⦁ ⩊ ⦁ ^≼)
 **/
public class NekoAdventure implements ModInitializer {
	public static final String MOD_ID = "neko-adventure";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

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

		LOGGER.info("create by Inf;version:0.1.3");
	}
}