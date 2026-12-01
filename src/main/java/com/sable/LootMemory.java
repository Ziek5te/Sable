package com.sable;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Where the last loot and kills came from, for the collection log and pet lines:
 * the game names the item there and not the monster, raid or clue.
 */
class LootMemory
{
	// How far apart a message and the loot or kill it belongs to may be, in game ticks.
	static final int NEAR_TICKS = 5;

	private static final class Seen
	{
		private final String source;
		private final Set<String> items;
		private final int tick;

		private Seen(String source, Set<String> items, int tick)
		{
			this.source = source;
			this.items = items;
			this.tick = tick;
		}
	}

	private static final Pattern MODE = Pattern.compile("(.+?) (?:Challenge|Hard|Expert|Entry) Mode");

	private final Deque<Seen> seen = new ArrayDeque<>();

	// The raids last finished in another mode, and which Gauntlet: loot names neither.
	private final Map<String, String> modes = new HashMap<>();
	private String gauntlet;

	/** A kill count line, which names the mode. The reward chest can be opened much later. */
	void kill(String boss, int tick)
	{
		Matcher m = MODE.matcher(boss);

		if (m.matches())
		{
			modes.put(m.group(1).toLowerCase(), boss);
		}
		else
		{
			// A normal run of that raid: the next chest is a normal one again.
			modes.remove(boss.toLowerCase());
		}

		if (boss.endsWith("Gauntlet"))
		{
			gauntlet = boss;
		}

		add(boss, Collections.emptyList(), tick);
	}

	/** The source as the last kill count line named it, mode and all; otherwise as given. */
	String fullName(String source)
	{
		if (source == null)
		{
			return null;
		}

		String low = source.toLowerCase();

		if (gauntlet != null && (low.endsWith("gauntlet") || low.endsWith("hunllef")))
		{
			return gauntlet;
		}

		return modes.getOrDefault(low, source);
	}

	/** Loot with its item names, or a kill with none. */
	void add(String source, Collection<String> itemNames, int tick)
	{
		if (source == null || source.isEmpty())
		{
			return;
		}

		Set<String> items = new HashSet<>();

		for (String name : itemNames)
		{
			items.add(name.toLowerCase());
		}

		seen.addFirst(new Seen(source, items, tick));

		while (seen.size() > 20)
		{
			seen.removeLast();
		}
	}

	/** Where this item came from, or null when no nearby loot held it. */
	String sourceOfItem(String item, int tick)
	{
		for (Seen s : seen)
		{
			if (Math.abs(tick - s.tick) <= NEAR_TICKS && s.items.contains(item.toLowerCase()))
			{
				return s.source;
			}
		}

		return null;
	}

	/** The newest loot or kill near this moment, or null. A pet is never in the loot itself. */
	String sourceNear(int tick)
	{
		for (Seen s : seen)
		{
			if (Math.abs(tick - s.tick) <= NEAR_TICKS)
			{
				return s.source;
			}
		}

		return null;
	}

	void clear()
	{
		seen.clear();
		modes.clear();
		gauntlet = null;
	}
}
