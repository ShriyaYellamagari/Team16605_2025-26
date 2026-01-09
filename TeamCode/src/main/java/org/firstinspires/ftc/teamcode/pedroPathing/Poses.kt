package org.firstinspires.ftc.teamcode.pedroPathing
import com.pedropathing.ftc.InvertedFTCCoordinates
import com.pedropathing.ftc.PoseConverter
import com.pedropathing.geometry.PedroCoordinates
import com.pedropathing.geometry.Pose
import dev.nextftc.core.units.Angle
import dev.nextftc.core.units.rad
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D
import kotlin.math.atan2

object Poses {

    // ------------- BLUE --------------
    val B1_startEdge = Pose(42.5, 8.6, Math.toRadians(90.0))
    val B1_endEdge = Pose(37.0, 8.6, Math.toRadians(90.0))

    val B1_start = Pose(56.0, 8.6, Math.toRadians(90.0))
    val B1_shoot = Pose(55.0, 19.5, Math.toRadians(110.0))
    val B1_tape1 = Pose(45.0, 36.0, Math.toRadians(180.0))
    val B1_pickup1 = Pose(20.0, 36.0, Math.toRadians(180.0))
    val B1_tape2 = Pose(45.0, 60.0, Math.toRadians(180.0))
    val B1_pickup2 = Pose(22.0, 60.0, Math.toRadians(180.0))
    val B1_end = Pose(39.0, 11.0, Math.toRadians(180.0))


    val gateAlign = Pose(22.0, 65.0, Math.toRadians(-180.0))
    val gatePush = Pose(17.0, 65.0, Math.toRadians(-180.0))


    val B2_startEdge = Pose(15.0, 111.5, Math.toRadians(90.0))
    val B2_endEdge = Pose(18.0, 104.0, Math.toRadians(90.0))

    val B2_start = Pose(18.25, 120.7, Math.toRadians(-35.7))
    val B2_shoot = Pose(48.0, 95.0, Math.toRadians(-45.0))
    val B2_tape1 = Pose(45.0, 84.0, Math.toRadians(180.0))
    val B2_pickup1 = Pose(20.0, 84.0, Math.toRadians(180.0))
    val B2_tape2 = Pose(45.0, 60.0, Math.toRadians(180.0))
    val B2_pickup2 = Pose(22.0, 60.0, Math.toRadians(180.0))
    val B2_end = Pose(18.0, 103.0, Math.toRadians(-90.0))



    val B_goal = PoseConverter.pose2DToPose(Pose2D(DistanceUnit.INCH, (-58.3727f).toDouble(),
        (-55.6425f).toDouble(),
        AngleUnit.RADIANS, 0.0), InvertedFTCCoordinates.INSTANCE).getAsCoordinateSystem(
        PedroCoordinates.INSTANCE)

    fun getAngleBlue(currentPose: Pose): Angle {
        return atan2(B_goal.y-currentPose.pose.x, B_goal.x-currentPose.pose.x).rad
    }






    // ------------- RED --------------

    val R1_startEdge = Pose(42.5, 8.6, Math.toRadians(90.0))
    val R1_endEdge = Pose(37.0, 8.6, Math.toRadians(90.0))
    val R2_startEdge = Pose(15.0, 111.5, Math.toRadians(90.0))
    val R2_endEdge = Pose(18.0, 104.0, Math.toRadians(90.0))

}