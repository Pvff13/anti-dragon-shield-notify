package com.antidragonshieldnotify;

import com.google.inject.Provides;
import java.awt.Rectangle;
import java.awt.Shape;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import javax.inject.Inject;
import lombok.Getter;
import net.runelite.api.Client;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.GameState;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.NPC;
import net.runelite.api.NPCComposition;
import net.runelite.api.Perspective;
import net.runelite.api.Point;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.events.ClientTick;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

@PluginDescriptor(
	name = "Anti-dragon Shield Notify",
	description = "Shows an anti-dragon shield icon when a dragon is on screen and no dragonfire shield is equipped",
	tags = {"dragon", "dragonfire", "anti-dragon", "antifire", "shield", "reminder"}
)
public class AntiDragonShieldNotifyPlugin extends Plugin
{
	// every shield that blocks dragonfire like an anti-dragon shield does
	private static final Set<Integer> DRAGONFIRE_SHIELDS = Set.of(
		ItemID.ANTIDRAGONBREATHSHIELD,
		ItemID.NZONE_ANTIDRAGONSHIELD,
		ItemID.DRAGONFIRE_SHIELD,
		ItemID.DRAGONFIRE_SHIELD_UNCHARGED,
		ItemID.BR_DRAGONFIRE_SHIELD,
		ItemID.DRAGONFIRE_WARD,
		ItemID.DRAGONFIRE_WARD_UNCHARGED,
		ItemID.WYVERN_SHIELD,
		ItemID.WYVERN_SHIELD_UNCHARGED
	);

	@Inject
	private Client client;

	@Inject
	private AntiDragonShieldNotifyOverlay overlay;

	@Inject
	private ScreenAlertOverlay screenAlertOverlay;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private AntiDragonShieldNotifyConfig config;

	@Getter
	private boolean showIcon = false;

	private static final long DRAGON_HOLD_MS = 1200;
	private long lastDragonSeen = 0;

	private List<String> extraNames = List.of();
	private List<String> excludedNames = List.of();

	@Provides
	AntiDragonShieldNotifyConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(AntiDragonShieldNotifyConfig.class);
	}

	@Override
	protected void startUp()
	{
		showIcon = false;
		loadNames();
		overlayManager.add(overlay);
		overlayManager.add(screenAlertOverlay);
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
		overlayManager.remove(screenAlertOverlay);
		showIcon = false;
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if ("antidragonshieldnotify".equals(event.getGroup()))
		{
			loadNames();
		}
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() != GameState.LOGGED_IN)
		{
			showIcon = false;
			lastDragonSeen = 0;
		}
	}

	// every client frame, so the icon follows the camera rather than lagging up to a tick
	@Subscribe
	public void onClientTick(ClientTick event)
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			showIcon = false;
			return;
		}
		long now = System.currentTimeMillis();
		if (isDragonOnScreen())
		{
			lastDragonSeen = now;
		}
		// the model hull can drop out for a frame or two (animations, model swaps), so keep the
		// dragon "seen" for a short grace period instead of blinking the icon off
		boolean dragonNearby = now - lastDragonSeen < DRAGON_HOLD_MS;
		showIcon = dragonNearby
			&& !isShieldEquipped()
			&& !(config.hideWithSuperAntifire() && client.getVarbitValue(VarbitID.SUPER_ANTIFIRE_POTION) > 0);
	}

	private boolean isShieldEquipped()
	{
		ItemContainer worn = client.getItemContainer(InventoryID.WORN);
		if (worn == null)
		{
			return false;
		}
		Item shield = worn.getItem(EquipmentInventorySlot.SHIELD.getSlotIdx());
		return shield != null && DRAGONFIRE_SHIELDS.contains(shield.getId());
	}

	private boolean isDragonOnScreen()
	{
		Rectangle viewport = new Rectangle(client.getViewportXOffset(), client.getViewportYOffset(),
			client.getViewportWidth(), client.getViewportHeight());
		for (NPC npc : client.getTopLevelWorldView().npcs())
		{
			if (npc == null || npc.isDead() || !isDragon(npc))
			{
				continue;
			}
			Shape hull = npc.getConvexHull();
			if (hull != null)
			{
				// SimplePolygon.intersects() only reports edge crossings, so a hull fully inside
				// the viewport reads as "not intersecting"; compare bounding boxes instead
				if (hull.getBounds().intersects(viewport))
				{
					return true;
				}
				continue;
			}
			// no hull this frame: fall back to the NPC's mid-height point on screen
			LocalPoint lp = npc.getLocalLocation();
			Point p = lp == null ? null : Perspective.localToCanvas(client, lp, client.getTopLevelWorldView().getPlane(),
				npc.getLogicalHeight() / 2);
			if (p != null && viewport.contains(p.getX(), p.getY()))
			{
				return true;
			}
		}
		return false;
	}

	private boolean isDragon(NPC npc)
	{
		NPCComposition comp = npc.getTransformedComposition();
		if (comp == null || comp.getName() == null || !hasAttack(comp))
		{
			return false;
		}
		String name = comp.getName().toLowerCase(Locale.ROOT);
		for (String excluded : excludedNames)
		{
			if (name.contains(excluded))
			{
				return false;
			}
		}
		if (name.contains("dragon"))
		{
			return true;
		}
		for (String extra : extraNames)
		{
			if (name.contains(extra))
			{
				return true;
			}
		}
		return false;
	}

	// pets, implings, statues etc. have no Attack option
	private static boolean hasAttack(NPCComposition comp)
	{
		String[] actions = comp.getActions();
		if (actions == null)
		{
			return false;
		}
		for (String action : actions)
		{
			if ("Attack".equalsIgnoreCase(action))
			{
				return true;
			}
		}
		return false;
	}

	private void loadNames()
	{
		extraNames = split(config.extraNames());
		excludedNames = split(config.excludedNames());
	}

	private static List<String> split(String csv)
	{
		if (csv == null)
		{
			return List.of();
		}
		return Arrays.stream(csv.split(","))
			.map(s -> s.trim().toLowerCase(Locale.ROOT))
			.filter(s -> !s.isEmpty())
			.collect(Collectors.toList());
	}
}
