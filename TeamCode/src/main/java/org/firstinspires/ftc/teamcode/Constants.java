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
    // Drive motors: goBILDA 5203 Yellow Jacket. Ticks/rev depends on the gearbox ratio, which is
    // printed on the motor label (RPM) and is the last part of the part number 5203-2402-00XX:
    //   1150 RPM (5.2:1,  ...0005) = 145.1      435 RPM (13.7:1, ...0014) = 384.5
    //    312 RPM (19.2:1, ...0019) = 537.7      223 RPM (26.9:1, ...0027) = 751.8
    // SET THIS TO MATCH OUR MOTORS. The Auto shows the Control Hub's configured ticks/rev
    // during INIT so you can compare.
    public static final double DRIVE_TICKS_PER_REV = 537.7;
    // > 1 only if there are gears/belts between the motor and the wheel (e.g. 2.0 for 2:1 down).
    public static final double DRIVE_GEAR_RATIO = 1.0;
    // Swyft Drive v2 mecanum wheels, 110 mm.
    public static final double WHEEL_DIAMETER_INCHES = 110.0 / 25.4;
    public static final double DRIVE_COUNTS_PER_INCH =
            (DRIVE_TICKS_PER_REV * DRIVE_GEAR_RATIO) / (WHEEL_DIAMETER_INCHES * Math.PI);
    // Mecanum wheels travel less sideways than forward. Raise this if strafes come up short
    // (e.g. asked for 24 in, got 20 in -> 24 / 20 = 1.2).
    public static final double STRAFE_CORRECTION = 1.1;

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

    // ----- Misc -----
    public static final Size CAMERA_RESOLUTION = new Size(640, 480);

    public static final double INTAKE_POWER = 0.3;
}
