package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import org.firstinspires.ftc.teamcode.Constants;

/**
 * Intake: one motor that spins the 6 intake wheels to pull balls in.
 * Hold-to-run: TeleOp calls setRunning(true) while the button is held
 * and setRunning(false) when it is released.
 */
public class Intake {
    // Starting guess. Raise it if balls stall, lower it if they bounce out.

    private final DcMotor motor;

    public Intake(DcMotor motor) {
        this.motor = motor;
        // If the wheels spin the wrong way (pushing balls out), change FORWARD to REVERSE.
        motor.setDirection(DcMotorSimple.Direction.FORWARD);
        // BRAKE makes the wheels stop quickly on release instead of coasting.
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    public void setRunning(boolean running) {
        if (running) {
            motor.setPower(Constants.INTAKE_POWER);
        } else {
            motor.setPower(0);
        }
    }
}
