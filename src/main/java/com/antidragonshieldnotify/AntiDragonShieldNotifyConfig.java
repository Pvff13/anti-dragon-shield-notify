package com.antidragonshieldnotify;

import java.awt.Color;
import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("antidragonshieldnotify")
public interface AntiDragonShieldNotifyConfig extends Config
{
	@ConfigItem(
		keyName = "scale",
		name = "Scale",
		description = "The scale of the anti-dragon shield image.",
		position = 0
	)
	default double scale()
	{
		return 2.0;
	}

	@ConfigItem(
		keyName = "hideWithSuperAntifire",
		name = "Hide with super antifire",
		description = "Don't show the icon while a super antifire potion is active (full dragonfire immunity on its own).",
		position = 1
	)
	default boolean hideWithSuperAntifire()
	{
		return false;
	}

	@ConfigItem(
		keyName = "extraNames",
		name = "Extra NPC names",
		description = "Comma-separated NPC names (or parts of names) that also count as dragons, e.g. Vorkath or Wyvern.",
		position = 2
	)
	default String extraNames()
	{
		return "Vorkath, Elvarg, Galvek, Wyvern";
	}

	@ConfigItem(
		keyName = "excludedNames",
		name = "Excluded NPC names",
		description = "Comma-separated NPC names (or parts of names) that never count, even if they contain 'dragon'.",
		position = 3
	)
	default String excludedNames()
	{
		return "Baby, Dragonkin, impling";
	}

	@ConfigItem(
		keyName = "screenAlert",
		name = "Screen alert",
		description = "Also colour the whole screen while a dragon is on screen and no anti-dragon shield is equipped.",
		position = 4
	)
	default boolean screenAlert()
	{
		return false;
	}

	@ConfigItem(
		keyName = "alertStyle",
		name = "Alert style",
		description = "Flash the colour on and off, or keep it on as a solid colour.",
		position = 5
	)
	default AlertStyle alertStyle()
	{
		return AlertStyle.FLASH;
	}

	@ConfigItem(
		keyName = "flashSpeed",
		name = "Flash speed",
		description = "How fast the screen flashes (Flash style only).",
		position = 6
	)
	default FlashSpeed flashSpeed()
	{
		return FlashSpeed.NORMAL;
	}

	@Alpha
	@ConfigItem(
		keyName = "alertColor",
		name = "Alert colour",
		description = "Colour (and transparency) of the screen alert.",
		position = 7
	)
	default Color alertColor()
	{
		return new Color(255, 0, 0, 70);
	}
}
