package org.firstinspires.ftc.teamcode.pedroPathing;

import com.pedropathing.control.FilteredPIDFCoefficients;
import com.pedropathing.control.PIDFCoefficients;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.FollowerConstants;
import com.pedropathing.ftc.FollowerBuilder;
import com.pedropathing.ftc.localization.constants.ThreeWheelIMUConstants;
import com.pedropathing.paths.PathConstraints;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.pedropathing.ftc.drivetrains.MecanumConstants;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.pedropathing.ftc.localization.Encoder;
import com.pedropathing.ftc.localization.constants.ThreeWheelConstants;
import com.qualcomm.robotcore.hardware.PIDCoefficients;


public class Constants {
    public static FollowerConstants followerConstants = new FollowerConstants()
            .mass(6.5)
            .forwardZeroPowerAcceleration(-42.233538015420116)
            .lateralZeroPowerAcceleration(-114.49997897772923)
            .translationalPIDFCoefficients(new PIDFCoefficients(0.15, 0, 0.002, 0.004))
            .headingPIDFCoefficients(new PIDFCoefficients(1.5, 0, 0.02, 0.03))
            .drivePIDFCoefficients(new FilteredPIDFCoefficients(0.02, 0, 0.00001, 0.6, 0.03))
            .centripetalScaling(0.0003);

    public static PathConstraints pathConstraints = new PathConstraints(0.99, 100, 1, 1);

    public static MecanumConstants driveConstants = new MecanumConstants()
            .maxPower(1)
            .rightFrontMotorName("Front_Right")
            .rightRearMotorName("Back_Right")
            .leftRearMotorName("Back_Left")
            .leftFrontMotorName("Front_Left")
            .leftFrontMotorDirection(DcMotorEx.Direction.FORWARD)
            .leftRearMotorDirection(DcMotorEx.Direction.FORWARD)
            .rightFrontMotorDirection(DcMotorEx.Direction.REVERSE)
            .rightRearMotorDirection(DcMotorEx.Direction.REVERSE)
            .xVelocity(17.59207030327661)
            .yVelocity(39.94684955104993);

    public static ThreeWheelIMUConstants localizerConstants = new ThreeWheelIMUConstants()
            .forwardTicksToInches(0.00296830299772)
            .strafeTicksToInches(0.00296830299772)
            .turnTicksToInches(0.00296830299772)
            .leftPodY(5.5)
            .rightPodY(-5.5)
            .strafePodX(-4.5)
            .leftEncoder_HardwareMapName("Back_Right")
            .rightEncoder_HardwareMapName("Front_Right")
            .strafeEncoder_HardwareMapName("Back_Left")
            .leftEncoderDirection(Encoder.REVERSE)
            .rightEncoderDirection(Encoder.FORWARD)
            .strafeEncoderDirection(Encoder.REVERSE)
            .IMU_HardwareMapName("imu")
            .IMU_Orientation(new RevHubOrientationOnRobot(RevHubOrientationOnRobot.LogoFacingDirection.RIGHT, RevHubOrientationOnRobot.UsbFacingDirection.FORWARD));

    public static Follower createFollower(HardwareMap hardwareMap) {
        return new FollowerBuilder(followerConstants, hardwareMap)
                .threeWheelIMULocalizer(localizerConstants)
                .pathConstraints(pathConstraints)
                .mecanumDrivetrain(driveConstants)
                .build();
    }


}
