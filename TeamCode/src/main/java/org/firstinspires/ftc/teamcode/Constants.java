package org.firstinspires.ftc.teamcode;

import android.util.Size;

import com.qualcomm.robotcore.hardware.DcMotor;

public class Constants {
    // ----- Hardware Names -----
    public static final String WheelBR = "WheelBR"; //ControlHub Motor 0
    public static final String WheelBL = "WheelBL"; //ControlHub Motor 1
    public static final String WheelFR = "WheelFR"; //ControlHub Motor 2
    public static final String WheelFL = "WheelFL"; //ControlHub Motor 3
    public static final String INTAKE_MOTOR = "Intake Motor";

    // Optional: if no webcam with this name is configured/plugged in, Vision is skipped.
    public static final String WEBCAM_NAME = "Webcam 1";

    // ----- Driving -----
    // Speed presets. X cycles drive speed, A cycles turn speed: 100% -> 20% -> 50% -> 100% ...
    public static final double[] DRIVE_SPEED_PRESETS = {0.20, 0.50, 1.00};
    public static final double[] TURN_SPEED_PRESETS = {0.20, 0.50, 1.00};
    // Which preset each starts on when TeleOp starts (0 = first in the list, 1 = second, ...)
    public static final int DRIVE_SPEED_START_INDEX = 2;
    public static final int TURN_SPEED_START_INDEX = 2;
    // What the drive wheels do at zero power when TeleOp starts. D-pad up switches BRAKE <-> FLOAT.
    // BRAKE = stops hard when the sticks are let go, FLOAT = coasts to a stop.
    public static final DcMotor.ZeroPowerBehavior DRIVE_ZERO_POWER_DEFAULT = DcMotor.ZeroPowerBehavior.BRAKE;

    // ----- Drivetrain encoders (used by Auto) -----
    // Swyft Drive v2: 6000 RPM goBILDA motor, geared down 12.7:1 to the wheel.
    // The encoder sits on the motor itself and counts 28 ticks per MOTOR turn,
    // so one WHEEL turn = 28 x 12.7 = 355.6 ticks.
    public static final double DRIVE_TICKS_PER_REV = 28.0;   // at the motor shaft
    public static final double DRIVE_GEAR_RATIO = 12.7;      // motor turns per wheel turn
    // Swyft Drive v2 mecanum wheels, 110 mm.
    public static final double WHEEL_DIAMETER_INCHES = 110.0 / 25.4;
    // CALIBRATE with the TuneAutoDriving test OpMode: it tells you the new numbers to put here.
    // Forward/back: robot goes too far -> smaller, comes up short -> bigger. Tune this FIRST.
    public static final double DRIVE_DISTANCE_CORRECTION = 1.0;
    // Mecanum wheels travel less sideways than forward, so strafing gets its own correction.
    // Tune this AFTER DRIVE_DISTANCE_CORRECTION.
    public static final double STRAFE_CORRECTION = 1.1;
    public static final double DRIVE_COUNTS_PER_INCH =
            (DRIVE_TICKS_PER_REV * DRIVE_GEAR_RATIO) / (WHEEL_DIAMETER_INCHES * Math.PI)
                    * DRIVE_DISTANCE_CORRECTION;

    // ----- Autonomous park -----
    // Measure on the field from our starting spot. One field tile is about 23.5 in.
    public static final double AUTO_FORWARD_INCHES = 24.0;
    public static final double AUTO_STRAFE_INCHES = 24.0;
    // Speed in Auto. Power starts at MIN, ramps up to MAX over the first RAMP_UP inches
    // (acceleration), then ramps back down to MIN over the last RAMP_DOWN inches (deceleration).
    // Wheels slipping? Lower AUTO_MAX_POWER or make the ramps longer.
    public static final double AUTO_MAX_POWER = 0.30;
    public static final double AUTO_MIN_POWER = 0.10;
    public static final double AUTO_RAMP_UP_INCHES = 8.0;
    public static final double AUTO_RAMP_DOWN_INCHES = 10.0;
    // Give up on a single move after this long (stalled wheel or unplugged encoder).
    public static final double AUTO_MOVE_TIMEOUT_SECONDS = 6.0;
    // Safety: if the encoders show less than half an inch of travel after this long,
    // they aren't counting, so the move (and every later move) is cancelled.
    public static final double AUTO_ENCODER_CHECK_SECONDS = 0.5;
    // Pause after every move so the next one starts from a full stop.
    public static final long AUTO_SETTLE_MS = 250;
    // How far TuneAutoDriving drives/strafes per test. Longer = more accurate calibration.
    public static final double TUNE_TEST_INCHES = 12.0;

    // ----- Misc -----
    public static final Size CAMERA_RESOLUTION = new Size(640, 480);

    public static final double INTAKE_POWER = 0.5;
}
