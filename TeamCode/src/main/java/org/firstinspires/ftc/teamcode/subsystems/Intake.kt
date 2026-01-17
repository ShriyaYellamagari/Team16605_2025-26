package org.firstinspires.ftc.teamcode.subsystems

import com.qualcomm.robotcore.hardware.CRServo
import dev.nextftc.core.commands.groups.ParallelGroup
import dev.nextftc.core.subsystems.Subsystem
import dev.nextftc.hardware.impl.MotorEx
import dev.nextftc.hardware.powerable.PowerableGroup
import dev.nextftc.hardware.powerable.SetPower


object Intake : Subsystem {

    val intake = MotorEx("intake").reversed()
    var intakePower = 1.0
    private const val intakeHalf = 0.9

    private const val reversePower = 0.5



    val intakeOn = SetPower(intake, intakePower).requires(this)
    val intakeHalfOn = SetPower(intake, intakeHalf).requires(this)

    val intakeHalfOnTeleOp = SetPower(intake, reversePower).requires(this)

    val intakeReverse = SetPower(intake, -intakePower).requires(this)
    val intakeHalfReverse = SetPower(intake, -intakeHalf).requires(this)

   // val intakeHalfReverse = SetPower(intake, -reversePower).requires(this)

    val intakeStop = SetPower(intake, 0.0).requires(this)
}