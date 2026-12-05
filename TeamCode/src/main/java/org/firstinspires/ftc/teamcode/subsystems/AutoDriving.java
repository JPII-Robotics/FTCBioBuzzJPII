package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Constants;

/**
 * Mecanum driving for Autonomous: move set distances by TIME.
 * <p>
 * We have no wheel encoders (sensors that count wheel turns), so the robot can't measure how far
 * it went. Instead it drives at a known power for a calculated number of seconds:
 * seconds = inches / AUTO_INCHES_PER_SECOND. Calibrate that speed with TuneAutoDriving.
 * <p>
 * To make timed driving repeatable:
 * - every move speeds up and slows down smoothly (less wheel slip), and
 * - power is adjusted for battery voltage, so a full and a tired battery go the same distance.
 * <p>
 * Uses the same four drive motors as TankDriving (TeleOp). Motor directions are set once in
 * Robot, so "positive power = forward" on every wheel here too.
 * Built by Robot when the OpMode does new Robot(this).
 */
public class AutoDriving {
    private final DcMotor Br;
    private final DcMotor Bl;
    private final DcMotor Fr;
    private final DcMotor Fl;
    private final VoltageSensor battery;
    private final LinearOpMode opMode;

    /**
     * @param dcMotors drive motors in the order Robot looks them up: BR, BL, FR, FL
     * @param battery  the Control Hub's battery voltage sensor
     * @param opMode   the running OpMode, so moves can check opModeIsActive()
     */
    public AutoDriving(DcMotor[] dcMotors, VoltageSensor battery, LinearOpMode opMode) {
        this.Br = dcMotors[0];
        this.Bl = dcMotors[1];
        this.Fr = dcMotors[2];
        this.Fl = dcMotors[3];
        this.battery = battery;
        this.opMode = opMode;
    }

    /**
     * Drives straight forward or backward.
     *
     * @param inches positive = forward, negative = backward
     */
    public void driveInches(double inches) {
        double direction = Math.signum(inches);
        // All four wheels turn the same way.
        moveWheels(direction, direction, direction, direction, secondsFor(Math.abs(inches)));
    }

    /**
     * Strafes sideways. Mecanum wheels move slower sideways, so strafes run STRAFE_CORRECTION
     * times longer than a forward move of the same distance.
     *
     * @param inches positive = right, negative = left
     */
    public void strafeInches(double inches) {
        double direction = Math.signum(inches);
        double seconds = secondsFor(Math.abs(inches) * Constants.STRAFE_CORRECTION);
        // Strafe right: Fl and Br forward, Fr and Bl backward (same as TankDriving.updateLoop()).
        moveWheels(direction, -direction, -direction, direction, seconds);
    }

    /**
     * How long to drive to go this many inches (forward speed).
     * The speed-up and slow-down parts are slower than full speed, so they need a bit extra time.
     */
    private double secondsFor(double inches) {
        if (inches <= 0) {
            return 0;
        }
        double rampSeconds = Constants.AUTO_RAMP_UP_SECONDS + Constants.AUTO_RAMP_DOWN_SECONDS;
        // During a ramp the power averages halfway between MIN and MAX.
        double rampSpeedFraction = (Constants.AUTO_MIN_POWER + Constants.AUTO_MAX_POWER)
                / (2 * Constants.AUTO_MAX_POWER);
        return inches / Constants.AUTO_INCHES_PER_SECOND + rampSeconds * (1 - rampSpeedFraction);
    }

    /**
     * Shared by driveInches and strafeInches. Runs each wheel in its direction (+1 or -1) for
     * this many seconds, then stops (BRAKE) and pauses AUTO_SETTLE_MS.
     * <p>
     * Power ramps from AUTO_MIN_POWER up to AUTO_MAX_POWER over the first AUTO_RAMP_UP_SECONDS,
     * then back down to AUTO_MIN_POWER over the last AUTO_RAMP_DOWN_SECONDS.
     */
    private void moveWheels(double fl, double fr, double bl, double br, double seconds) {
        if (seconds <= 0) {
            return;
        }
        DcMotor[] motors = {Fl, Fr, Bl, Br};
        double[] directions = {fl, fr, bl, br};

        for (DcMotor motor : motors) {
            // BRAKE so the robot stops hard at the end of the move instead of coasting.
            motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        }

        // A full battery makes the motors faster than a tired one. Scale the power so the robot
        // moves like it would on a AUTO_NOMINAL_VOLTAGE battery. (Ignore a bad reading.)
        double volts = battery.getVoltage();
        double voltageScale = volts > 6 ? Constants.AUTO_NOMINAL_VOLTAGE / volts : 1.0;

        double minPower = Constants.AUTO_MIN_POWER;
        double maxPower = Constants.AUTO_MAX_POWER;
        double rampUp = Constants.AUTO_RAMP_UP_SECONDS;
        double rampDown = Constants.AUTO_RAMP_DOWN_SECONDS;

        ElapsedTime moveTimer = new ElapsedTime();
        while (opMode.opModeIsActive() && moveTimer.seconds() < seconds) {
            double elapsed = moveTimer.seconds();
            double remaining = seconds - elapsed;

            // Speeding up: power grows with time since the start.
            double upPower = rampUp > 0 ? minPower + (maxPower - minPower) * (elapsed / rampUp) : maxPower;
            // Slowing down: power shrinks as the end gets closer.
            double downPower = rampDown > 0 ? minPower + (maxPower - minPower) * (remaining / rampDown) : maxPower;
            // Use whichever is slower, never above the max, then adjust for the battery.
            double power = Math.min(maxPower, Math.min(upPower, downPower));
            double motorPower = Math.min(power * voltageScale, 1.0);

            for (int i = 0; i < motors.length; i++) {
                motors[i].setPower(directions[i] * motorPower);
            }

            opMode.telemetry.addData("Power", "%.2f (battery %.1f V)", motorPower, volts);
            opMode.telemetry.addData("Time", "%.2f / %.2f s", elapsed, seconds);
            opMode.telemetry.update();
        }

        for (DcMotor motor : motors) {
            motor.setPower(0);
        }
        opMode.sleep(Constants.AUTO_SETTLE_MS);
    }
}
