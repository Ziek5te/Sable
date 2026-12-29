package com.sable;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class DiscordLineTest
{
	@Test
	public void onlyOldDiscordLinesGo()
	{
		String ours = "[<img=42>] Mosinyte: hello";

		assertTrue(SableSender.oldDiscordLine(ours, 42, 1000, 4600));
		assertFalse(SableSender.oldDiscordLine(ours, 42, 1000, 4599));
		assertFalse(SableSender.oldDiscordLine("Sable: this character is not linked", 42, 1000, 90000));
		assertFalse(SableSender.oldDiscordLine("[<img=4>] somebody else", 42, 1000, 90000));
		assertFalse(SableSender.oldDiscordLine(null, 42, 1000, 90000));
	}
}
