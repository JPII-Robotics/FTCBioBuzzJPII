package org.firstinspires.ftc.teamcode.opmodes.tests;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.subsystems.AutoDriving;

/**
 * Calibrates AutoDriving distances. Run it, let the robot drive a test distance, measure how far
 * it really went with a tape measure, enter that with the D-pad, and copy the number it shows
 * into Constants.
 * <p>
 * Order: calibrate forward first (DRIVE_DISTANCE_CORRECTION), redeploy, then strafe
 * (STRAFE_CORRECTION). The strafe number depends on the forward one.
 * <p>
 * Controls (gamepad 1, after START):
 * - A: drive forward TUNE_TEST_INCHES     Y: drive back TUNE_TEST_INCHES
 * - B: strafe right TUNE_TEST_INCHES      X: strafe left TUNE_TEST_INCHES
 * - D-pad up/down: measured distance +/- 0.25 in
 * - D-pad right/left: measured distance +/- 1 in
 */
@TeleOp(name = "TuneAutoDriving", group = "Tests")
public class TuneAutoDriving extends LinearOpMode {

    @Override
    public void runOpMode() {
        Robot robot = new Robot(this);
        AutoDriving drive = robot.autoDriving;
        double testInches = Constants.TUNE_TEST_INCHES;

        boolean hasRun = false;          // no suggestion until a test move has happened
        boolean lastWasStrafe = false;   // which constant the suggestion is for
        double measuredInches = testInches;

        telemetry.addLine("Mark the robot's starting spot so you can measure, then press START.");
        telemetry.addData("Test distance", "%.1f in", testInches);
        telemetry.update();
        waitForStart();

        while (opModeIsActive()) {
            // ----- Test moves (each one resets the measured distance to the test distance) -----
            if (gamepad1.aWasPressed()) {
                drive.driveInches(testInches);
                hasRun = true;
                lastWasStrafe = false;
                measuredInches = testInches;
            } else if (gamepad1.yWasPressed()) {
                drive.driveInches(-testInches);
                hasRun = true;
                lastWasStrafe = false;
                measuredInches = testInches;
            } else if (gamepad1.bWasPressed()) {
                drive.strafeInches(testInches);
                hasRun = true;
                lastWasStrafe = true;
                measuredInches = testInches;
            } else if (gamepad1.xWasPressed()) {
                drive.strafeInches(-testInches);
                hasRun = true;
                lastWasStrafe = true;
                measuredInches = testInches;
            }

            // ----- Enter how far it really went -----
            if (gamepad1.dpadUpWasPressed()) {
                measuredInches += 0.25;
            }
            if (gamepad1.dpadDownWasPressed()) {
                measuredInches -= 0.25;
            }
            if (gamepad1.dpadRightWasPressed()) {
                measuredInches += 1.0;
            }
            if (gamepad1.dpadLeftWasPressed()) {
                measuredInches -= 1.0;
            }
            measuredInches = Math.max(measuredInches, 0.25); // can't divide by zero below

            // ----- Show the result -----
            telemetry.addLine("A = forward, Y = back, B = strafe right, X = strafe left");
            telemetry.addLine("D-pad up/down = +/- 0.25 in, right/left = +/- 1 in");
            telemetry.addData("Asked for", "%.2f in", testInches);
            telemetry.addData("Measured", "%.2f in", measuredInches);

            if (hasRun) {
                // Went too far -> correction gets smaller. Came up short -> bigger.
                double scale = testInches / measuredInches;
                if (lastWasStrafe) {
                    telemetry.addData("Last test", "STRAFE");
                    telemetry.addData("Now", "STRAFE_CORRECTION = %.3f", Constants.STRAFE_CORRECTION);
                    telemetry.addData("Set to", "STRAFE_CORRECTION = %.3f",
                            Constants.STRAFE_CORRECTION * scale);
                } else {
                    telemetry.addData("Last test", "FORWARD / BACK");
                    telemetry.addData("Now", "DRIVE_DISTANCE_CORRECTION = %.3f",
                            Constants.DRIVE_DISTANCE_CORRECTION);
                    telemetry.addData("Set to", "DRIVE_DISTANCE_CORRECTION = %.3f",
                            Constants.DRIVE_DISTANCE_CORRECTION * scale);
                }
            } else {
                telemetry.addLine("Press A to drive the first test.");
            }
            telemetry.update();
        }

        if (robot.hasVision()) {
            robot.vision.close();
        }
    }
}
