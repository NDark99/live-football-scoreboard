# AI Usage

I used AI as a design and review assistant while building this solution. The main goal was to challenge my decisions, compare options, and check that the final project matched the task requirements.

## How AI Was Used

- To summarize the requirements from the PDF and turn them into a short implementation checklist.
- To compare a few possible API shapes before settling on the final one.
- To prepare the basic Maven configuration and test setup.
- To discuss validation rules and document the assumptions clearly.
- To review the README, tests, and git history before final submission.
- To help keep the wording simple and easy to review.

## Tool And Version Choices

I chose a plain Maven project because the task asks for a simple Java package. Maven is widely understood, easy to run in review, and does not add framework-specific setup.

I chose Java 21 because it is a current LTS release and a good default for a new project. It gives the project a longer support runway while still keeping the implementation simple and stable.

I used JUnit 5 for tests because it is the current standard choice for Java unit testing. The tests focus on the required behavior, the PDF example, validation, and the extra lookup operation.

## Design Decisions

I designed the library as a small Java package with a `Scoreboard` interface and an `InMemoryScoreboard` implementation.

The main model is intentionally small:

- `Scoreboard` defines the public operations.
- `InMemoryScoreboard` stores live matches in memory.
- `Score` represents the home and away score.
- `MatchSummary` is an immutable snapshot returned to callers.
- `MatchNotFoundException` is used when an update or finish operation targets a match that is not live.

## Extra Operation

The task asks for exactly one extra operation. I considered a lookup by both teams first, but that felt less useful because the caller would need to know the full pair of teams.

I chose:

```java
Optional<MatchSummary> findMatchByTeam(String teamName)
```

This is useful when a caller knows one team and wants to find that team's current live match. This choice also fits the assumption that one team can only play one live match at a time.

## Assumptions Reviewed

AI helped me check and document these assumptions:

- The scoreboard tracks only matches currently in progress.
- It does not handle future fixtures or historical results.
- Team names are matched case-insensitively.
- A team cannot play two live matches at the same time.
- Scores cannot be negative.
- The summary order should be deterministic, so the implementation uses an internal start counter.

## Prompt History

This is a selected and shortened prompt history. I kept the parts that explain design and implementation decisions. I left out environment setup details that do not affect the solution.

My prompt:

> Read this task and make me a short checklist for the Java library

AI response:

> The task is asking for a small Java library, not a web application. The core operations are starting a match, updating a score, finishing a match, and returning a summary of live matches. The summary needs to be sorted by total score first and then by the most recently started match. The repository should also include tests, README.md, AI.md, and a clean git history. One extra operation should be added in its own commit.

My prompt:

> Prepare the basic Maven config for Java 21 and JUnit 5

AI response:

> A plain Maven project is enough here. The `pom.xml` should target Java 21, include JUnit Jupiter for tests, and use Maven Surefire so `mvn test` can run the test suite. Since this is a library, there is no need for Spring Boot, a database, or any runtime framework.

My prompt:

> Draft the core scoreboard API with start, update, finish and summary, but keep it small

AI response:

> I would keep the public API focused on the required operations. A `Scoreboard` interface can expose `startMatch`, `updateScore`, `finishMatch`, and `getSummary`. The implementation can be `InMemoryScoreboard`. For returned data, small immutable records such as `Score` and `MatchSummary` make the API clear and prevent callers from changing internal state.

My prompt:

> Review the API and tell me what assumptions are unclear

AI response:

> The main assumptions to document are validation and match identity. Scores should not be negative. Team names should be trimmed and matched case-insensitively. Home and away teams should be different. A team should not be allowed to play two live matches at the same time. Updating or finishing a missing match should fail clearly, for example with a custom exception.

My prompt:

> What extra operation would you propose? I do not want a weak method just to satisfy the requirement

AI response:

> A lookup operation is a good fit because it is useful but still small. One option is `findMatch(homeTeam, awayTeam)`, which finds a match by both teams. It is simple and close to the rest of the API, but it does require the caller to know the full home-away pair.

My follow-up:

> I am not sure about passing both teams. What if the caller only knows one team and wants the live match for that team? I think `findMatchByTeam` may be better. What do you think

AI response:

> That may be the better extra operation. Since the scoreboard only tracks current live matches and one team can only play one live match at a time, `findMatchByTeam(teamName)` is practical and easy to explain. It is also nicer for callers because they can ask for the current match of one team without first loading and filtering the whole summary.

My prompt:

> Review the tests, README, AI.md and git status before submission. Make the docs simple and clear

AI response:

> The project covers the required operations, the PDF summary example, validation cases, and the extra operation. README.md explains the API, assumptions, trade-offs, and how to run tests. AI.md explains how AI was used. The build output is under `target/`, which is ignored by git, so it will not be pushed.

## Final Review

AI was also used to review the final project structure, documentation, and test coverage. The final decisions and trade-offs are documented in `README.md`.
