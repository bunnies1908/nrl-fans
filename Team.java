package com.nrlfans;

/** One NRL club, loaded from data/nrlfans/teams.json (edit that file to fix colours/names, no recompile needed for assets). */
public record Team(String id, String name, String primary, String secondary, String tertiary, String pattern, String dye) {}
