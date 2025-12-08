package org.firstinspires.ftc.teamcode.opmodes;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.BezierLine;
import com.pedropathing.geometry.Pose;
import com.pedropathing.paths.PathChain;
import com.pedropathing.util.Timer;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

import java.sql.Time;

@Autonomous(name = "Blue Auto", group = "Autonomous")
@Configurable // Panels
public class BlueAuto extends OpMode {

    private TelemetryManager panelsTelemetry; // Panels Telemetry instance
    public Follower follower; // Pedro Pathing follower instance
    private int pathState; // Current autonomous path state (state machine)
    private Paths paths; // Paths defined in the Paths class
    private Timer pathTimer, actionTimer, opmodeTimer, shootDebounceTimer;
    private int shooterStep = 0;
    private int totalArtifactShooted = 0;
    private boolean runOnce = false;
    private flyWheel flywheel;
    private Intake intake;

    @Override
    public void init() {
        actionTimer = new Timer();
        pathTimer = new Timer();
        shootDebounceTimer = new Timer();
        panelsTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();

        follower = Constants.createFollower(hardwareMap);
        follower.setStartingPose(new Pose(21.42560553633218, 122.90657439446368, Math.toRadians(145)));
        follower.setMaxPower(0.9);

        paths = new Paths(follower); // Build paths

        flywheel = flyWheel.getInstance(hardwareMap, gamepad1);
        intake = Intake.getInstance(hardwareMap, gamepad1);

        flywheel.init();
        intake.init();

        panelsTelemetry.debug("Status", "Initialized");
        panelsTelemetry.update(telemetry);
    }

    @Override
    public void loop() {
        //follower.update(); // Update Pedro Pathing
        //autonomousPathUpdate(); // Update autonomous state machine
        shootAll(3);

        // Log values to Panels and Driver Station
        panelsTelemetry.debug("Path State", pathState);
        panelsTelemetry.debug("elapsed", shootDebounceTimer.getElapsedTime());
        panelsTelemetry.debug("balls", shooterStep);
        panelsTelemetry.debug("shooted", totalArtifactShooted);
        panelsTelemetry.debug("veloc", flywheel.flywheel.getVelocity());
        panelsTelemetry.update(telemetry);
    }

    @Override
    public void start() {
        // This is from OldBlueAuto, starts the state machine

        setPathState(0);
    }
    public static class Paths {

        public PathChain preloadScore;
        public PathChain pickUp1;
        public PathChain Score1;
        public PathChain preparePickup2;
        public PathChain Pickup2;
        public PathChain Score2;
        public PathChain preparePickup3;
        public PathChain Pickup3;
        public PathChain Score3;

        public Paths(Follower follower) {
            preloadScore = follower
                    .pathBuilder()
                    .addPath(
                            new BezierLine(new Pose(21.426, 122.907), new Pose(60.000, 83.000))
                    )
                    .setLinearHeadingInterpolation(Math.toRadians(145), Math.toRadians(135))
                    .build();

            pickUp1 = follower
                    .pathBuilder()
                    .addPath(
                            new BezierLine(new Pose(60.000, 83.000), new Pose(16.443, 83.045))
                    )
                    .setTangentHeadingInterpolation()
                    .build();

            Score1 = follower
                    .pathBuilder()
                    .addPath(
                            new BezierLine(new Pose(16.443, 83.045), new Pose(60.000, 83.000))
                    )
                    .setLinearHeadingInterpolation(Math.toRadians(180), Math.toRadians(135))
                    .build();

            preparePickup2 = follower
                    .pathBuilder()
                    .addPath(
                            new BezierLine(new Pose(60.000, 83.000), new Pose(42.353, 59.958))
                    )
                    .setLinearHeadingInterpolation(Math.toRadians(135), Math.toRadians(180))
                    .build();

            Pickup2 = follower
                    .pathBuilder()
                    .addPath(
                            new BezierLine(new Pose(42.353, 59.958), new Pose(15.114, 59.792))
                    )
                    .setTangentHeadingInterpolation()
                    .build();

            Score2 = follower
                    .pathBuilder()
                    .addPath(
                            new BezierLine(new Pose(15.114, 59.792), new Pose(60.000, 83.000))
                    )
                    .setLinearHeadingInterpolation(Math.toRadians(180), Math.toRadians(135))
                    .build();

            preparePickup3 = follower
                    .pathBuilder()
                    .addPath(
                            new BezierLine(new Pose(60.000, 83.000), new Pose(41.855, 35.377))
                    )
                    .setLinearHeadingInterpolation(Math.toRadians(135), Math.toRadians(180))
                    .build();

            Pickup3 = follower
                    .pathBuilder()
                    .addPath(
                            new BezierLine(new Pose(41.855, 35.377), new Pose(14.118, 35.543))
                    )
                    .setTangentHeadingInterpolation()
                    .build();

            Score3 = follower
                    .pathBuilder()
                    .addPath(
                            new BezierLine(new Pose(14.118, 35.543), new Pose(60.000, 83.000))
                    )
                    .setLinearHeadingInterpolation(Math.toRadians(180), Math.toRadians(135))
                    .build();
        }
    }

    public void setPathState(int pState) {
        pathState = pState;
        pathTimer.resetTimer();
    }

    public void resetShooter() {
        shooterStep = 0;
    }

    public void shootAll(int artifactCount) {
        int targetVelocity = 800;
        int intakeOnDuration = 500;

        switch (shooterStep) {
            case 0:
                flywheel.shootAuto();
                if (Math.abs(flywheel.flywheel.getVelocity()) >= targetVelocity) {

                    intake.run(1);
                    totalArtifactShooted++;
                    shootDebounceTimer.resetTimer();
                    shooterStep = 1;
                }
                break;

            case 1:
                if (shootDebounceTimer.getElapsedTime() >= intakeOnDuration) {
                    intake.stop();
                    shootDebounceTimer.resetTimer();
                    shooterStep = (totalArtifactShooted >= artifactCount) ? 3 : 2;
                }
                break;

            case 2:
                if (Math.abs(flywheel.flywheel.getVelocity()) >= targetVelocity) {
                    intake.run(1);
                    totalArtifactShooted++;
                    shootDebounceTimer.resetTimer();
                    shooterStep = 1;
                }
                break;

            case 3:
                flywheel.stop();
                shooterStep = -1;
                totalArtifactShooted = 0;
                break;
        }
    }

    public void autonomousPathUpdate() {
        // This is the state machine logic from OldBlueAuto, adapted for the new path names
        switch (pathState) {
            // start scoring preload, prepare the flywheel
            case 0:
                follower.followPath(paths.preloadScore, true);
                setPathState(1);
                break;


            // At scoring point, fire the preload
            // ( feed the ball into the prepared flywheel )
            case 1:
                if (!follower.isBusy()) {
                    if (!runOnce) {
                        actionTimer.resetTimer();
                        runOnce = true;
                    }

                    shootAll(3);

                    if (shooterStep == -1) { // shootAll is completed
                        follower.followPath(paths.pickUp1, true);
                        setPathState(2);
                    }
                }
                break;

            // wait feeder done -> intake first ball set -> go score1 pose;
            case 2:
                if (!follower.isBusy() && actionTimer.getElapsedTime() > 2000) {
                    // feeder.stop();
                    // intake.run(1.0);
                    follower.followPath(paths.Score1, true);
                    setPathState(3);
                }
                break;

            // score first ball set, prepare for pickup2
            case 3:
                if (!follower.isBusy()) {

                    // feeder.run(0.8);
                    // intake.stop();
                    actionTimer.resetTimer();

                    follower.followPath(paths.preparePickup2, true);
                    setPathState(4);
                }
                break;

            // pickup2
            case 4:
                if (!follower.isBusy() && actionTimer.getElapsedTime() > 2000 ) {

                    flywheel.stop();
                    // intake.run(1.0);
                    follower.followPath(paths.Pickup2, true);
                    setPathState(5);
                }
                break;

            // pickup2 -> scorePose
            case 5:
                if (!follower.isBusy()) {

                    // intake.stop();
                    flywheel.shootAuto();

                    follower.followPath(paths.Score2, true);
                    setPathState(6);
                }
                break;

            // score2 -> prepare for pickup3;
            case 6:
                if (!follower.isBusy()) {

                    // feeder.run(0.8);
                    actionTimer.resetTimer();
                    follower.followPath(paths.preparePickup3, true);
                    setPathState(7);
                }
                break;

            // pickup3
            case 7:
                if (!follower.isBusy() && actionTimer.getElapsedTime() > 2000 ) {
                    // feeder.stop();
                    flywheel.stop();
                    // intake.run(1.0);

                    follower.followPath(paths.Pickup3, true);
                    setPathState(8);
                }
                break;

            // pickup3 -> scorePose
            case 8:
                if (!follower.isBusy()) {

                    // intake.stop();
                    flywheel.shootAuto();

                    follower.followPath(paths.Score3, true);
                    setPathState(9);
                }
                break;

            // Finished
            case 9:
                if (!follower.isBusy()) {
                    // feeder.run(0.8);
                    setPathState(-1);
                }
                break;

            case -1:
                if (actionTimer.getElapsedTime() > 2000) break;
        }
    }
}
