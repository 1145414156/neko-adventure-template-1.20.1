package com.nekoadventure.impl;


import com.nekoadventure.api.screenfx.client.ScreenEffectsClient;
import com.nekoadventure.api.tool.NekoAdventureConstants;
import com.nekoadventure.impl.block.ModBlocks;
import com.nekoadventure.impl.block.blockentity.ItemBaseBlockEntityRenderer;
import com.nekoadventure.impl.block.blockentity.ModBlockEntityTypes;
import com.nekoadventure.impl.block.blockentity.RerollFurnaceBlockEntityRenderer;
import com.nekoadventure.impl.block.blockentity.ResetFurnaceBlockEntityRenderer;
import com.nekoadventure.impl.client.ShowItemPoolKeyHelper;
import com.nekoadventure.api.tool.ShiftKeyHelper;
import com.nekoadventure.impl.entity.ModEntityRenderer;
import com.nekoadventure.api.item.nekoItem.AbstractNekoItem;
import com.nekoadventure.impl.keyboard.ModKeyBoard;
import com.nekoadventure.impl.network.item.ClientNekoPackageDataHandler;
import com.nekoadventure.impl.network.maze.ClientMobIdInputHandler;
import com.nekoadventure.impl.network.maze.ClientMonumentCreditsHandler;
import com.nekoadventure.impl.network.maze.ClientScreenEffectHandler;
import com.nekoadventure.impl.network.maze.ClientStoredMobBlockNetworking;
import com.nekoadventure.api.tool.itemApart.SpawnRandomNekoItems;
import com.nekoadventure.impl.particle.ModClientParticle;
import com.nekoadventure.impl.sound.BossMusicHandler;
import com.nekoadventure.impl.ui.NekoBossBars;
import com.nekoadventure.impl.ui.NekoPackageScreen;
import com.nekoadventure.impl.ui.PropPrototypePoolScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.PreparableModelLoadingPlugin;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.resource.ResourceManager;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class NekoAdventureClient implements ClientModInitializer {

	private record ItemPoolTag(TagKey<Item> tag, String displayName, Formatting color) {
	}

	private static final List<ItemPoolTag> ITEM_POOL_TAGS = List.of(
			new ItemPoolTag(SpawnRandomNekoItems.TREASURE_POOL, "宝箱池", Formatting.GREEN),
			new ItemPoolTag(SpawnRandomNekoItems.SHOP_POOL, "商店池", Formatting.GOLD),
			new ItemPoolTag(SpawnRandomNekoItems.BOSS_POOL, "首领池", Formatting.BLUE),
			new ItemPoolTag(SpawnRandomNekoItems.FORGE_POOL, "锻造池", Formatting.WHITE),
			new ItemPoolTag(SpawnRandomNekoItems.FOOD_POOL, "食物池", Formatting.RED),
			new ItemPoolTag(SpawnRandomNekoItems.GAMBLE_POOL, "赌博池", Formatting.DARK_AQUA),
			new ItemPoolTag(SpawnRandomNekoItems.SOUL_POOL, "魂石池", Formatting.LIGHT_PURPLE),
			new ItemPoolTag(SpawnRandomNekoItems.CONCEAL_POOL, "隐藏池", Formatting.YELLOW)
	);

	@Override
	public void onInitializeClient() {
		ShiftKeyHelper.setShiftDownSupplier(Screen::hasShiftDown);
		BlockEntityRendererFactories.register(ModBlockEntityTypes.ITEM_BASE_BLOCK_ENTITY, ctx -> new ItemBaseBlockEntityRenderer());
		BlockEntityRendererFactories.register(ModBlockEntityTypes.REROLL_FURNACE_BLOCK_ENTITY,ctx -> new RerollFurnaceBlockEntityRenderer());
		BlockEntityRendererFactories.register(ModBlockEntityTypes.RESET_FURNACE_BLOCK_ENTITY,ctx -> new ResetFurnaceBlockEntityRenderer());

		HudRenderCallback.EVENT.register(new NekoPackageScreen());

		ModKeyBoard.register();
		ShowItemPoolKeyHelper.setKeyNameSupplier(ModKeyBoard::getShowItemPoolKeyName);

		ItemTooltipCallback.EVENT.register((stack, context, lines) -> {
			if (!(stack.getItem() instanceof AbstractNekoItem)) {
				return;
			}
			if (ModKeyBoard.isShowItemPoolKeyDown() || PropPrototypePoolScreen.isShowing()) {
				appendItemPoolTooltip(stack, lines);
			} else {
				lines.add(Text.literal("按住").formatted(Formatting.DARK_GRAY)
						.append(ModKeyBoard.getShowItemPoolKeyName())
						.append(Text.literal("查看道具池")).formatted(Formatting.DARK_GRAY));
			}
		});

		ClientMonumentCreditsHandler.init();
		ClientMobIdInputHandler.init();
		ClientStoredMobBlockNetworking.init();
		ClientScreenEffectHandler.register();
		ScreenEffectsClient.register();
		ClientNekoPackageDataHandler.init();
		ModClientParticle.init();
		NekoBossBars.init();
		BossMusicHandler.init();

		ModEntityRenderer.register();
		ModelLoadingPlugin.register(context -> {for (int i = 0; i <= 20; i++) {context.addModels(new Identifier(NekoAdventureConstants.MOD_ID, "item/zenith_sword_" + i));}});

		// 因为本人是懒逼所以说写了一个统一注册json模型的代码，是为了给MissileModelType.JSON_MODEL服务的
		// (因为这个的作用就是将json储存的文件渲染出来，不事先注册会导致一些问题，主要是觉得json模型也可以好好利用一下，就做了一个)
		PreparableModelLoadingPlugin.register(
				(resourceManager, executor) -> CompletableFuture.supplyAsync(
						() -> collectModelIds(resourceManager), executor),
				(ids, context) -> context.addModels(ids));

		BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getTranslucent(),
				ModBlocks.ROLL_ITEM_BLOCK, ModBlocks.SLOT_MACHINE_BLOCK,
				ModBlocks.WISH_POOL_BLOCK,ModBlocks.SPAWN_MOB_BLOCK,
				ModBlocks.RESET_FURNACE_BLOCK,ModBlocks.REROLL_FURNACE_BLOCK,
				ModBlocks.TP_DUNGEON_BLOCK,ModBlocks.ITEM_BASE_BLOCK,
				ModBlocks.MONUMENT_BLOCK,ModBlocks.TP_NEXT_LEVEL_BLOCK);

	}

	private static List<Identifier> collectModelIds(ResourceManager resourceManager) {
		List<Identifier> ids = new ArrayList<>();
		resourceManager.findResources("models", path -> path.getPath().endsWith(".json"))
				.keySet().forEach(resourceId -> {
					if (!NekoAdventureConstants.MOD_ID.equals(resourceId.getNamespace())) {
						return;
					}
					String path = resourceId.getPath();
					ids.add(new Identifier(resourceId.getNamespace(),
							path.substring("models/".length(), path.length() - ".json".length())));
				});
		return ids;
	}

	private static void appendItemPoolTooltip(ItemStack stack, List<Text> tooltip) {
		tooltip.add(Text.literal("所属道具池：").formatted(Formatting.GRAY));
		boolean hasPool = false;
		for (ItemPoolTag pool : ITEM_POOL_TAGS) {
			if (stack.isIn(pool.tag())) {
				tooltip.add(Text.literal(" - " + pool.displayName()).formatted(pool.color()));
				hasPool = true;
			}
		}
		if (!hasPool) {
			tooltip.add(Text.literal(" - 无").formatted(Formatting.DARK_GRAY));
		}
	}
}
