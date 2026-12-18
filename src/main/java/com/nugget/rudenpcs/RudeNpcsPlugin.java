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

import com.google.inject.Provides;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Predicate;
import javax.inject.Inject;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.MenuAction;
import net.runelite.api.NPC;
import net.runelite.api.NPCComposition;
import net.runelite.api.Player;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.ActorDeath;
import net.runelite.api.events.ChatMessage;
import net.runelite.client.events.ConfigChanged;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.NpcSpawned;
import net.runelite.api.events.StatChanged;
import net.runelite.api.events.WidgetLoaded;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.NpcLootReceived;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.ItemStack;
import net.runelite.client.input.KeyManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.HotkeyListener;
import net.runelite.client.util.Text;

/**
 * Makes NPCs mutter bleeped cuss words and insults, at random and in reaction to what you do.
 * Purely client side: only you can see it.
 */
@Slf4j
@PluginDescriptor(
	name = "im gonna slur",
	description = "NPCs randomly mutter censored cuss words and insults. Pure comedy, everything is bleeped.",
	tags = {"npc", "funny", "meme", "swear", "censored", "fun", "overhead"}
)
public class RudeNpcsPlugin extends Plugin
{
	private static final double TICKS_PER_MINUTE = 100.0;
	private static final double SECONDS_PER_TICK = 0.6;
	private static final int CYCLES_PER_SECOND = 50;
	private static final int WALK_PAST_RADIUS = 2;
	private static final int REPLY_RADIUS = 6;
	private static final int COMBAT_TICKS = 10;
	private static final int ACTIVITY_TICKS = 17;
	private static final int BURST_TICKS = 200;
	private static final int DEATH_DELAY_TICKS = 6;
	private static final int REPLY_DELAY_TICKS = 3;
	private static final int PERSIST_EVERY = 10;

	enum Trigger
	{
		RANDOM, WALK_PAST, CLICKED, LEVEL_UP, BIG_DROP, DEATH, BANK, TRADE, FAIL, AFK, LOW_HP, NO_PRAYER, OUTFIT, REPLY
	}

	private enum Role
	{
		BANKER, SHOPKEEPER, GUARD, BOSS, MONSTER, OTHER
	}

	private static final class Picked
	{
		final String text;
		final boolean legendary;

		Picked(final String text, final boolean legendary)
		{
			this.text = text;
			this.legendary = legendary;
		}
	}

	private static final class PendingReply
	{
		final int dueTick;
		final NPC npc;

		PendingReply(final int dueTick, final NPC npc)
		{
			this.dueTick = dueTick;
			this.npc = npc;
		}
	}

	private static final class DeferredReaction
	{
		final int dueTick;
		final Trigger trigger;

		DeferredReaction(final int dueTick, final Trigger trigger)
		{
			this.dueTick = dueTick;
			this.trigger = trigger;
		}
	}

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private RudeNpcsConfig config;

	@Inject
	private ConfigManager configManager;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private KeyManager keyManager;

	@Inject
	private ItemManager itemManager;

	@Inject
	private SpeechBubbleOverlay bubbleOverlay;

	@Inject
	private InsultCounterOverlay counterOverlay;

	// NPCs currently speaking (read by the bubble overlay)
	@Getter(AccessLevel.PACKAGE)
	private final Map<NPC, Speech> speeches = new HashMap<>();

	@Getter(AccessLevel.PACKAGE)
	private int insultCount;

	private final List<NPC> npcs = new ArrayList<>();
	private final Map<NPC, Integer> lastSpoke = new HashMap<>();
	private final List<PendingReply> pendingReplies = new ArrayList<>();
	private final List<DeferredReaction> deferred = new ArrayList<>();
	private final Set<NPC> previouslyNear = new HashSet<>();
	private final Map<Skill, Integer> levels = new EnumMap<>(Skill.class);
	private final Map<Skill, Integer> xps = new EnumMap<>(Skill.class);
	private final Set<Integer> wornMatches = new HashSet<>();

	private final Set<String> excluded = new HashSet<>();
	private final Set<String> only = new HashSet<>();
	private final Set<Integer> onlyRegions = new HashSet<>();
	private final Set<Integer> neverRegions = new HashSet<>();
	private final List<String> triggerItems = new ArrayList<>();
	private final List<String> pool = new ArrayList<>();
	private final List<String> allPool = new ArrayList<>();
	private final Random random = new Random();

	private boolean muted;
	private boolean wornBaselineSet;
	private boolean lowHpActive;
	private boolean hadPrayer;
	private int lastCombatTick = -1000;
	private int lastAfkTick = -1000;
	private int lastActivityTick = -1000;
	private Skill lastActivitySkill;
	private int burstEndTick = -1;

	private final HotkeyListener hotkeyListener = new HotkeyListener(() -> config.toggleHotkey())
	{
		@Override
		public void hotkeyPressed()
		{
			muted = !muted;
			clientThread.invoke(() -> client.addChatMessage(ChatMessageType.GAMEMESSAGE, "",
				"Rude NPCs: " + (muted ? "muted" : "unmuted"), null));
		}
	};

	@Provides
	RudeNpcsConfig provideConfig(final ConfigManager configManager)
	{
		return configManager.getConfig(RudeNpcsConfig.class);
	}

	@Override
	protected void startUp()
	{
		insultCount = config.insultCount();
		rebuild();
		overlayManager.add(bubbleOverlay);
		overlayManager.add(counterOverlay);
		keyManager.registerKeyListener(hotkeyListener);
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(bubbleOverlay);
		overlayManager.remove(counterOverlay);
		keyManager.unregisterKeyListener(hotkeyListener);

		for (final Map.Entry<NPC, Speech> entry : speeches.entrySet())
		{
			final NPC npc = entry.getKey();
			if (!entry.getValue().bubble && npc.getOverheadText() != null)
			{
				npc.setOverheadText(null);
				npc.setOverheadCycle(0);
			}
		}

		persistCount();
		speeches.clear();
		npcs.clear();
		lastSpoke.clear();
		pendingReplies.clear();
		deferred.clear();
		previouslyNear.clear();
		resetSession();
	}

	@Subscribe
	public void onConfigChanged(final ConfigChanged event)
	{
		if (!RudeNpcsConfig.GROUP.equals(event.getGroup()) || "insultCount".equals(event.getKey()))
		{
			return;
		}

		if ("resetCounter".equals(event.getKey()))
		{
			if (config.resetCounter())
			{
				insultCount = 0;
				persistCount();
				configManager.setConfiguration(RudeNpcsConfig.GROUP, "resetCounter", false);
			}
			return;
		}

		rebuild();
	}

	@Subscribe
	public void onGameStateChanged(final GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOGIN_SCREEN || event.getGameState() == GameState.HOPPING)
		{
			npcs.clear();
			speeches.clear();
			lastSpoke.clear();
			pendingReplies.clear();
			deferred.clear();
			previouslyNear.clear();
			resetSession();
		}
	}

	@Subscribe
	public void onNpcSpawned(final NpcSpawned event)
	{
		npcs.add(event.getNpc());
	}

	@Subscribe
	public void onNpcDespawned(final NpcDespawned event)
	{
		npcs.remove(event.getNpc());
		speeches.remove(event.getNpc());
		lastSpoke.remove(event.getNpc());
		previouslyNear.remove(event.getNpc());
	}

	@Subscribe
	public void onGameTick(final GameTick tick)
	{
		final int now = client.getTickCount();
		final long nowMs = System.currentTimeMillis();
		speeches.entrySet().removeIf(e -> nowMs >= e.getValue().expiresAtMs);

		final Player player = client.getLocalPlayer();
		if (player == null || client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}

		// Combat tracking for the quiet-in-combat option and fighting lines
		final net.runelite.api.Actor target = player.getInteracting();
		if (target instanceof NPC && ((NPC) target).getCombatLevel() > 0)
		{
			lastCombatTick = now;
		}

		// Surprise bursts
		if (config.surpriseBursts() && now >= burstEndTick && random.nextInt(3000) == 0)
		{
			burstEndTick = now + BURST_TICKS;
		}
		final boolean burst = now < burstEndTick;

		runDeferred(now);
		runReplies(now, player);

		if (!pool.isEmpty() || !allPool.isEmpty())
		{
			checkStatEdges();
			checkAfk(now);
			checkWalkPast(player);

			if (config.randomChatter())
			{
				final double perMinute = Math.min(100, config.linesPerMinute() * (burst ? 4 : 1));
				if (random.nextDouble() < perMinute / TICKS_PER_MINUTE)
				{
					react(Trigger.RANDOM, false, null);
				}
			}
		}
	}

	@Subscribe
	public void onHitsplatApplied(final HitsplatApplied event)
	{
		if (event.getActor() == client.getLocalPlayer())
		{
			lastCombatTick = client.getTickCount();
		}
	}

	@Subscribe
	public void onMenuOptionClicked(final MenuOptionClicked event)
	{
		if (!config.onClick())
		{
			return;
		}

		final MenuAction action = event.getMenuAction();
		final boolean npcAction = action == MenuAction.NPC_FIRST_OPTION
			|| action == MenuAction.NPC_SECOND_OPTION
			|| action == MenuAction.NPC_THIRD_OPTION
			|| action == MenuAction.NPC_FOURTH_OPTION
			|| action == MenuAction.NPC_FIFTH_OPTION
			|| action == MenuAction.EXAMINE_NPC
			|| action == MenuAction.WIDGET_TARGET_ON_NPC;
		if (!npcAction || random.nextInt(100) >= config.clickChance())
		{
			return;
		}

		final Player player = client.getLocalPlayer();
		if (player == null || quietNow(player))
		{
			return;
		}

		for (final NPC npc : npcs)
		{
			if (npc.getIndex() == event.getId())
			{
				if (eligible(npc, player))
				{
					speak(npc, Trigger.CLICKED);
				}
				return;
			}
		}
	}

	@Subscribe
	public void onStatChanged(final StatChanged event)
	{
		final Skill skill = event.getSkill();
		final int level = event.getLevel();
		final Integer oldLevel = levels.put(skill, level);
		final Integer oldXp = xps.put(skill, event.getXp());

		if (oldXp != null && event.getXp() > oldXp)
		{
			lastActivitySkill = skill;
			lastActivityTick = client.getTickCount();
		}

		if (oldLevel != null && level > oldLevel && config.levelUp())
		{
			react(Trigger.LEVEL_UP, true, null);
		}
	}

	@Subscribe
	public void onNpcLootReceived(final NpcLootReceived event)
	{
		if (!config.bigDrop())
		{
			return;
		}

		long total = 0;
		for (final ItemStack item : event.getItems())
		{
			total += (long) itemManager.getItemPrice(item.getId()) * item.getQuantity();
		}

		if (total >= config.bigDropValue())
		{
			react(Trigger.BIG_DROP, true, null);
		}
	}

	@Subscribe
	public void onActorDeath(final ActorDeath event)
	{
		if (config.onDeath() && event.getActor() == client.getLocalPlayer())
		{
			// Wait until you've respawned so the NPCs near your respawn point are the ones laughing
			deferred.add(new DeferredReaction(client.getTickCount() + DEATH_DELAY_TICKS, Trigger.DEATH));
		}
	}

	@Subscribe
	public void onWidgetLoaded(final WidgetLoaded event)
	{
		if (event.getGroupId() == InterfaceID.BANKMAIN && config.onBank())
		{
			react(Trigger.BANK, true, npc -> role(npc) == Role.BANKER);
		}
		else if (event.getGroupId() == InterfaceID.TRADEMAIN && config.onTrade())
		{
			react(Trigger.TRADE, true, null);
		}
	}

	@Subscribe
	public void onChatMessage(final ChatMessage event)
	{
		if (event.getType() != ChatMessageType.GAMEMESSAGE || !config.onFail())
		{
			return;
		}

		final String message = Text.removeTags(event.getMessage()).toLowerCase(Locale.ROOT);
		if (message.contains("you fail") || message.contains("you slip") || message.contains("you accidentally"))
		{
			react(Trigger.FAIL, true, null);
		}
	}

	@Subscribe
	public void onItemContainerChanged(final ItemContainerChanged event)
	{
		if (event.getContainerId() != InventoryID.WORN)
		{
			return;
		}

		final Set<Integer> matches = new HashSet<>();
		if (!triggerItems.isEmpty())
		{
			for (final net.runelite.api.Item item : event.getItemContainer().getItems())
			{
				if (item.getId() <= 0)
				{
					continue;
				}
				final String name = itemManager.getItemComposition(item.getId()).getName().toLowerCase(Locale.ROOT);
				for (final String part : triggerItems)
				{
					if (name.contains(part))
					{
						matches.add(item.getId());
						break;
					}
				}
			}
		}

		final boolean newlyWorn = wornBaselineSet && !wornMatches.containsAll(matches);
		wornMatches.clear();
		wornMatches.addAll(matches);
		wornBaselineSet = true;

		if (newlyWorn && config.outfit())
		{
			react(Trigger.OUTFIT, true, null);
		}
	}

	// ---- Tick checks ----

	private void runDeferred(final int now)
	{
		final Iterator<DeferredReaction> it = deferred.iterator();
		while (it.hasNext())
		{
			final DeferredReaction reaction = it.next();
			if (now >= reaction.dueTick)
			{
				it.remove();
				react(reaction.trigger, true, null);
			}
		}
	}

	private void runReplies(final int now, final Player player)
	{
		final Iterator<PendingReply> it = pendingReplies.iterator();
		while (it.hasNext())
		{
			final PendingReply reply = it.next();
			if (now < reply.dueTick)
			{
				continue;
			}
			it.remove();

			if (npcs.contains(reply.npc) && !quietNow(player) && eligible(reply.npc, player))
			{
				speak(reply.npc, Trigger.REPLY);
			}
		}
	}

	private void checkStatEdges()
	{
		final int hp = client.getBoostedSkillLevel(Skill.HITPOINTS);
		final int maxHp = client.getRealSkillLevel(Skill.HITPOINTS);
		final boolean low = hp > 0 && maxHp > 0 && hp * 100 <= maxHp * config.lowHpPercent();
		if (low && !lowHpActive && config.lowHp())
		{
			react(Trigger.LOW_HP, true, null);
		}
		lowHpActive = low;

		final boolean hasPrayer = client.getBoostedSkillLevel(Skill.PRAYER) > 0;
		if (hadPrayer && !hasPrayer && config.noPrayer())
		{
			react(Trigger.NO_PRAYER, true, null);
		}
		hadPrayer = hasPrayer;
	}

	private void checkAfk(final int now)
	{
		if (!config.afkTaunts())
		{
			return;
		}

		final int idle = Math.min(client.getKeyboardIdleTicks(), client.getMouseIdleTicks());
		final int afkCycles = config.afkSeconds() * CYCLES_PER_SECOND;
		final double ticksBetween = config.afkSeconds() / SECONDS_PER_TICK;
		if (idle >= afkCycles && now - lastAfkTick >= ticksBetween)
		{
			lastAfkTick = now;
			react(Trigger.AFK, true, null);
		}
	}

	private void checkWalkPast(final Player player)
	{
		if (!config.walkPast())
		{
			previouslyNear.clear();
			return;
		}

		final WorldPoint here = player.getWorldLocation();
		final Set<NPC> near = new HashSet<>();
		for (final NPC npc : npcs)
		{
			if (npc.getWorldLocation().distanceTo(here) <= WALK_PAST_RADIUS)
			{
				near.add(npc);
			}
		}

		for (final NPC npc : near)
		{
			if (!previouslyNear.contains(npc)
				&& random.nextInt(100) < config.walkPastChance()
				&& !quietNow(player)
				&& eligible(npc, player))
			{
				speak(npc, Trigger.WALK_PAST);
				break;
			}
		}

		previouslyNear.clear();
		previouslyNear.addAll(near);
	}

	// ---- Choosing speakers ----

	private void react(final Trigger trigger, final boolean nearest, final Predicate<NPC> preferred)
	{
		final Player player = client.getLocalPlayer();
		if (player == null || client.getGameState() != GameState.LOGGED_IN || quietNow(player))
		{
			return;
		}

		final NPC npc = pickSpeaker(player, nearest, preferred);
		if (npc != null)
		{
			speak(npc, trigger);
		}
	}

	private NPC pickSpeaker(final Player player, final boolean nearest, final Predicate<NPC> preferred)
	{
		List<NPC> candidates = new ArrayList<>();
		for (final NPC npc : npcs)
		{
			if (eligible(npc, player))
			{
				candidates.add(npc);
			}
		}

		if (candidates.isEmpty())
		{
			return null;
		}

		if (preferred != null)
		{
			final List<NPC> filtered = new ArrayList<>();
			for (final NPC npc : candidates)
			{
				if (preferred.test(npc))
				{
					filtered.add(npc);
				}
			}
			if (!filtered.isEmpty())
			{
				candidates = filtered;
			}
		}

		if (!nearest)
		{
			return candidates.get(random.nextInt(candidates.size()));
		}

		final WorldPoint here = player.getWorldLocation();
		NPC best = null;
		int bestDistance = Integer.MAX_VALUE;
		for (final NPC npc : candidates)
		{
			final int distance = npc.getWorldLocation().distanceTo(here);
			if (distance < bestDistance)
			{
				bestDistance = distance;
				best = npc;
			}
		}
		return best;
	}

	private boolean quietNow(final Player player)
	{
		if (muted || speeches.size() >= config.maxSpeakers())
		{
			return true;
		}
		if (config.quietInInstances() && client.isInInstancedRegion())
		{
			return true;
		}
		if (config.noWilderness() && client.getVarbitValue(VarbitID.INSIDE_WILDERNESS) == 1)
		{
			return true;
		}
		if (config.quietInCombat() && client.getTickCount() - lastCombatTick < COMBAT_TICKS)
		{
			return true;
		}

		if (!onlyRegions.isEmpty() || !neverRegions.isEmpty())
		{
			final int region = WorldPoint.fromLocalInstance(client, player.getLocalLocation()).getRegionID();
			if (!onlyRegions.isEmpty() && !onlyRegions.contains(region))
			{
				return true;
			}
			if (neverRegions.contains(region))
			{
				return true;
			}
		}
		return false;
	}

	private boolean eligible(final NPC npc, final Player player)
	{
		final String name = npc.getName();
		if (name == null || "null".equals(name) || npc.isDead() || npc.getOverheadText() != null || speeches.containsKey(npc))
		{
			return false;
		}

		final String lower = name.toLowerCase(Locale.ROOT);
		if (excluded.contains(lower) || (!only.isEmpty() && !only.contains(lower)))
		{
			return false;
		}

		if (npc.getWorldLocation().distanceTo(player.getWorldLocation()) > config.maxDistance())
		{
			return false;
		}

		final Integer last = lastSpoke.get(npc);
		if (last != null && (client.getTickCount() - last) * SECONDS_PER_TICK < config.cooldownSeconds())
		{
			return false;
		}

		final NPCComposition comp = composition(npc);
		if (comp == null)
		{
			return false;
		}

		if (comp.isFollower())
		{
			return npc == client.getFollower() ? config.ownPet() : config.otherPets();
		}

		final boolean monster = hasAction(comp, "Attack");
		if ((monster && !config.includeMonsters()) || (!monster && !config.includeFriendly()))
		{
			return false;
		}
		if (config.onlyTalkable() && !hasAction(comp, "Talk-to"))
		{
			return false;
		}
		return !config.onlyTargetingYou() || npc.getInteracting() == player;
	}

	private NPCComposition composition(final NPC npc)
	{
		final NPCComposition transformed = npc.getTransformedComposition();
		return transformed != null ? transformed : npc.getComposition();
	}

	private boolean hasAction(final NPCComposition comp, final String action)
	{
		final String[] actions = comp.getActions();
		if (actions == null)
		{
			return false;
		}
		for (final String a : actions)
		{
			if (action.equalsIgnoreCase(a))
			{
				return true;
			}
		}
		return false;
	}

	private Role role(final NPC npc)
	{
		final NPCComposition comp = composition(npc);
		if (comp == null)
		{
			return Role.OTHER;
		}
		if (hasAction(comp, "Bank"))
		{
			return Role.BANKER;
		}
		if (hasAction(comp, "Trade"))
		{
			return Role.SHOPKEEPER;
		}
		final String name = npc.getName() == null ? "" : npc.getName().toLowerCase(Locale.ROOT);
		if (name.contains("guard"))
		{
			return Role.GUARD;
		}
		if (hasAction(comp, "Attack"))
		{
			return npc.getCombatLevel() >= 250 ? Role.BOSS : Role.MONSTER;
		}
		return Role.OTHER;
	}

	// ---- Choosing and showing lines ----

	private void speak(final NPC npc, final Trigger trigger)
	{
		final Picked picked = pick(npc, trigger);
		if (picked == null)
		{
			return;
		}

		final Player player = client.getLocalPlayer();
		final String playerName = player != null && player.getName() != null ? player.getName() : "adventurer";
		final String line = picked.text.replace("%player%", playerName);

		final long expires = System.currentTimeMillis() + config.displaySeconds() * 1000L;
		final boolean bubble = config.speechBubble();
		if (!bubble)
		{
			npc.setOverheadText(config.textColour().wrap(line));
			npc.setOverheadCycle(config.displaySeconds() * CYCLES_PER_SECOND);
		}
		speeches.put(npc, new Speech(line, expires, bubble));
		lastSpoke.put(npc, client.getTickCount());

		if (config.postInChat())
		{
			client.addChatMessage(ChatMessageType.NPC_SAY, npc.getName(), line, null);
		}

		if (picked.legendary && config.legendarySound())
		{
			client.playSoundEffect(config.legendarySoundId());
		}
		else if (config.bleepSound())
		{
			client.playSoundEffect(config.soundId());
		}

		insultCount++;
		if (insultCount % PERSIST_EVERY == 0)
		{
			persistCount();
		}

		if (trigger != Trigger.REPLY)
		{
			scheduleReply(npc);
		}
	}

	private void scheduleReply(final NPC speaker)
	{
		if (!config.replies() || random.nextInt(100) >= config.replyChance())
		{
			return;
		}

		final Player player = client.getLocalPlayer();
		if (player == null)
		{
			return;
		}

		final List<NPC> options = new ArrayList<>();
		for (final NPC npc : npcs)
		{
			if (npc != speaker
				&& npc.getWorldLocation().distanceTo(speaker.getWorldLocation()) <= REPLY_RADIUS
				&& eligible(npc, player))
			{
				options.add(npc);
			}
		}

		if (!options.isEmpty())
		{
			pendingReplies.add(new PendingReply(client.getTickCount() + REPLY_DELAY_TICKS,
				options.get(random.nextInt(options.size()))));
		}
	}

	private Picked pick(final NPC npc, final Trigger trigger)
	{
		final int now = client.getTickCount();
		final boolean burst = now < burstEndTick;

		// Rare and legendary lines can show up anywhere
		if (config.rareLines() && random.nextInt(100) < config.rareChance())
		{
			final boolean legendary = random.nextInt(4) == 0;
			return new Picked(Lines.pick(legendary ? Lines.LEGENDARY : Lines.RARE, random), legendary);
		}

		final List<String> event = eventPool(trigger);
		if (event != null)
		{
			return new Picked(Lines.pick(event, random), false);
		}

		// The spiciness slider swaps some lines for clean-ish ones
		if (!burst && config.spiciness() < 100 && random.nextInt(100) >= config.spiciness())
		{
			return new Picked(Lines.pick(Lines.MILD, random), false);
		}

		if (trigger == Trigger.WALK_PAST && random.nextInt(100) < 60)
		{
			return new Picked(Lines.pick(Lines.WALK_PAST, random), false);
		}
		if (trigger == Trigger.CLICKED && random.nextInt(100) < 60)
		{
			return new Picked(Lines.pick(Lines.CLICKED, random), false);
		}

		if (config.activityLines() && random.nextInt(100) < 35)
		{
			final List<String> activity = activityPool(now);
			if (activity != null)
			{
				return new Picked(Lines.pick(activity, random), false);
			}
		}

		if (config.typeLines() && random.nextInt(100) < 50)
		{
			final List<String> type = typePool(npc);
			if (type != null)
			{
				return new Picked(Lines.pick(type, random), false);
			}
		}

		if (config.nameLines() && random.nextInt(100) < 15)
		{
			return new Picked(Lines.pick(Lines.NAME, random), false);
		}
		if (config.mashedLines() && random.nextInt(100) < 15)
		{
			return new Picked(Lines.mash(random), false);
		}
		if (config.pureBleepLines() && random.nextInt(100) < 10)
		{
			return new Picked(Lines.bleep(random), false);
		}

		final List<String> source = burst || pool.isEmpty() ? allPool : pool;
		return source.isEmpty() ? null : new Picked(Lines.pick(source, random), false);
	}

	private List<String> eventPool(final Trigger trigger)
	{
		switch (trigger)
		{
			case LEVEL_UP:
				return Lines.LEVEL_UP;
			case BIG_DROP:
				return Lines.BIG_DROP;
			case DEATH:
				return Lines.DEATH;
			case BANK:
				return Lines.BANK;
			case TRADE:
				return Lines.TRADE;
			case FAIL:
				return Lines.FAIL;
			case AFK:
				return Lines.AFK;
			case LOW_HP:
				return Lines.LOW_HP;
			case NO_PRAYER:
				return Lines.NO_PRAYER;
			case OUTFIT:
				return Lines.OUTFIT;
			case REPLY:
				return Lines.REPLIES;
			default:
				return null;
		}
	}

	private List<String> activityPool(final int now)
	{
		if (now - lastCombatTick < COMBAT_TICKS)
		{
			return Lines.FIGHTING;
		}
		if (lastActivitySkill != null && now - lastActivityTick < ACTIVITY_TICKS)
		{
			final List<String> lines = Lines.ACTIVITY.get(lastActivitySkill);
			return lines != null ? lines : Lines.SKILLING;
		}
		return null;
	}

	private List<String> typePool(final NPC npc)
	{
		switch (role(npc))
		{
			case BANKER:
				return Lines.BANKER;
			case SHOPKEEPER:
				return Lines.GRUMPY_SHOPKEEPER;
			case GUARD:
				return Lines.TIRED_GUARD;
			case BOSS:
				return Lines.BOSS;
			case MONSTER:
				return Lines.ANGRY_MONSTER;
			default:
				return null;
		}
	}

	// ---- Setup ----

	private void rebuild()
	{
		pool.clear();
		allPool.clear();

		addIf(config.packGeneral(), Lines.GENERAL);
		addIf(config.packGrumpyShopkeeper(), Lines.GRUMPY_SHOPKEEPER);
		addIf(config.packTiredGuard(), Lines.TIRED_GUARD);
		addIf(config.packAngryMonster(), Lines.ANGRY_MONSTER);
		addIf(config.packPassiveAggressive(), Lines.PASSIVE_AGGRESSIVE);
		addIf(config.packDramatic(), Lines.DRAMATIC);
		addIf(config.packMild(), Lines.MILD);
		addIf(config.packChaos(), Lines.CHAOS);
		addIf(config.packMemes(), Lines.MEMES);

		final List<String> custom = new ArrayList<>();
		for (final String line : config.customLines().split("\\|"))
		{
			final String trimmed = line.trim();
			if (!trimmed.isEmpty())
			{
				custom.add(trimmed);
			}
		}
		pool.addAll(custom);

		if (pool.isEmpty())
		{
			pool.addAll(Lines.GENERAL);
		}

		// Surprise bursts use everything
		allPool.addAll(Lines.GENERAL);
		allPool.addAll(Lines.GRUMPY_SHOPKEEPER);
		allPool.addAll(Lines.TIRED_GUARD);
		allPool.addAll(Lines.ANGRY_MONSTER);
		allPool.addAll(Lines.PASSIVE_AGGRESSIVE);
		allPool.addAll(Lines.DRAMATIC);
		allPool.addAll(Lines.CHAOS);
		allPool.addAll(Lines.MEMES);
		allPool.addAll(custom);

		fillNames(excluded, config.excludedNpcs());
		fillNames(only, config.onlyNpcs());
		triggerItems.clear();
		for (final String part : config.triggerItems().split(","))
		{
			final String trimmed = part.trim().toLowerCase(Locale.ROOT);
			if (!trimmed.isEmpty())
			{
				triggerItems.add(trimmed);
			}
		}

		fillRegions(onlyRegions, config.onlyRegions());
		fillRegions(neverRegions, config.neverRegions());
	}

	private void addIf(final boolean enabled, final List<String> lines)
	{
		if (enabled)
		{
			pool.addAll(lines);
		}
	}

	private void fillNames(final Set<String> target, final String csv)
	{
		if (target == null)
		{
			return;
		}
		target.clear();
		for (final String name : csv.split(","))
		{
			final String trimmed = name.trim().toLowerCase(Locale.ROOT);
			if (!trimmed.isEmpty())
			{
				target.add(trimmed);
			}
		}
	}

	private void fillRegions(final Set<Integer> target, final String csv)
	{
		target.clear();
		for (final String part : csv.split(","))
		{
			try
			{
				target.add(Integer.parseInt(part.trim()));
			}
			catch (NumberFormatException ignored)
			{
				// skip anything that isn't a number
			}
		}
	}

	private void resetSession()
	{
		levels.clear();
		xps.clear();
		wornMatches.clear();
		wornBaselineSet = false;
		lowHpActive = false;
		hadPrayer = false;
		lastActivitySkill = null;
		burstEndTick = -1;
	}

	private void persistCount()
	{
		configManager.setConfiguration(RudeNpcsConfig.GROUP, "insultCount", insultCount);
	}
}
