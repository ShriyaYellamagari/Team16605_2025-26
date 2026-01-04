package org.firstinspires.ftc.teamcode.subsystems

import dev.nextftc.core.commands.groups.ParallelGroup
import dev.nextftc.core.subsystems.Subsystem
import dev.nextftc.hardware.impl.CRServoEx
import dev.nextftc.hardware.impl.MotorEx
import dev.nextftc.hardware.powerable.PowerableGroup
import dev.nextftc.hardware.powerable.SetPower

object Outtake : Subsystem {

    val outtake1 = MotorEx("motor1")
    val outtake2 = MotorEx("motor2").reversed()

    private const val outtakePower = 1.0
    private const val outtakeHalf = 0.5


    val outtakeOn = ParallelGroup(
        SetPower(outtake1, outtakePower),
        SetPower(outtake2, outtakePower)
    ).requires(this)


    val outtakeStop = ParallelGroup(
        SetPower(outtake1, 0.0),
        SetPower(outtake2, 0.0)
    ).requires(this)

    val outtakeHalfOn = ParallelGroup(
        SetPower(outtake1, outtakeHalf),
        SetPower(outtake2, outtakeHalf)
    ).requires(this)

}