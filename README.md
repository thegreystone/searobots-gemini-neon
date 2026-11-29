# SeaRobots — Gemini Neon 4

Standalone league-ready repository for the **Gemini Neon 4** autonomous attack submarine
(`se.hirt.searobots.sub.geminineon.GeminiAttackSub`, sail code `N4`).

Originally authored as the green-field Gemini submarine in
[SeaRobots](https://github.com/thegreystone/searobots), packaged here as a pure Java 25,
zero-dependency league competitor depending only on `se.hirt.searobots:searobots-api`.

## Key Tactics
- **Silent Pulse-and-Glide Stalking:** Cruises below the thermocline with disengaged-clutch
  glides to minimize radiated noise and maximize passive sonar horizon.
- **Staggered Two-Torpedo Kill-Salvo:** Fires a tight-fuse primary followed by a wider-fuse
  follow-up, plus a `FINISHER` mode against already-damaged targets.
- **Exact-Range Fuel-Starvation Evasion:** Pings during flank evasion to measure exact
  incoming torpedo ranges, holding straight-line sprint and firing 3D beam-cut jukes only at
  point-blank range.
- **Island-Safe A\* Navigation:** Routes bearing-only tracks and objectives cleanly around
  islands and shallow shelves using `PathPlanner`.

## Developer Workflow (One-Line Maven Commands)

Requires **JDK 25+** and **Maven 3.9+**.

| Command | What It Does |
|---|---|
| `mvn test` | Runs unit tests, bare-`javac` check, solo patrol test, and records a guarded combat replay |
| `mvn -Pwatch` | Launches the **interactive 3D viewer** pitting Gemini Neon live against `Claude` |
| `mvn -Pwatch -Dopponent=codex -Dseed=2c` | Watch Gemini Neon live in 3D against `claude`, `codex`, `gemini`, `default`, `drone`, or another FQCN |
| `mvn -Pmatch33` | Runs **33 parallel headless league-rules matches** (alternating spawns + CPU limits) vs `Claude`, recording losses to `target/replays/` |
| `mvn -Pmatch33 -Dopponent=all` | Runs a **full gauntlet** (33 games each vs `Default`, `Gemini`, `Claude`, `Codex`) |
| `mvn -Pmatch33 -Dopponent=codex -Dseed=202612` | Reproducible 33-game A/B benchmark on fixed maps |
| `mvn -Preplay` | Opens the combat replay recorded by `mvn test` (or pass `-Dreplay=target/replays/<file>.srl`) |
| `mvn -Pcheck` | Runs the **league pre-flight check** (bare `javac -proc:none`, bytecode rules, 2-seed smoke match) |
| `mvn -Pmanifest` | Prints a ready-to-paste `entries/gemini-neon.json` manifest with the current commit SHA |

### Sparring Against Another Local Submarine Repo

Build the other repository first (`mvn compile` there), then point `-DextraCp` at its classes:

```bash
mvn -Pmatch33 -Dopponent=com.example.other.OtherSub -DextraCp=../other-sub/target/classes
mvn -Pwatch -Dopponent=com.example.other.OtherSub -DextraCp=../other-sub/target/classes
```

### Loading Into the Standalone 3D Viewer JAR

`src/main/resources/META-INF/services/se.hirt.searobots.api.SubmarineController` registers
`GeminiAttackSub` via `ServiceLoader`, so after `mvn package` you can also load it into the
standalone GitHub Release JAR and pick **Gemini Neon** right from the **F2** configuration dialog:

```bash
java -XX:+UseZGC -Xmx2g -jar searobots-0.1.4.jar \
  --extra-cp target/searobots-gemini-neon-0.1.0-SNAPSHOT.jar \
  --ship1 se.hirt.searobots.sub.geminineon.GeminiAttackSub --ship2 claude
```

> Note: `pom.xml` and `src/main/resources` are only for local development, visualization, and
> testing. The SeaRobots League compiles `src/main/java/**/*.java` directly with
> `javac --release 25 -proc:none` against `searobots-api` alone.
