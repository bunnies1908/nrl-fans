package com.nrlfans;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.Vec3;

/** Right-click a block to place one fan of this club on top of it, facing you. Handy for testing. */
public class FanSpawnerItem extends Item {
	private final int teamIndex;
	public FanSpawnerItem(int teamIndex, Properties props) { super(props); this.teamIndex = teamIndex; }

	@Override public InteractionResult useOn(UseOnContext ctx) {
		if (!(ctx.getLevel() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
		Vec3 p = Vec3.atBottomCenterOf(ctx.getClickedPos().above());
		FanEntity fan = new FanEntity(NrlFansMod.FAN, level);
		fan.snapTo(p.x, p.y, p.z, ctx.getRotation() + 180f, 0f);
		fan.setTeam(teamIndex);
		level.addFreshEntity(fan);
		return InteractionResult.SUCCESS;
	}
}
