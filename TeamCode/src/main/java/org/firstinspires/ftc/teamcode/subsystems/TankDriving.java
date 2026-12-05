package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.util.Range;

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
    private double speedMultiplier = Constants.DRIVE_MULTIPLIER_MAX;
    private double turnMultiplier = Constants.DRIVE_MULTIPLIER_MAX;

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
    }

    /**
     * Reads the gamepad and sets all four wheel powers. Call once per loop.
     */
    public void updateLoop() {
        double forward = -gamepad.left_stick_y * speedMultiplier; // stick Y is negative when pushed up
        double strafe = (gamepad.right_trigger - gamepad.left_trigger) * speedMultiplier;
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
            updateSpeed(true);
        }
        if (speedDown) {
            updateSpeed(false);
        }
        if (turnUp) {
            updateTurn(true);
        }
        if (turnDown) {
            updateTurn(false);
        }
    }

    /**
     * Raises or lowers the drive (forward + strafe) speed by one step.
     *
     * @return the new speed multiplier
     */
    private double updateSpeed(boolean increase) {
        speedMultiplier = stepMultiplier(speedMultiplier, increase);
        return speedMultiplier;
    }

    /**
     * Raises or lowers the turning speed by one step.
     *
     * @return the new turn multiplier
     */
    private double updateTurn(boolean increase) {
        turnMultiplier = stepMultiplier(turnMultiplier, increase);
        return turnMultiplier;
    }

    public double getSpeedMultiplier() {
        return speedMultiplier;
    }

    public double getTurnMultiplier() {
        return turnMultiplier;
    }

    /**
     * Moves a multiplier up or down one step and keeps it between MIN and MAX.
     * Rounding to 2 decimals stops tiny decimal errors from building up
     * (0.05 added many times can become 0.9999999 instead of 1.0).
     */
    private static double stepMultiplier(double value, boolean increase) {
        double step = increase ? Constants.DRIVE_MULTIPLIER_STEP : -Constants.DRIVE_MULTIPLIER_STEP;
        double next = Math.round((value + step) * 100.0) / 100.0;
        return Range.clip(next, Constants.DRIVE_MULTIPLIER_MIN, Constants.DRIVE_MULTIPLIER_MAX);
    }
}
