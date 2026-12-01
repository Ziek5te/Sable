package com.sable;

import java.util.Arrays;
import java.util.Collections;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class LootMemoryTest
{
	@Test
	public void anItemIsMatchedToTheLootThatHeldIt()
	{
		LootMemory m = new LootMemory();
		m.add("Zulrah", Arrays.asList("Tanzanite fang", "Zulrah's scales"), 100);
		m.add("Snakeling", Collections.singletonList("Bones"), 102);

		assertEquals("Zulrah", m.sourceOfItem("tanzanite fang", 103));
		assertNull(m.sourceOfItem("Dragon warhammer", 103));
		assertNull(m.sourceOfItem("Tanzanite fang", 200));
	}

	@Test
	public void aPetTakesTheNewestKillNearby()
	{
		LootMemory m = new LootMemory();
		m.add("Vorkath", Collections.emptyList(), 100);

		assertEquals("Vorkath", m.sourceNear(102));
		assertNull(m.sourceNear(100 + LootMemory.NEAR_TICKS + 1));

		m.clear();
		assertNull(m.sourceNear(100));
	}
}
