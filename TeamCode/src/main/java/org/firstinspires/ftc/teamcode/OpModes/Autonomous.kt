package org.firstinspires.ftc.teamcode.OpModes

import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import dev.nextftc.core.components.SubsystemComponent
import dev.nextftc.ftc.NextFTCOpMode
import dev.nextftc.ftc.components.BulkReadComponent
import org.firstinspires.ftc.teamcode.subsystems.Intake
import org.firstinspires.ftc.teamcode.subsystems.Indexer
import org.firstinspires.ftc.teamcode.subsystems.Outtake


@Autonomous(name = "NextFTC Autonomous Program Kotlin")
class Autonomous : NextFTCOpMode() {

    init {
        addComponents(
            SubsystemComponent(Intake, Indexer, Outtake),
            BulkReadComponent
        )
    }



}