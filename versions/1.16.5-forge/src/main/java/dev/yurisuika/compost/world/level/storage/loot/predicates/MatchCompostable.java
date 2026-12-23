package dev.yurisuika.compost.world.level.storage.loot.predicates;

import com.google.common.collect.ImmutableSet;
import com.google.gson.*;
import dev.yurisuika.compost.world.level.storage.loot.parameters.CompostLootContextParams;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class MatchCompostable implements LootItemCondition {

    private final List<ItemPredicate> predicates;
    private final MatchMode mode;

    public MatchCompostable(List<ItemPredicate> predicates, MatchMode mode) {
        this.predicates = predicates;
        this.mode = mode;
    }

    public List<ItemPredicate> predicates() {
        return predicates;
    }

    public MatchMode mode() {
        return mode;
    }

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

        List<ItemStack> validStacks = stacks.stream().filter(stack -> stack != null && !stack.isEmpty()).collect(Collectors.toList());

        if (validStacks.isEmpty()) {
            return false;
        }

        switch (this.mode) {
            case ALL_ONLY:
                return onlyListedItems(validStacks) && matchesAllItems(validStacks);
            case ALL:
                return matchesAllItems(validStacks);
            case ANY_ONLY:
                return onlyListedItems(validStacks);
            case ANY:
            default:
                return predicates.stream().anyMatch(predicate -> validStacks.stream().anyMatch(predicate::matches));
        }
    }

    private boolean onlyListedItems(List<ItemStack> validStacks) {
        return validStacks.stream().allMatch(itemStack -> predicates.stream().anyMatch(predicate -> predicate.matches(itemStack)));
    }

    private boolean matchesAllItems(List<ItemStack> validStacks) {
        return predicates.stream().allMatch(predicate -> validStacks.stream().anyMatch(predicate::matches));
    }

    public static Builder compostableMatches(ItemPredicate.Builder... builders) {
        return compostableMatches(MatchMode.ANY, builders);
    }

    public static LootItemCondition.Builder compostableMatches(MatchMode mode, ItemPredicate.Builder... builders) {
        List<ItemPredicate> predicates = Arrays.stream(builders).map(ItemPredicate.Builder::build).collect(Collectors.toList());
        return () -> new MatchCompostable(predicates, mode);
    }

    public static class Serializer implements net.minecraft.world.level.storage.loot.Serializer<MatchCompostable> {

        @Override
        public void serialize(JsonObject json, MatchCompostable value, JsonSerializationContext context) {
            JsonArray predicates = new JsonArray();
            for (ItemPredicate predicate : value.predicates()) {
                predicates.add(predicate.serializeToJson());
            }
            json.add("predicates", predicates);
            json.addProperty("mode", value.mode().getSerializedName());
        }

        @Override
        public MatchCompostable deserialize(JsonObject json, JsonDeserializationContext context) {
            ItemPredicate[] predicates = ItemPredicate.fromJsonArray(json.get("predicates"));
            MatchMode mode = MatchMode.getByName(GsonHelper.getAsString(json, "mode", "any"));
            return new MatchCompostable(Arrays.asList(predicates), mode);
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
