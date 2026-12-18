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

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Keybind;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;

@ConfigGroup(RudeNpcsConfig.GROUP)
public interface RudeNpcsConfig extends Config
{
	String GROUP = "rudenpcs";

	@ConfigSection(
		name = "General",
		description = "Frequency, timing and limits",
		position = 0
	)
	String generalSection = "generalSection";

	@ConfigSection(
		name = "Who speaks",
		description = "Which NPCs are allowed to talk",
		position = 1
	)
	String whoSection = "whoSection";

	@ConfigSection(
		name = "Quiet zones",
		description = "Places and moments where NPCs stay quiet",
		position = 2
	)
	String quietSection = "quietSection";

	@ConfigSection(
		name = "When they speak",
		description = "Triggers that make NPCs talk",
		position = 3
	)
	String whenSection = "whenSection";

	@ConfigSection(
		name = "What they say",
		description = "Line packs and special line types",
		position = 4
	)
	String saySection = "saySection";

	@ConfigSection(
		name = "Look and sound",
		description = "How the lines appear",
		position = 5
	)
	String lookSection = "lookSection";

	@ConfigSection(
		name = "Fun extras",
		description = "Counter, surprise bursts and more",
		position = 6
	)
	String extraSection = "extraSection";

	@ConfigItem(
		keyName = "randomChatter",
		name = "Random chatter",
		description = "NPCs mutter at random, at the rate below",
		section = generalSection,
		position = 0
	)
	default boolean randomChatter()
	{
		return true;
	}

	@Range(min = 1, max = 60)
	@ConfigItem(
		keyName = "linesPerMinute",
		name = "Lines per minute",
		description = "Roughly how many times a minute a random nearby NPC speaks",
		section = generalSection,
		position = 1
	)
	default int linesPerMinute()
	{
		return 8;
	}

	@Range(min = 1, max = 30)
	@Units(" tiles")
	@ConfigItem(
		keyName = "maxDistance",
		name = "Max distance",
		description = "Only NPCs this close to you will speak",
		section = generalSection,
		position = 2
	)
	default int maxDistance()
	{
		return 12;
	}

	@Range(min = 1, max = 10)
	@Units(Units.SECONDS)
	@ConfigItem(
		keyName = "displaySeconds",
		name = "Text duration",
		description = "How long the text stays up",
		section = generalSection,
		position = 3
	)
	default int displaySeconds()
	{
		return 3;
	}

	@Range(min = 0, max = 120)
	@Units(Units.SECONDS)
	@ConfigItem(
		keyName = "cooldownSeconds",
		name = "Cooldown per NPC",
		description = "Minimum time before the same NPC can speak again",
		section = generalSection,
		position = 4
	)
	default int cooldownSeconds()
	{
		return 10;
	}

	@Range(min = 1, max = 10)
	@ConfigItem(
		keyName = "maxSpeakers",
		name = "Max talking at once",
		description = "Most NPCs that can be talking at the same moment",
		section = generalSection,
		position = 5
	)
	default int maxSpeakers()
	{
		return 3;
	}

	@Range(min = 0, max = 100)
	@Units("%")
	@ConfigItem(
		keyName = "spiciness",
		name = "Spiciness",
		description = "100 = full swearing, 0 = only the mild clean-ish insults. In between mixes them",
		section = generalSection,
		position = 6
	)
	default int spiciness()
	{
		return 100;
	}

	@ConfigItem(
		keyName = "toggleHotkey",
		name = "Mute hotkey",
		description = "Press to mute or unmute all NPC chatter",
		section = generalSection,
		position = 7
	)
	default Keybind toggleHotkey()
	{
		return Keybind.NOT_SET;
	}

	@ConfigItem(
		keyName = "includeMonsters",
		name = "Monsters",
		description = "Allow NPCs you can attack to speak",
		section = whoSection,
		position = 0
	)
	default boolean includeMonsters()
	{
		return true;
	}

	@ConfigItem(
		keyName = "includeFriendly",
		name = "Friendly NPCs",
		description = "Allow NPCs you can't attack to speak (shopkeepers, guards, bankers...)",
		section = whoSection,
		position = 1
	)
	default boolean includeFriendly()
	{
		return true;
	}

	@ConfigItem(
		keyName = "onlyTalkable",
		name = "Only talkable NPCs",
		description = "Only NPCs with a Talk-to option speak",
		section = whoSection,
		position = 2
	)
	default boolean onlyTalkable()
	{
		return false;
	}

	@ConfigItem(
		keyName = "onlyTargetingYou",
		name = "Only NPCs targeting you",
		description = "Only NPCs that are currently fighting you speak",
		section = whoSection,
		position = 3
	)
	default boolean onlyTargetingYou()
	{
		return false;
	}

	@ConfigItem(
		keyName = "ownPet",
		name = "Your pet talks",
		description = "Your own pet or follower can speak",
		section = whoSection,
		position = 4
	)
	default boolean ownPet()
	{
		return false;
	}

	@ConfigItem(
		keyName = "otherPets",
		name = "Other players' pets talk",
		description = "Other players' pets and followers can speak",
		section = whoSection,
		position = 5
	)
	default boolean otherPets()
	{
		return false;
	}

	@ConfigItem(
		keyName = "onlyNpcs",
		name = "Only these NPCs",
		description = "If set, only NPCs with these names speak. Separate with commas",
		section = whoSection,
		position = 6
	)
	default String onlyNpcs()
	{
		return "";
	}

	@ConfigItem(
		keyName = "excludedNpcs",
		name = "Quiet NPCs",
		description = "NPC names that never speak. Separate with commas",
		section = whoSection,
		position = 7
	)
	default String excludedNpcs()
	{
		return "";
	}

	@ConfigItem(
		keyName = "noWilderness",
		name = "Quiet in the Wilderness",
		description = "No chatter while you're in the Wilderness",
		section = quietSection,
		position = 0
	)
	default boolean noWilderness()
	{
		return false;
	}

	@ConfigItem(
		keyName = "quietInInstances",
		name = "Quiet in instances",
		description = "No chatter in instanced areas, which covers raids and many bosses",
		section = quietSection,
		position = 1
	)
	default boolean quietInInstances()
	{
		return false;
	}

	@ConfigItem(
		keyName = "quietInCombat",
		name = "Quiet in combat",
		description = "No chatter for a few seconds after you fight or get hit",
		section = quietSection,
		position = 2
	)
	default boolean quietInCombat()
	{
		return false;
	}

	@ConfigItem(
		keyName = "onlyRegions",
		name = "Only in regions",
		description = "If set, chatter only happens in these region IDs. Separate with commas",
		section = quietSection,
		position = 3
	)
	default String onlyRegions()
	{
		return "";
	}

	@ConfigItem(
		keyName = "neverRegions",
		name = "Never in regions",
		description = "Chatter never happens in these region IDs. Separate with commas",
		section = quietSection,
		position = 4
	)
	default String neverRegions()
	{
		return "";
	}

	@ConfigItem(
		keyName = "walkPast",
		name = "Walk past",
		description = "NPCs may speak when you walk up to them",
		section = whenSection,
		position = 0
	)
	default boolean walkPast()
	{
		return true;
	}

	@Range(min = 1, max = 100)
	@Units("%")
	@ConfigItem(
		keyName = "walkPastChance",
		name = "Walk past chance",
		description = "Chance an NPC speaks when you walk past",
		section = whenSection,
		position = 1
	)
	default int walkPastChance()
	{
		return 25;
	}

	@ConfigItem(
		keyName = "onClick",
		name = "Clicked",
		description = "NPCs may speak when you click or examine them",
		section = whenSection,
		position = 2
	)
	default boolean onClick()
	{
		return true;
	}

	@Range(min = 1, max = 100)
	@Units("%")
	@ConfigItem(
		keyName = "clickChance",
		name = "Click chance",
		description = "Chance an NPC speaks when you click it",
		section = whenSection,
		position = 3
	)
	default int clickChance()
	{
		return 40;
	}

	@ConfigItem(
		keyName = "levelUp",
		name = "Level up",
		description = "Someone reacts when you level up",
		section = whenSection,
		position = 4
	)
	default boolean levelUp()
	{
		return true;
	}

	@ConfigItem(
		keyName = "bigDrop",
		name = "Big drop",
		description = "Someone reacts when you get a valuable drop",
		section = whenSection,
		position = 5
	)
	default boolean bigDrop()
	{
		return true;
	}

	@Range(min = 1000, max = 2147483647)
	@Units(" gp")
	@ConfigItem(
		keyName = "bigDropValue",
		name = "Big drop value",
		description = "Minimum total drop value (gp) that counts as big",
		section = whenSection,
		position = 6
	)
	default int bigDropValue()
	{
		return 500000;
	}

	@ConfigItem(
		keyName = "onDeath",
		name = "Death",
		description = "Someone laughs when you die",
		section = whenSection,
		position = 7
	)
	default boolean onDeath()
	{
		return true;
	}

	@ConfigItem(
		keyName = "onBank",
		name = "Bank",
		description = "Someone reacts when you open your bank",
		section = whenSection,
		position = 8
	)
	default boolean onBank()
	{
		return true;
	}

	@ConfigItem(
		keyName = "onTrade",
		name = "Trade",
		description = "Someone reacts when a trade window opens",
		section = whenSection,
		position = 9
	)
	default boolean onTrade()
	{
		return true;
	}

	@ConfigItem(
		keyName = "onFail",
		name = "Fail",
		description = "Someone reacts when a game message says you failed something",
		section = whenSection,
		position = 10
	)
	default boolean onFail()
	{
		return true;
	}

	@ConfigItem(
		keyName = "afkTaunts",
		name = "AFK taunts",
		description = "Someone taunts you when you stand still for too long",
		section = whenSection,
		position = 11
	)
	default boolean afkTaunts()
	{
		return true;
	}

	@Range(min = 10, max = 600)
	@Units(Units.SECONDS)
	@ConfigItem(
		keyName = "afkSeconds",
		name = "AFK time",
		description = "How long without mouse or keyboard input counts as AFK",
		section = whenSection,
		position = 12
	)
	default int afkSeconds()
	{
		return 60;
	}

	@ConfigItem(
		keyName = "lowHp",
		name = "Low hitpoints",
		description = "Someone reacts when your hitpoints get low",
		section = whenSection,
		position = 13
	)
	default boolean lowHp()
	{
		return true;
	}

	@Range(min = 1, max = 90)
	@Units("%")
	@ConfigItem(
		keyName = "lowHpPercent",
		name = "Low HP level",
		description = "Hitpoints percentage that counts as low",
		section = whenSection,
		position = 14
	)
	default int lowHpPercent()
	{
		return 25;
	}

	@ConfigItem(
		keyName = "noPrayer",
		name = "Out of prayer",
		description = "Someone reacts when your prayer points run out",
		section = whenSection,
		position = 15
	)
	default boolean noPrayer()
	{
		return true;
	}

	@ConfigItem(
		keyName = "outfit",
		name = "Outfit",
		description = "Someone reacts when you put on certain items",
		section = whenSection,
		position = 16
	)
	default boolean outfit()
	{
		return true;
	}

	@ConfigItem(
		keyName = "triggerItems",
		name = "Outfit items",
		description = "Item name parts that trigger it, separated by commas",
		section = whenSection,
		position = 17
	)
	default String triggerItems()
	{
		return "cape,cabbage";
	}

	@ConfigItem(
		keyName = "packGeneral",
		name = "General pack",
		description = "The original 44 bleeped one-liners",
		section = saySection,
		position = 0
	)
	default boolean packGeneral()
	{
		return true;
	}

	@ConfigItem(
		keyName = "packGrumpyShopkeeper",
		name = "Grumpy shopkeeper pack",
		description = "Grumpy shopkeeper lines, for any NPC",
		section = saySection,
		position = 1
	)
	default boolean packGrumpyShopkeeper()
	{
		return false;
	}

	@ConfigItem(
		keyName = "packTiredGuard",
		name = "Tired guard pack",
		description = "Tired guard lines, for any NPC",
		section = saySection,
		position = 2
	)
	default boolean packTiredGuard()
	{
		return false;
	}

	@ConfigItem(
		keyName = "packAngryMonster",
		name = "Angry monster pack",
		description = "Angry monster lines, for any NPC",
		section = saySection,
		position = 3
	)
	default boolean packAngryMonster()
	{
		return false;
	}

	@ConfigItem(
		keyName = "packPassiveAggressive",
		name = "Passive-aggressive pack",
		description = "Sarcastic, passive-aggressive lines",
		section = saySection,
		position = 4
	)
	default boolean packPassiveAggressive()
	{
		return true;
	}

	@ConfigItem(
		keyName = "packDramatic",
		name = "Dramatic pack",
		description = "Over the top dramatic lines",
		section = saySection,
		position = 5
	)
	default boolean packDramatic()
	{
		return true;
	}

	@ConfigItem(
		keyName = "packMild",
		name = "Mild pack",
		description = "Clean-ish insults with no bleeping at all",
		section = saySection,
		position = 6
	)
	default boolean packMild()
	{
		return false;
	}

	@ConfigItem(
		keyName = "packChaos",
		name = "Full chaos pack",
		description = "Walls of asterisks and shouting",
		section = saySection,
		position = 7
	)
	default boolean packChaos()
	{
		return false;
	}

	@ConfigItem(
		keyName = "packMemes",
		name = "OSRS memes pack",
		description = "Bleeped jokes about RNG, ticks, banking and more",
		section = saySection,
		position = 8
	)
	default boolean packMemes()
	{
		return true;
	}

	@ConfigItem(
		keyName = "typeLines",
		name = "NPC-type lines",
		description = "Bankers, shopkeepers, guards, monsters and bosses use lines that suit them",
		section = saySection,
		position = 9
	)
	default boolean typeLines()
	{
		return true;
	}

	@ConfigItem(
		keyName = "nameLines",
		name = "Use your name",
		description = "Some lines use your character name",
		section = saySection,
		position = 10
	)
	default boolean nameLines()
	{
		return true;
	}

	@ConfigItem(
		keyName = "activityLines",
		name = "React to what you're doing",
		description = "Lines about the skill or fighting you've just been doing",
		section = saySection,
		position = 11
	)
	default boolean activityLines()
	{
		return true;
	}

	@ConfigItem(
		keyName = "mashedLines",
		name = "Mashed sentences",
		description = "Randomly built sentences, for endless variety",
		section = saySection,
		position = 12
	)
	default boolean mashedLines()
	{
		return true;
	}

	@ConfigItem(
		keyName = "pureBleepLines",
		name = "Pure bleep lines",
		description = "Lines that are nothing but asterisks",
		section = saySection,
		position = 13
	)
	default boolean pureBleepLines()
	{
		return true;
	}

	@ConfigItem(
		keyName = "replies",
		name = "NPC replies",
		description = "A nearby NPC sometimes answers back, like a mini argument",
		section = saySection,
		position = 14
	)
	default boolean replies()
	{
		return true;
	}

	@Range(min = 1, max = 100)
	@Units("%")
	@ConfigItem(
		keyName = "replyChance",
		name = "Reply chance",
		description = "Chance a nearby NPC replies",
		section = saySection,
		position = 15
	)
	default int replyChance()
	{
		return 30;
	}

	@ConfigItem(
		keyName = "rareLines",
		name = "Rare lines",
		description = "Occasional rare lines, some of them legendary",
		section = saySection,
		position = 16
	)
	default boolean rareLines()
	{
		return true;
	}

	@Range(min = 1, max = 50)
	@Units("%")
	@ConfigItem(
		keyName = "rareChance",
		name = "Rare chance",
		description = "Chance any line is a rare one",
		section = saySection,
		position = 17
	)
	default int rareChance()
	{
		return 1;
	}

	@ConfigItem(
		keyName = "customLines",
		name = "Custom lines",
		description = "Your own lines, separated by |. Use %player% for your name. Keep bad words bleeped!",
		section = saySection,
		position = 18
	)
	default String customLines()
	{
		return "";
	}

	@ConfigItem(
		keyName = "speechBubble",
		name = "Speech bubble style",
		description = "Draw a comic speech bubble instead of overhead text",
		section = lookSection,
		position = 0
	)
	default boolean speechBubble()
	{
		return false;
	}

	@ConfigItem(
		keyName = "textColour",
		name = "Text colour",
		description = "Colour of the overhead text",
		section = lookSection,
		position = 1
	)
	default TextColour textColour()
	{
		return TextColour.DEFAULT;
	}

	@ConfigItem(
		keyName = "postInChat",
		name = "Post in chatbox",
		description = "Also write each line in your chatbox",
		section = lookSection,
		position = 2
	)
	default boolean postInChat()
	{
		return false;
	}

	@ConfigItem(
		keyName = "bleepSound",
		name = "Bleep sound",
		description = "Play a sound when an NPC speaks",
		section = lookSection,
		position = 3
	)
	default boolean bleepSound()
	{
		return false;
	}

	@Range(min = 0, max = 10000)
	@ConfigItem(
		keyName = "soundId",
		name = "Bleep sound ID",
		description = "Game sound effect ID used for the bleep",
		section = lookSection,
		position = 4
	)
	default int soundId()
	{
		return 2266;
	}

	@ConfigItem(
		keyName = "showCounter",
		name = "Insult counter",
		description = "Show how many times you've been insulted",
		section = extraSection,
		position = 0
	)
	default boolean showCounter()
	{
		return false;
	}

	@ConfigItem(
		keyName = "resetCounter",
		name = "Reset counter",
		description = "Turn on to reset the insult counter to zero",
		section = extraSection,
		position = 1
	)
	default boolean resetCounter()
	{
		return false;
	}

	@ConfigItem(
		keyName = "legendarySound",
		name = "Legendary insult sound",
		description = "Play a sound for legendary rare lines",
		section = extraSection,
		position = 2
	)
	default boolean legendarySound()
	{
		return true;
	}

	@Range(min = 0, max = 10000)
	@ConfigItem(
		keyName = "legendarySoundId",
		name = "Legendary sound ID",
		description = "Game sound effect ID for legendary insults",
		section = extraSection,
		position = 3
	)
	default int legendarySoundId()
	{
		return 3925;
	}

	@ConfigItem(
		keyName = "surpriseBursts",
		name = "Surprise bursts",
		description = "Now and then NPCs go wild for a couple of minutes: more chatter and every pack",
		section = extraSection,
		position = 4
	)
	default boolean surpriseBursts()
	{
		return true;
	}

	@ConfigItem(
		keyName = "insultCount",
		name = "Insult count",
		description = "Saved insult counter",
		hidden = true
	)
	default int insultCount()
	{
		return 0;
	}
}
