package com.nrlfans.client;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

public class FanRenderState extends HumanoidRenderState {
	public int team;
	public int anim;   // Mood ordinal: 0 idle, 1 cheer, 2 wave, 3 sing
}
