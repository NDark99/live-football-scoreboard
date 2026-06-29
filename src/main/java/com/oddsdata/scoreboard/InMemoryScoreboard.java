package com.oddsdata.scoreboard;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * In-memory implementation intended for a single JVM process.
 */
public class InMemoryScoreboard implements Scoreboard {

    private final Map<MatchKey, LiveMatch> matches = new HashMap<>();
    private final Set<String> activeTeams = new HashSet<>();
    private final Map<String, MatchKey> matchKeyByTeam = new HashMap<>();
    private long startSequence;

    @Override
    public void startMatch(String homeTeam, String awayTeam) {
        TeamPair teams = TeamPair.of(homeTeam, awayTeam);
        MatchKey key = MatchKey.from(teams);

        if (matches.containsKey(key)) {
            throw new IllegalArgumentException("Match is already in progress: " + teams.label());
        }
        if (activeTeams.contains(teams.normalizedHome()) || activeTeams.contains(teams.normalizedAway())) {
            throw new IllegalArgumentException("A team cannot play more than one match at the same time.");
        }

        matches.put(key, new LiveMatch(teams.home(), teams.away(), new Score(0, 0), ++startSequence));
        activeTeams.add(teams.normalizedHome());
        activeTeams.add(teams.normalizedAway());
        matchKeyByTeam.put(teams.normalizedHome(), key);
        matchKeyByTeam.put(teams.normalizedAway(), key);
    }

    @Override
    public void updateScore(String homeTeam, String awayTeam, int homeScore, int awayScore) {
        LiveMatch match = requireMatch(homeTeam, awayTeam);
        match.updateScore(new Score(homeScore, awayScore));
    }

    @Override
    public void finishMatch(String homeTeam, String awayTeam) {
        TeamPair teams = TeamPair.of(homeTeam, awayTeam);
        LiveMatch removed = matches.remove(MatchKey.from(teams));
        if (removed == null) {
            throw new MatchNotFoundException("Match is not in progress: " + teams.label());
        }

        activeTeams.remove(teams.normalizedHome());
        activeTeams.remove(teams.normalizedAway());
        matchKeyByTeam.remove(teams.normalizedHome());
        matchKeyByTeam.remove(teams.normalizedAway());
    }

    @Override
    public List<MatchSummary> getSummary() {
        return matches.values().stream()
                .sorted(Comparator
                        .comparingInt((LiveMatch match) -> match.score().total()).reversed()
                        .thenComparing(Comparator.comparingLong(LiveMatch::startSequence).reversed()))
                .map(LiveMatch::toSummary)
                .toList();
    }

    @Override
    public Optional<MatchSummary> findMatchByTeam(String teamName) {
        String normalizedTeam = TeamPair.normalize(TeamPair.requireTeamName(teamName, "teamName"));
        MatchKey matchKey = matchKeyByTeam.get(normalizedTeam);
        if (matchKey == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(matches.get(matchKey))
                .map(LiveMatch::toSummary);
    }

    private LiveMatch requireMatch(String homeTeam, String awayTeam) {
        TeamPair teams = TeamPair.of(homeTeam, awayTeam);
        LiveMatch match = matches.get(MatchKey.from(teams));
        if (match == null) {
            throw new MatchNotFoundException("Match is not in progress: " + teams.label());
        }
        return match;
    }

    private static final class LiveMatch {

        private final String homeTeam;
        private final String awayTeam;
        private final long startSequence;
        private Score score;

        private LiveMatch(String homeTeam, String awayTeam, Score score, long startSequence) {
            this.homeTeam = homeTeam;
            this.awayTeam = awayTeam;
            this.score = score;
            this.startSequence = startSequence;
        }

        private Score score() {
            return score;
        }

        private long startSequence() {
            return startSequence;
        }

        private void updateScore(Score newScore) {
            this.score = newScore;
        }

        private MatchSummary toSummary() {
            return new MatchSummary(homeTeam, awayTeam, score);
        }
    }

    private record MatchKey(String normalizedHome, String normalizedAway) {

        private static MatchKey from(TeamPair teams) {
            return new MatchKey(teams.normalizedHome(), teams.normalizedAway());
        }
    }

    private record TeamPair(String home, String away, String normalizedHome, String normalizedAway) {

        private static TeamPair of(String homeTeam, String awayTeam) {
            String home = requireTeamName(homeTeam, "homeTeam");
            String away = requireTeamName(awayTeam, "awayTeam");
            String normalizedHome = normalize(home);
            String normalizedAway = normalize(away);

            if (normalizedHome.equals(normalizedAway)) {
                throw new IllegalArgumentException("Home and away teams must be different.");
            }

            return new TeamPair(home, away, normalizedHome, normalizedAway);
        }

        private String label() {
            return home + " vs " + away;
        }

        private static String requireTeamName(String value, String fieldName) {
            if (value == null || value.isBlank()) {
                throw new IllegalArgumentException(fieldName + " must not be blank.");
            }
            return value.trim();
        }

        private static String normalize(String value) {
            return value.trim().toLowerCase(Locale.ROOT);
        }
    }
}
