package com.antidragonshieldnotify;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.gameval.ItemID;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

public class AntiDragonShieldNotifyOverlay extends Overlay
{
	private final AntiDragonShieldNotifyPlugin plugin;
	private final AntiDragonShieldNotifyConfig config;
	private final Client client;
	private final ItemManager itemManager;
	private BufferedImage shieldImage;

	@Inject
	AntiDragonShieldNotifyOverlay(AntiDragonShieldNotifyPlugin plugin, AntiDragonShieldNotifyConfig config,
		Client client, ItemManager itemManager)
	{
		super(plugin);
		setPriority(Overlay.PRIORITY_MED);
		setPosition(OverlayPosition.BOTTOM_LEFT);
		setLayer(OverlayLayer.ALWAYS_ON_TOP);
		this.plugin = plugin;
		this.config = config;
		this.client = client;
		this.itemManager = itemManager;
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!plugin.isShowIcon())
		{
			return null;
		}
		if (shieldImage == null)
		{
			// item sprites are loaded on the client thread; the AsyncBufferedImage fills in once ready
			shieldImage = itemManager.getImage(ItemID.ANTIDRAGONBREATHSHIELD);
		}

		double scale = config.scale() > 0 ? config.scale() : 1.0;
		int w = Math.min((int) Math.round(shieldImage.getWidth() * scale), client.getCanvasWidth());
		int h = Math.min((int) Math.round(shieldImage.getHeight() * scale), client.getCanvasHeight());
		graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		graphics.drawImage(shieldImage, 0, 0, w, h, null);
		return new Dimension(w, h);
	}
}
