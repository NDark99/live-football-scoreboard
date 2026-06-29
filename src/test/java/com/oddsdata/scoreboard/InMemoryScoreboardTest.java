package com.oddsdata.scoreboard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

class InMemoryScoreboardTest {

    private final InMemoryScoreboard scoreboard = new InMemoryScoreboard();

    @Test
    void startsMatchWithInitialZeroScore() {
        scoreboard.startMatch("Mexico", "Canada");

        assertEquals(List.of(new MatchSummary("Mexico", "Canada", new Score(0, 0))), scoreboard.getSummary());
    }

    @Test
    void updatesScoreForMatchInProgress() {
        scoreboard.startMatch("Mexico", "Canada");

        scoreboard.updateScore("Mexico", "Canada", 0, 5);

        assertEquals(List.of(new MatchSummary("Mexico", "Canada", new Score(0, 5))), scoreboard.getSummary());
    }

    @Test
    void finishesMatchAndRemovesItFromSummary() {
        scoreboard.startMatch("Mexico", "Canada");

        scoreboard.finishMatch("Mexico", "Canada");

        assertTrue(scoreboard.getSummary().isEmpty());
    }

    @Test
    void ordersSummaryByTotalScoreThenMostRecentlyStarted() {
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

        assertEquals(List.of(
                new MatchSummary("Uruguay", "Italy", new Score(6, 6)),
                new MatchSummary("Spain", "Brazil", new Score(10, 2)),
                new MatchSummary("Mexico", "Canada", new Score(0, 5)),
                new MatchSummary("Argentina", "Australia", new Score(3, 1)),
                new MatchSummary("Germany", "France", new Score(2, 2))
        ), scoreboard.getSummary());
    }

    @Test
    void rejectsNegativeScores() {
        scoreboard.startMatch("Mexico", "Canada");

        assertThrows(IllegalArgumentException.class, () -> scoreboard.updateScore("Mexico", "Canada", -1, 0));
    }

    @Test
    void rejectsDuplicateLiveMatch() {
        scoreboard.startMatch("Mexico", "Canada");

        assertThrows(IllegalArgumentException.class, () -> scoreboard.startMatch("Mexico", "Canada"));
    }

    @Test
    void rejectsTeamAlreadyPlayingAnotherMatch() {
        scoreboard.startMatch("Mexico", "Canada");

        assertThrows(IllegalArgumentException.class, () -> scoreboard.startMatch("Mexico", "Brazil"));
    }

    @Test
    void throwsWhenUpdatingUnknownMatch() {
        assertThrows(MatchNotFoundException.class, () -> scoreboard.updateScore("Mexico", "Canada", 1, 0));
    }

    @Test
    void throwsWhenFinishingUnknownMatch() {
        assertThrows(MatchNotFoundException.class, () -> scoreboard.finishMatch("Mexico", "Canada"));
    }

    @Test
    void findsMatchInProgressByHomeTeam() {
        scoreboard.startMatch("Mexico", "Canada");
        scoreboard.updateScore("Mexico", "Canada", 0, 5);

        assertEquals(
                Optional.of(new MatchSummary("Mexico", "Canada", new Score(0, 5))),
                scoreboard.findMatchByTeam("Mexico")
        );
    }

    @Test
    void findsMatchInProgressByAwayTeam() {
        scoreboard.startMatch("Mexico", "Canada");
        scoreboard.updateScore("Mexico", "Canada", 0, 5);

        assertEquals(
                Optional.of(new MatchSummary("Mexico", "Canada", new Score(0, 5))),
                scoreboard.findMatchByTeam("Canada")
        );
    }

    @Test
    void returnsEmptyWhenFindingTeamThatIsNotPlaying() {
        assertEquals(Optional.empty(), scoreboard.findMatchByTeam("Mexico"));
    }
}
