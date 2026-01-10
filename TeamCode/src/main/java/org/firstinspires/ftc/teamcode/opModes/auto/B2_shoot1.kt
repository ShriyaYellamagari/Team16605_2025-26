package org.firstinspires.ftc.teamcode.opModes.auto

import com.pedropathing.follower.Follower
import com.pedropathing.geometry.BezierLine
import com.pedropathing.paths.PathChain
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
import org.firstinspires.ftc.teamcode.subsystems.Shooter.shooterRPM_close
import org.firstinspires.ftc.teamcode.subsystems.Shooter.shooterRPM_far
import org.firstinspires.ftc.teamcode.subsystems.Shooter.shooterRPM_farauto


@Autonomous(name = "B2_shoot1")
class B2_shoot1 : NextFTCOpMode() {

    init {
        addComponents(
            PedroComponent(Constants::createFollower),
            SubsystemComponent(Intake, Shooter),
            BulkReadComponent
        )
    }

    private lateinit var follower: Follower

    // -------------------- INITIALIZING POSES --------------------
    private val startPose = Poses.B2_start
    private val shootPose = Poses.B2_shoot
    private val endPose = Poses.B2_end

    // -------------------- PATH INITIALIZING --------------------
    private lateinit var shootPreload: PathChain
    private lateinit var leave: PathChain

    fun buildPaths() {

        shootPreload = follower.pathBuilder()
            .addPath(BezierLine(startPose,shootPose))
            .setLinearHeadingInterpolation(startPose.heading,shootPose.heading)
            //.setLinearHeadingInterpolation(startPose.heading, Poses.getAngleBlue(shootPose))
            .build()

        leave = follower.pathBuilder()
            .addPath(BezierLine(shootPose, endPose))
            .setLinearHeadingInterpolation(shootPose.heading,endPose.heading)
            .build()
    }

    // --------------------------------------------------------

    val autonomousRoutine: Command
        get() = SequentialGroup(
            FollowPath(shootPreload),
            //TurnTo(Poses.getAngleBlue(Poses.B1_shoot)), // Turns to goal
            Commands.shootSequence(shooterRPM_close),
            FollowPath(leave)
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
        telemetry.addData("x", follower.pose.x)
        telemetry.addData("y", follower.pose.y)
        telemetry.addData("heading", follower.pose.heading)

        telemetry.update()
    }

}