package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import org.firstinspires.ftc.teamcode.Constants;

/**
 * Intake: one motor that spins the 6 intake wheels to pull balls in.
 * Hold-to-run: TeleOp calls update(...) every loop with the in / out buttons.
 * Holding "in" pulls balls in, holding "out" spins the other way to push them out.
 */
public class Intake {
    private final DcMotor motor;

    public Intake(DcMotor motor) {
        this.motor = motor;
        // If the wheels spin the wrong way (pushing balls out), change FORWARD to REVERSE.
        motor.setDirection(DcMotorSimple.Direction.FORWARD);
        // BRAKE makes the wheels stop quickly on release instead of coasting.
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    /**
     * Call once per loop.
     *
     * @param in  true while the "intake in" button is held
     * @param out true while the "intake out" (reverse) button is held
     *            If both or neither are held, the motor stops.
     */
    public void update(boolean in, boolean out) {
        if (in && !out) {
            motor.setPower(Constants.INTAKE_POWER);
        } else if (out && !in) {
            motor.setPower(-Constants.INTAKE_POWER);
        } else {
            motor.setPower(0);
        }
    }
}
