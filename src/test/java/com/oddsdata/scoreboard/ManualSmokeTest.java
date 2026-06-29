package com.oddsdata.scoreboard;

import java.util.List;

/**
 * Small manual smoke test that can be run without JUnit.
 */
public final class ManualSmokeTest {

    private ManualSmokeTest() {
    }

    public static void main(String[] args) {
        InMemoryScoreboard scoreboard = new InMemoryScoreboard();
        scoreboard.startMatch("Mexico", "Canada");
        scoreboard.updateScore("Mexico", "Canada", 0, 5);
        scoreboard.startMatch("Spain", "Brazil");
        scoreboard.updateScore("Spain", "Brazil", 10, 2);
        scoreboard.startMatch("Germany", "France");
        scoreboard.updateScore("Germany", "France", 2, 2);
        scoreboard.startMatch("Uruguay", "Italy");
        scoreboard.updateScore("Uruguay", "Italy", 6, 6);
        scoreboard.startMatch("Argentina", "Australia");
        scoreboard.updateScore("Argentina", "Australia", 3, 1);

        List<MatchSummary> expectedSummary = List.of(
                new MatchSummary("Uruguay", "Italy", new Score(6, 6)),
                new MatchSummary("Spain", "Brazil", new Score(10, 2)),
                new MatchSummary("Mexico", "Canada", new Score(0, 5)),
                new MatchSummary("Argentina", "Australia", new Score(3, 1)),
                new MatchSummary("Germany", "France", new Score(2, 2))
        );

        if (!expectedSummary.equals(scoreboard.getSummary())) {
            throw new AssertionError("Unexpected summary: " + scoreboard.getSummary());
        }
        if (scoreboard.findMatchByTeam("Canada").isEmpty()) {
            throw new AssertionError("Expected Canada match to be found.");
        }
        if (scoreboard.findMatchByTeam("Portugal").isPresent()) {
            throw new AssertionError("Expected Portugal match to be absent.");
        }

        System.out.println("Manual smoke test passed.");
    }
}
