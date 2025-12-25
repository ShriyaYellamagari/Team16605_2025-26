package org.firstinspires.ftc.teamcode.OpModes

import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import dev.nextftc.bindings.BindingManager
import dev.nextftc.bindings.Button
import dev.nextftc.bindings.button
import dev.nextftc.core.components.BindingsComponent
import dev.nextftc.core.components.SubsystemComponent
import dev.nextftc.ftc.Gamepads
import dev.nextftc.ftc.NextFTCOpMode
import dev.nextftc.ftc.components.BulkReadComponent
import dev.nextftc.hardware.driving.MecanumDriverControlled
import dev.nextftc.hardware.impl.MotorEx
import org.firstinspires.ftc.teamcode.subsystems.Intake
import org.firstinspires.ftc.teamcode.subsystems.Indexer
import org.firstinspires.ftc.teamcode.subsystems.Outtake


@TeleOp(name = "TeleOp")
class TeleOpTest : NextFTCOpMode() {
    init {
        addComponents(
            SubsystemComponent(Intake, Indexer, Outtake),
            BulkReadComponent,
            BindingsComponent
        )
    }

    private val frontLeft = MotorEx("frontLeft")
    private val frontRight = MotorEx("frontRight")
    private val rearLeft = MotorEx("rearLeft").reversed()
    private val rearRight = MotorEx("rearRight")


    override fun onStartButtonPressed() {
        //------ DRIVE ------
        val driverControlled = MecanumDriverControlled(
            frontLeft,
            frontRight,
            rearLeft,
            rearRight,
            -Gamepads.gamepad2.leftStickY, // forward/backward
            Gamepads.gamepad2.leftStickX, // strafe left/right
            Gamepads.gamepad2.rightStickX // rotation
        )
        driverControlled()



        //------ INTAKE - BUMPERS (hold) ------
//Gamepads.gamepad2.rightBumper whenBecomesTrue Intake.intakeOn whenBecomesFalse Intake.intakeStop
//Gamepads.gamepad2.leeftBumper whenBecomesTrue Intake.intakeReverse whenBecomesFalse Intake.intakeStop

        button { gamepad2.right_bumper }
            .whenBecomesTrue { Intake.intakeOn() }
         //   .whenBecomesFalse { Intake.intakeStop() }

        button { gamepad2.left_bumper }
            .whenBecomesTrue { Intake.intakeReverse() }
            //.whenBecomesFalse { Intake.intakeStop() }



        //------ INDEXER - BUTTON Y ------
        Gamepads.gamepad2.y.whenBecomesTrue {
            Indexer.moveSlot()
            telemetry.addData("Y PRESSED", Indexer.slotNumber)
            telemetry.update()
        }


        //------ OUTTAKE - BUTTON X ------
        button { gamepad2.x }
            .toggleOnBecomesTrue()
            .whenBecomesTrue { Outtake.outtakeOn() }
            .whenBecomesFalse { Outtake.outtakeStop() }
    }

    override fun onUpdate() {
        BindingManager.update()
        Indexer.update()

        // Debug telemetry
        telemetry.addData("Indexer Power", Indexer.indexer.power)
        telemetry.addData("Slot Number", Indexer.slotNumber)
        telemetry.update()
    }

    override fun onStop() {
        BindingManager.reset()
    }

}