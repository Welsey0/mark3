package org.firstinspires.ftc.teamcode.opmode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.robot.Constants;
import org.firstinspires.ftc.teamcode.robot.RobotContext;
import org.firstinspires.ftc.teamcode.subsystems.AutoDriveSubsystem;
import org.firstinspires.ftc.teamcode.supersystems.AutonomousSupersystem;

/**
 * Demonstration OpMode implementing basic mecanum drive.
 */

@TeleOp(name = "laith boutta lock in")
public class Autonymous extends OpMode {
    private RobotContext robot;
    public enum AutoState {
        gotopollinone,
        collectpollinone,
        gotonearsideshoot,
        shootnearside,
        gotopollintwo,
        collectpollintwo,
        gotofarsideshoot,
        shootfarside
        //yes i know this is cooked and it is temporary
    }

    private AutoState State = AutoState.gotopollinone;

    private AutonomousSupersystem auto;

    @Override
    public void init() {
        robot = RobotContext.builder(hardwareMap, telemetry)
                .withDrive()
                .withPosition(true, true)
                //.withShooter()
                .withAutoDrive()
                .build();
        robot.init();
        auto = new AutonomousSupersystem(robot);

    }

    @Override
    public void loop() {

        if (robot == null) {return;}

        switch (State) {
            case gotopollinone:
                robot.autonomous().followPath(new AutoDriveSubsystem.Path(new AutoDriveSubsystem.Point(0,0), new AutoDriveSubsystem.Point(333,0), new AutoDriveSubsystem.Point(666,0), new AutoDriveSubsystem.Point(1000,0)), new AutoDriveSubsystem.MotionProfile(800,800), 0);
                State = AutoState.gotonearsideshoot;
            break;
        }
        robot.periodic();
    }

    @Override
    public void stop() {
        if (robot != null) {
            robot.stop();
        }
    }

    private static double applyDeadband(double value) {
        double deadband = Constants.Drive.JOYSTICK_DEADZONE;
        if (Math.abs(value) <= deadband) return 0.0;
        return value > 0
                ? (value - deadband) / (1.0 - deadband)
                : (value + deadband) / (1.0 - deadband);
    }
}