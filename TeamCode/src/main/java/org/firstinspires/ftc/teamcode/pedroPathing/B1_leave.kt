package org.firstinspires.ftc.teamcode.pedroPathing

import com.pedropathing.follower.Follower
import com.pedropathing.geometry.BezierLine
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
import org.firstinspires.ftc.teamcode.subsystems.Intake
import org.firstinspires.ftc.teamcode.subsystems.Outtake



@Autonomous(name = "B1_leave")
class B1_leave : NextFTCOpMode() {

    init {
        addComponents(
            PedroComponent(Constants::createFollower),
            SubsystemComponent(Intake, Outtake),
            BulkReadComponent,
            BindingsComponent
        )
    }

    private lateinit var follower: Follower
    private lateinit var opModeTimer: Timer
    private lateinit var pathTimer: Timer
    private var pathState: Int = 0


    // -------------------- INITIALIZING POSES --------------------
    private val startPose = Poses.B1_leave_start
    private val endPose = Poses.B1_leave_end

    // -------------------- PATH INITIALIZING --------------------
    private lateinit var startToEnd: PathChain

    fun buildPaths() {
        startToEnd = follower.pathBuilder()
            .addPath(BezierLine(startPose, endPose))
            .setConstantHeadingInterpolation(startPose.heading)
            .build()
    }

    // -------------------- MANAGING PATH STATES --------------------
    val autonomousRoutine: Command
        get() = SequentialGroup(
            FollowPath(startToEnd,true,0.5),
            Delay(1.0)
        )


    //------------------------------------

    /*
    fun autonomousPathUpdate() {
        when (pathState) {
            0 -> {
                FollowPath(startToEnd, true, 0.5)
                setPathState(-1)
            }

        }
    }


    fun setPathState(pState: Int) {
        pathState = pState
        pathTimer.resetTimer()
    }

    */


    // -------------------- INIT AND LOOP METHODS --------------------

    override fun onInit() {
        /*
        pathTimer = Timer()
        opModeTimer = Timer()
        opModeTimer.resetTimer()

        follower = Constants.createFollower(hardwareMap)
        buildPaths()
        follower.setStartingPose(startPose)
         */

        //follower = Follower(hardwareMap, FConstants::class.java, LConstants::class.java)
        follower.setStartingPose(startPose)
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