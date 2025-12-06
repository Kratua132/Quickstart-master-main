package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@TeleOp(name = "testshooter")
public class shooter extends LinearOpMode {
    public int velocity = 400;

    public double power = 0;
    public Controller controller = new Controller(0, 0, 0, 0, 0, 1);
    DcMotorEx flywheel;

    @Override
    public void runOpMode() {
        flywheel = hardwareMap.get(DcMotorEx.class, "flywheel");
        flywheel.setDirection(DcMotorSimple.Direction.REVERSE);
        flywheel.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        waitForStart();

        while (opModeIsActive()) {
            if (gamepad1.a) {
                velocity += 50;
                sleep(300);
            } else if (gamepad1.b) {
                velocity -= 50;
                sleep(300);
            }

            if (gamepad1.dpad_up) {controller.Kf += 0.001; sleep(300);}
            if (gamepad1.dpad_down) {controller.Kf -= 0.001; sleep(300);}
//            if (gamepad1.dpad_right) {controller.Kd += 0.001;}




            power = controller.Calculate(velocity, flywheel.getVelocity());
            flywheel.setPower(power);
            telemetry.addData("target", velocity);
            telemetry.addData("Kf", controller.Kf);
            telemetry.addData("velocity", flywheel.getVelocity());
            telemetry.update();
        }
    }
}
