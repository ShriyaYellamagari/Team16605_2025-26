//Pedropathing
import com.bylazar.configurables.annotations.Configurable
import com.bylazar.telemetry.JoinedTelemetry
import com.bylazar.telemetry.PanelsTelemetry
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import dev.nextftc.control.KineticState
import dev.nextftc.core.components.BindingsComponent
import dev.nextftc.core.components.SubsystemComponent
import dev.nextftc.extensions.fateweaver.FateComponent
import dev.nextftc.extensions.pedro.PedroComponent
import dev.nextftc.extensions.pedro.PedroDriverControlled
import dev.nextftc.ftc.Gamepads
import dev.nextftc.ftc.NextFTCOpMode
import dev.nextftc.ftc.components.BulkReadComponent
import dev.nextftc.hardware.controllable.RunToVelocity
import gay.zharel.fateweaver.flight.FlightRecorder
import org.firstinspires.ftc.teamcode.pedroPathing.Constants
import org.firstinspires.ftc.teamcode.subsystems.Shooter
import org.firstinspires.ftc.teamcode.subsystems.Shooter.gear

@TeleOp(name = "ShooterTuner")
@Configurable
class ShooterTuner : NextFTCOpMode() {
    init {
        addComponents(
            SubsystemComponent(Shooter),
            PedroComponent(Constants::createFollower),
            FateComponent,
            BulkReadComponent,
            BindingsComponent
        )
    }

    val joinedTelemetry = JoinedTelemetry(PanelsTelemetry.ftcTelemetry, super.telemetry,
        FlightRecorder)

    companion object{
        @JvmField
        var targetVel = 5000.0 //250.0
    }

    //val velChannel = FateComponent.registerPublisher("Flywheel Velocity", Double::class, Shooter.shooter::velocity)


    override fun onUpdate() {
        Shooter.controller.goal = KineticState(velocity=targetVel)
        joinedTelemetry.addData("Power", Shooter.shooter.power)
        //joinedTelemetry.addData("Raw Power", Shooter.leadMotor.power)
        joinedTelemetry.addData("TimeStamp", System.nanoTime())
        joinedTelemetry.addData("Velocity", Shooter.shooter.velocity*60/(28*gear))
        joinedTelemetry.addData("Target", targetVel)
        joinedTelemetry.addData("KV", Shooter.FeedForward.kV)
        joinedTelemetry.update()
    }
}