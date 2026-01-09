package org.firstinspires.ftc.teamcode.opModes.auto

import com.pedropathing.follower.Follower
import com.pedropathing.geometry.BezierLine
import com.pedropathing.paths.PathChain
import com.pedropathing.util.Timer
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import dev.nextftc.core.commands.Command
import dev.nextftc.core.commands.groups.SequentialGroup
import dev.nextftc.core.components.SubsystemComponent
import dev.nextftc.extensions.pedro.FollowPath
import dev.nextftc.extensions.pedro.PedroComponent
import dev.nextftc.extensions.pedro.TurnTo
import dev.nextftc.ftc.NextFTCOpMode
import dev.nextftc.ftc.components.BulkReadComponent
import org.firstinspires.ftc.teamcode.pedroPathing.Constants
import org.firstinspires.ftc.teamcode.pedroPathing.Poses
import org.firstinspires.ftc.teamcode.subsystems.Commands
import org.firstinspires.ftc.teamcode.subsystems.Intake
import org.firstinspires.ftc.teamcode.subsystems.Shooter
import org.firstinspires.ftc.teamcode.subsystems.Shooter.shooterRPM_far


@Autonomous(name = "B1_basic")
class B1_basic : NextFTCOpMode() {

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
    private val startPose = Poses.B1_startEdge
    private val endPose = Poses.B1_endEdge

    // -------------------- PATH INITIALIZING --------------------
    private lateinit var leave: PathChain

    fun buildPaths() {
        leave = follower.pathBuilder()
            .addPath(BezierLine(startPose, endPose))
            .setConstantHeadingInterpolation(startPose.heading)
            .build()
    }

    // --------------------------------------------------------

    val autonomousRoutine: Command
        get() = SequentialGroup(
            FollowPath(leave),
            TurnTo(Poses.getAngleBlue(Poses.B1_endEdge)), // Turns to goal
            Commands.shootSequence(shooterRPM_far)
        )

    // -------------------- INIT AND LOOP METHODS --------------------

    override fun onInit() {
        follower = PedroComponent.follower
        follower.setStartingPose(startPose)
        buildPaths()
    }

    override fun onStartButtonPressed() {
        autonomousRoutine()
    }


    override fun onUpdate() {
        super.onUpdate()
        telemetry.addData("path state", pathState)
        telemetry.addData("x", follower.pose.x)
        telemetry.addData("y", follower.pose.y)
        telemetry.addData("heading", follower.pose.heading)
        telemetry.update()
   }

}