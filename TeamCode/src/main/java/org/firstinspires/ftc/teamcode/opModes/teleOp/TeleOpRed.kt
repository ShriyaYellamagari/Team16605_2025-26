package org.firstinspires.ftc.teamcode.opModes.teleOp

import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import org.firstinspires.ftc.teamcode.pedroPathing.Poses

@TeleOp(name = "TeleOpBlue")
class TeleOpRed : TeleOpBlue() {
    override val goalPos = Poses.redGOAL
}