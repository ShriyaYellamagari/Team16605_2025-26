package org.firstinspires.ftc.teamcode.pedroPathing

import com.pedropathing.follower.Follower
import com.pedropathing.geometry.BezierLine
import com.pedropathing.geometry.Pose
import com.pedropathing.paths.PathChain
import com.pedropathing.util.Timer
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.OpMode

@Autonomous(name = "B2", group = "Autonomous")
class B2: OpMode() {

    private lateinit var follower: Follower
    private lateinit var opModeTimer: Timer
    private lateinit var pathTimer: Timer
    private var pathState: Int = 0


    // -------------------- INITIALIZING POSES --------------------
    private val startPose = Pose(19.0, 121.0, Math.toRadians(-35.7))
    private val endPose = Pose(48.0, 95.0,Math.toRadians(-45.0))

    // -------------------- PATH INITIALIZING --------------------
    private var startToEnd: PathChain? = null

    fun buildPaths() {
        startToEnd = follower.pathBuilder()
            .addPath(BezierLine(startPose, endPose))
            .setConstantHeadingInterpolation(startPose.heading)
            .setVelocityConstraint(2.0)
            //.setTranslationalConstraint(1.0)
            .setHeadingConstraint(Math.toRadians(3.0))
            //.setTimeoutConstraint(500.0) THIS IS FOR THE WAITTIME FROM OPENING GATE
            .build()
    }


    // -------------------- MANAGING PATH STATES --------------------

    fun autonomousPathUpdate() {
        when (pathState) {
            0 -> {
                follower.followPath(startToEnd)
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

    override fun init() {
        pathTimer = Timer()
        opModeTimer = Timer()
        opModeTimer.resetTimer()

        follower = Constants.createFollower(hardwareMap)
        buildPaths()
        follower.setStartingPose(startPose)

        // TODO add in any other init mechanisms
    }

    override fun start() {
        opModeTimer.resetTimer()
        setPathState(0)
    }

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
}