# SeaRobots — Gemini Neon

Standalone league-ready repository for the **Gemini Neon** autonomous attack submarine
(`se.hirt.searobots.sub.geminineon.GeminiAttackSub`, sail code `GN`).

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
- **Island-Safe A* Navigation:** Routes bearing-only tracks and objectives cleanly around
  islands and shallow shelves using `PathPlanner`.

## Testing Locally

```bash
mvn test
```

> Note: `pom.xml` is only for local development and testing. The SeaRobots League compiles
> `src/main/java/**/*.java` directly with `javac --release 25 -proc:none` against
> `searobots-api` alone.
