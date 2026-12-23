package dev.yurisuika.compost.world.level.storage.loot.predicates;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import dev.yurisuika.compost.world.level.storage.loot.parameters.CompostLootContextParams;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

import java.util.List;
import java.util.Set;

public record MatchCompostable(ItemPredicate predicate, boolean requireAll, boolean requireOnly) implements LootItemCondition {

    @Override
    public LootItemConditionType getType() {
        return CompostLootItemConditions.MATCH_COMPOSTABLE;
    }

    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return ImmutableSet.of(CompostLootContextParams.COMPOSTABLES);
    }

    @Override
    public boolean test(LootContext context) {
        List<ItemStack> stacks = context.getParamOrNull(CompostLootContextParams.COMPOSTABLES);
        if (stacks == null || stacks.isEmpty()) {
            return false;
        }

        List<ItemStack> validStacks = stacks.stream().filter(stack -> stack != null && !stack.isEmpty()).toList();

        if (validStacks.isEmpty()) {
            return false;
        }

        if (requireOnly && !validStacks.stream().allMatch(predicate::matches)) {
            return false;
        }

        if (requireAll) {
            Set<Item> requiredItems = predicate.items;

            if (requiredItems != null && !requiredItems.isEmpty()) {
                return requiredItems.stream().allMatch(requiredItem -> validStacks.stream()
                        .anyMatch(itemStack -> itemStack.is(requiredItem) && predicate.matches(itemStack)));
            }

            return validStacks.stream().anyMatch(predicate::matches);
        }

        return validStacks.stream().anyMatch(predicate::matches);
    }

    public static Builder compostableMatches(ItemPredicate.Builder builder) {
        return compostableMatches(builder, false, false);
    }

    public static Builder compostableMatches(ItemPredicate.Builder builder, boolean requireAll, boolean requireOnly) {
        return () -> new MatchCompostable(builder.build(), requireAll, requireOnly);
    }

    public static class Serializer implements net.minecraft.world.level.storage.loot.Serializer<MatchCompostable> {

        @Override
        public void serialize(JsonObject json, MatchCompostable value, JsonSerializationContext context) {
            json.add("predicate", value.predicate().serializeToJson());
            if (value.requireAll) {
                json.addProperty("require_all", true);
            }
            if (value.requireOnly()) {
                json.addProperty("require_only", true);
            }
        }

        @Override
        public MatchCompostable deserialize(JsonObject json, JsonDeserializationContext context) {
            ItemPredicate predicate = ItemPredicate.fromJson(GsonHelper.getAsJsonObject(json, "predicate"));
            boolean requireAll =  GsonHelper.getAsBoolean(json, "require_all", false);
            boolean requireOnly = GsonHelper.getAsBoolean(json, "require_only", false);
            return new MatchCompostable(predicate, requireAll, requireOnly);
        }

    }

}