package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.Constants;

/**
 * Mecanum drive for TeleOp (the class name is left over from when it drove like a tank).
 * Autonomous driving lives in AutoDriving.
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

        // Motor directions are set once in Robot (shared with AutoDriving).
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

        drive(forward, strafe, turn);
    }

    /**
     * Sets all four wheel powers from plain numbers, ignoring the speed presets.
     * Used by updateLoop() and by tests that drive the robot themselves.
     *
     * @param forward -1 to 1, positive = forward
     * @param strafe  -1 to 1, positive = right
     * @param turn    -1 to 1, positive = right (clockwise)
     */
    public void drive(double forward, double strafe, double turn) {
        // If the sum is over 1, scale every wheel down by the same amount so
        // no power goes past 1.0 and the direction of travel stays the same.
        double denominator = Math.max(Math.abs(forward) + Math.abs(strafe) + Math.abs(turn), 1.0);

        Fl.setPower((forward + strafe + turn) / denominator);
        Bl.setPower((forward - strafe + turn) / denominator);
        Fr.setPower((forward - strafe - turn) / denominator);
        Br.setPower((forward + strafe - turn) / denominator);
    }

    /** Sets all four wheel powers to 0. */
    public void stop() {
        drive(0, 0, 0);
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
}
