package org.firstinspires.ftc.teamcode.opModes.auto

import com.pedropathing.follower.Follower
import com.pedropathing.geometry.BezierLine
import com.pedropathing.geometry.Pose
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
import kotlin.math.PI


@Autonomous(name = "R2_pickup2")
class R2_pickup2 : B2_pickup2() {

    override val startPose = Poses.B2_startEdge.mirror()
    override val shootPose = Poses.B2_shoot.mirror()
    override val tape1Pose = Poses.B2_tape1.mirror()
    override val pickup1Pose = Poses.B2_pickup1.mirror()
    override val tape2Pose = Poses.B2_tape2.mirror()
    override val pickup2Pose = Poses.B2_pickup2.mirror()

    override val goalPos = Poses.redGOAL
    override val endPose = Poses.B2_end.mirror()
}