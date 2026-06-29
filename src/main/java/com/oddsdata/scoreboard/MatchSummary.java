package com.oddsdata.scoreboard;

/**
 * Immutable snapshot returned to scoreboard clients.
 */
public record MatchSummary(String homeTeam, String awayTeam, Score score) {
}
