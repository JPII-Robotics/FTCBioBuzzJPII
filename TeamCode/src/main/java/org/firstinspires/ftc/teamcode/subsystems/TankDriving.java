package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;

import java.security.interfaces.RSAMultiPrimePrivateCrtKey;

public class TankDriving {
    Gamepad gamepad;
    DcMotor Br;
    DcMotor Bl;
    DcMotor Fr;
    DcMotor Fl;

    float speedMultiplier = 1;
    float turnMultiplier = 1;

    public TankDriving(Gamepad gamepad, DcMotor[] dcMotors) {
        this.gamepad = gamepad;
        this.Br = dcMotors[0];
        this.Bl = dcMotors[1];
        this.Fr = dcMotors[2];
        this.Fl = dcMotors[3];
    }

    public void updateLoop() {
        float y = -gamepad.left_stick_y * speedMultiplier;
        float x = gamepad.right_stick_x * turnMultiplier;

        float denominator = (float) Math.max(Math.abs(y) + Math.abs(x), 1.0);

        leftPower((y + x) / denominator);
        rightPower((y - x) / denominator);
    }

    private void rightPower(float power) {
        power *= -1;
        Br.setPower(power);
        Fr.setPower(power);
    }

    private void leftPower(float power) {
        Bl.setPower(power);
        Fl.setPower(power);
    }

    public float updateSpeed(boolean increase) {
        if (increase && speedMultiplier < 1) {
            speedMultiplier += (float) 0.05;
        } else if (speedMultiplier > 0) {
            speedMultiplier -= (float) 0.05;
        }

        return speedMultiplier;
    }

    public float updateTurn(boolean increase) {
        return turnMultiplier;
    }
}
