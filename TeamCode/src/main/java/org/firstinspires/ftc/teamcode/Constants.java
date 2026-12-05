package org.firstinspires.ftc.teamcode;

import android.util.Size;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;

public class Constants {
    // ----- Hardware Names ----- (must match the Driver Station configuration exactly)
    public static final String WheelBR = "WheelBR"; //ControlHub Motor 0
    public static final String WheelBL = "WheelBL"; //ControlHub Motor 1
    public static final String WheelFR = "WheelFR"; //ControlHub Motor 2
    public static final String WheelFL = "WheelFL"; //ControlHub Motor 3
    public static final String PINPOINT = "pinpoint"; //ControlHub I2C Bus 1, "goBILDA Pinpoint Odometry Computer"
    public static final String WEBCAM_NAME = "Webcam 1";

    // ----- Odometry ----- (see Odometry.java for what each one means)

    // Encoder ticks per millimeter of dead wheel travel. Pick the one that matches our pods.
    // 4-bar pod = 32 mm wheel, swingarm pod = 48 mm wheel. Both are 2000 ticks per wheel turn.
    public static final double GOBILDA_4_BAR_POD_TICKS_PER_MM = 19.89436789;
    public static final double GOBILDA_SWINGARM_POD_TICKS_PER_MM = 13.26291192;
    public static final double ODOMETRY_TICKS_PER_MM = GOBILDA_4_BAR_POD_TICKS_PER_MM;

    // Where the dead wheels are, in millimeters, measured from the robot's center of rotation.
    // Run the "TuneOdometry" op mode to measure these, then copy its numbers here.
    // X_POD_OFFSET_MM: how far LEFT of center the X (forward) pod is. Right of center is negative.
    // Y_POD_OFFSET_MM: how far FORWARD of center the Y (strafe) pod is. Behind center is negative.
    public static final double X_POD_OFFSET_MM = 0.0;
    public static final double Y_POD_OFFSET_MM = 0.0;

    // X must count up when the robot moves forward, Y must count up when the robot moves left.
    // If one counts the wrong way in TestOdometry, change that one to REVERSED.
    public static final GoBildaPinpointDriver.EncoderDirection X_POD_DIRECTION = GoBildaPinpointDriver.EncoderDirection.FORWARD;
    public static final GoBildaPinpointDriver.EncoderDirection Y_POD_DIRECTION = GoBildaPinpointDriver.EncoderDirection.FORWARD;

    // ----- Misc -----
    public static final Size CAMERA_RESOLUTION = new Size(640, 480);
}
