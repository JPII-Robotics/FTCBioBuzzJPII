package org.firstinspires.ftc.teamcode.opmodes.tests;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.subsystems.Odometry;
import org.firstinspires.ftc.teamcode.subsystems.TankDriving;

/**
 * Measures the dead wheel pod offsets (X_POD_OFFSET_MM and Y_POD_OFFSET_MM in Constants)
 * by spinning the robot in place. No tape measure needed.
 * <p>
 * Before running this, use TestOdometry to set the pod directions and ODOMETRY_TICKS_PER_MM.
 * If either one is wrong, these numbers will be wrong too.
 * <p>
 * How it works: the offsets are set to 0, so the Pinpoint thinks the pods are at the center.
 * When the robot spins in place, a pod that is off-center rolls in a circle, and the Pinpoint
 * reports the robot "moving" in a circle. The size and direction of that circle tell us exactly
 * where each pod is. The point the robot spins around becomes the point odometry tracks,
 * which is about the middle of the drivetrain.
 * <p>
 * Steps:
 * <ol>
 *     <li>Put the robot on the field tiles with room to spin. Press INIT.</li>
 *     <li>Keep it still until Status is READY, then press START. It spins left 3 times and stops.</li>
 *     <li>Copy the two numbers into Constants. Run it 2 or 3 times; they should agree within a few mm.</li>
 *     <li>Optional: press A to try the new numbers right away and turn in place with the right stick.
 *         X and Y should stay near 0.</li>
 * </ol>
 * If the Pinpoint or a pod stops working, the robot stops and no numbers are shown.
 */
@TeleOp(name = "TuneOdometry", group = "Tests")
public class TuneOdometry extends LinearOpMode {
    private static final double SPIN_POWER = 0.4;      // Slow enough that the dead wheels don't bounce.
    private static final double SLOW_POWER = 0.2;      // Used for the last part of the spin.
    private static final double MIN_POWER = 0.1;       // Where the ramp starts.
    private static final double RAMP_SECONDS = 0.5;    // Speeds up gently instead of jerking.
    private static final double TURNS = 3;
    private static final double TIMEOUT_SECONDS = 20;  // Stops if the robot is stuck.
    private static final double SETTLE_SECONDS = 0.75; // Keeps measuring while it coasts to a stop.
    private static final double READY_WAIT_SECONDS = 2;  // For START pressed while still calibrating.
    private static final double MAX_FAULT_SECONDS = 0.25; // One bad read is fine; longer is a real problem.
    private static final double SUSPICIOUS_OFFSET_MM = 5; // Smaller may mean the wheel never turned.
    private static final double MM_PER_INCH = 25.4;

    // Results of a successful spinAndMeasure().
    private double xPodOffset = 0;
    private double yPodOffset = 0;

    @Override
    public void runOpMode() {
        Robot robot = new Robot(hardwareMap, gamepad1);
        if (robot.hasOdometry()) {
            tune(robot.tankDriving, robot.odometry);
        } else {
            showUntilStop("No Pinpoint found (\"" + Constants.PINPOINT + "\" in the configuration).");
        }

        if (robot.hasVision()) {
            robot.vision.close();
        }
    }

    private void tune(TankDriving tankDriving, Odometry odometry) {
        // Measure with no offsets, so the Pinpoint does not correct for where the pods are.
        odometry.setPodOffsets(0, 0);
        odometry.reset();

        while (opModeInInit()) {
            odometry.update();
            telemetry.addLine("Robot will SPIN IN PLACE 3 times after START. Give it room.");
            telemetry.addLine("Keep it still. Press START when Status is READY.");
            telemetry.addData("Status", odometry.getStatus());
            telemetry.update();
            sleep(20);
        }

        // Never spin without good data.
        ElapsedTime readyTimer = new ElapsedTime();
        odometry.update();
        while (opModeIsActive() && !odometry.isReady() && readyTimer.seconds() < READY_WAIT_SECONDS) {
            sleep(20);
            odometry.update();
        }

        String problem = odometry.isReady()
                ? spinAndMeasure(tankDriving, odometry)
                : "Did not spin: Pinpoint status is " + odometry.getStatus() + ".";
        tankDriving.stop();

        if (problem != null) {
            showUntilStop("NO RESULT. " + problem + " Fix it and run this again.");
        } else {
            showResults(tankDriving, odometry);
        }
    }

    /**
     * Spins the robot left TURNS times and works out xPodOffset and yPodOffset.
     *
     * @return What went wrong, or null if the offsets are good.
     */
    private String spinAndMeasure(TankDriving tankDriving, Odometry odometry) {
        // Everything is measured from where the robot is now.
        double startX = odometry.getX() * MM_PER_INCH;
        double startY = odometry.getY() * MM_PER_INCH;
        double startHeading = Math.toRadians(odometry.getHeading());
        double lastHeading = startHeading;
        double turned = 0; // Radians, keeps counting past 360 degrees. Left is positive.

        // Running sums for a least squares fit of the circle.
        double sumX = 0;
        double sumY = 0;
        double sumWeight = 0;

        ElapsedTime spinTimer = new ElapsedTime();
        ElapsedTime lastGoodRead = new ElapsedTime();
        ElapsedTime settleTimer = null; // Starts when the turns are done.

        while (opModeIsActive()) {
            odometry.update();

            if (odometry.isReady()) {
                lastGoodRead.reset();
            } else if (lastGoodRead.seconds() > MAX_FAULT_SECONDS) {
                return "Pinpoint status changed to " + odometry.getStatus() + " while spinning.";
            }

            double heading = Math.toRadians(odometry.getHeading());
            turned += AngleUnit.normalizeRadians(heading - lastHeading);
            lastHeading = heading;

            // Position change since the start, turned so it is relative to the starting direction.
            double dx = odometry.getX() * MM_PER_INCH - startX;
            double dy = odometry.getY() * MM_PER_INCH - startY;
            double relX = dx * Math.cos(startHeading) + dy * Math.sin(startHeading);
            double relY = -dx * Math.sin(startHeading) + dy * Math.cos(startHeading);

            // With zero offsets, spinning by angle t moves the reported position by
            //   relX = sin(t) * a + (cos(t) - 1) * b
            //   relY = (1 - cos(t)) * a + sin(t) * b
            // where a = -(X pod offset) and b = (Y pod offset). These sums solve for a and b.
            double sin = Math.sin(turned);
            double cos = Math.cos(turned);
            sumX += sin * relX + (1 - cos) * relY;
            sumY += (cos - 1) * relX + sin * relY;
            sumWeight += 2 - 2 * cos;

            if (settleTimer == null) {
                double remaining = TURNS * 2 * Math.PI - turned;
                if (remaining <= 0) {
                    tankDriving.stop();
                    settleTimer = new ElapsedTime();
                } else if (spinTimer.seconds() > TIMEOUT_SECONDS) {
                    return "Did not finish " + (int) TURNS + " left turns in "
                            + (int) TIMEOUT_SECONDS + " seconds.";
                } else {
                    double power = Math.min(SPIN_POWER, SPIN_POWER * spinTimer.seconds() / RAMP_SECONDS);
                    if (remaining < Math.toRadians(45)) {
                        power = SLOW_POWER;
                    }
                    // Negative turn = spin left (counter-clockwise).
                    tankDriving.drive(0, 0, -Math.max(power, MIN_POWER));
                }
            } else if (settleTimer.seconds() > SETTLE_SECONDS) {
                // An unplugged wheel at the very end must not look like a good result.
                if (!odometry.isReady()) {
                    return "Pinpoint status is " + odometry.getStatus() + " after spinning.";
                }
                xPodOffset = -sumX / sumWeight;
                yPodOffset = sumY / sumWeight;
                return null;
            }

            telemetry.addLine("Measuring... press STOP if anything goes wrong.");
            telemetry.addData("Turned (deg)", "%.0f of %.0f", Math.toDegrees(turned), TURNS * 360);
            telemetry.addData("Status", odometry.getStatus());
            telemetry.update();
        }
        return "Stopped early.";
    }

    /** Shows the offsets until STOP. Pressing A applies them so they can be tried by driving. */
    private void showResults(TankDriving tankDriving, Odometry odometry) {
        boolean triedOffsets = false;

        while (opModeIsActive()) {
            odometry.update();

            if (gamepad1.aWasPressed()) {
                odometry.setPodOffsets(xPodOffset, yPodOffset);
                odometry.setPose(0, 0, 0);
                triedOffsets = true;
            }
            if (triedOffsets) {
                tankDriving.drive(-gamepad1.left_stick_y * SPIN_POWER, 0, gamepad1.right_stick_x * SPIN_POWER);
            }

            telemetry.addLine("Copy these into Constants.java:");
            telemetry.addData("X_POD_OFFSET_MM", "%.1f", xPodOffset);
            telemetry.addData("Y_POD_OFFSET_MM", "%.1f", yPodOffset);
            warnIfSuspicious("X (forward)", xPodOffset);
            warnIfSuspicious("Y (strafe)", yPodOffset);
            telemetry.addLine();
            telemetry.addLine("Check with a tape measure (from the middle of the drivetrain):");
            telemetry.addData("X (forward) pod", "%.1f in %s of center",
                    Math.abs(xPodOffset) / MM_PER_INCH, xPodOffset >= 0 ? "LEFT" : "RIGHT");
            telemetry.addData("Y (strafe) pod", "%.1f in %s center",
                    Math.abs(yPodOffset) / MM_PER_INCH, yPodOffset >= 0 ? "IN FRONT OF" : "BEHIND");
            telemetry.addLine();
            if (triedOffsets) {
                telemetry.addLine("Using the new offsets. Turn in place: X and Y should stay near 0.");
                telemetry.addData("Status", odometry.getStatus());
                telemetry.addData("X / Y (in)", "%.2f / %.2f", odometry.getX(), odometry.getY());
                telemetry.addData("Heading (deg)", "%.1f", odometry.getHeading());
            } else {
                telemetry.addLine("Press A to try these offsets now (until the op mode stops).");
            }
            telemetry.update();
        }

        tankDriving.stop();
    }

    /** A wheel that is not touching the floor also measures about 0, and the Pinpoint can't tell. */
    private void warnIfSuspicious(String pod, double offsetMm) {
        if (Math.abs(offsetMm) < SUSPICIOUS_OFFSET_MM) {
            telemetry.addLine("CHECK: the " + pod + " pod barely moved. Is its wheel touching the floor?");
        }
    }

    private void showUntilStop(String message) {
        telemetry.addLine(message);
        telemetry.update();
        waitForStart();
        while (opModeIsActive()) {
            sleep(50);
        }
    }
}
