package org.firstinspires.ftc.teamcode.opmodes.main;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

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
        telemetry.addData("Vision", robot.hasVision() ? "Webcam found" : "No webcam, disabled");
    }

    /*
     * Code to run REPEATEDLY after the driver hits INIT, but before they hit START
     */
    @Override
    public void init_loop() {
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
        if (tankDriving != null) {
            tankDriving.updateLoop();

            // "WasPressed" is true for only ONE loop per press, so holding the
            // button changes the value once instead of every loop.
            if (gamepad1.aWasPressed()) {
                tankDriving.updateSpeed(true);
            }
            if (gamepad1.bWasPressed()) {
                tankDriving.updateSpeed(false);
            }
            if (gamepad1.xWasPressed()) {
                tankDriving.updateTurn(true);
            }
            if (gamepad1.yWasPressed()) {
                tankDriving.updateTurn(false);
            }
        }

        // Button guide for the driver, shown on the Driver Station
        telemetry.addLine("--- Controls ---");
        telemetry.addData("Left stick", "Drive forward / back");
        telemetry.addData("Right stick", "Turn");
        telemetry.addData("RT / LT", "Strafe right / left");
        telemetry.addData("A / B", "Drive speed up / down");
        telemetry.addData("X / Y", "Turn speed up / down");

        if (tankDriving != null) {
            telemetry.addLine("--- Drive ---");
            telemetry.addData("Drive speed", "%.0f%%", tankDriving.getSpeedMultiplier() * 100);
            telemetry.addData("Turn speed", "%.0f%%", tankDriving.getTurnMultiplier() * 100);
        }
        telemetry.addData("Run time", "%.1f s", runtime.seconds());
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
