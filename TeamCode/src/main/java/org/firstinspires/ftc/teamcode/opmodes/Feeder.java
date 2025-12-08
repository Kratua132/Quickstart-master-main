//package org.firstinspires.ftc.teamcode.opmodes;
//
//import com.arcrobotics.ftclib.hardware.motors.MotorEx;
//import com.qualcomm.robotcore.hardware.HardwareMap;
//
//public class Feeder {
//    private static Feeder instance;
//    private MotorEx feedMotor;
//    public final HardwareMap hardwareMap;
//
//    public Feeder(HardwareMap hardwareMap) {
//        this.hardwareMap = hardwareMap;
//    }
//
//
//    public void init() {
//        feedMotor = new MotorEx(hardwareMap, "feedMotor");
//
////        feedMotor.setInverted(true);
//    }
//
//    public void run(double power) {
//        feedMotor.set(power);
//    }
//
//    public void stop() {
//        feedMotor.stopMotor();
//    }
//
//    public static Feeder getInstance(HardwareMap hardwareMap) {
//        if (instance == null) {
//            instance = new Feeder(hardwareMap);
//        }
//        return instance;
//    }
//
//    public static Feeder getInstance() {
//        if (instance == null) {
//            throw new IllegalStateException("error");
//        }
//        return instance;
//    }
//}
