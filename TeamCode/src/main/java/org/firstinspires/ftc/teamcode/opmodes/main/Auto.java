package org.firstinspires.ftc.teamcode.opmodes.main;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

/**
 * Placeholder autonomous. It does not use any hardware, so the robot stays still.
 * Replace the inside of runOpMode with real autonomous steps later.
 * <p>
 * preselectTeleOp: when this OpMode ends, the Driver Station automatically
 * queues up "TeleOp" so the drive team doesn't have to pick it from the list.
 */
@Autonomous(name = "Auto", group = "Main", preselectTeleOp = "TeleOp")
public class Auto extends LinearOpMode {

    @Override
    public void runOpMode() {
        telemetry.addData("Status", "Placeholder Auto - robot will not move");
        telemetry.update();

        waitForStart();

        // Do nothing until the autonomous period ends or the driver presses STOP
        while (opModeIsActive()) {
            sleep(50);
        }
    }
}
