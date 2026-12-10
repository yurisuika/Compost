package dev.yurisuika.compost;

import dev.yurisuika.compost.data.loot.CompostLootTableProvider;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.registries.RegistriesDatapackGenerator;
import net.minecraft.data.registries.RegistryPatchGenerator;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.util.Util;

import java.util.concurrent.CompletableFuture;

public class CompostData implements DataGeneratorEntrypoint {

    public static final RegistrySetBuilder RELOADABLE_BUILDER = new RegistrySetBuilder().add(Registries.LOOT_TABLE, CompostLootTableProvider.create());

    @Override
    public void onInitializeDataGenerator(FabricDataGenerator generator) {
        DataGenerator.PackGenerator pack = generator.createPack();

        CompletableFuture<HolderLookup.Provider> worldRegistriesFuture =
                CompletableFuture.supplyAsync(VanillaRegistries::createWorldLookup, Util.backgroundExecutor());
        CompletableFuture<HolderLookup.Provider> vanillaReloadableFuture =
                worldRegistriesFuture.thenApplyAsync(VanillaRegistries::createReloadableLookup, Util.backgroundExecutor());
        CompletableFuture<HolderLookup.Provider> reloadableRegistries =
                RegistryPatchGenerator.createReloadableLookup(
                        worldRegistriesFuture,
                        vanillaReloadableFuture,
                        RELOADABLE_BUILDER
                ).thenApply(RegistrySetBuilder.PatchedRegistries::patches);

        pack.addProvider(output -> new RegistriesDatapackGenerator(
                output,
                "reloadable",
                RegistryDataLoader.RELOADABLE_REGISTRIES,
                reloadableRegistries
        ));
    }

}