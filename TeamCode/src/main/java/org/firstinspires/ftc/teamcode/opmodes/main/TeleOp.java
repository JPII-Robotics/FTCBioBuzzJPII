package org.firstinspires.ftc.teamcode.opmodes.main;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.subsystems.TankDriving;

/*
 * This is an iterative Op Mode
 */

@com.qualcomm.robotcore.eventloop.opmode.TeleOp(name = "TeleOp", group = "Main")
public class TeleOp extends OpMode {
    // Declare OpMode members.
    private final ElapsedTime runtime = new ElapsedTime();

    private Robot robot = null;
    private TankDriving tankDriving = null;

    /*
     * Code to run ONCE when the driver hits INIT
     */
    @Override
    public void init() {
        robot = new Robot(hardwareMap, gamepad1);
        this.tankDriving = robot.tankDriving;
    }

    /*
     * Code to run REPEATEDLY after the driver hits INIT, but before they hit START
     */
    @Override
    public void init_loop() {
        // Show the controls and starting speeds while waiting for START
        telemetry.addLine("Ready - press START");
        telemetry.addData("Vision", robot.hasVision() ? "Webcam found" : "No webcam, disabled");
        addControlsTelemetry();
        addDriveTelemetry();
    }

    /*
     * Code to run ONCE when the driver hits START
     */
    @Override
    public void start() {
        runtime.reset();
    }

    /*
     * Code to run REPEATEDLY after the driver hits START but before they hit STOP
     */
    @Override
    public void loop() {
        tankDriving.updateLoop();

        // "WasPressed" is true for only ONE loop per press, so holding the
        // button moves one preset instead of changing every loop.
        // X = next drive speed preset, A = next turn speed preset
        if (gamepad1.xWasPressed()) {
            tankDriving.cycleSpeedPreset();
        }
        if (gamepad1.aWasPressed()) {
            tankDriving.cycleTurnPreset();
        }

        // D-pad up switches the drive wheels between BRAKE and FLOAT (one switch per press)
        if (gamepad1.dpadUpWasPressed()) {
            tankDriving.toggleZeroPowerBehavior();
        }

        // Intake runs only while a button is held: Y = in, B = out (reverse)
        robot.intake.update(gamepad1.y, gamepad1.b);

        addDriveTelemetry();
        String intakeState = "stopped";
        if (gamepad1.y && !gamepad1.b) {
            intakeState = "IN";
        } else if (gamepad1.b && !gamepad1.y) {
            intakeState = "OUT";
        }
        telemetry.addData("Intake", intakeState);
        telemetry.addData("Run time", "%.1f s", runtime.seconds());
        addControlsTelemetry();
    }

    /**
     * Button guide for the driver, shown on the Driver Station during INIT and while running.
     * If you change a button in loop(), change it here too.
     */
    private void addControlsTelemetry() {
        telemetry.addLine("--- Controls ---");
        telemetry.addData("Left stick", "Drive forward / back");
        telemetry.addData("Right stick", "Turn");
        telemetry.addData("RT / LT", "Strafe right / left");
        telemetry.addData("X", "Drive speed mode (" + presetList(Constants.DRIVE_SPEED_PRESETS) + ")");
        telemetry.addData("A", "Turn speed mode (" + presetList(Constants.TURN_SPEED_PRESETS) + ")");
        telemetry.addData("Y (hold)", "Intake in");
        telemetry.addData("B (hold)", "Intake out (reverse)");
        telemetry.addData("D-pad up", "Drive zero power mode BRAKE / FLOAT");
    }

    /** Current drive speed / turn speed modes and drive zero power mode. */
    private void addDriveTelemetry() {
        telemetry.addLine("--- Drive ---");
        telemetry.addData("Drive speed", "%.0f%% (mode %d of %d)",
                tankDriving.getSpeedMultiplier() * 100,
                tankDriving.getSpeedPresetNumber(),
                Constants.DRIVE_SPEED_PRESETS.length);
        telemetry.addData("Turn speed", "%.0f%% (mode %d of %d)",
                tankDriving.getTurnMultiplier() * 100,
                tankDriving.getTurnPresetNumber(),
                Constants.TURN_SPEED_PRESETS.length);
        telemetry.addData("Zero power mode", "%s (default %s)",
                describe(tankDriving.getZeroPowerBehavior()),
                Constants.DRIVE_ZERO_POWER_DEFAULT);
    }

    /** "BRAKE (stops hard)" or "FLOAT (coasts)" for telemetry. */
    private static String describe(DcMotor.ZeroPowerBehavior behavior) {
        if (behavior == DcMotor.ZeroPowerBehavior.BRAKE) {
            return "BRAKE (stops hard)";
        }
        if (behavior == DcMotor.ZeroPowerBehavior.FLOAT) {
            return "FLOAT (coasts)";
        }
        return behavior.toString();
    }

    /** Turns {0.2, 0.5, 1.0} into "20/50/100%" for the controls list. */
    private static String presetList(double[] presets) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < presets.length; i++) {
            if (i > 0) {
                text.append("/");
            }
            text.append(Math.round(presets[i] * 100));
        }
        return text.append("%").toString();
    }

    /*
     * Code to run ONCE after the driver hits STOP
     */
    @Override
    public void stop() {
        // Release the camera if one was opened
        if (robot != null && robot.hasVision()) {
            robot.vision.close();
        }
    }

}
