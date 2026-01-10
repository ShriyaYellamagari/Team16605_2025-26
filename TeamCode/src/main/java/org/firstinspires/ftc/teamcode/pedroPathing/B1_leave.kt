package org.firstinspires.ftc.teamcode.pedroPathing

import com.pedropathing.follower.Follower
import com.pedropathing.geometry.BezierLine
import com.pedropathing.math.MathFunctions
import com.pedropathing.paths.HeadingInterpolator
import com.pedropathing.paths.PathChain
import com.pedropathing.util.Timer
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.OpMode
import dev.nextftc.core.commands.Command
import dev.nextftc.core.commands.delays.Delay
import dev.nextftc.core.commands.groups.SequentialGroup
import dev.nextftc.core.components.BindingsComponent
import dev.nextftc.core.components.SubsystemComponent
import dev.nextftc.extensions.pedro.FollowPath
import dev.nextftc.extensions.pedro.PedroComponent
import dev.nextftc.ftc.NextFTCOpMode
import dev.nextftc.ftc.components.BulkReadComponent
import dev.nextftc.hardware.controllable.RunToVelocity
import org.firstinspires.ftc.teamcode.subsystems.Intake
import org.firstinspires.ftc.teamcode.subsystems.Shooter


@Autonomous(name = "B1_leave")
class B1_leave : NextFTCOpMode() {

    init {
        addComponents(
            PedroComponent(Constants::createFollower),
            SubsystemComponent(Intake, Shooter),
            BulkReadComponent
        )
    }

    private lateinit var follower: Follower
    private lateinit var opModeTimer: Timer
    private lateinit var pathTimer: Timer
    private var pathState: Int = 0


    // -------------------- INITIALIZING POSES --------------------
    private val startPose = Poses.B1_start
    private val endPose = Poses.B1_end

    // -------------------- PATH INITIALIZING --------------------
    private lateinit var leave: PathChain

    fun buildPaths() {
        leave = follower.pathBuilder()
            .addPath(BezierLine(startPose, endPose))
            .setHeadingInterpolation { HeadingInterpolator.facingPoint() }
            .setConstantHeadingInterpolation(startPose.heading)
            .build()
    }

    MathFunctions.normalizeAngle(kotlin.math.atan2(
    y - closestPoint.pose.getY(),
    x - closestPoint.pose.getX()
    ))

    // --------------------------------------------------------

    val autonomousRoutine: Command
        get() = SequentialGroup(
            FollowPath(leave)
        )


    // -------------------- INIT AND LOOP METHODS --------------------

    override fun onInit() {
        //follower = Follower(hardwareMap, FConstants::class.java, LConstants::class.java)
        //follower.setStartingPose(startPose)
        buildPaths()
    }

    override fun onStartButtonPressed() {
        //opModeTimer.resetTimer()
        //setPathState(0)

        autonomousRoutine()
    }

    override fun onUpdate() {
        // These loop the movements of the robot, MUST be called continuously in order to work
        //follower.update()
        //autonomousPathUpdate()

        // Feedback to Driver Hub for debugging
        telemetry.addData("path state", pathState)
        telemetry.addData("x", follower.getPose().getX())
        telemetry.addData("y", follower.getPose().getY())
        telemetry.addData("heading", follower.getPose().getHeading())
        telemetry.update()
    }
}