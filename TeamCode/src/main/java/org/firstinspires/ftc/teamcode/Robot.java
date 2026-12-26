package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.teamcode.subsystems.AutoDriving;
import org.firstinspires.ftc.teamcode.subsystems.Intake;
import org.firstinspires.ftc.teamcode.subsystems.Odometry;
import org.firstinspires.ftc.teamcode.subsystems.TankDriving;
import org.firstinspires.ftc.teamcode.subsystems.Vision;

/**
 * To be run in every opmode/driving file.
 * Allows each opmode to access subsystems: hardware and helping files.
 * In a test, allows access to things like the camera and for the main
 * files, gives access to the entire bot.
 */
public class Robot {

    public final TankDriving tankDriving; // TeleOp driving (gamepad)
    /**
     * Autonomous driving (timed distances). Only built by {@link #Robot(LinearOpMode)};
     * null in TeleOp, which uses tankDriving instead.
     */
    public final AutoDriving autoDriving;
    public final Intake intake;

    /**
     * Optional subsystem. Null when no webcam is configured or plugged in,
     * so the robot can still run without a camera. Check {@link #hasVision()} first.
     */
    public final Vision vision;

    /**
     * Optional subsystem. Null when no Pinpoint is configured, so the robot can still
     * run without odometry. Check {@link #hasOdometry()} first.
     */
    public final Odometry odometry;

    /**
     * For TeleOp and tests. Finds the hardware and gives specific hardware to subsystems.
     *
     * @param hardwareMap is given
     */
    public Robot(HardwareMap hardwareMap, Gamepad gamepad) {
        this(hardwareMap, gamepad, null);
    }

    /**
     * For Autonomous (any LinearOpMode that drives with autoDriving). Call as new Robot(this).
     */
    public Robot(LinearOpMode opMode) {
        this(opMode.hardwareMap, opMode.gamepad1, opMode);
    }

    private Robot(HardwareMap hardwareMap, Gamepad gamepad, LinearOpMode opMode) {
        // ----- Hardware Lookup -----
        DcMotor[] dcMotors = new DcMotor[4];
        dcMotors[0] = hardwareMap.get(DcMotor.class, Constants.WheelBR);
        dcMotors[1] = hardwareMap.get(DcMotor.class, Constants.WheelBL);
        dcMotors[2] = hardwareMap.get(DcMotor.class, Constants.WheelFR);
        dcMotors[3] = hardwareMap.get(DcMotor.class, Constants.WheelFL);

        // The right-side motors are mounted mirrored, so they are reversed here, once.
        // Every wheel can then be given "positive = forward" power, in TeleOp and in Auto.
        dcMotors[3].setDirection(DcMotorSimple.Direction.FORWARD); // FL
        dcMotors[1].setDirection(DcMotorSimple.Direction.FORWARD); // BL
        dcMotors[2].setDirection(DcMotorSimple.Direction.REVERSE); // FR
        dcMotors[0].setDirection(DcMotorSimple.Direction.REVERSE); // BR

        DcMotor intakeMotor = hardwareMap.get(DcMotor.class, Constants.INTAKE_MOTOR);

        // tryGet returns null instead of throwing when the webcam isn't in the configuration
        WebcamName webcamName = hardwareMap.tryGet(WebcamName.class, Constants.WEBCAM_NAME);

        // The two dead wheels plug into the Pinpoint, not the Control Hub. Null if not configured.
        GoBildaPinpointDriver pinpoint =
                hardwareMap.tryGet(GoBildaPinpointDriver.class, Constants.PINPOINT);

        // ----- Building Subsystems -----
        tankDriving = new TankDriving(gamepad, dcMotors);
        autoDriving = opMode != null
                ? new AutoDriving(dcMotors, hardwareMap.voltageSensor.iterator().next(), opMode)
                : null;
        intake = new Intake(intakeMotor);
        vision = buildVision(webcamName);
        odometry = pinpoint != null ? new Odometry(pinpoint) : null;
    }

    /**
     * @return True if a webcam was found and the Vision subsystem is available.
     */
    public boolean hasVision() {
        return vision != null;
    }

    /**
     * @return True if a Pinpoint is configured and the Odometry subsystem is available.
     */
    public boolean hasOdometry() {
        return odometry != null;
    }

    /**
     * Only builds Vision if the webcam is configured and physically attached.
     * Any failure starting the camera is swallowed so driving still works.
     */
    private static Vision buildVision(WebcamName webcamName) {
        if (webcamName == null || !webcamName.isAttached()) {
            return null;
        }
        try {
            return new Vision(webcamName);
        } catch (RuntimeException e) {
            return null;
        }
    }
}
