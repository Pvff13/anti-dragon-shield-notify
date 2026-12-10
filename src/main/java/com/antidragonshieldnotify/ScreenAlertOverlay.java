package com.antidragonshieldnotify;

import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

public class ScreenAlertOverlay extends Overlay
{
	private final AntiDragonShieldNotifyPlugin plugin;
	private final AntiDragonShieldNotifyConfig config;
	private final Client client;

	@Inject
	ScreenAlertOverlay(AntiDragonShieldNotifyPlugin plugin, AntiDragonShieldNotifyConfig config, Client client)
	{
		this.plugin = plugin;
		this.config = config;
		this.client = client;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
		setPriority(PRIORITY_LOW);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.screenAlert() || !plugin.isShowIcon())
		{
			return null;
		}
		if (config.alertStyle() == AlertStyle.FLASH)
		{
			int rate = config.flashSpeed().getRate();
			if (client.getGameCycle() % rate < rate / 2)
			{
				return null; // "off" half of the flash
			}
		}
		graphics.setColor(config.alertColor());
		graphics.fillRect(0, 0, client.getCanvasWidth(), client.getCanvasHeight());
		return null;
	}
}
