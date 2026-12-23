package com.nekoadventure.impl;

import com.nekoadventure.impl.datagen.language.ModCNLanguageProvider;
import com.nekoadventure.impl.datagen.language.ModENLanguageProvider;
import com.nekoadventure.impl.datagen.model.ModModelProvider;
import com.nekoadventure.impl.datagen.recipe.ModRecipeProvider;
import com.nekoadventure.impl.datagen.tags.ModDimensionTagProvider;
import com.nekoadventure.impl.datagen.tags.ModItemTagsProvider;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

public class NekoAdventureDataGenerator implements DataGeneratorEntrypoint {
    @Override
    public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
        FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();
        pack.addProvider(ModModelProvider::new);
        pack.addProvider(ModCNLanguageProvider::new);
        pack.addProvider(ModENLanguageProvider::new);
        pack.addProvider(ModDimensionTagProvider::new);
        pack.addProvider(ModItemTagsProvider::new);
        pack.addProvider(ModRecipeProvider::new);
    }
}
