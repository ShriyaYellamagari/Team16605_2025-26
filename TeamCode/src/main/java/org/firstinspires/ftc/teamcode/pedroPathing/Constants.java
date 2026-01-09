package org.firstinspires.ftc.teamcode.pedroPathing;

import com.pedropathing.control.FilteredPIDFCoefficients;
import com.pedropathing.control.PIDFCoefficients;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.FollowerConstants;
import com.pedropathing.ftc.FollowerBuilder;
import com.pedropathing.ftc.drivetrains.MecanumConstants;
import com.pedropathing.ftc.localization.Encoder;
import com.pedropathing.ftc.localization.constants.PinpointConstants;
import com.pedropathing.paths.PathConstraints;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
public class Constants {

    public static FollowerConstants followerConstants = new FollowerConstants()
            .mass(24/2.205)
            .forwardZeroPowerAcceleration(-48.54149398185433)
            .lateralZeroPowerAcceleration(-64.51153016163259)
            .translationalPIDFCoefficients(new PIDFCoefficients(0.08,0,0.01,0.04))
            .headingPIDFCoefficients(new PIDFCoefficients(2.5,0,0.13,0.05))
            .drivePIDFCoefficients(new FilteredPIDFCoefficients(0.03,0,0.00001,0.6,0.01))
            .centripetalScaling(0.000001)
            ;

    public static MecanumConstants driveConstants = new MecanumConstants()
            .maxPower(1.0)
            .rightFrontMotorName("front_Right")
            .rightRearMotorName("rear_Right")
            .leftRearMotorName("rear_Left")
            .leftFrontMotorName("front_Left")
            .leftFrontMotorDirection(DcMotorSimple.Direction.REVERSE)
            .leftRearMotorDirection(DcMotorSimple.Direction.FORWARD)
            .rightFrontMotorDirection(DcMotorSimple.Direction.FORWARD)
            .rightRearMotorDirection(DcMotorSimple.Direction.FORWARD)
            .useVoltageCompensation(true)
            .useBrakeModeInTeleOp(true)
            .xVelocity(67.97881647545523)
            .yVelocity(49.623122808501485)
            ;

    public static PinpointConstants localizerConstants = new PinpointConstants()
            .forwardPodY(0.375)
            .strafePodX(4.05)
            .distanceUnit(DistanceUnit.INCH)
            .hardwareMapName("pinpoint")
            .encoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD)
            .forwardEncoderDirection(GoBildaPinpointDriver.EncoderDirection.REVERSED)
            .strafeEncoderDirection(GoBildaPinpointDriver.EncoderDirection.REVERSED)
            ;


    public static PathConstraints pathConstraints = new PathConstraints(
            0.99,
            100,
            1.1,
            1
    );

    public static Follower createFollower(HardwareMap hardwareMap) {
        return new FollowerBuilder(followerConstants, hardwareMap)
                .pathConstraints(pathConstraints)
                .mecanumDrivetrain(driveConstants)
                .pinpointLocalizer(localizerConstants)
                .build();
    }

}


//    public static FollowerConstants followerConstants = new FollowerConstants()
//            .mass(24/2.205)
//            .forwardZeroPowerAcceleration(-47.73616775111556)
//            .lateralZeroPowerAcceleration(-62.82265819441674)
//            .translationalPIDFCoefficients(new PIDFCoefficients(0.04,0,0.015,0.02))
//            .headingPIDFCoefficients(new PIDFCoefficients(1,0,0.05,0.025))
//            .drivePIDFCoefficients(new FilteredPIDFCoefficients(0.035,0,0.0005,0.6,0.01))
//            .centripetalScaling(0.0007)
            ;

            /*.mass(12.4/2.205)
            .forwardZeroPowerAcceleration(-47.73616775111556)
            .lateralZeroPowerAcceleration(-62.82265819441674)
            .translationalPIDFCoefficients(new PIDFCoefficients(0.04,0,0.015,0.02))
            .headingPIDFCoefficients(new PIDFCoefficients(1,0,0.05,0.025))
            .drivePIDFCoefficients(new FilteredPIDFCoefficients(0.035,0,0.0005,0.6,0.01))
            .centripetalScaling(0.0007);
             */

            //.secondaryTranslationalPIDFCoefficients(new PIDFCoefficients())x
            //.secondaryDrivePIDFCoefficients(new FilteredPIDFCoefficients())

            //.useSecondaryTranslationalPIDF(true)
            //.useSecondaryHeadingPIDF(true)
            //.useSecondaryDrivePIDF(true);


/*
    public static MecanumConstants driveConstants = new MecanumConstants()
            .maxPower(1)
            .useVoltageCompensation(true)
            .useBrakeModeInTeleOp(true)
            .rightFrontMotorName("front_Right")
            .rightRearMotorName("rear_Right")
            .leftRearMotorName("rear_Left")
            .leftFrontMotorName("front_Left")
            .leftFrontMotorDirection(DcMotorSimple.Direction.FORWARD)
            .leftRearMotorDirection(DcMotorSimple.Direction.REVERSE)
            .rightFrontMotorDirection(DcMotorSimple.Direction.FORWARD)
            .rightRearMotorDirection(DcMotorSimple.Direction.FORWARD)

            .xVelocity(64.02604903574066)
            .yVelocity(56.79613921398254)

            ;

    public static PinpointConstants localizerConstants = new PinpointConstants()
            .forwardPodY(0.375)
            .strafePodX(4.05)
            .distanceUnit(DistanceUnit.INCH)
            .hardwareMapName("pinpoint")
            .encoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD)
            .forwardEncoderDirection(GoBildaPinpointDriver.EncoderDirection.REVERSED)
            .strafeEncoderDirection(GoBildaPinpointDriver.EncoderDirection.REVERSED)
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
 */



