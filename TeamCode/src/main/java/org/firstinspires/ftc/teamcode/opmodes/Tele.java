package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp(name = "TeleMain")
public class Tele extends OpMode {
    Drive drive;
//    flyWheel flywheel;

    @Override
    public void init() {
        drive = Drive.getInstance(hardwareMap, gamepad1);
//        flywheel = flyWheel.getInstance(hardwareMap, gamepad1);

        drive.init();
//        flywheel.init();

    }

    @Override
    public void start() {
        drive.start();
    }

    @Override
    public void loop() {
        drive.loop();
//        flywheel.loop();
    }
}
