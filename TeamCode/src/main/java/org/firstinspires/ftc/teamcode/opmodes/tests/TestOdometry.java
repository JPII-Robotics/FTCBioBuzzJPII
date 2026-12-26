package org.firstinspires.ftc.teamcode.opmodes.tests;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.subsystems.Odometry;
import org.firstinspires.ftc.teamcode.subsystems.TankDriving;

/**
 * Tests the dead wheels and Pinpoint, and measures ODOMETRY_TICKS_PER_MM.
 * The wheels are in FLOAT so the robot can be pushed by hand. It can also be driven slowly with
 * the TeleOp sticks and triggers.
 * <p>
 * Checklist (press A before each step to go back to zero):
 * <ol>
 *     <li>Status says READY before pressing START. FAULT_X/Y_POD_NOT_DETECTED means a pod is unplugged.</li>
 *     <li>Push forward: Raw X goes up. If it goes down, set X_POD_DIRECTION to REVERSED in Constants.</li>
 *     <li>Push sideways to the left: Raw Y goes up. If it goes down, set Y_POD_DIRECTION to REVERSED.</li>
 *     <li>Press A, push straight forward exactly 48 in, and read "from X". Press A, push straight left
 *         exactly 48 in, and read "from Y". They should nearly match. Copy the number into
 *         ODOMETRY_TICKS_PER_MM and redeploy. X and Y should now read the real distance.</li>
 *     <li>Turn left 90 degrees in place: Heading reads about +90.
 *         If heading goes negative, the Pinpoint is probably mounted upside down; mount it label side up.
 *         If X/Y change while turning in place, run TuneOdometry to measure the pod offsets.</li>
 *     <li>Drive around and come back to the start: X, Y, heading should all be close to 0.</li>
 * </ol>
 */
@TeleOp(name = "TestOdometry", group = "Tests")
public class TestOdometry extends LinearOpMode {
    private static final double DRIVE_POWER = 0.3;  // Fraction of full power, to keep tests slow.
    private static final double PUSH_INCHES = 48.0; // Distance to push when measuring ticks per mm.
    private static final double MM_PER_INCH = 25.4;

    // Raw encoder counts the last time the position was set to zero.
    private int zeroRawX = 0;
    private int zeroRawY = 0;

    @Override
    public void runOpMode() {
        Robot robot = new Robot(hardwareMap, gamepad1);
        if (robot.hasOdometry()) {
            runTest(robot.tankDriving, robot.odometry);
        } else {
            telemetry.addLine("No Pinpoint found (\"" + Constants.PINPOINT + "\" in the configuration).");
            telemetry.update();
            waitForStart();
        }

        if (robot.hasVision()) {
            robot.vision.close();
        }
    }

    private void runTest(TankDriving tankDriving, Odometry odometry) {
        // BRAKE would fight someone pushing the robot by hand.
        tankDriving.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        // Start at (0, 0) heading 0. Recalibrates the IMU, so the robot must be still.
        odometry.reset();

        // Shows the status during init so we know the Pinpoint is READY before starting.
        while (opModeInInit()) {
            odometry.update();
            telemetry.addLine("Keep the robot still. Press START when Status is READY.");
            addOdometryTelemetry(odometry);
            telemetry.update();
            sleep(20);
        }

        setZero(odometry);
        while (opModeIsActive()) {
            odometry.update();

            // Same controls as TeleOp, but slow. Stick y is negative when pushed forward.
            tankDriving.drive(
                    -gamepad1.left_stick_y * DRIVE_POWER,
                    (gamepad1.right_trigger - gamepad1.left_trigger) * DRIVE_POWER,
                    gamepad1.right_stick_x * DRIVE_POWER);

            if (gamepad1.aWasPressed()) {
                setZero(odometry);
            }

            telemetry.addLine("Press A to set everything to 0");
            addOdometryTelemetry(odometry);
            telemetry.addLine();
            telemetry.addData("After pushing exactly", "%.0f in, ODOMETRY_TICKS_PER_MM is", PUSH_INCHES);
            telemetry.addData("  from X (pushed forward)", "%.2f", ticksPerMm(odometry.getRawX() - zeroRawX));
            telemetry.addData("  from Y (pushed left)", "%.2f", ticksPerMm(odometry.getRawY() - zeroRawY));
            telemetry.addData("  now in Constants", "%.2f", Constants.ODOMETRY_TICKS_PER_MM);
            telemetry.update();
        }

        tankDriving.stop();
    }

    private void setZero(Odometry odometry) {
        odometry.setPose(0, 0, 0);
        zeroRawX = odometry.getRawX();
        zeroRawY = odometry.getRawY();
    }

    /** Ticks per mm, if the robot was pushed exactly PUSH_INCHES since the last zero. */
    private static double ticksPerMm(int ticks) {
        return Math.abs(ticks) / (PUSH_INCHES * MM_PER_INCH);
    }

    private void addOdometryTelemetry(Odometry odometry) {
        telemetry.addData("Status", odometry.getStatus());
        if (!odometry.isReady()) {
            telemetry.addLine("NOT READY: do not trust the numbers below.");
        }
        telemetry.addData("X (in)", "%.2f", odometry.getX());
        telemetry.addData("Y (in)", "%.2f", odometry.getY());
        telemetry.addData("Heading (deg)", "%.2f", odometry.getHeading());
        telemetry.addData("Raw X / Raw Y (ticks)", "%d / %d",
                odometry.getRawX() - zeroRawX, odometry.getRawY() - zeroRawY);
        telemetry.addData("Pinpoint loop rate (Hz)", "%.0f", odometry.getFrequency());
    }
}
