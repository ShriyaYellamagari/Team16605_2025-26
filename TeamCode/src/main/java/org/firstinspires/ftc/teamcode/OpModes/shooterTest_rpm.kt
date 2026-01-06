package org.firstinspires.ftc.teamcode.OpModes

import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.util.ElapsedTime
import dev.nextftc.bindings.BindingManager
import dev.nextftc.control.KineticState
import dev.nextftc.core.commands.Command
import dev.nextftc.core.commands.delays.Delay
import dev.nextftc.core.commands.groups.SequentialGroup
import dev.nextftc.core.commands.utility.InstantCommand
import dev.nextftc.core.components.SubsystemComponent
import dev.nextftc.ftc.NextFTCOpMode
import dev.nextftc.hardware.powerable.SetPower
import org.firstinspires.ftc.teamcode.subsystems.Shooter
import dev.nextftc.ftc.components.BulkReadComponent
import org.firstinspires.ftc.teamcode.subsystems.Intake.intake


@Autonomous(name = "shooterTest_rpm")
class shooterTest_rpm : NextFTCOpMode() {
    init {
        addComponents(
            SubsystemComponent(Shooter),
            BulkReadComponent
        )
    }

    private val autonomousRoutine: Command
        get() = SequentialGroup(
            InstantCommand { Shooter.controller.goal = KineticState(velocity = 400.0) },
            Delay(2.0),
            InstantCommand { Shooter.controller.goal = KineticState(velocity = 0.0) },

            )

    override fun onStartButtonPressed() {
        autonomousRoutine()
    }

    override fun onInit() {
        Shooter.controller.goal = KineticState(velocity = 0.0)
    }

    override fun onUpdate() {
        telemetry.addData("rpm goal", Shooter.controller.goal)
    }

}