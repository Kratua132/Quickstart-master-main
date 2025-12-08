package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.hardware.motors.TetrixMotor;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.Telemetry;

@TeleOp
public class TestTurretMotor extends LinearOpMode {
    DcMotor turret;   // Declare the Tetrix motor
    public double power = 0.0;  // Default motor power
    private HardwareMap hardwareMap;  // HardwareMap for hardware access
    private Telemetry telemetry;     // Telemetry for feedback

    @Override
    public void runOpMode() {
        // Initialize hardware and motor
        turret = hardwareMap.get(DcMotor.class, "turret"); // Get the motor from the HardwareMap

        // Wait for the start button to be pressed
        waitForStart();

        while (opModeIsActive()) {
            // Adjust power using the gamepad D-pad
            if (gamepad1.dpad_up) {
                power += 0.1;  // Increase power when D-pad up is pressed
            }
            if (gamepad1.dpad_down) {
                power -= 0.1;  // Decrease power when D-pad down is pressed
            }

            // Clip the power to be within the valid range of -1.0 to 1.0
            power = Math.max(-1.0, Math.min(1.0, power));

            // Set the motor power to the adjusted power value
            turret.setPower(power);

            // Display the current motor power on the telemetry
            telemetry.addData("Turret Power", power);
            telemetry.update();  // Update telemetry to show data

            // Continue looping until the opmode is stopped
        }
    }
}
