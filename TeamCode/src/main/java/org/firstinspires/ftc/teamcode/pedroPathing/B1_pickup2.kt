package org.firstinspires.ftc.teamcode.pedroPathing

import com.pedropathing.follower.Follower
import com.pedropathing.geometry.BezierCurve
import com.pedropathing.geometry.BezierLine
import com.pedropathing.geometry.BezierPoint
import com.pedropathing.geometry.Pose
import com.pedropathing.paths.PathChain
import com.pedropathing.util.Timer
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.OpMode

@Autonomous(name = "B1_pickup2", group = "Autonomous")
class B1_pickup2: OpMode() {

    private lateinit var follower: Follower
    private lateinit var opModeTimer: Timer
    private lateinit var pathTimer: Timer

    private var pathState: Int = 0


    // -------------------- INITIALIZING POSES --------------------
    private val startPose = Pose(56.75, 8.75, Math.toRadians(-90.0))
    private val shootPose = Pose(56.75, 16.0,Math.toRadians(-70.0))
    private val tape1Pose = Pose(42.0, 36.0, Math.toRadians(180.0))
    private val pickup1Pose = Pose(20.0, 36.0, Math.toRadians(180.0))
    private val tape2Pose = Pose(42.0, 60.0, Math.toRadians(180.0))
    private val pickup2Pose = Pose(20.0, 60.0, Math.toRadians(180.0))
    private val gatePose = Pose(20.0, 63.0, Math.toRadians(180.0))

    private val hitGatePose = Pose(17.0, 63.0, Math.toRadians(180.0))

    private val shootPose2 = Pose(65.0, 87.0, Math.toRadians(-40.0))

    //private val c1 = BezierPoint(53.0, 67.0,)

    // -------------------- PATH INITIALIZING --------------------
    private var startShoot: PathChain? = null

    private var Pickup1: PathChain? = null

    private var shootPickup1 : PathChain? = null

    private var Pickup2: PathChain? = null

    private var gate : PathChain? = null

    private var shootPickup2 : PathChain? = null


    fun buildPaths() {
        startShoot = follower.pathBuilder()
            .addPath(BezierLine(startPose, shootPose))
            .setLinearHeadingInterpolation(startPose.heading,shootPose.heading)
            .setVelocityConstraint(2.0)
            //.setTranslationalConstraint(1.0)
            .setHeadingConstraint(Math.toRadians(3.0))
            //.setTimeoutConstraint(500.0)
            .build()

        Pickup1 = follower.pathBuilder()
            .addPath(BezierLine(shootPose, tape1Pose))
            .setLinearHeadingInterpolation(shootPose.heading, tape1Pose.heading)
            .addPath(BezierLine(tape1Pose, pickup1Pose))
            .setConstantHeadingInterpolation(pickup1Pose.heading)
            .build()

        shootPickup1 = follower.pathBuilder()
            .addPath(BezierLine(pickup1Pose, shootPose))
            .setLinearHeadingInterpolation(pickup1Pose.heading, shootPose.heading)
            .setVelocityConstraint(2.0)
            .setHeadingConstraint(Math.toRadians(3.0))
            .build()

        Pickup2 = follower.pathBuilder()
            .addPath(BezierLine(shootPose, tape2Pose))
            .setConstantHeadingInterpolation(tape2Pose.heading)
            .addPath(BezierLine(tape2Pose, pickup2Pose))
            .setConstantHeadingInterpolation(pickup2Pose.heading)
            .build()

        gate = follower.pathBuilder()
            .addPath(BezierLine(pickup2Pose, gatePose))
            .setConstantHeadingInterpolation(gatePose.heading)
            .addPath(BezierLine(gatePose, hitGatePose))
            .setConstantHeadingInterpolation(gatePose.heading)
            .build()

        shootPickup2 = follower.pathBuilder()
            //.addPath(BezierCurve(gatePose, c1,  shootPose2))
            //.setLinearHeadingInterpolation(gatePose.heading, shootPose2.heading)
            .addPath(BezierLine(gatePose, shootPose2))
            .setLinearHeadingInterpolation(gatePose.heading, shootPose2.heading)
            .build()

    }


    // -------------------- MANAGING PATH STATES --------------------

    fun autonomousPathUpdate() {
        when (pathState) {
            0 -> {
                follower.followPath(startShoot)
                setPathState(1)
            }
            1 ->
                // Checks the robot's position & will wait until robot's pos is close (1in away) from the shootPose's pos
                if (!follower.isBusy()) {

                    /* Since this is a pathChain, we can have Pedro hold the end point while we are grabbing the sample */

                    follower.followPath(Pickup1, true)
                    setPathState(2) //resets timer and makes new state
                }
            2 ->
                if (!follower.isBusy()) {
                    follower.followPath(shootPickup1, true)
                    setPathState(3)
                }
            3 ->
                if (!follower.isBusy()) {
                    follower.followPath(Pickup2, true)
                    setPathState(4)
                }
            4 ->
                if (!follower.isBusy()) {
                    follower.followPath(gate, true)
                    setPathState(5)
                }
            5 ->
                if (!follower.isBusy()) {
                    follower.followPath(shootPickup2, true)
                    setPathState(-1)
                }

            8 ->
                if (!follower.isBusy()) {
                    // Set the state to a Case we won't use or define, so it just stops running an new paths
                    setPathState(-1)
                }

        }
    }

    /** These change the states of the paths and actions. It will also reset the timers of the individual switches  */
    fun setPathState(pState: Int) {
        pathState = pState
        pathTimer.resetTimer()
    }


    // -------------------- INIT AND LOOP METHODS --------------------

    /** Called once at the init of the OpMode. */
    override fun init() {
        pathTimer = Timer()
        opModeTimer = Timer()
        opModeTimer.resetTimer()

        follower = Constants.createFollower(hardwareMap)
        buildPaths()
        follower.setStartingPose(startPose)

        // TODO add in any other init mechanisms
    }

    /** This method is called once at the start of the OpMode.
     * It runs all the setup actions, including building paths and starting the path system  */
    override fun start() {
        opModeTimer.resetTimer()
        setPathState(0)
    }

    /** This is the main loop of the OpMode, it will run repeatedly after clicking "Play".  */
    override fun loop() {
        // These loop the movements of the robot, MUST be called continuously in order to work
        follower.update()
        autonomousPathUpdate()

        // Feedback to Driver Hub for debugging
        telemetry.addData("path state", pathState)
        telemetry.addData("x", follower.getPose().getX())
        telemetry.addData("y", follower.getPose().getY())
        telemetry.addData("heading", follower.getPose().getHeading())
        telemetry.update()
    }

    /** This method is called continuously after Init while waiting for "play".  */
    //override fun init_loop() {}
    //override fun stop() {}

}