package org.firstinspires.ftc.teamcode.OpModes


import android.util.Size
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import dev.nextftc.core.commands.Command
import dev.nextftc.core.commands.groups.SequentialGroup
import dev.nextftc.core.commands.utility.InstantCommand
import dev.nextftc.core.units.deg
import dev.nextftc.extensions.pedro.PedroComponent
import dev.nextftc.extensions.pedro.TurnBy
import dev.nextftc.ftc.NextFTCOpMode
import dev.nextftc.ftc.components.BulkReadComponent
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName
import org.firstinspires.ftc.teamcode.pedroPathing.Constants
import org.firstinspires.ftc.vision.VisionPortal
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor
import kotlin.time.Instant


@Autonomous(name = "NextFTC Autonomous Program Kotlin")
class CVTurn : NextFTCOpMode() {

    init {
        addComponents(
            PedroComponent(Constants::createFollower),
            BulkReadComponent
        )
    }

    val aprilTagProcessor = AprilTagProcessor.Builder().setLensIntrinsics(
        2.762715009545436e+02,
        2.763737697338531e+02,
        1.594582870508608e+02,
        1.218982052056785e+02
    ).build()

    lateinit var visionPortal: VisionPortal


    var angle = 0.0

    override fun onInit() {
        visionPortal = VisionPortal.Builder()
            .setCamera(
                hardwareMap.get(
                    WebcamName::class.java,
                    "Webcam 1"
                )
            ).setCameraResolution(Size(640, 480)).setStreamFormat(VisionPortal.StreamFormat.MJPEG)
            .addProcessor(aprilTagProcessor).build()

    }

    private val autonomousRoutine: Command
        get() = SequentialGroup(
            InstantCommand {
                angle =
                    aprilTagProcessor.detections.filter { detection -> detection.id == 20 }[0].ftcPose.yaw
            }, //Blue Target
            TurnBy(angle.deg)
        )

    override fun onStartButtonPressed() {
        try {
            autonomousRoutine()
        } catch (e: Exception) {
            telemetry.addData("tag not found", e.message)
            telemetry.update()
        }
    }
}