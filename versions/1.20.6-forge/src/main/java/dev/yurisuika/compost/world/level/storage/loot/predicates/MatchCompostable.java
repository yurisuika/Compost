package dev.yurisuika.compost.world.level.storage.loot.predicates;

import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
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
import java.util.function.Predicate;

public record MatchCompostable(ItemPredicate predicate, boolean matchAll) implements LootItemCondition {

    public static final MapCodec<MatchCompostable> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ItemPredicate.CODEC.fieldOf("predicate").forGetter(MatchCompostable::predicate),
            Codec.BOOL.optionalFieldOf("match_all", false).forGetter(MatchCompostable::matchAll)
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
        Predicate<ItemStack> matchesCondition = itemStack -> (itemStack != null) && predicate.test(itemStack);

        return (stacks != null && !stacks.isEmpty()) && (matchAll ? stacks.stream().allMatch(matchesCondition) : stacks.stream().anyMatch(matchesCondition));
    }

    public static Builder compostableMatches(ItemPredicate.Builder builder) {
        return compostableMatches(builder, false);
    }

    public static Builder compostableMatches(ItemPredicate.Builder builder, boolean matchAll) {
        return () -> new MatchCompostable(builder.build(), matchAll);
    }

}