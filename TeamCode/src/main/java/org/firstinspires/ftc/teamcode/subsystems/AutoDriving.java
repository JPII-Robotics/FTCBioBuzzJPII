package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Constants;

/**
 * Mecanum driving for Autonomous: move set distances using the wheel encoders.
 * No odometry yet, so distances assume the wheels don't slip. To help with that, every move
 * speeds up and slows down smoothly (see the AUTO_ constants in Constants).
 * <p>
 * Uses the same four drive motors as TankDriving (TeleOp). Motor directions are set once in
 * Robot, so "positive power = forward" on every wheel here too.
 * <p>
 * Built by Robot when the OpMode does new Robot(this), so the moves can check
 * opModeIsActive() and show telemetry without the OpMode passing itself in every time.
 */
public class AutoDriving {
    private final DcMotor Br;
    private final DcMotor Bl;
    private final DcMotor Fr;
    private final DcMotor Fl;
    private final LinearOpMode opMode;

    // Set when a move sees the wheels' encoders not counting. Every later move is skipped,
    // because without encoders the motors would just run at full power until the timeout.
    private boolean encoderProblem = false;

    /**
     * @param dcMotors drive motors in the order Robot looks them up: BR, BL, FR, FL
     * @param opMode   the running OpMode, so moves can check opModeIsActive()
     */
    public AutoDriving(DcMotor[] dcMotors, LinearOpMode opMode) {
        this.opMode = opMode;
        this.Br = dcMotors[0];
        this.Bl = dcMotors[1];
        this.Fr = dcMotors[2];
        this.Fl = dcMotors[3];
    }

    /**
     * Drives straight forward or backward.
     *
     * @param inches positive = forward, negative = backward
     */
    public void driveInches(double inches) {
        int ticks = (int) Math.round(inches * Constants.DRIVE_COUNTS_PER_INCH);
        // All four wheels turn the same way.
        moveWheels(ticks, ticks, ticks, ticks);
    }

    /**
     * Strafes sideways.
     *
     * @param inches positive = right, negative = left
     */
    public void strafeInches(double inches) {
        int ticks = (int) Math.round(inches * Constants.DRIVE_COUNTS_PER_INCH * Constants.STRAFE_CORRECTION);
        // Strafe right: Fl and Br forward, Fr and Bl backward (same as TankDriving.updateLoop()).
        moveWheels(ticks, -ticks, -ticks, ticks);
    }

    /**
     * Shared by driveInches and strafeInches. Sends each wheel to its target (in encoder ticks)
     * and waits until it gets there, the timeout passes, or the OpMode is stopped.
     * Then pauses AUTO_SETTLE_MS so the next move starts from a full stop.
     * <p>
     * Power ramps from AUTO_MIN_POWER up to AUTO_MAX_POWER over the first AUTO_RAMP_UP_INCHES,
     * then back down to AUTO_MIN_POWER over the last AUTO_RAMP_DOWN_INCHES.
     */
    private void moveWheels(int flTarget, int frTarget, int blTarget, int brTarget) {
        if (encoderProblem) {
            return; // an earlier move found the encoders not counting: don't move blind
        }
        DcMotor[] motors = {Fl, Fr, Bl, Br};
        int[] targets = {flTarget, frTarget, blTarget, brTarget};

        for (int i = 0; i < motors.length; i++) {
            // BRAKE so the robot stops hard at the end of the move instead of coasting.
            motors[i].setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            motors[i].setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            // Target must be set before switching to RUN_TO_POSITION or the SDK throws.
            motors[i].setTargetPosition(targets[i]);
            motors[i].setMode(DcMotor.RunMode.RUN_TO_POSITION);
        }

        double minPower = Constants.AUTO_MIN_POWER;
        double maxPower = Constants.AUTO_MAX_POWER;
        double totalTicks = Math.abs(flTarget); // every wheel moves the same distance
        double rampUpTicks = Constants.AUTO_RAMP_UP_INCHES * Constants.DRIVE_COUNTS_PER_INCH;
        double rampDownTicks = Constants.AUTO_RAMP_DOWN_INCHES * Constants.DRIVE_COUNTS_PER_INCH;

        ElapsedTime moveTimer = new ElapsedTime();

        // Stop as soon as any wheel arrives (same as the SDK encoder sample), or on timeout.
        do {
            // How far the wheels have gone so far (average of all four) and how far is left.
            double traveled = (Math.abs(Fl.getCurrentPosition()) + Math.abs(Fr.getCurrentPosition())
                    + Math.abs(Bl.getCurrentPosition()) + Math.abs(Br.getCurrentPosition())) / 4.0;
            double remaining = Math.max(totalTicks - traveled, 0);

            // Safety: if the wheels have had power for a while but the encoders say we've barely
            // moved, the encoders aren't counting (unplugged or wrong port). Stop instead of
            // running blind at full power.
            if (moveTimer.seconds() > Constants.AUTO_ENCODER_CHECK_SECONDS
                    && totalTicks > 0
                    && traveled < Constants.DRIVE_COUNTS_PER_INCH * 0.5) {
                encoderProblem = true;
                break;
            }

            // Speeding up: power grows the farther we have gone from the start.
            double upPower = rampUpTicks > 0
                    ? minPower + (maxPower - minPower) * (traveled / rampUpTicks)
                    : maxPower;
            // Slowing down: power shrinks the closer we get to the target.
            double downPower = rampDownTicks > 0
                    ? minPower + (maxPower - minPower) * (remaining / rampDownTicks)
                    : maxPower;
            // Use whichever is slower, and never go above the max.
            double power = Math.min(maxPower, Math.min(upPower, downPower));

            for (DcMotor motor : motors) {
                motor.setPower(power);
            }

            opMode.telemetry.addData("Power", "%.2f", power);
            opMode.telemetry.addData("Distance", "%.1f / %.1f in",
                    traveled / Constants.DRIVE_COUNTS_PER_INCH, totalTicks / Constants.DRIVE_COUNTS_PER_INCH);
            opMode.telemetry.addData("Time", "%.1f s", moveTimer.seconds());
            addEncoderTelemetry(targets);
            opMode.telemetry.update();
        } while (opMode.opModeIsActive()
                && moveTimer.seconds() < Constants.AUTO_MOVE_TIMEOUT_SECONDS
                && Fl.isBusy() && Fr.isBusy() && Bl.isBusy() && Br.isBusy());

        for (DcMotor motor : motors) {
            motor.setPower(0);
            motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        }
        if (encoderProblem) {
            opMode.telemetry.addLine("STOPPED: drive encoders are not counting.");
            opMode.telemetry.addLine("Check encoder cables, then run TestDriveEncoders.");
            addEncoderTelemetry(targets);
            opMode.telemetry.update();
        }
        opMode.sleep(Constants.AUTO_SETTLE_MS);
    }

    /**
     * @return True if a move stopped because the drive encoders weren't counting.
     */
    public boolean hasEncoderProblem() {
        return encoderProblem;
    }

    /**
     * Zeroes all four drive encoders. Used by TestDriveEncoders.
     */
    public void resetEncoders() {
        DcMotor[] motors = {Fl, Fr, Bl, Br};
        for (DcMotor motor : motors) {
            motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        }
    }

    /**
     * Adds each wheel's encoder reading to telemetry (caller does telemetry.update()).
     *
     * @param targets target ticks for FL, FR, BL, BR, or null to show readings only
     */
    public void addEncoderTelemetry(int[] targets) {
        DcMotor[] motors = {Fl, Fr, Bl, Br};
        String[] names = {"FL", "FR", "BL", "BR"};
        for (int i = 0; i < motors.length; i++) {
            int ticks = motors[i].getCurrentPosition();
            if (targets != null) {
                opMode.telemetry.addData(names[i] + " encoder", "%d / %d ticks", ticks, targets[i]);
            } else {
                opMode.telemetry.addData(names[i] + " encoder", "%d ticks (%.1f in)",
                        ticks, ticks / Constants.DRIVE_COUNTS_PER_INCH);
            }
        }
    }
}
