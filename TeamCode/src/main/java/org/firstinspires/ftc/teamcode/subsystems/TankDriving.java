package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;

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

    // Scales forward/strafe (speed) and turning. Changed with updateMultipliers.
    private double speedMultiplier = Constants.DRIVE_MULTIPLIER_START;
    private double turnMultiplier = Constants.DRIVE_MULTIPLIER_START;

    // True = wheels BRAKE (stop hard) at zero power, false = wheels FLOAT (coast).
    private boolean brakeOn;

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

        // Start with brake on, so the robot stops when the sticks are let go
        setBrake(true);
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
        forward = forward / moveDenominator * speedMultiplier;
        strafe = strafe / moveDenominator * speedMultiplier;

        double turn = gamepad.right_stick_x * turnMultiplier;

        // If the sum is over 1, scale every wheel down by the same amount so
        // no power goes past 1.0 and the direction of travel stays the same.
        double denominator = Math.max(Math.abs(forward) + Math.abs(strafe) + Math.abs(turn), 1.0);

        Fl.setPower((forward + strafe + turn) / denominator);
        Bl.setPower((forward - strafe + turn) / denominator);
        Fr.setPower((forward - strafe - turn) / denominator);
        Br.setPower((forward + strafe - turn) / denominator);
    }

    /**
     * Changes the speed and turn multipliers from button presses. Call once per loop
     * with the "WasPressed" value of each button, so one press = one step.
     *
     * @param speedUp   raise drive speed one step
     * @param speedDown lower drive speed one step
     * @param turnUp    raise turn speed one step
     * @param turnDown  lower turn speed one step
     */
    public void updateMultipliers(boolean speedUp, boolean speedDown, boolean turnUp, boolean turnDown) {
        if (speedUp) {
            speedMultiplier += Constants.DRIVE_MULTIPLIER_STEP;
        }
        if (speedDown) {
            speedMultiplier -= Constants.DRIVE_MULTIPLIER_STEP;
        }
        if (turnUp) {
            turnMultiplier += Constants.DRIVE_MULTIPLIER_STEP;
        }
        if (turnDown) {
            turnMultiplier -= Constants.DRIVE_MULTIPLIER_STEP;
        }

        // Keep both multipliers between MIN and MAX
        if (speedMultiplier > Constants.DRIVE_MULTIPLIER_MAX) {
            speedMultiplier = Constants.DRIVE_MULTIPLIER_MAX;
        }
        if (speedMultiplier < Constants.DRIVE_MULTIPLIER_MIN) {
            speedMultiplier = Constants.DRIVE_MULTIPLIER_MIN;
        }
        if (turnMultiplier > Constants.DRIVE_MULTIPLIER_MAX) {
            turnMultiplier = Constants.DRIVE_MULTIPLIER_MAX;
        }
        if (turnMultiplier < Constants.DRIVE_MULTIPLIER_MIN) {
            turnMultiplier = Constants.DRIVE_MULTIPLIER_MIN;
        }
    }

    /**
     * Sets what all four wheels do when their power is 0.
     *
     * @param on true = BRAKE (stop hard), false = FLOAT (coast to a stop)
     */
    public void setBrake(boolean on) {
        brakeOn = on;
        DcMotor.ZeroPowerBehavior behavior =
                on ? DcMotor.ZeroPowerBehavior.BRAKE : DcMotor.ZeroPowerBehavior.FLOAT;

        Fl.setZeroPowerBehavior(behavior);
        Bl.setZeroPowerBehavior(behavior);
        Fr.setZeroPowerBehavior(behavior);
        Br.setZeroPowerBehavior(behavior);
    }

    public boolean isBrakeOn() {
        return brakeOn;
    }

    public double getSpeedMultiplier() {
        return speedMultiplier;
    }

    public double getTurnMultiplier() {
        return turnMultiplier;
    }
}
