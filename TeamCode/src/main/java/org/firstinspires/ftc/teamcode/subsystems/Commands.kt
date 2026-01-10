package org.firstinspires.ftc.teamcode.subsystems

import android.util.Log
import dev.nextftc.control.KineticState
import dev.nextftc.core.commands.delays.Delay
import dev.nextftc.core.commands.groups.ParallelDeadlineGroup
import dev.nextftc.core.commands.groups.ParallelGroup
import dev.nextftc.core.commands.groups.ParallelRaceGroup
import dev.nextftc.core.commands.groups.SequentialGroup
import dev.nextftc.core.commands.utility.InstantCommand
import dev.nextftc.hardware.controllable.RunToVelocity

object Commands {
    fun shootSequenceOn(vel: Double) = // for use in teleop
        SequentialGroup(
            ParallelDeadlineGroup(Delay(2.0),RunToVelocity(Shooter.controller, vel, tolerance = KineticState(velocity = 30.0))),
            Intake.intakeHalfOn // al
    )

    fun shootSequenceOff() =
        ParallelGroup(
            InstantCommand({ Shooter.controller.goal= KineticState(velocity=0.0)}),
            Intake.intakeStop
            )

    fun shootSequence(vel: Double, time: Double = 4.0) = // for use in auto
        SequentialGroup(
            shootSequenceOn(vel),
            Delay(time), // How long to shoot for
            shootSequenceOff()
        )

    fun shootSequenceOffAuto() =
        ParallelGroup(
            InstantCommand({ Shooter.controller.goal= KineticState(velocity=0.0)}),
            Intake.intakeStop
        )

    fun shootSequenceAuto(vel: Double, time: Double = 4.0) = // for use in auto
        SequentialGroup(
            shootSequenceOn(vel),
            Delay(time), // How long to shoot for
            shootSequenceOffAuto()
        )
}











