package com.sable;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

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

	private final Deque<Seen> seen = new ArrayDeque<>();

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
	}
}
