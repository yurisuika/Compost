package dev.yurisuika.compost.world.level.storage.loot.predicates;

import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.yurisuika.compost.world.level.storage.loot.parameters.CompostLootContextParams;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

import java.util.List;
import java.util.Set;

public record MatchCompostable(ItemPredicate predicate, boolean requireAll, boolean onlyMatched) implements LootItemCondition {

        public static final Codec<MatchCompostable> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ItemPredicate.CODEC.fieldOf("predicate").forGetter(MatchCompostable::predicate),
            Codec.BOOL.optionalFieldOf("require_all", false).forGetter(MatchCompostable::requireAll),
            Codec.BOOL.optionalFieldOf("only_matched", false).forGetter(MatchCompostable::onlyMatched)
    ).apply(instance, MatchCompostable::new));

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

        if (onlyMatched && !validStacks.stream().allMatch(predicate::matches)) {
            return false;
        }

        if (requireAll) {
            return predicate.items().map(holderSet -> holderSet.stream()
                            .allMatch(requiredItem -> validStacks.stream()
                                    .anyMatch(itemStack -> itemStack.is(requiredItem) && predicate.matches(itemStack))))
                    .orElseGet(() -> validStacks.stream().anyMatch(predicate::matches));
        }

        return validStacks.stream().anyMatch(predicate::matches);
    }

    public static Builder compostableMatches(ItemPredicate.Builder builder) {
        return compostableMatches(builder, false, false);
    }

    public static Builder compostableMatches(ItemPredicate.Builder builder, boolean requireAll, boolean onlyMatched) {
        return () -> new MatchCompostable(builder.build(), requireAll, onlyMatched);
    }

}