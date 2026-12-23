package dev.yurisuika.compost.world.level.storage.loot.predicates;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSyntaxException;
import dev.yurisuika.compost.world.level.storage.loot.parameters.CompostLootContextParams;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

import java.util.List;
import java.util.Set;

public record MatchCompostable(ItemPredicate predicate, MatchMode mode) implements LootItemCondition {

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

        return switch (mode) {
            case ALL_ONLY -> onlyListedItems(validStacks) && matchesAllItems(validStacks);
            case ALL -> matchesAllItems(validStacks);
            case ANY_ONLY -> onlyListedItems(validStacks);
            case ANY -> validStacks.stream().anyMatch(predicate::matches);
        };
    }

    private boolean onlyListedItems(List<ItemStack> validStacks) {
        return validStacks.stream().allMatch(predicate::matches);
    }

    private boolean matchesAllItems(List<ItemStack> validStacks) {
        Set<Item> requiredItems = predicate.items;
        if (requiredItems != null && !requiredItems.isEmpty()) {
            return requiredItems.stream()
                    .allMatch(requiredItem -> validStacks.stream()
                            .anyMatch(itemStack -> itemStack.is(requiredItem) && predicate.matches(itemStack))
            );
        }
        return validStacks.stream().anyMatch(predicate::matches);
    }

    public static Builder compostableMatches(ItemPredicate.Builder builder) {
        return compostableMatches(MatchMode.ANY, builder);
    }

    public static Builder compostableMatches(MatchMode mode, ItemPredicate.Builder builder) {
        return () -> new MatchCompostable(builder.build(), mode);
    }

    public static class Serializer implements net.minecraft.world.level.storage.loot.Serializer<MatchCompostable> {

        @Override
        public void serialize(JsonObject json, MatchCompostable value, JsonSerializationContext context) {
            json.add("predicate", value.predicate().serializeToJson());
            json.addProperty("mode", value.mode().getSerializedName());
        }

        @Override
        public MatchCompostable deserialize(JsonObject json, JsonDeserializationContext context) {
            ItemPredicate predicate = ItemPredicate.fromJson(GsonHelper.getAsJsonObject(json, "predicate"));
            MatchMode mode = MatchMode.getByName(GsonHelper.getAsString(json, "mode", "any"));
            return new MatchCompostable(predicate, mode);
        }

    }

    public enum MatchMode implements StringRepresentable {

        ANY("any"),
        ANY_ONLY("any_only"),
        ALL("all"),
        ALL_ONLY("all_only");

        private final String name;

        MatchMode(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }

        public static MatchMode getByName(String name) {
            for (MatchMode mode : values()) {
                if (mode.name.equals(name)) {
                    return mode;
                }
            }
            throw new JsonSyntaxException("Invalid match mode: " + name);
        }

    }

}