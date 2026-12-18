package com.nrlfans;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;

public class NrlFansMod implements ModInitializer {
	public static final String MOD_ID = "nrlfans";
	public static EntityType<FanEntity> FAN;

	@Override public void onInitialize() {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "fan"));
		FAN = Registry.register(BuiltInRegistries.ENTITY_TYPE, key,
			EntityType.Builder.of(FanEntity::new, MobCategory.MISC).sized(0.6f, 1.8f).clientTrackingRange(10).build(key));
		FabricDefaultAttributeRegistry.register(FAN, FanEntity.createAttributes());

		Chants.register();

		for (int i = 0; i < Teams.ALL.size(); i++) {
			ResourceKey<Item> ik = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, "fan_" + Teams.ALL.get(i).id()));
			Registry.register(BuiltInRegistries.ITEM, ik, new FanSpawnerItem(i, new Item.Properties().setId(ik)));
		}
		CommandRegistrationCallback.EVENT.register(FanCommand::register);
	}
}
