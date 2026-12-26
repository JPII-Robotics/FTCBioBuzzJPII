# CLAUDE.md

Guidance for Claude Code when working in this repository.

## What this repo is

FTC (FIRST Tech Challenge) robot code for JPII Robotics, BIOBUZZ 2026-2027 season. It is a fork of
the official `FtcRobotController` SDK project (SDK 12.0.0, Java 8, Android Gradle build).

**Claude writes the code**, including control code such as PID. The team does not need to read or
understand every line, so the rules below matter more, not less.

## How Claude works here

These rules are for Claude Code and replace the older mentorship policy.
`.github/copilot-instructions.md` still has that policy; it does not apply to Claude.

- **Do the whole job.** Write complete subsystems, OpModes, and multi-file changes. Do not hand back
  hints, exercises, or partial snippets.
- **Do not teach unless asked.** Finish with a short summary: what changed, how to use it, and what
  to test.
- **Make the technical decisions.** Ask only about what the team alone knows: hardware,
  measurements, driver preferences, and strategy.
- **Fix bugs in the code being changed.** Mention other bugs instead of silently expanding the
  change.
- **Keep the code clean.** Future Claude sessions have to work from it.
- **Never guess hardware facts** (config names, ports, motor directions, dimensions, tuned values).
  Ask, or put a clearly marked placeholder in `Constants.java`.
- **Say whether the code was compiled.** If it could not be built, say so.
- **Give robot test steps in plain language**: which OpMode to run, what to press, what should
  happen, and what to do if it does not.
- **Warn about movement** before any test where the robot could move unexpectedly. First tests go at
  low power, with the wheels off the ground where possible.
- **Work on a branch and open a pull request**, one feature or fix each. A person on the team merges
  it. If asked only to look at or show something, do not change the repo.
- **In PR reviews**, analyze correctness, logic, and risk to the robot, suggest concrete fixes, and
  end with a clear approve / don't-approve verdict.

## Layout

- `FtcRobotController/` - the SDK app module. **Do not edit.** It is upstream code; changes make
  SDK updates painful. `.../external/samples/` holds the official sample OpModes (good
  references).
- `TeamCode/src/main/java/org/firstinspires/ftc/teamcode/` - all team code:
  - `Constants.java` - hardware config names and tunable values. Names here must match the robot
    configuration on the Control Hub exactly.
  - `Robot.java` - looks up hardware from the `HardwareMap` and builds the subsystems. Every
    OpMode constructs one.
  - `subsystems/` - one class per mechanism (`TankDriving`, `Vision`).
  - `opmodes/main/` - competition OpModes (`TeleOp`, `Auto`).
  - `opmodes/tests/` - single-purpose test OpModes (`Test*`), group `"Tests"`.
  - `Todo.md` - the team's running task list.
- `GAME.md` - summary of this season's game and the team's strategy (strategy section is filled
  in by the team). Check the official Competition Manual for exact rules and point values.
- `ROADMAP.md` - the high-level software plan for the season. Kept general on purpose; do not add
  implementation detail to it unless asked.
- `build.dependencies.gradle` - SDK and library versions. Third-party libraries get added here.

## Current robot state

- Hardware: 4 drive motors with mecanum wheels on a REV Control Hub (`WheelBR` port 0, `WheelBL` 1,
  `WheelFR` 2, `WheelFL` 3) and an optional webcam (`Webcam 1`). No other mechanisms yet.
- Planned: goBILDA Pinpoint odometry computer with 2 dead-wheel pods, a REV Servo Hub, an intake,
  and a launcher on a turret that turns independently of the drivetrain. Aiming is planned from
  odometry, not the camera. Mechanism designs are not settled; keep suggestions high level.
- Do **not** add third-party libraries (no Road Runner / Pedro Pathing) unless the team decides to.
  That choice is open again: when autonomous driving comes up, recommend whether to use one. The
  SDK's built-in drivers and samples are fine.
- `TankDriving` is actually arcade-style (left stick Y = forward, right stick X = turn), driven as
  left/right sides. No encoders, IMU, or odometry in use.
- `Vision` wraps a `VisionPortal` + `AprilTagProcessor`; it is optional and `null` when no webcam
  is attached - check `robot.hasVision()`.
- `Auto.java` is still the unmodified SDK sample (references `left_drive` / `right_drive`, which
  are not in the robot configuration, and reads the gamepad). It is a placeholder, not a working
  autonomous.

## Conventions

- New mechanism = new class in `subsystems/`, hardware name in `Constants`, constructed in `Robot`.
- New hardware should be looked up in `Robot`, not inside OpModes.
- Optional hardware uses `hardwareMap.tryGet(...)` so the robot still runs without it.
- Test OpModes are named `Test<Thing>` and annotated `@TeleOp(group = "Tests")`.
- Branch + pull request workflow; see `.github/PULL_REQUEST_TEMPLATE.md` and `CONTRIBUTING.md`.

## Build and deploy

- Build: `./gradlew :TeamCode:assembleDebug` (needs the Android SDK; normally done from Android
  Studio).
- Deploy: run the `TeamCode` configuration from Android Studio to the Control Hub over USB or
  Wi-Fi.
- There are no unit tests or CI. Verification means running the OpMode on the robot, so call out
  anything that could move hardware unexpectedly.

## Things to watch for in FTC code

- Config-name mismatches throw at INIT - check `Constants` against the Control Hub configuration.
- Loops in a `LinearOpMode` must check `opModeIsActive()` and should not block for long.
- Gamepads do nothing during Autonomous.
- Motor direction belongs in one place (prefer `setDirection` at setup over negating powers).
