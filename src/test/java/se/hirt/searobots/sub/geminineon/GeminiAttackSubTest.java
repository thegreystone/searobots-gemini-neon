package se.hirt.searobots.sub.geminineon;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import se.hirt.searobots.api.MatchConfig;
import se.hirt.searobots.api.SonarContact;
import se.hirt.searobots.api.SubmarineController;
import se.hirt.searobots.api.VehicleConfig;
import se.hirt.searobots.engine.SimulationListener;
import se.hirt.searobots.engine.SimulationListeners;
import se.hirt.searobots.engine.SimulationLoop;
import se.hirt.searobots.engine.SimulationLoop.ControllerLimits;
import se.hirt.searobots.engine.SubmarineSnapshot;
import se.hirt.searobots.engine.TorpedoSnapshot;
import se.hirt.searobots.engine.WorldGenerator;
import se.hirt.searobots.engine.replay.ReplayWriter;
import se.hirt.searobots.engine.ships.DefaultAttackSub;

import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

class GeminiAttackSubTest {

	@Test
	void compilesStandaloneWithOnlySeaRobotsApi() throws Exception {
		JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
		assertTrue(compiler != null, "Tests must run on a JDK");

		Path apiLocation = Path.of(SubmarineController.class.getProtectionDomain().getCodeSource().getLocation().toURI());
		List<String> sources;
		try (var stream = Files.walk(Path.of("src", "main", "java"))) {
			sources = stream.filter(p -> p.toString().endsWith(".java")).map(Path::toString).toList();
		}
		assertFalse(sources.isEmpty(), "Expected Java sources under src/main/java");

		Path outDir = Files.createTempDirectory("gemini-neon-javac-check");
		var args = new ArrayList<String>();
		args.add("--release");
		args.add("25");
		args.add("-proc:none");
		args.add("-cp");
		args.add(apiLocation.toString());
		args.add("-d");
		args.add(outDir.toString());
		args.addAll(sources);

		var err = new ByteArrayOutputStream();
		int exitCode = compiler.run(null, null, err, args.toArray(String[]::new));
		assertEquals(0, exitCode,
				"Standalone javac against searobots-api only failed:\n" + err.toString(StandardCharsets.UTF_8));
	}

	@Test
	void survivesSoloPatrolUnderLeagueLimits() {
		var config = MatchConfig.withDefaults(0x2cL).withMatchDurationTicks(5 * 60 * 50);
		var world = new WorldGenerator().generate(config);

		var sim = new SimulationLoop();
		sim.setSpeedMultiplier(1e9);
		sim.setControllerLimits(ControllerLimits.leagueDefaults());

		var survived = new AtomicBoolean(true);
		var finalHp = new AtomicInteger();

		sim.run(world, List.of(new GeminiAttackSub()), List.of(VehicleConfig.submarine()), new SimulationListener() {
			@Override
			public void onTick(long tick, List<SubmarineSnapshot> subs, List<TorpedoSnapshot> torps) {
				var self = subs.getFirst();
				finalHp.set(self.hp());
				if (self.hp() <= 0 || self.forfeited()) {
					survived.set(false);
					sim.stop();
				}
			}

			@Override
			public void onMatchEnd() {
			}
		});

		assertEquals("", sim.forfeitReason(0), "Controller should not trigger league guardrails");
		assertTrue(survived.get(), "Gemini Neon should survive solo patrol (final HP=" + finalHp.get() + ")");
	}

	@Test
	void runsCombatCleanlyUnderLeagueLimits() throws Exception {
		var config = MatchConfig.withDefaults(0x2cL).withMatchDurationTicks(10 * 60 * 50);
		var world = new WorldGenerator().generate(config);

		var sim = new SimulationLoop();
		sim.setSpeedMultiplier(1e9);
		sim.setControllerLimits(ControllerLimits.leagueDefaults());
		sim.setTicksAfterDecision(10 * 50);

		Path replayPath = Path.of("target", "replays", "gemini-neon-vs-default.srl");
		var forfeited = new AtomicBoolean(false);
		var listener = new SimulationListener() {
			@Override
			public void onTick(long tick, List<SubmarineSnapshot> subs, List<TorpedoSnapshot> torps) {
				if (subs.getFirst().forfeited()) {
					forfeited.set(true);
				}
			}

			@Override
			public void onMatchEnd() {
			}
		};

		try (var writer = new ReplayWriter(config, world.spawnPoints(), replayPath)) {
			sim.run(world, List.of(new GeminiAttackSub(), new DefaultAttackSub()),
					List.of(VehicleConfig.submarine(), VehicleConfig.submarine()),
					SimulationListeners.composite(listener, writer));
		}

		assertEquals("", sim.forfeitReason(0));
		assertFalse(forfeited.get(), "Gemini Neon should not forfeit during combat");
		assertTrue(Files.isRegularFile(replayPath) && Files.size(replayPath) > 0,
				"Expected replay written to " + replayPath);
	}

	@Test
	void classifiesPassiveAndActiveContactsForSeaRobots014() {
		var passiveTorp = new SonarContact(1.0, 22.0, 0.0, false, 7.5, 0.03, 0.0, Double.NaN, 0.0, Double.NaN,
				Double.NaN, SonarContact.Classification.TORPEDO);
		var faintUnknownTorp = new SonarContact(1.0, 6.5, 0.0, false, 18.0, 0.08, 0.0, Double.NaN, 0.0, Double.NaN,
				Double.NaN, SonarContact.Classification.UNKNOWN);
		var dyingCoastingTorp = new SonarContact(1.0, 12.0, 0.0, false, 1.7, 0.06, 0.0, Double.NaN, 0.0, Double.NaN,
				Double.NaN, SonarContact.Classification.SUBMARINE);
		var fastPassiveSub = new SonarContact(2.0, 35.0, 1800.0, false, 15.0, 0.02, 900.0, 130.0, 0.45, 0.5,
				Double.NaN, SonarContact.Classification.SUBMARINE);
		var bafflePassiveSub = new SonarContact(2.0, 10.0, 0.0, false, 10.0, 0.08, Double.MAX_VALUE, Double.NaN, 0.0,
				Double.NaN, Double.NaN, SonarContact.Classification.SUBMARINE);

		assertTrue(GeminiSonarSuite.isPassiveTorpedoContact(passiveTorp));
		assertTrue(GeminiSonarSuite.isPassiveTorpedoContact(faintUnknownTorp));
		assertTrue(GeminiSonarSuite.isPassiveTorpedoContact(dyingCoastingTorp));
		assertFalse(GeminiSonarSuite.isPassiveTorpedoContact(fastPassiveSub));
		assertFalse(GeminiSonarSuite.isPassiveTorpedoContact(bafflePassiveSub));

		var activeTorp = new SonarContact(1.0, 28.0, 420.0, true, 16.0, 0.02, 8.4, Double.NaN, 0.0, Double.NaN, -120.0,
				SonarContact.Classification.TORPEDO);
		var faintActiveTorp = new SonarContact(1.0, 6.5, 900.0, true, 12.0, 0.08, 18.0, Double.NaN, 0.0, Double.NaN,
				-150.0, SonarContact.Classification.UNKNOWN);
		var activeSub = new SonarContact(2.0, 32.0, 1500.0, true, 6.0, 0.02, 30.0, 95.0, 0.95, 1.2, -200.0,
				SonarContact.Classification.SUBMARINE);

		assertTrue(GeminiSonarSuite.isActiveTorpedoContact(activeTorp));
		assertTrue(GeminiSonarSuite.isActiveTorpedoContact(faintActiveTorp));
		assertFalse(GeminiSonarSuite.isActiveTorpedoContact(activeSub));
	}
}
