package org.firstinspires.ftc.teamcode.opmodes.main;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;

import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.subsystems.TankDriving;

/**
 * Simple park: drive forward off the wall (LEAVE), then strafe sideways.
 * No odometry: distances come from the wheel encoders and assume the wheels don't slip.
 * <p>
 * During INIT, press X on gamepad 1 to strafe LEFT or B to strafe RIGHT (default right),
 * so the same OpMode works from the mirrored starting spot on the other alliance.
 * <p>
 * preselectTeleOp: when this OpMode ends, the Driver Station automatically
 * queues up "TeleOp" so the drive team doesn't have to pick it from the list.
 */
@Autonomous(name = "Auto", group = "Main", preselectTeleOp = "TeleOp")
public class Auto extends LinearOpMode {

    @Override
    public void runOpMode() {
        Robot robot = new Robot(hardwareMap, gamepad1);
        TankDriving drive = robot.tankDriving;

        // Always BRAKE in Auto so the robot stops hard at the end of each move instead of coasting.
        drive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        boolean strafeRight = true;

        // Like waitForStart(), but lets us pick the strafe direction while waiting.
        while (opModeInInit()) {
            if (gamepad1.x) {
                strafeRight = false;
            } else if (gamepad1.b) {
                strafeRight = true;
            }

            telemetry.addData("Strafe direction", strafeRight ? "RIGHT" : "LEFT");
            telemetry.addData("Change it", "X = left, B = right");
            telemetry.addData("Path", "forward %.1f in, then strafe %.1f in",
                    Constants.AUTO_FORWARD_INCHES, Constants.AUTO_STRAFE_INCHES);
            telemetry.addData("Ticks/rev", "Constants %.1f, configured motor %.1f",
                    Constants.DRIVE_TICKS_PER_REV, drive.configuredTicksPerRev());
            telemetry.update();
        }

        if (!opModeIsActive()) {
            return; // STOP was pressed during INIT
        }

        // 1) Forward off the wall.
        drive.driveInches(Constants.AUTO_FORWARD_INCHES, this);
        sleep(250); // let the robot settle so the strafe starts from a stop

        // 2) Strafe to the park spot.
        double strafe = strafeRight ? Constants.AUTO_STRAFE_INCHES : -Constants.AUTO_STRAFE_INCHES;
        drive.strafeInches(strafe, this);

        telemetry.addData("Status", "Parked");
        telemetry.update();

        if (robot.hasVision()) {
            robot.vision.close();
        }
    }
}
