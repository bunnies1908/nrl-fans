package com.nrlfans;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 *  /nrlfans mood <idle|cheer|wave|sing>
 *  /nrlfans fill <team|mixed> <from> <to>      puts one fan on top of every STAIR block in the box (1 stair = 1 seat)
 *  /nrlfans clear <from> <to>                   removes fans in the box
 *  /nrlfans painting <flag|poster> <team>       gives you that club's flag (3x2) or poster (2x3) painting
 */
public final class FanCommand {
	public static void register(CommandDispatcher<CommandSourceStack> d, CommandBuildContext ctx, Commands.CommandSelection sel) {
		d.register(Commands.literal("nrlfans").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
			.then(Commands.literal("mood").then(Commands.argument("mood", StringArgumentType.word())
				.suggests((c, b) -> { for (Mood m : Mood.values()) b.suggest(m.name().toLowerCase()); return b.buildFuture(); })
				.executes(FanCommand::mood)))
			.then(Commands.literal("fill").then(Commands.argument("team", StringArgumentType.word())
				.suggests((c, b) -> { b.suggest("mixed"); for (String s : Teams.ids()) b.suggest(s); return b.buildFuture(); })
				.then(Commands.argument("from", BlockPosArgument.blockPos()).then(Commands.argument("to", BlockPosArgument.blockPos())
					.executes(FanCommand::fill)))))
			.then(Commands.literal("painting").then(Commands.argument("kind", StringArgumentType.word())
				.suggests((c, b) -> { b.suggest("flag"); b.suggest("poster"); return b.buildFuture(); })
				.then(Commands.argument("team", StringArgumentType.word())
					.suggests((c, b) -> { for (String s : Teams.ids()) b.suggest(s); return b.buildFuture(); })
					.executes(FanCommand::painting))))
			.then(Commands.literal("clear").then(Commands.argument("from", BlockPosArgument.blockPos())
				.then(Commands.argument("to", BlockPosArgument.blockPos()).executes(FanCommand::clear)))));
	}

	private static int mood(CommandContext<CommandSourceStack> c) {
		String s = StringArgumentType.getString(c, "mood").toUpperCase();
		try { Mood.current = Mood.valueOf(s); } catch (IllegalArgumentException e) { c.getSource().sendFailure(Component.literal("idle, cheer, wave or sing")); return 0; }
		c.getSource().sendSuccess(() -> Component.literal("Crowd mood: " + s.toLowerCase()), true);
		return 1;
	}

	private static int fill(CommandContext<CommandSourceStack> c) {
		ServerLevel level = c.getSource().getLevel();
		String team = StringArgumentType.getString(c, "team");
		int fixed = team.equals("mixed") ? -1 : Teams.indexOf(team);
		if (!team.equals("mixed") && fixed < 0) { c.getSource().sendFailure(Component.literal("Unknown team: " + team)); return 0; }
		BlockPos a = BlockPosArgument.getLoadedBlockPos(c, "from"), b = BlockPosArgument.getLoadedBlockPos(c, "to");
		int n = 0;
		for (BlockPos p : BlockPos.betweenClosed(a, b)) {
			BlockState st = level.getBlockState(p);
			if (!(st.getBlock() instanceof StairBlock) || !level.getBlockState(p.above()).isAir()) continue;
			Direction f = st.getValue(BlockStateProperties.HORIZONTAL_FACING);   // stair "facing" = the way the seat looks
			FanEntity fan = new FanEntity(NrlFansMod.FAN, level);
			fan.snapTo(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, f.toYRot(), 0f);
			fan.setTeam(fixed >= 0 ? fixed : level.getRandom().nextInt(Teams.ALL.size()));
			level.addFreshEntity(fan); n++;
		}
		int total = n;
		c.getSource().sendSuccess(() -> Component.literal("Placed " + total + " fans"), true);
		return n;
	}

	private static int painting(CommandContext<CommandSourceStack> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
		String kind = StringArgumentType.getString(c, "kind"), team = StringArgumentType.getString(c, "team");
		if (!(kind.equals("flag") || kind.equals("poster")) || Teams.indexOf(team) < 0) {
			c.getSource().sendFailure(Component.literal("Usage: /nrlfans painting <flag|poster> <team id>")); return 0;
		}
		var player = c.getSource().getPlayerOrException();
		// Reuse vanilla /give so we don't depend on item-component APIs. If performPrefixedCommand differs in 26.2, adjust here.
		String cmd = "give " + player.getGameProfile().name() + " painting[entity_data={id:\"minecraft:painting\",variant:\"nrlfans:" + kind + "_" + team + "\"}]";
		c.getSource().getServer().getCommands().performPrefixedCommand(c.getSource().withSuppressedOutput(), cmd);
		return 1;
	}

	private static int clear(CommandContext<CommandSourceStack> c) {
		ServerLevel level = c.getSource().getLevel();
		BlockPos a = BlockPosArgument.getLoadedBlockPos(c, "from"), b = BlockPosArgument.getLoadedBlockPos(c, "to");
		var box = new net.minecraft.world.phys.AABB(a.getX(), a.getY(), a.getZ(), b.getX() + 1, b.getY() + 2, b.getZ() + 1);
		var fans = level.getEntitiesOfClass(FanEntity.class, box);
		fans.forEach(FanEntity::discard);
		c.getSource().sendSuccess(() -> Component.literal("Removed " + fans.size() + " fans"), true);
		return fans.size();
	}
}
