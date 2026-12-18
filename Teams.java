package com.nrlfans;

import com.google.gson.Gson;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.List;

public final class Teams {
	public static final List<Team> ALL;
	static {
		try (var in = Teams.class.getResourceAsStream("/data/nrlfans/teams.json")) {
			ALL = List.of(new Gson().fromJson(new InputStreamReader(in), Team[].class));
		} catch (Exception e) { throw new RuntimeException("Could not read teams.json", e); }
	}
	public static Team get(int index) { return ALL.get(Math.floorMod(index, ALL.size())); }
	public static int indexOf(String id) {
		for (int i = 0; i < ALL.size(); i++) if (ALL.get(i).id().equals(id)) return i;
		return -1;
	}
	public static String[] ids() { return ALL.stream().map(Team::id).toArray(String[]::new); }
}
