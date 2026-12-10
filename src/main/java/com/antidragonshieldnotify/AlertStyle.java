package com.antidragonshieldnotify;

public enum AlertStyle
{
	FLASH("Flash"),
	SOLID("Solid colour");

	private final String label;

	AlertStyle(String label)
	{
		this.label = label;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
