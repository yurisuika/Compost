package dev.yurisuika.compost.world.level.storage.loot.predicates;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import dev.yurisuika.compost.world.level.storage.loot.parameters.CompostLootContextParams;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

public class MatchCompostable implements LootItemCondition {

    private final ItemPredicate predicate;
    private final boolean matchAll;

    public MatchCompostable(ItemPredicate predicate, boolean matchAll) {
        this.predicate = predicate;
        this.matchAll = matchAll;
    }

    public ItemPredicate predicate() {
        return predicate;
    }

    public boolean matchAll() {
        return matchAll;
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
        Predicate<ItemStack> matchesCondition = itemStack -> (itemStack != null) && predicate.matches(itemStack);

        return (stacks != null && !stacks.isEmpty()) && (matchAll ? stacks.stream().allMatch(matchesCondition) : stacks.stream().anyMatch(matchesCondition));
    }

    public static Builder compostableMatches(ItemPredicate.Builder builder) {
        return compostableMatches(builder, false);
    }

    public static Builder compostableMatches(ItemPredicate.Builder builder, boolean matchAll) {
        return () -> new MatchCompostable(builder.build(), matchAll);
    }

    public static class Serializer implements net.minecraft.world.level.storage.loot.Serializer<MatchCompostable> {

        @Override
        public void serialize(JsonObject json, MatchCompostable value, JsonSerializationContext context) {
            json.add("predicate", value.predicate().serializeToJson());
            if (value.matchAll()) {
                json.addProperty("match_all", true);
            }
        }

        @Override
        public MatchCompostable deserialize(JsonObject json, JsonDeserializationContext context) {
            ItemPredicate predicate = ItemPredicate.fromJson(GsonHelper.getAsJsonObject(json, "predicate"));
            boolean matchAll = GsonHelper.getAsBoolean(json, "match_all", false);
            return new MatchCompostable(predicate, matchAll);
        }

    }

}
