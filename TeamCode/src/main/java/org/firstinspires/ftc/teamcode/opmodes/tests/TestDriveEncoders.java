package org.firstinspires.ftc.teamcode.opmodes.tests;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.Robot;

/**
 * Shows what each drive wheel's encoder reads. The motors never get power here: you move the
 * robot by hand, so it is safe to run anywhere.
 * <p>
 * Checks (press A to zero the readings before each one):
 * 1. Robot on blocks: spin ONE wheel forward by hand. Only that wheel's number should change,
 *    and it should go UP. Another wheel's number changing = encoder cable in the wrong port.
 *    Stuck at 0 = encoder cable unplugged. Going down = encoder direction is backwards.
 * 2. Robot on the floor: push it straight forward exactly 24 in. All four should read about
 *    the "Expected" number. Much smaller = Constants ticks/gear ratio are too high.
 */
@TeleOp(name = "TestDriveEncoders", group = "Tests")
public class TestDriveEncoders extends LinearOpMode {

    @Override
    public void runOpMode() {
        Robot robot = new Robot(this);
        // FLOAT so the wheels turn freely when you push the robot.
        robot.tankDriving.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        robot.autoDriving.resetEncoders();

        telemetry.addLine("Motors stay OFF in this test. Press START, then move the robot by hand.");
        telemetry.update();
        waitForStart();

        while (opModeIsActive()) {
            if (gamepad1.aWasPressed()) {
                robot.autoDriving.resetEncoders();
            }

            telemetry.addLine("A = zero all encoders");
            telemetry.addLine("On blocks: spin one wheel forward -> only that one goes UP");
            telemetry.addData("Push 24 in forward, expected", "about %.0f ticks each",
                    24 * Constants.DRIVE_COUNTS_PER_INCH);
            robot.autoDriving.addEncoderTelemetry(null);
            telemetry.update();
        }

        if (robot.hasVision()) {
            robot.vision.close();
        }
    }
}
