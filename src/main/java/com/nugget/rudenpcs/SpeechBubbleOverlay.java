/*
 * Copyright (c) 2026, 20pc Nugget <https://github.com/20pc-Nugget>
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.nugget.rudenpcs;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Polygon;
import java.util.Map;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.NPC;
import net.runelite.api.Point;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

/**
 * Draws a comic-style speech bubble above NPCs instead of overhead text.
 */
@Singleton
class SpeechBubbleOverlay extends Overlay
{
	private static final int PADDING_X = 6;
	private static final int PADDING_Y = 4;
	private static final int TAIL = 6;

	private final RudeNpcsPlugin plugin;

	@Inject
	private SpeechBubbleOverlay(final RudeNpcsPlugin plugin)
	{
		this.plugin = plugin;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	@Override
	public Dimension render(final Graphics2D graphics)
	{
		final long now = System.currentTimeMillis();
		graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		final FontMetrics fm = graphics.getFontMetrics();

		for (final Map.Entry<NPC, Speech> entry : plugin.getSpeeches().entrySet())
		{
			final Speech speech = entry.getValue();
			final NPC npc = entry.getKey();
			if (!speech.bubble || now >= speech.expiresAtMs)
			{
				continue;
			}

			final Point anchor = npc.getCanvasTextLocation(graphics, speech.text, npc.getLogicalHeight() + 40);
			if (anchor == null)
			{
				continue;
			}

			final int textWidth = fm.stringWidth(speech.text);
			final int width = textWidth + PADDING_X * 2;
			final int height = fm.getHeight() + PADDING_Y * 2;
			final int x = anchor.getX() - PADDING_X;
			final int y = anchor.getY() - fm.getAscent() - PADDING_Y;

			graphics.setColor(new Color(255, 255, 255, 240));
			graphics.fillRoundRect(x, y, width, height, 10, 10);

			final int tailX = x + width / 2;
			final Polygon tail = new Polygon(
				new int[]{tailX - TAIL, tailX + TAIL, tailX},
				new int[]{y + height - 1, y + height - 1, y + height + TAIL},
				3);
			graphics.fill(tail);

			graphics.setColor(Color.BLACK);
			graphics.drawRoundRect(x, y, width, height, 10, 10);
			graphics.drawString(speech.text, anchor.getX(), anchor.getY());
		}
		return null;
	}
}
