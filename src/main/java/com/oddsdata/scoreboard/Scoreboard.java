package com.oddsdata.scoreboard;

import java.util.List;
import java.util.Optional;

/**
 * Live Football World Cup Scoreboard library API.
 */
public interface Scoreboard {

    void startMatch(String homeTeam, String awayTeam);

    void updateScore(String homeTeam, String awayTeam, int homeScore, int awayScore);

    void finishMatch(String homeTeam, String awayTeam);

    List<MatchSummary> getSummary();

    Optional<MatchSummary> findMatchByTeam(String teamName);
}
