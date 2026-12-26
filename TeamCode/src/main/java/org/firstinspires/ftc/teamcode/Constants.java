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

    // ----- Autonomous driving (timed: we have no wheel encoders) -----
    // How many inches per second the robot drives forward at AUTO_MAX_POWER.
    // CALIBRATE with TuneAutoDriving (forward first). Goes too far -> it shows a bigger number.
    public static final double AUTO_INCHES_PER_SECOND = 25.0;
    // Strafing is slower than driving forward, so strafes run this many times longer.
    // CALIBRATE with TuneAutoDriving AFTER the forward speed.
    public static final double STRAFE_CORRECTION = 1.2;
    // Power is scaled so the robot drives like it would on a battery at this voltage.
    // This keeps distances the same on a full or a tired battery. Leave it alone.
    public static final double AUTO_NOMINAL_VOLTAGE = 12.5;
    // Power starts at MIN, ramps up to MAX over the first RAMP_UP seconds (acceleration),
    // then back down to MIN over the last RAMP_DOWN seconds (deceleration).
    // Wheels slipping? Lower AUTO_MAX_POWER or make the ramps longer (then re-calibrate).
    public static final double AUTO_MAX_POWER = 0.30;
    public static final double AUTO_MIN_POWER = 0.10;
    public static final double AUTO_RAMP_UP_SECONDS = 0.4;
    public static final double AUTO_RAMP_DOWN_SECONDS = 0.5;
    // Pause after every move so the next one starts from a full stop.
    public static final long AUTO_SETTLE_MS = 250;
    // How far TuneAutoDriving drives/strafes per test. Calibrate at the distance Auto uses.
    public static final double TUNE_TEST_INCHES = 24.0;

    // ----- Autonomous park -----
    // Measure on the field from our starting spot. One field tile is about 23.5 in.
    public static final double AUTO_FORWARD_INCHES = 24.0;
    public static final double AUTO_STRAFE_INCHES = 24.0;

    // ----- Misc -----
    public static final Size CAMERA_RESOLUTION = new Size(640, 480);

    public static final double INTAKE_POWER = 0.5;
}
