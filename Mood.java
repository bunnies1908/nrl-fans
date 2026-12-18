package com.nrlfans;

/** What the whole crowd is doing. Set with /nrlfans mood <idle|cheer|wave|sing>. */
public enum Mood {
	IDLE, CHEER, WAVE, SING;
	public static volatile Mood current = IDLE;
}
