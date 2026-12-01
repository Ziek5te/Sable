package com.sable;

import java.util.Arrays;
import java.util.Collections;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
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
	public void aChestTakesTheModeFromTheLastKillLine()
	{
		LootMemory m = new LootMemory();
		m.kill("Chambers of Xeric Challenge Mode", 100);

		assertEquals("Chambers of Xeric Challenge Mode", m.fullName("Chambers of Xeric"));
		assertEquals("Theatre of Blood", m.fullName("Theatre of Blood"));

		m.kill("Chambers of Xeric", 900);
		assertEquals("Chambers of Xeric", m.fullName("Chambers of Xeric"));

		m.kill("Corrupted Gauntlet", 1000);
		assertEquals("Corrupted Gauntlet", m.fullName("The Gauntlet"));
		assertEquals("Corrupted Gauntlet", m.fullName("Corrupted Hunllef"));
		assertEquals("Zulrah", m.fullName("Zulrah"));
	}

	@Test
	public void anAwakenedBossIsNamedAsSuch()
	{
		LootMemory m = new LootMemory();
		m.kill("Duke Sucellus (Awakened)", 100);

		assertEquals("Duke Sucellus (Awakened)", m.fullName("Duke Sucellus"));
		assertTrue(LootMemory.waitsForKillLine("The Leviathan"));
		assertFalse(LootMemory.waitsForKillLine("Zulrah"));

		m.kill("Leviathan (awakened)", 200);
		assertEquals("Leviathan (awakened)", m.fullName("The Leviathan"));

		m.kill("Duke Sucellus", 900);
		assertEquals("Duke Sucellus", m.fullName("Duke Sucellus"));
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
