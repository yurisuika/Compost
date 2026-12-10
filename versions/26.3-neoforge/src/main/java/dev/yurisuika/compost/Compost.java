package dev.yurisuika.compost;

import dev.yurisuika.compost.world.level.block.entity.CompostBlockEntityType;
import dev.yurisuika.compost.world.level.storage.loot.parameters.CompostLootContextParamSets;
import dev.yurisuika.compost.world.level.storage.loot.parameters.CompostLootContextParams;
import dev.yurisuika.compost.world.level.storage.loot.predicates.MatchCompostable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterLootContextParamsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(Compost.MOD_ID)
public class Compost {

    public static final String MOD_ID = "compost";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @EventBusSubscriber(modid = MOD_ID)
    public static class ModEvents {

        @SubscribeEvent
        public static void registerLootContextParams(RegisterLootContextParamsEvent event) {
            event.register(CompostLootContextParams.COMPOSTABLES);
        }

        @SubscribeEvent
        public static void registerLootContextKeySets(RegisterEvent event) {
            event.register(BuiltInRegistries.CONTEXT_KEY_SET.key(), helper -> helper.register(Identifier.fromNamespaceAndPath(MOD_ID, "composter"), CompostLootContextParamSets.COMPOSTER));
        }

        @SubscribeEvent
        public static void registerLootItemConditionTypes(RegisterEvent event) {
            event.register(BuiltInRegistries.LOOT_CONDITION_TYPE.key(), helper -> helper.register(Identifier.fromNamespaceAndPath(MOD_ID, "match_compostable"), MatchCompostable.CODEC));
        }

        @SubscribeEvent
        public static void registerBlockEntityTypes(RegisterEvent event) {
            event.register(BuiltInRegistries.BLOCK_ENTITY_TYPE.key(), helper -> helper.register(Identifier.fromNamespaceAndPath(MOD_ID, "composter"), CompostBlockEntityType.COMPOSTER));
        }

    }

    public Compost() {}

}