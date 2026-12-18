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

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.runelite.api.Skill;

/**
 * Built-in one-liners. Every bad word is bleeped with asterisks, it's all just for laughs.
 * %player% is replaced with your character name.
 */
final class Lines
{
	// The original pack
	static final List<String> GENERAL = List.of(
		"**** you!",
		"Oh, **** off.",
		"What the ****?",
		"******!",
		"******* ******!",
		"I hate this ****ing job.",
		"Get lost, you ****.",
		"This place is a total ****show.",
		"Who the **** put that there?",
		"****ing hell, my feet hurt.",
		"Another day, another ****ing coin.",
		"Go **** yourself, adventurer.",
		"I'm getting too old for this ****.",
		"Holy ****, is that a dragon?",
		"My boss owes me ****ing wages.",
		"Don't **** with me today.",
		"What a ****ing day.",
		"This ****ing weather...",
		"My dog ate my ****ing homework.",
		"Mind your own ****ing business.",
		"You smell like a wet ****ing goblin.",
		"For **** sake, not again.",
		"Stop ****ing staring at me.",
		"Who farted? ****ing hell.",
		"I didn't sign up for this ****.",
		"Where's my ****ing sandwich?",
		"**** this, I'm going on break.",
		"Oh for ****'s sake.",
		"****ing tourists.",
		"Nobody pays me enough for this ****.",
		"Another one of these ****ing adventurers.",
		"I bet he's using a ****ing bot.",
		"Kiss my ****ing grits.",
		"Well, **** me sideways.",
		"Eat ****, Zamorak.",
		"You call that armour? That's ****ing embarrassing.",
		"My ****ing back is killing me.",
		"Who invented ****ing stairs?",
		"Bloody ****ing hell, it's cold.",
		"Ah ****, I left the oven on.",
		"Do I look like a ****ing quest NPC?",
		"This ****ing lag...",
		"I need a ****ing holiday.",
		"****, ****, ****, ****!"
	);

	static final List<String> GRUMPY_SHOPKEEPER = List.of(
		"Buy something or ****ing leave.",
		"No, you can't have a discount, you cheapskate.",
		"These prices are ****ing fair, thank you.",
		"Stop ****ing browsing and pay up.",
		"I'm not a ****ing charity.",
		"You touch it, you ****ing buy it.",
		"Ten coins? Are you ****ing kidding me?",
		"My feet are killing me and you're ****ing haggling.",
		"Out of stock? Yeah, because nobody ****ing pays.",
		"I swear this shop is cursed. ****ing cursed."
	);

	static final List<String> TIRED_GUARD = List.of(
		"I've been on my feet since ****ing dawn.",
		"Move along, citizen. Or don't. I'm ****ing exhausted.",
		"Not my ****ing problem, mate.",
		"Another ****ing shift, another ****ing day.",
		"Report it to the captain. I don't give a ****.",
		"I'm paid to stand here, not to **** care.",
		"Who let that ****ing goblin in?",
		"Yes, I saw it. No, I'm not ****ing doing anything.",
		"Halt! ...actually, **** it, carry on.",
		"This ****ing helmet itches."
	);

	static final List<String> ANGRY_MONSTER = List.of(
		"RAAAH! **** you!",
		"I'll ****ing eat you!",
		"Grrr... ****ing adventurers...",
		"Come here, you tasty ****.",
		"I was here first, you ****!",
		"Get off my ****ing lawn!",
		"*snarls* ****ing hell.",
		"You look like lunch, you ****.",
		"Stop ****ing hitting me!",
		"My ****ing mum is gonna hear about this."
	);

	static final List<String> PASSIVE_AGGRESSIVE = List.of(
		"Oh sure, don't mind me. ****ing great.",
		"No no, you go first. ****.",
		"Lovely weather for ignoring me, isn't it? ****.",
		"I'm fine. Totally ****ing fine.",
		"Don't worry about me. Nobody ****ing does.",
		"Great job. Really. ****ing riveting.",
		"Take your time. It's not like I've got ****ing places to be.",
		"Oh, you're busy? That's ****ing fantastic.",
		"Wow, you really ****ing showed me.",
		"Sure. Whatever. ****ing fine."
	);

	static final List<String> DRAMATIC = List.of(
		"Why, gods?! Why must everything be so ****ing hard?!",
		"I curse this ****ing day!",
		"My life is a ****ing tragedy!",
		"The ****ing prophecy was wrong!",
		"I can't go on! Well, I can. But **** it.",
		"Behold! A ****ing disaster!",
		"Woe is me! And also, ****.",
		"Fate is a ****ing cruel mistress.",
		"The ****ing humanity!",
		"Take me, Zamorak! ...Wait, ****, not like that."
	);

	static final List<String> MILD = List.of(
		"Oh, what a day.",
		"Honestly, the cheek of it.",
		"Get lost, you muppet.",
		"Sod off, would you?",
		"You absolute numpty.",
		"Pardon me, but... no.",
		"Rather rude of you, isn't it?",
		"Blimey, not you again.",
		"What a load of rubbish.",
		"I'm not paid enough for this.",
		"Ugh, adventurers.",
		"Do one, will you?"
	);

	static final List<String> CHAOS = List.of(
		"**** **** **** ****, **** **** ****!",
		"*******! ****! *****! ****!!!",
		"WHAT THE ****ING **** ****!",
		"****ING **** ****ER ****!",
		"I'LL **** YOUR ****ING **** ****!",
		"****?! ****!! ****!!!",
		"******* ****** ****!",
		"OH YOU ****ING ****ING **** ****!!",
		"****ity ****ing ****ety ****!",
		"AAARGH, ****ING ****!"
	);

	static final List<String> MEMES = List.of(
		"1 in 5000? ****ing rigged.",
		"Dry streak? ****ing RNG.",
		"I came here for the ****ing pet.",
		"Bank standing? ****ing riveting.",
		"Ironman? ****ing legend, no help from anyone.",
		"Dragon scimitar? Never nerfed, ****ing never.",
		"Barrows chest again? ****ing hell.",
		"Wintertodt? Warm ****ing welcome.",
		"Fishing Trawler? ****ing hell no.",
		"I'm skilling, not ****ing killing.",
		"Bonds? Who the **** pays for those?",
		"One more ****ing tick.",
		"Another ****ing tick manipulation video.",
		"Hans? ****ing Hans, always walking.",
		"Scammer? ****ing scammer!",
		"Wait, is that ****ing Zulrah?",
		"Another ****ing Falador party, I swear."
	);

	static final List<String> NAME = List.of(
		"Oh great, %player% is here. ****ing wonderful.",
		"Hey %player%, **** off.",
		"Of course it's ****ing %player%.",
		"Not now, %player%, I'm ****ing busy.",
		"%player%, you absolute ****.",
		"Look who it is. %player%. ****ing hell.",
		"%player% again? Give me a ****ing break.",
		"I knew %player% would show up. ****."
	);

	static final List<String> BANKER = List.of(
		"Yes, yes, here's your ****ing stuff.",
		"Do you ever ****ing stop hoarding?",
		"Another ****ing deposit? Wow.",
		"Your bank is a ****ing disaster, by the way.",
		"Seven thousand ****ing logs? Really?",
		"I'm a banker, not your ****ing butler.",
		"Placeholders? ****ing placeholders everywhere.",
		"PIN? ****ing hell, not this again."
	);

	static final List<String> BOSS = List.of(
		"KNEEL, you ****ing worm!",
		"You dare **** with ME?",
		"I've killed better ****ers than you!",
		"Your ****ing gear is a joke!",
		"Face me, you ****ing coward!",
		"I'll ****ing end you!",
		"Is that all you've ****ing got?",
		"Kill me again, see if I ****ing care."
	);

	static final List<String> LEVEL_UP = List.of(
		"Oh, congrats. ****ing show-off.",
		"Another ****ing level. Who cares?",
		"Level up? Good for you, ****er.",
		"Yeah, yeah, **** you too, high-level.",
		"Wow, a number went up. ****ing riveting.",
		"Don't get ****ing cocky.",
		"Fireworks? ****ing fireworks.",
		"Big ****ing deal."
	);

	static final List<String> BIG_DROP = List.of(
		"WHAT?! That ****ing drop?!",
		"Rigged! ****ing rigged!",
		"You lucky ****er!",
		"Share that ****ing loot!",
		"Of course YOU get that. ****!",
		"****ing hell, that's shiny.",
		"I want half, you ****.",
		"Lucky ****ing git."
	);

	static final List<String> DEATH = List.of(
		"Haha, you ****ing died!",
		"Skill issue. ****ing skill issue.",
		"Oh dear. Oh dear. ****.",
		"RIP. ****ing RIP.",
		"That was ****ing embarrassing.",
		"Maybe bring a ****ing prayer next time.",
		"Gravestone ****ing time.",
		"You absolute ****ing muppet."
	);

	static final List<String> BANK = List.of(
		"Let me guess, more ****ing junk.",
		"Oh look, the hoarder's back.",
		"Do you have a ****ing bank problem?",
		"****ing bank tabs, I swear.",
		"What's in there, a ****ing dragon?"
	);

	static final List<String> TRADE = List.of(
		"Don't you ****ing scam me.",
		"Another ****ing trade? Fine.",
		"I swear if this is a ****ing scam...",
		"Count the coins twice, ****er.",
		"Ha, you think I'd fall for that ****?"
	);

	static final List<String> FAIL = List.of(
		"Ha! You ****ing failed!",
		"Oh, that was ****ing pathetic.",
		"Try again, ****er.",
		"Smooth. Really ****ing smooth.",
		"You're ****ing terrible at this.",
		"Yikes. ****ing yikes.",
		"Practice makes perfect. Or at least less ****ing awful."
	);

	static final List<String> AFK = List.of(
		"Hello? Anybody ****ing home?",
		"Did you ****ing die irl?",
		"Standing there like a ****ing lemon.",
		"Move your ****ing butt!",
		"Are you ****ing asleep?",
		"Wake up, you ****ing statue!",
		"I've seen trees with more ****ing energy.",
		"AFK again? ****ing typical."
	);

	static final List<String> LOW_HP = List.of(
		"You're looking ****ing rough.",
		"Eat something, you ****ing idiot!",
		"You're about to ****ing die, mate.",
		"Health ****ing check!",
		"Oh ****, that's a lot of red.",
		"Heal up, you ****ing walking corpse.",
		"Why aren't you ****ing eating?!"
	);

	static final List<String> NO_PRAYER = List.of(
		"Out of prayer? ****ing amateur.",
		"Pray harder, you ****.",
		"No prayer? **** me, good luck.",
		"Go drink a ****ing restore.",
		"The gods have ****ing abandoned you.",
		"Prayer's gone. So is your ****ing hope."
	);

	static final List<String> OUTFIT = List.of(
		"Nice ****ing cape. Compensating?",
		"Oh, look at ****ing Mr Fancy.",
		"Showing off, are we? ****er.",
		"That's a ****ing ridiculous outfit.",
		"Who dressed you? A ****ing goblin?",
		"Wow. Fancy. ****ing wow.",
		"Fashionscape? More like ****ing fashion-crime.",
		"Cabbage? ****ing cabbage? Really?"
	);

	static final List<String> WALK_PAST = List.of(
		"Oi, watch where you're ****ing walking!",
		"Do you mind? ****ing hell.",
		"Personal space, you ****!",
		"Don't ****ing bump me.",
		"Move it, you ****.",
		"Nice walk. Real ****ing nice.",
		"Yes, hello, **** off.",
		"Careful, ****er!"
	);

	static final List<String> CLICKED = List.of(
		"What?! What do you ****ing want?!",
		"Stop ****ing poking me!",
		"Hands off, you ****!",
		"I said don't ****ing touch me.",
		"Click me again, I dare you.",
		"Oi! Personal ****ing space!",
		"I'm ****ing busy, go away.",
		"Yes? WHAT? ****!"
	);

	static final List<String> REPLIES = List.of(
		"Oh **** off, mate.",
		"Don't you start.",
		"Say that to my face, ****er.",
		"You wanna ****ing go?",
		"Takes one to know one, ****.",
		"Mind your own ****ing business.",
		"Ha! You wish, you ****.",
		"Talk to the hand, ****.",
		"Yeah? Well your mum's a ****ing goblin.",
		"****ing right I am."
	);

	static final List<String> RARE = List.of(
		"You've been ****ing blessed by the gods of insults.",
		"Legend has it, only one in a hundred NPCs says this. **** you.",
		"Congratulations, you hit the ****ing jackpot.",
		"The prophecy foretold a ****ing walnut.",
		"I am the ****ing chosen insult.",
		"This message is 1% rare. Frame the ****ing screenshot.",
		"Roll the ****ing dice, adventurer.",
		"Today you've earned my ****ing respect. Just kidding. **** you."
	);

	static final List<String> LEGENDARY = List.of(
		"BEHOLD! THE LEGENDARY ****ING INSULT!",
		"May the ****ing heavens rain ****ing shame upon thee!",
		"I curse thee with a thousand ****ing dry streaks!",
		"ALL HAIL THE ****ING ADVENTURER. ...just kidding, **** you.",
		"The gods themselves ****ing roar with laughter."
	);

	static final List<String> FIGHTING = List.of(
		"Hit it harder, you ****!",
		"That's a ****ing weak swing.",
		"Go on then, ****ing kill it.",
		"Violence solves ****ing everything, eh.",
		"Is that ****ing blood?",
		"Poor ****ing thing never stood a chance.",
		"You fight like a ****ing cow."
	);

	static final List<String> SKILLING = List.of(
		"Busy little ****ing bee, aren't you?",
		"Work work work. ****ing boring.",
		"Look at you, ****ing skilling.",
		"Is this really how you spend your ****ing day?"
	);

	static final Map<Skill, List<String>> ACTIVITY = new EnumMap<>(Skill.class);

	static
	{
		ACTIVITY.put(Skill.FISHING, List.of("Still ****ing fishing? Catch something already.", "Smells like ****ing fish.", "You've been staring at that ****ing water for hours."));
		ACTIVITY.put(Skill.MINING, List.of("Hit that ****ing rock again, I dare you.", "Pickaxe? More like pick-****ing-axe.", "Another ****ing rock. Riveting."));
		ACTIVITY.put(Skill.WOODCUTTING, List.of("Tree-hugger! ****ing tree-hugger!", "That's a ****ing lot of logs.", "Chop chop, you ****."));
		ACTIVITY.put(Skill.COOKING, List.of("You burnt it. You ****ing burnt it.", "Is that supposed to be ****ing food?", "That smells ****ing burnt."));
		ACTIVITY.put(Skill.SMITHING, List.of("Clang clang clang. ****ing hell, my ears.", "Hit it harder, you ****.", "Is that supposed to be a ****ing sword?"));
		ACTIVITY.put(Skill.FARMING, List.of("Weeds. ****ing weeds everywhere.", "Check your ****ing herbs.", "Dead crops? ****ing typical."));
		ACTIVITY.put(Skill.CONSTRUCTION, List.of("Mahogany ****ing Homes again?", "Planks? ****ing planks everywhere.", "Hammer time, ****er.", "Measure twice, cut once, you ****."));
		ACTIVITY.put(Skill.AGILITY, List.of("Run, you ****, run!", "Don't ****ing fall.", "Another ****ing lap, huh."));
		ACTIVITY.put(Skill.RUNECRAFT, List.of("Runes? ****ing runes everywhere.", "Another ****ing lap."));
		ACTIVITY.put(Skill.THIEVING, List.of("I saw that, you ****ing thief!", "Hands off my ****ing purse!", "Guards! ****ing guards!"));
		ACTIVITY.put(Skill.FLETCHING, List.of("Arrow shafts. ****ing riveting.", "Knife ****ing fetish."));
		ACTIVITY.put(Skill.CRAFTING, List.of("Needle and ****ing thread.", "That's a ****ing ugly pot."));
		ACTIVITY.put(Skill.HERBLORE, List.of("Smells like ****ing swamp.", "Don't drink that ****."));
		ACTIVITY.put(Skill.FIREMAKING, List.of("Fire! ****ing fire!", "You'll burn the ****ing place down."));
		ACTIVITY.put(Skill.HUNTER, List.of("Poor ****ing birdies.", "Caught anything yet, ****er?"));
		ACTIVITY.put(Skill.PRAYER, List.of("Bones? ****ing bones.", "Praying won't save you, ****er."));
		ACTIVITY.put(Skill.SLAYER, List.of("Another ****ing task, huh.", "Slayer? More like ****ing slaughter."));
		ACTIVITY.put(Skill.ATTACK, FIGHTING);
		ACTIVITY.put(Skill.STRENGTH, FIGHTING);
		ACTIVITY.put(Skill.DEFENCE, FIGHTING);
		ACTIVITY.put(Skill.RANGED, FIGHTING);
		ACTIVITY.put(Skill.MAGIC, FIGHTING);
		ACTIVITY.put(Skill.HITPOINTS, FIGHTING);
	}

	private static final List<String> OPENERS = List.of("Oh great,", "Seriously?", "Listen,", "Hey,", "Look,", "Honestly,", "Wow,", "Ugh,", "Congratulations,", "Excuse me,");
	private static final List<String> MIDDLES = List.of("you absolute ****ing", "what a ****ing", "get your ****ing", "you smell like a ****ing", "you're a total ****ing", "stop being such a ****ing", "go back to your ****ing", "nobody asked you, you ****ing");
	private static final List<String> NOUNS = List.of("walnut", "muppet", "potato", "doorknob", "cabbage", "plank", "numpty", "goblin", "wizard", "turnip", "bucket", "sock", "spoon", "banker", "chicken");
	private static final List<String> ENDS = List.of("!", ".", "...", " ****!", ", mate.");

	/**
	 * Randomly built sentence, e.g. "Oh great, you absolute ****ing walnut!"
	 */
	static String mash(final Random random)
	{
		return pick(OPENERS, random) + " " + pick(MIDDLES, random) + " " + pick(NOUNS, random) + pick(ENDS, random);
	}

	/**
	 * A line that is nothing but bleeps, e.g. "****** *****!"
	 */
	static String bleep(final Random random)
	{
		final StringBuilder sb = new StringBuilder();
		final int words = 1 + random.nextInt(3);
		for (int i = 0; i < words; i++)
		{
			if (i > 0)
			{
				sb.append(' ');
			}
			for (int c = 3 + random.nextInt(6); c > 0; c--)
			{
				sb.append('*');
			}
		}
		sb.append(random.nextBoolean() ? "!" : "!!!");
		return sb.toString();
	}

	static String pick(final List<String> list, final Random random)
	{
		return list.get(random.nextInt(list.size()));
	}

	private Lines()
	{
	}
}
