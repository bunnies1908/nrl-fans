package com.nrlfans.client;

import com.nrlfans.FanEntity;
import com.nrlfans.NrlFansMod;
import com.nrlfans.Teams;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.Identifier;

public class FanRenderer extends HumanoidMobRenderer<FanEntity, FanRenderState, FanModel> {
	public FanRenderer(EntityRendererProvider.Context ctx) {
		super(ctx, new FanModel(ctx.bakeLayer(ModelLayers.ZOMBIE)), 0.4f);
	}
	@Override public FanRenderState createRenderState() { return new FanRenderState(); }

	@Override public void extractRenderState(FanEntity e, FanRenderState s, float partialTick) {
		super.extractRenderState(e, s, partialTick);
		s.team = e.teamIndex();
		s.anim = e.animation();
	}

	@Override public Identifier getTextureLocation(FanRenderState s) {
		return Identifier.fromNamespaceAndPath(NrlFansMod.MOD_ID, "textures/entity/fan/" + Teams.get(s.team).id() + ".png");
	}
}
