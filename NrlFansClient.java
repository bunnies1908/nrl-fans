package com.nrlfans.client;

import com.nrlfans.NrlFansMod;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.entity.EntityRenderers;

public class NrlFansClient implements ClientModInitializer {
	@Override public void onInitializeClient() {
		// If this exact call doesn't exist in 26.2, use Fabric's EntityRendererRegistry.register(...) instead.
		EntityRenderers.register(NrlFansMod.FAN, FanRenderer::new);
	}
}
