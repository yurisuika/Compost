package dev.yurisuika.compost.data.loot.packs;

import dev.yurisuika.compost.world.level.storage.loot.CompostLootTables;
import dev.yurisuika.compost.world.level.storage.loot.predicates.MatchCompostable;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.ConstantIntValue;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.RandomValueBounds;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.AlternativeLootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class ComposterLoot implements Consumer<BiConsumer<ResourceLocation, LootTable.Builder>> {

    @Override
    public void accept(BiConsumer<ResourceLocation, LootTable.Builder> output) {
        output.accept(CompostLootTables.COMPOSTERS_COMPOST, LootTable.lootTable()
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantIntValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.DIRT))
                        .add(LootItem.lootTableItem(Items.COARSE_DIRT)
                                .setWeight(5)
                                .when(MatchCompostable.compostableMatches(
                                        MatchCompostable.MatchMode.ANY_ONLY,
                                        ItemPredicate.Builder.item()
                                                .of(ItemTags.SAPLINGS)))))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantIntValue.exactly(1))
                        .when(LootItemRandomChanceCondition.randomChance(0.5F))
                        .when(MatchCompostable.compostableMatches(
                                ItemPredicate.Builder.item()
                                        .of(ItemTags.SAPLINGS)))
                        .add(LootItem.lootTableItem(Items.STICK)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantIntValue.exactly(1))
                        .when(MatchCompostable.compostableMatches(
                                ItemPredicate.Builder.item()
                                        .of(Items.WHEAT_SEEDS),
                                ItemPredicate.Builder.item()
                                        .of(Items.POTATO),
                                ItemPredicate.Builder.item()
                                        .of(Items.CARROT),
                                ItemPredicate.Builder.item()
                                        .of(Items.BEETROOT_SEEDS)))
                        .add(LootItem.lootTableItem(Items.BONE_MEAL)))
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantIntValue.exactly(1))
                        .when(MatchCompostable.compostableMatches(
                                ItemPredicate.Builder.item()
                                        .of(Items.GLISTERING_MELON_SLICE),
                                ItemPredicate.Builder.item()
                                        .of(Items.GOLDEN_CARROT),
                                ItemPredicate.Builder.item()
                                        .of(Items.GOLDEN_APPLE),
                                ItemPredicate.Builder.item()
                                        .of(Items.ENCHANTED_GOLDEN_APPLE)))
                        .add(LootItem.lootTableItem(Items.GOLD_NUGGET)))
                .withPool(LootPool.lootPool()
                        .setRolls(RandomValueBounds.between(1.0F, 2.0F))
                        .when(LootItemRandomChanceCondition.randomChance(0.25F))
                        .add(LootItem.lootTableItem(Items.BROWN_MUSHROOM)
                                .when(MatchCompostable.compostableMatches(
                                        ItemPredicate.Builder.item()
                                                .of(Items.BROWN_MUSHROOM))))
                        .add(LootItem.lootTableItem(Items.RED_MUSHROOM)
                                .when(MatchCompostable.compostableMatches(
                                        ItemPredicate.Builder.item()
                                                .of(Items.RED_MUSHROOM))))
                        .add(LootItem.lootTableItem(Items.WARPED_FUNGUS)
                                .when(MatchCompostable.compostableMatches(
                                        ItemPredicate.Builder.item()
                                                .of(Items.WARPED_FUNGUS))))
                        .add(LootItem.lootTableItem(Items.CRIMSON_FUNGUS)
                                .when(MatchCompostable.compostableMatches
                                        (ItemPredicate.Builder.item()
                                                .of(Items.CRIMSON_FUNGUS))))));
    }

}