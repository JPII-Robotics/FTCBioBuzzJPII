package org.firstinspires.ftc.teamcode;

import android.util.Size;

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
    // How much one press of A/B (drive speed) or X/Y (turn speed) changes the multiplier.
    public static final double DRIVE_MULTIPLIER_STEP = 0.05;
    // Multipliers never go below this, so the robot can always move.
    public static final double DRIVE_MULTIPLIER_MIN = 0.20;
    public static final double DRIVE_MULTIPLIER_MAX = 1.00;
    // Drive speed and turn speed both start here when TeleOp starts (0.8 = 80%).
    public static final double DRIVE_MULTIPLIER_START = 0.80;

    // ----- Misc -----
    public static final Size CAMERA_RESOLUTION = new Size(640, 480);

    public static final double INTAKE_POWER = 0.3;
}
