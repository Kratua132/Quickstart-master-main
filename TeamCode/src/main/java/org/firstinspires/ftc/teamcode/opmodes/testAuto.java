package org.firstinspires.ftc.teamcode.opmodes;

import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.BezierLine;
import com.pedropathing.geometry.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.PathChain;
import com.pedropathing.util.Timer;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

@Autonomous(name = "test Auto", group = "tests")
public abstract class testAuto extends OpMode {

    Feeder feeder;
    flyWheel flywheel;
    Intake intake;

    private Follower follower;
    private Timer pathTimer, actionTimer, opmodeTimer;
    private int pathState = 0;

    private final Pose startPose = new Pose(20, 122, Math.toRadians(145)); // Start Pose of our robot.
    private final Pose scorePose = new Pose(60, 83.5, Math.toRadians(135)); // Scoring Pose of our robot. It is facing the goal at a 135 degree angle.
    private final Pose pickup1Pose = new Pose(18, 83.5, Math.toRadians(180)); // Highest (First Set) of Artifacts from the Spike Mark.
    private final Pose pickup2Pose = new Pose(15.0460644684867, 60.2300194457227, Math.toRadians(180)); // Middle (Second Set) of Artifacts from the Spike Mark.
    private final Pose pickup3Pose = new Pose(13.826113295366154, 35.62767078779174, Math.toRadians(180)); // Lowest (Third Set) of Artifacts from the Spike Mark.
    private final Pose prepare2 = new Pose(42.69829105921901, 60.026694250202624, Math.toRadians(180));
    private final Pose prepare3 = new Pose(42.7,35, Math.toRadians(180));

    private Path scorePreload;
    private PathChain grabPickup1, scorePickup1, grabPickup2, scorePickup2, grabPickup3, scorePickup3, preparePickup2, preparePickup3;

    public void buildPaths() {
        /* This is our scorePreload path. We are using a BezierLine, which is a straight line. */
        scorePreload = new Path(new BezierLine(startPose, scorePose));
        scorePreload.setLinearHeadingInterpolation(startPose.getHeading(), scorePose.getHeading());

    /* Here is an example for Constant Interpolation
    scorePreload.setConstantInterpolation(startPose.getHeading()); */

        grabPickup1 = follower.pathBuilder()
                .addPath(new BezierLine(scorePose, pickup1Pose))
                .setLinearHeadingInterpolation(scorePose.getHeading(), pickup1Pose.getHeading())
                .build();

        scorePickup1 = follower.pathBuilder()
                .addPath(new BezierLine(pickup1Pose, scorePose))
                .setLinearHeadingInterpolation(pickup1Pose.getHeading(), scorePose.getHeading())
                .build();

        preparePickup2 = follower.pathBuilder()
                .addPath(new BezierLine(scorePose, prepare2))
                .setLinearHeadingInterpolation(scorePose.getHeading(), prepare2.getHeading())
                .build();

        grabPickup2 = follower.pathBuilder()
                .addPath(new BezierLine(prepare2, pickup2Pose))
                .setLinearHeadingInterpolation(prepare2.getHeading(), pickup2Pose.getHeading())
                .build();

        scorePickup2 = follower.pathBuilder()
                .addPath(new BezierLine(pickup2Pose, scorePose))
                .setLinearHeadingInterpolation(pickup2Pose.getHeading(), scorePose.getHeading())
                .build();

        preparePickup3 = follower.pathBuilder()
                .addPath(new BezierLine(scorePose, prepare3))
                .setLinearHeadingInterpolation(scorePose.getHeading(), prepare3.getHeading())
                .build();

        grabPickup3 = follower.pathBuilder()
                .addPath(new BezierLine(prepare3, pickup3Pose))
                .setLinearHeadingInterpolation(prepare3.getHeading(), pickup3Pose.getHeading())
                .build();

        scorePickup3 = follower.pathBuilder()
                .addPath(new BezierLine(pickup3Pose, scorePose))
                .setLinearHeadingInterpolation(pickup3Pose.getHeading(), scorePose.getHeading())
                .build();
    }

    public void autonomousPathUpdate() {
        switch (pathState) {
            // start scoring preload, prepare the flywheel
            case 0:
                follower.followPath(scorePreload);
                flywheel.shootAuto();
                setPathState(1);
                break;

            // At scoring point, fire the preload
            // ( feed the ball into the prepared flywheel )
            case 1:
                if(!follower.isBusy()) {
                    feeder.run(0.8);
                    actionTimer.resetTimer();

                    follower.followPath(grabPickup1,true);
                    setPathState(2);
                }
                break;

            // wait feeder done -> intake first ball set -> go score1 pose;
            case 2:
                if (actionTimer.getElapsedTimeSeconds() > 0.5){
                    feeder.stop();
                    intake.run(1.0);

                    follower.followPath(scorePickup1,true);
                    setPathState(3);
                }
                break;

            // score first ball set, prepare for pickup2
            case 3:
                if(!follower.isBusy()) {

                    feeder.run(0.8);
                    intake.stop();

                    actionTimer.resetTimer();
                    follower.followPath(preparePickup2,true);
                    setPathState(4);
                }
                break;

            // pickup2
            case 4:
                if(!follower.isBusy()) {

                    flywheel.stop();
                    intake.run(1.0);

                    follower.followPath(grabPickup2,true);
                    setPathState(5);
                }
                break;

            // pickup2 -> scorePose
            case 5:
                if(!follower.isBusy()) {

                    intake.stop();
                    flywheel.shootAuto();

                    follower.followPath(scorePickup2,true);
                    setPathState(6);
                }
                break;

            // score2 -> prepare for pickup3;
            case 6:
                if(!follower.isBusy()) {

                    feeder.run(0.8);
                    actionTimer.resetTimer();

                    follower.followPath(preparePickup3, true);
                    setPathState(7);
                }
                break;

            // pickup3
            case 7:
                if(actionTimer.getElapsedTimeSeconds() > 0.5) {
                    feeder.stop();
                    flywheel.stop();
                    intake.run(1.0);
                    follower.followPath(grabPickup3, true);
                    setPathState(8);
                }
                break;

            // pickup3 -> scorePose
            case 8:
                if(!follower.isBusy()) {

                    intake.stop();
                    flywheel.shootAuto();

                    follower.followPath(scorePickup3, true);
                    setPathState(9);
                }
                break;

            // Finished
            case 9:
                if(!follower.isBusy()) {
                    feeder.run(0.8);
                    actionTimer.resetTimer();
                    setPathState(-1);
                }
                break;

            case -1:
                break;
        }
    }

    /** These change the states of the paths and actions. It will also reset the timers of the individual switches **/
    public void setPathState(int pState) {
        pathState = pState;
        pathTimer.resetTimer();
    }

    /** This is the main loop of the OpMode, it will run repeatedly after clicking "Play". **/
    @Override
    public void loop() {

        // These loop the movements of the robot, these must be called continuously in order to work
        follower.update();
        autonomousPathUpdate();

        // Feedback to Driver Hub for debugging
        telemetry.addData("path state", pathState);
        telemetry.addData("x", follower.getPose().getX());
        telemetry.addData("y", follower.getPose().getY());
        telemetry.addData("heading", follower.getPose().getHeading());
        telemetry.update();
    }

    /** This method is called once at the init of the OpMode. **/
    @Override
    public void init() {
        flywheel = flyWheel.getInstance(hardwareMap, gamepad1);
        feeder = Feeder.getInstance(hardwareMap);
        intake = Intake.getInstance(hardwareMap);

        flywheel.init();
        intake.init();
        feeder.init();
        pathTimer = new Timer();
        actionTimer = new Timer();
        opmodeTimer = new Timer();
        opmodeTimer.resetTimer();


        follower = Constants.createFollower(hardwareMap);
        buildPaths();
        follower.setStartingPose(startPose);

    }

    /** This method is called continuously after Init while waiting for "play". **/
    @Override
    public void init_loop() {}

    /** This method is called once at the start of the OpMode.
     * It runs all the setup actions, including building paths and starting the path system **/
    @Override
    public void start() {
        opmodeTimer.resetTimer();
        setPathState(0);
    }
}