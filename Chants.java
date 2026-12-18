package com.nrlfans;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

/** One sound event per club: nrlfans:chant.<id>  ->  assets/nrlfans/sounds/chant/<id>.ogg (YOUR audio; see README). */
public final class Chants {
	public static final List<SoundEvent> EVENTS = new ArrayList<>();
	static void register() {
		for (Team t : Teams.ALL) {
			Identifier id = Identifier.fromNamespaceAndPath(NrlFansMod.MOD_ID, "chant." + t.id());
			EVENTS.add(Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id)));
		}
	}
}
