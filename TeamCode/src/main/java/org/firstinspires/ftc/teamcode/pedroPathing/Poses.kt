package org.firstinspires.ftc.teamcode.pedroPathing
import com.pedropathing.ftc.InvertedFTCCoordinates
import com.pedropathing.ftc.PoseConverter
import com.pedropathing.geometry.PedroCoordinates
import com.pedropathing.geometry.Pose
import com.pedropathing.math.Vector
import dev.nextftc.core.units.Angle
import dev.nextftc.core.units.rad
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D
import kotlin.math.atan2

object Poses {

    // ------------- BLUE - POSITION 1 --------------
    val B1_startEdge = Pose(42.5, 8.6, Math.toRadians(90.0))
    val B1_endEdge = Pose(37.0, 8.6, Math.toRadians(90.0))

    val B1_start = Pose(56.0, 8.6, Math.toRadians(90.0))
    val B1_shoot = Pose(56.0, 18.0, Math.toRadians(100.0))
    val B1_tape1 = Pose(45.0, 36.0, Math.toRadians(180.0))
    val B1_pickup1 = Pose(20.0, 36.0, Math.toRadians(180.0))
    val B1_tape2 = Pose(45.0, 60.0, Math.toRadians(180.0))
    val B1_pickup2 = Pose(22.0, 60.0, Math.toRadians(180.0))
    val B1_end = Pose(39.0, 11.0, Math.toRadians(180.0))


    val gateAlign = Pose(22.0, 65.0, Math.toRadians(-180.0))
    val gatePush = Pose(17.0, 65.0, Math.toRadians(-180.0))


    //-------------------------------------------------------------------------
    // -------------------------- BLUE - POSITION 2 ---------------------------

    val B2_startEdge = Pose(15.0, 111.5, Math.toRadians(90.0))

    val B2_start = Pose(18.2, 120.5, Math.toRadians(144.0))
    val B2_shoot = Pose(61.0, 83.0, Math.toRadians(135.0))
    val B2_tape1 = Pose(45.0, 84.0, Math.toRadians(180.0))
    val B2_pickup1 = Pose(20.0, 84.0, Math.toRadians(180.0))
    val B2_tape2 = Pose(45.0, 60.0, Math.toRadians(180.0))
    val B2_pickup2 = Pose(22.0, 60.0, Math.toRadians(180.0))
    val B2_end = Pose(18.0, 103.0, Math.toRadians(90.0))

    val blueGOAL = Pose(14.0, 133.0) //y=127 before
    val redGOAL = Pose(130.0, 133.0) //y=127 before
    fun getAngle(currentPose: Pose, goalPose: Pose): Double {
        return atan2( goalPose.y-currentPose.pose.y, goalPose.x-currentPose.pose.x)
    }


    // -------------------------- RED - POSITION 1 ---------------------------

    val R1_startEdge = Pose(101.5, 8.6, Math.toRadians(90.0))
    val R1_endEdge = Pose(107.0, 8.6, Math.toRadians(90.0))
    val R2_startEdge = Pose(129.0, 111.5, Math.toRadians(90.0))
    val R2_end = Pose(126.0, 103.0, Math.toRadians(90.0))


}