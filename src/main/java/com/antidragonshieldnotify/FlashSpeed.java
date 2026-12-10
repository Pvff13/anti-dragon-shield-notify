package com.antidragonshieldnotify;

import lombok.Getter;

@Getter
public enum FlashSpeed
{
	SLOW("Slow", 80),
	NORMAL("Normal", 40),
	FAST("Fast", 20);

	private final String label;
	// length of one on+off cycle in client game cycles (20 ms each)
	private final int rate;

	FlashSpeed(String label, int rate)
	{
		this.label = label;
		this.rate = rate;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
