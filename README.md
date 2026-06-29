# Live Football Scoreboard

A small Java 21 library for tracking live football matches in memory.

The project is intentionally a library, not a web application. A caller updates the scoreboard by calling the public methods, and the library returns the current state.

## Features

- Start a match with an initial score of `0 - 0`.
- Update the score of a match in progress.
- Finish a match and remove it from the live scoreboard.
- Return a summary of live matches ordered by:
  - total score, highest first;
  - newest match first when total score is tied.
- Find the current match for a given team.

## API

```java
Scoreboard scoreboard = new InMemoryScoreboard();

scoreboard.startMatch("Mexico", "Canada");
scoreboard.updateScore("Mexico", "Canada", 0, 5);

List<MatchSummary> summary = scoreboard.getSummary();
Optional<MatchSummary> mexicoMatch = scoreboard.findMatchByTeam("Mexico");
```

## Additional Operation

The extra operation is:

```java
Optional<MatchSummary> findMatchByTeam(String teamName)
```

It returns the live match currently being played by the given team. If the team is not playing, it returns `Optional.empty()`.

I chose this operation because a caller may know only one team name and still need to find that team's current match. It keeps the API small and does not add unrelated ideas like schedules, history, or storage.

## Requirements

- Java 21
- Maven 3.9+

Check your Java version before running the project:

```bash
java -version
javac -version
```

Both commands should report version 21.

## Running Tests

```bash
mvn test
```

## Manual Smoke Test

If Maven is not available, you can run a small manual check:

```bash
javac --release 21 -d target/manual-smoke src/main/java/com/oddsdata/scoreboard/*.java src/test/java/com/oddsdata/scoreboard/ManualSmokeTest.java
java -cp target/manual-smoke com.oddsdata.scoreboard.ManualSmokeTest
```

On Windows PowerShell, if Java 21 is installed but not first on `PATH`, point `JAVA_HOME` to JDK 21 and run:

```powershell
& "$env:JAVA_HOME\bin\javac.exe" --release 21 -d target/manual-smoke src/main/java/com/oddsdata/scoreboard/*.java src/test/java/com/oddsdata/scoreboard/ManualSmokeTest.java
& "$env:JAVA_HOME\bin\java.exe" -cp target/manual-smoke com.oddsdata.scoreboard.ManualSmokeTest
```

Expected output:

```text
Manual smoke test passed.
```

The generated `target/` directory is ignored by git.

## Assumptions

- The scoreboard stores only matches that are currently in progress.
- It does not store future fixtures or past results.
- Data is kept in memory and is lost when the object is discarded.
- Team names are trimmed before use.
- Team matching is case-insensitive.
- Home and away teams must be different.
- A team can play only one live match at a time.
- Scores cannot be negative.
- Updating or finishing a missing match throws `MatchNotFoundException`.

## Design Notes

The public API is small because the task asks for a simple package. `Scoreboard` defines the operations, and `InMemoryScoreboard` provides an in-memory implementation.

The summary order uses an internal start counter instead of wall-clock time. This makes the order deterministic and easy to test.

`MatchSummary` and `Score` are immutable records, so callers receive snapshots and cannot change the internal scoreboard state.

## Trade-offs

- The implementation is not thread-safe. For concurrent updates, the internal state would need synchronization.
- Match identity uses the home and away team names. This is enough for the task because the same pair cannot have two live matches at once.
- `findMatchByTeam` depends on the rule that one team can have only one live match at a time.
