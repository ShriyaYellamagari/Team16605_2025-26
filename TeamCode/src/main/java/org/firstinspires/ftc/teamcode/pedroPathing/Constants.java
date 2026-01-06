package org.firstinspires.ftc.teamcode.pedroPathing;

import com.pedropathing.control.FilteredPIDFCoefficients;
import com.pedropathing.control.PIDFCoefficients;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.FollowerConstants;
import com.pedropathing.ftc.FollowerBuilder;
import com.pedropathing.ftc.drivetrains.MecanumConstants;
import com.pedropathing.ftc.localization.constants.PinpointConstants;
import com.pedropathing.paths.PathConstraints;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class Constants {
    public static FollowerConstants followerConstants = new FollowerConstants()
                        /*.mass(12.4/2.205)
            .forwardZeroPowerAcceleration(-47.73616775111556)
            .lateralZeroPowerAcceleration(-62.82265819441674)
            .translationalPIDFCoefficients(new PIDFCoefficients(0.04,0,0.015,0.02))
            .headingPIDFCoefficients(new PIDFCoefficients(1,0,0.05,0.025))
            .drivePIDFCoefficients(new FilteredPIDFCoefficients(0.035,0,0.0005,0.6,0.01))
            .centripetalScaling(0.0007);

            //.secondaryTranslationalPIDFCoefficients(new PIDFCoefficients())x
            //.secondaryDrivePIDFCoefficients(new FilteredPIDFCoefficients())

    //.useSecondaryTranslationalPIDF(true)
            //.useSecondaryHeadingPIDF(true)
            //.useSecondaryDrivePIDF(true);*/


            ;


    public static MecanumConstants driveConstants = new MecanumConstants()
            .maxPower(1)
            .useVoltageCompensation(true)
            .useBrakeModeInTeleOp(true)

            /*.rightFrontMotorName("front_Right")
            .rightRearMotorName("rear_Right")
            .leftRearMotorName("rear_Left")
            .leftFrontMotorName("front_Left")
            .leftFrontMotorDirection(DcMotorSimple.Direction.FORWARD)
            .leftRearMotorDirection(DcMotorSimple.Direction.FORWARD)
            .rightFrontMotorDirection(DcMotorSimple.Direction.REVERSE)
            .rightRearMotorDirection(DcMotorSimple.Direction.FORWARD)
            .xVelocity(64.02604903574066)
            .useBrakeModeInTeleOp(true)
            .yVelocity(56.79613921398254);
//            .useVoltageCompensation(true)*/
            ;

    public static PinpointConstants localizerConstants = new PinpointConstants()
            .distanceUnit(DistanceUnit.INCH)
            .hardwareMapName("pinpoint")
            .encoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD)
            .forwardEncoderDirection(GoBildaPinpointDriver.EncoderDirection.FORWARD)
            .strafeEncoderDirection(GoBildaPinpointDriver.EncoderDirection.FORWARD)

            /*.forwardPodY(-10.5/2.54)
            .strafePodX(0.5/2.54)*/

            ;

    public static PathConstraints pathConstraints = new PathConstraints(
            0.99,
            100,
            1.4,
            1);

    public static Follower createFollower(HardwareMap hardwareMap) {
        return new FollowerBuilder(followerConstants, hardwareMap)
                .pathConstraints(pathConstraints)
                .mecanumDrivetrain(driveConstants)
                .pinpointLocalizer(localizerConstants)
                .build();
    }
}
