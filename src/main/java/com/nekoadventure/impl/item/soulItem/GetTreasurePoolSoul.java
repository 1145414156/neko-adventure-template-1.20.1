package com.nekoadventure.impl.item.soulItem;

import com.nekoadventure.api.item.soulItem.AbstractSoulPoolItem;
import com.nekoadventure.api.tool.itemApart.SpawnRandomNekoItems;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class GetTreasurePoolSoul extends AbstractSoulPoolItem {
    public GetTreasurePoolSoul(Settings settings, int maxCharge) {
        super(settings, maxCharge);
        text= Text.literal("使用时，提取出道具池中涉及到宝箱池的道具").formatted(Formatting.GOLD);
    }

    @Override
    public List<Item> getStoragePoolItems(List<Item> inputPools, PlayerEntity player) {
        if (inputPools.isEmpty()) {
            return player.getWorld().getRegistryManager()
                    .get(RegistryKeys.ITEM)
                    .getEntryList(SpawnRandomNekoItems.TREASURE_POOL)
                    .map(entryList -> entryList.stream()
                            .map(RegistryEntry::value)
                            .collect(Collectors.toList()))
                    .orElse(Collections.emptyList());
        }
        if (player.isSneaking()) {
            return inputPools.stream()
                    .filter(item -> !Registries.ITEM.getEntry(item).isIn(SpawnRandomNekoItems.TREASURE_POOL))
                    .toList();
        } else {
            return inputPools.stream()
                    .filter(item -> Registries.ITEM.getEntry(item).isIn(SpawnRandomNekoItems.TREASURE_POOL))
                    .toList();
        }
    }
}
