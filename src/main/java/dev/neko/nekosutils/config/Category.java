package dev.neko.nekosutils.config;

public enum Category {
	HUD("HUD"),
	PVP("PvP"),
	VISUALS("Visuals"),
	SURVIVAL("Survival"),
	GENERAL("General & Chat"),
	KEYS("Keybinds");

	public final String title;

	Category(String title) {
		this.title = title;
	}
}
