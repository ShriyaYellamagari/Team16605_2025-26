package org.firstinspires.ftc.teamcode.opModes.auto

import android.util.Log
import com.bylazar.telemetry.JoinedTelemetry
import com.bylazar.telemetry.PanelsTelemetry
import com.pedropathing.follower.Follower
import com.pedropathing.geometry.BezierLine
import com.pedropathing.paths.PathChain
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.util.ElapsedTime
import dev.nextftc.core.commands.groups.SequentialGroup
import dev.nextftc.core.components.SubsystemComponent
import dev.nextftc.extensions.pedro.FollowPath
import dev.nextftc.extensions.pedro.PedroComponent
import dev.nextftc.ftc.NextFTCOpMode
import dev.nextftc.ftc.components.BulkReadComponent
import gay.zharel.fateweaver.flight.FlightRecorder
import org.firstinspires.ftc.teamcode.pedroPathing.Constants
import org.firstinspires.ftc.teamcode.pedroPathing.Poses
import org.firstinspires.ftc.teamcode.subsystems.Commands
import org.firstinspires.ftc.teamcode.subsystems.Intake
import org.firstinspires.ftc.teamcode.subsystems.Shooter
import org.firstinspires.ftc.teamcode.subsystems.Shooter.gear


@Autonomous(name = "B2_pickup2")
open class B2_pickup2 : NextFTCOpMode() {

    init {
        addComponents(
            PedroComponent(Constants::createFollower),
            SubsystemComponent(Intake, Shooter),
            BulkReadComponent
        )
    }

    lateinit var follower: Follower
    lateinit var elapsedtime: ElapsedTime


    open val startPose = Poses.B2_startEdge
    open val shootPose = Poses.B2_shoot
    open val tape1Pose = Poses.B2_tape1
    open val pickup1Pose = Poses.B2_pickup1
    open val tape2Pose = Poses.B2_tape2
    open val pickup2Pose = Poses.B2_pickup2
    open val goalPos = Poses.blueGOAL
    open val endPose = Poses.B2_end


    private lateinit var shootPreload: PathChain
    private lateinit var tape1: PathChain
    private lateinit var pickup1: PathChain
    private lateinit var shootPickup1: PathChain
    private lateinit var tape2: PathChain
    private lateinit var pickup2: PathChain

    private lateinit var hitGate: PathChain

    private lateinit var shootPickup2: PathChain
    private lateinit var leave: PathChain

    val joinedTelemetry = JoinedTelemetry(PanelsTelemetry.ftcTelemetry, super.telemetry,
        FlightRecorder)

    //var intakeReady = false
    fun buildPaths() {

        shootPreload = follower.pathBuilder()
            .addPath(BezierLine(startPose,shootPose))
            .setLinearHeadingInterpolation(startPose.heading, Poses.getAngle(shootPose, goalPos))
            .build()

        tape1 = follower.pathBuilder()
            .addPath(BezierLine(goalPos,tape1Pose))
            .setLinearHeadingInterpolation(Poses.getAngle(shootPose, goalPos), tape1Pose.heading)
            .build()

        pickup1 = follower.pathBuilder()
            .addPath(BezierLine(tape1Pose,pickup1Pose))
            .setConstantHeadingInterpolation(tape1Pose.heading)
            .build()

        shootPickup1 = follower.pathBuilder()
            .addPath(BezierLine(pickup1Pose,shootPose))
            .setLinearHeadingInterpolation(pickup1Pose.heading, Poses.getAngle(shootPose, goalPos))
            .build()

        tape2 = follower.pathBuilder()
            .addPath(BezierLine(goalPos,tape2Pose))
            .setLinearHeadingInterpolation(Poses.getAngle(shootPose, goalPos), tape2Pose.heading)
            .build()

        pickup2 = follower.pathBuilder()
            .addPath(BezierLine(tape2Pose,pickup2Pose))
            .setConstantHeadingInterpolation(tape2Pose.heading)
            .build()

        shootPickup2 = follower.pathBuilder()
            .addPath(BezierLine(pickup2Pose,shootPose))
            .setLinearHeadingInterpolation(pickup1Pose.heading, Poses.getAngle(shootPose, goalPos))
            .build()

        leave = follower.pathBuilder()
            .addPath(BezierLine(shootPose, endPose))
            .setLinearHeadingInterpolation(Poses.getAngle(shootPose, goalPos),endPose.heading)
            .build()
    }


    override fun onInit() {
        follower = PedroComponent.follower
        follower.setStartingPose(startPose)
        buildPaths()
        joinedTelemetry.addData("Velocity", Shooter.shooter.velocity*60/(28*gear))
        joinedTelemetry.addData("Target", Shooter.controller.goal)
        elapsedtime = ElapsedTime()
        elapsedtime.reset()
        joinedTelemetry.update()
    }

    override fun onStartButtonPressed() {
        SequentialGroup(
            FollowPath(shootPreload),
            Commands.shootSequence(shootPose.distanceFrom(goalPos)),
            FollowPath(tape1),
            Intake.intakeOn,
            FollowPath(pickup1, true, maxPower = 0.5),
            Intake.intakeStop,
            FollowPath(shootPickup1),

            Commands.shootSequence(shootPose.distanceFrom(goalPos)),
            FollowPath(tape2),
            Intake.intakeOn,
            FollowPath(pickup2, true, maxPower = 0.5),
            Intake.intakeStop,
            FollowPath(shootPickup2),
            Commands.shootSequence(shootPose.distanceFrom(goalPos)),
            FollowPath(leave)
        ).schedule()
    }

    override fun onUpdate() {
        super.onUpdate()
        joinedTelemetry.addData("distance", follower.pose.distanceFrom(goalPos))
        telemetry.addData("x", follower.pose.x)
        telemetry.addData("y", follower.pose.y)
        telemetry.addData("heading", follower.pose.heading)
        joinedTelemetry.addData("Velocity", Shooter.shooter.velocity*60/(28*gear))
        joinedTelemetry.addData("Target", Shooter.controller.goal.velocity)
        joinedTelemetry.addData("busy", follower.isBusy)
        joinedTelemetry.update()
        Log.d("Loop Times", elapsedtime.milliseconds().toString())
        Log.d("busy", follower.isBusy.toString())
        elapsedtime.reset()


        telemetry.update()
    }

    override fun onStop() {
        super.onStop()
        Poses.autoEnd=follower.pose
    }


}