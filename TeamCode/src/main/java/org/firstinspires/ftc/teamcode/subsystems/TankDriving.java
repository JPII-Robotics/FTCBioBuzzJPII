package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Constants;

/**
 * Mecanum drive (the class name is left over from when it drove like a tank).
 * <p>
 * Controls:
 * - Left stick Y:  forward / backward
 * - Right stick X: turn
 * - Right trigger: strafe right, Left trigger: strafe left
 * All three can be used at the same time (e.g. forward + strafe = diagonal).
 */
public class TankDriving {
    private final Gamepad gamepad;
    private final DcMotor Br;
    private final DcMotor Bl;
    private final DcMotor Fr;
    private final DcMotor Fl;

    // Which preset (index into Constants.DRIVE_SPEED_PRESETS / TURN_SPEED_PRESETS) is active.
    // Changed with cycleSpeedPreset / cycleTurnPreset.
    private int speedPresetIndex = Constants.DRIVE_SPEED_START_INDEX;
    private int turnPresetIndex = Constants.TURN_SPEED_START_INDEX;

    // What the wheels do at zero power: BRAKE (stop hard) or FLOAT (coast).
    private DcMotor.ZeroPowerBehavior zeroPowerBehavior;

    public TankDriving(Gamepad gamepad, DcMotor[] dcMotors) {
        this.gamepad = gamepad;
        this.Br = dcMotors[0];
        this.Bl = dcMotors[1];
        this.Fr = dcMotors[2];
        this.Fl = dcMotors[3];

        // The right-side motors are mounted mirrored, so they are reversed here, once.
        // Every wheel can then be given "positive = forward" power.
        Fl.setDirection(DcMotorSimple.Direction.FORWARD);
        Bl.setDirection(DcMotorSimple.Direction.FORWARD);
        Fr.setDirection(DcMotorSimple.Direction.REVERSE);
        Br.setDirection(DcMotorSimple.Direction.REVERSE);

        setZeroPowerBehavior(Constants.DRIVE_ZERO_POWER_DEFAULT);
    }

    /**
     * Reads the gamepad and sets all four wheel powers. Call once per loop.
     */
    public void updateLoop() {
        double forward = -gamepad.left_stick_y; // stick Y is negative when pushed up
        double strafe = gamepad.right_trigger - gamepad.left_trigger;

        // Scale forward + strafe together first, so moving diagonally is never
        // faster than the drive speed limit (just like straight or sideways).
        double moveDenominator = Math.max(Math.abs(forward) + Math.abs(strafe), 1.0);
        forward = forward / moveDenominator * getSpeedMultiplier();
        strafe = strafe / moveDenominator * getSpeedMultiplier();

        double turn = gamepad.right_stick_x * getTurnMultiplier();

        // If the sum is over 1, scale every wheel down by the same amount so
        // no power goes past 1.0 and the direction of travel stays the same.
        double denominator = Math.max(Math.abs(forward) + Math.abs(strafe) + Math.abs(turn), 1.0);

        Fl.setPower((forward + strafe + turn) / denominator);
        Bl.setPower((forward - strafe + turn) / denominator);
        Fr.setPower((forward - strafe - turn) / denominator);
        Br.setPower((forward + strafe - turn) / denominator);
    }

    /**
     * Moves drive speed to the next preset (20% -> 50% -> 100% -> back to 20%).
     * Call once per button press.
     */
    public void cycleSpeedPreset() {
        speedPresetIndex = (speedPresetIndex + 1) % Constants.DRIVE_SPEED_PRESETS.length;
    }

    /**
     * Moves turn speed to the next preset (20% -> 50% -> 100% -> back to 20%).
     * Call once per button press.
     */
    public void cycleTurnPreset() {
        turnPresetIndex = (turnPresetIndex + 1) % Constants.TURN_SPEED_PRESETS.length;
    }

    /**
     * Sets what all four wheels do when their power is 0.
     *
     * @param behavior BRAKE (stop hard) or FLOAT (coast to a stop)
     */
    public void setZeroPowerBehavior(DcMotor.ZeroPowerBehavior behavior) {
        zeroPowerBehavior = behavior;
        Fl.setZeroPowerBehavior(behavior);
        Bl.setZeroPowerBehavior(behavior);
        Fr.setZeroPowerBehavior(behavior);
        Br.setZeroPowerBehavior(behavior);
    }

    /**
     * Switches between BRAKE and FLOAT. Call once per button press.
     */
    public void toggleZeroPowerBehavior() {
        if (zeroPowerBehavior == DcMotor.ZeroPowerBehavior.BRAKE) {
            setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        } else {
            setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        }
    }

    public DcMotor.ZeroPowerBehavior getZeroPowerBehavior() {
        return zeroPowerBehavior;
    }

    public double getSpeedMultiplier() {
        return Constants.DRIVE_SPEED_PRESETS[speedPresetIndex];
    }

    public double getTurnMultiplier() {
        return Constants.TURN_SPEED_PRESETS[turnPresetIndex];
    }

    /** Preset number for telemetry, starting at 1 (e.g. 2 means "mode 2 of 3"). */
    public int getSpeedPresetNumber() {
        return speedPresetIndex + 1;
    }

    /** Preset number for telemetry, starting at 1 (e.g. 2 means "mode 2 of 3"). */
    public int getTurnPresetNumber() {
        return turnPresetIndex + 1;
    }

    /**
     * @return Ticks per revolution of the front-left motor, as set in the Control Hub
     * configuration. Used to sanity check Constants.DRIVE_TICKS_PER_REV.
     */
    public double configuredTicksPerRev() {
        return Fl.getMotorType().getTicksPerRev();
    }

    /**
     * Autonomous only. Drives straight forward or backward using the wheel encoders.
     * Speeds up and slows down smoothly (see the AUTO_RAMP constants) so the wheels don't slip.
     *
     * @param inches positive = forward, negative = backward
     * @param opMode the running OpMode, so we can check opModeIsActive()
     */
    public void driveInches(double inches, LinearOpMode opMode) {
        int ticks = (int) Math.round(inches * Constants.DRIVE_COUNTS_PER_INCH);
        // All four wheels turn the same way.
        moveWheels(ticks, ticks, ticks, ticks, opMode);
    }

    /**
     * Autonomous only. Strafes sideways using the wheel encoders.
     * Speeds up and slows down smoothly (see the AUTO_RAMP constants) so the wheels don't slip.
     *
     * @param inches positive = right, negative = left
     * @param opMode the running OpMode, so we can check opModeIsActive()
     */
    public void strafeInches(double inches, LinearOpMode opMode) {
        int ticks = (int) Math.round(inches * Constants.DRIVE_COUNTS_PER_INCH * Constants.STRAFE_CORRECTION);
        // Strafe right: Fl and Br forward, Fr and Bl backward (same as updateLoop()).
        moveWheels(ticks, -ticks, -ticks, ticks, opMode);
    }

    /**
     * Shared by driveInches and strafeInches. Sends each wheel to its target (in encoder ticks)
     * and waits until it gets there, the timeout passes, or the OpMode is stopped.
     * <p>
     * Power ramps from AUTO_MIN_POWER up to AUTO_MAX_POWER over the first AUTO_RAMP_UP_INCHES,
     * then back down to AUTO_MIN_POWER over the last AUTO_RAMP_DOWN_INCHES.
     */
    private void moveWheels(int flTarget, int frTarget, int blTarget, int brTarget, LinearOpMode opMode) {
        DcMotor[] motors = {Fl, Fr, Bl, Br};
        int[] targets = {flTarget, frTarget, blTarget, brTarget};

        for (int i = 0; i < motors.length; i++) {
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
            opMode.telemetry.update();
        } while (opMode.opModeIsActive()
                && moveTimer.seconds() < Constants.AUTO_MOVE_TIMEOUT_SECONDS
                && Fl.isBusy() && Fr.isBusy() && Bl.isBusy() && Br.isBusy());

        for (DcMotor motor : motors) {
            motor.setPower(0);
            motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        }
    }
}
