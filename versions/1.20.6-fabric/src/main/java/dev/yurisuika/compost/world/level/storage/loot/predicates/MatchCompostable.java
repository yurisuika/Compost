package dev.yurisuika.compost.world.level.storage.loot.predicates;

import com.google.common.collect.ImmutableSet;
import com.google.gson.JsonSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.yurisuika.compost.world.level.storage.loot.parameters.CompostLootContextParams;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

import java.util.List;
import java.util.Set;

public record MatchCompostable(ItemPredicate predicate, MatchMode mode) implements LootItemCondition {

    public static final MapCodec<MatchCompostable> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ItemPredicate.CODEC.fieldOf("predicate").forGetter(MatchCompostable::predicate),
            MatchMode.CODEC.optionalFieldOf("mode", MatchMode.ANY).forGetter(match -> match.mode)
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

        return switch (mode) {
            case ALL_ONLY -> onlyListedItems(validStacks) && matchesAllItems(validStacks);
            case ALL -> matchesAllItems(validStacks);
            case ANY_ONLY -> onlyListedItems(validStacks);
            case ANY -> validStacks.stream().anyMatch(predicate);
        };
    }

    private boolean onlyListedItems(List<ItemStack> validStacks) {
        return validStacks.stream().allMatch(predicate);
    }

    private boolean matchesAllItems(List<ItemStack> validStacks) {
        return predicate.items().map(holderSet -> holderSet.stream()
                        .allMatch(requiredItem -> validStacks.stream()
                                .anyMatch(itemStack -> itemStack.is(requiredItem) && predicate.test(itemStack))))
                .orElseGet(() -> validStacks.stream().anyMatch(predicate));
    }

    public static Builder compostableMatches(ItemPredicate.Builder builder) {
        return compostableMatches(MatchMode.ANY, builder);
    }

    public static Builder compostableMatches(MatchMode mode, ItemPredicate.Builder builder) {
        return () -> new MatchCompostable(builder.build(), mode);
    }

    public enum MatchMode implements StringRepresentable {

        ANY("any"),
        ANY_ONLY("any_only"),
        ALL("all"),
        ALL_ONLY("all_only");

        public static final Codec<MatchMode> CODEC = StringRepresentable.fromEnum(MatchMode::values);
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