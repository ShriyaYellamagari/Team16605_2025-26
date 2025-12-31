//Pedropathing
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import dev.nextftc.bindings.button
import dev.nextftc.core.components.BindingsComponent
import dev.nextftc.core.components.SubsystemComponent
import dev.nextftc.extensions.pedro.PedroComponent
import dev.nextftc.extensions.pedro.PedroDriverControlled
import dev.nextftc.ftc.Gamepads
import dev.nextftc.ftc.NextFTCOpMode
import dev.nextftc.ftc.components.BulkReadComponent
import org.firstinspires.ftc.teamcode.pedroPathing.Constants
import org.firstinspires.ftc.teamcode.subsystems.Intake
import org.firstinspires.ftc.teamcode.subsystems.Outtake


@TeleOp(name = "TeleOp Program")
class TeleOpProgram : NextFTCOpMode() {
    init {
        addComponents(
            PedroComponent(Constants::createFollower),
            SubsystemComponent(Intake, Outtake),
            BulkReadComponent,
            BindingsComponent
        )
    }

    override fun onStartButtonPressed() {
        val driverControlled = PedroDriverControlled(
            -Gamepads.gamepad1.leftStickY,
            -Gamepads.gamepad1.leftStickX,
            -Gamepads.gamepad1.rightStickX
        )
        driverControlled()


        //------ INTAKE - BUMPERS (hold) ------
        Gamepads.gamepad2.rightBumper whenBecomesTrue Intake.intakeOn whenBecomesFalse Intake.intakeStop
        Gamepads.gamepad2.leftBumper whenBecomesTrue Intake.intakeReverse whenBecomesFalse Intake.intakeStop


        //------ OUTTAKE - BUTTON X ------
        button { gamepad2.x }
            .toggleOnBecomesTrue()
            .whenBecomesTrue { Outtake.outtakeOn() }
            .whenBecomesFalse { Outtake.outtakeStop() }


        //------ INTAKE - BUTTON B ------
        button { gamepad2.b }
            .toggleOnBecomesTrue()
            .whenBecomesTrue { Intake.intakeOn() }
            .whenBecomesFalse { Intake.intakeStop() }

    }
}