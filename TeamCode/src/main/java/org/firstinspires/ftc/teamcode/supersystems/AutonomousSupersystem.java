package org.firstinspires.ftc.teamcode.supersystems;

import org.firstinspires.ftc.teamcode.framework.Supersystem;
import org.firstinspires.ftc.teamcode.framework.RobotInitializationException;
import org.firstinspires.ftc.teamcode.robot.RobotContext;
import org.firstinspires.ftc.teamcode.subsystems.AutoDriveSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.DriveSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.PositionSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.ShooterSubsystem;

/**
 * Autonomous convenience layer. The opmode owns the step switch and decides
 * when to call these methods; this class only coordinates selected subsystems.
 */
public final class AutonomousSupersystem implements Supersystem {

    private RobotContext robot;

    public AutonomousSupersystem(RobotContext robotcontext){
        robot = robotcontext;
    }


    public AutoDriveSubsystem drive() {
        return robot;
    }

    public DriveSubsystem drivetrain() {
        return drivetrain;
    }

    public PositionSubsystem position() {
        return position;
    }

    public ShooterSubsystem shooter() {
        return shooter;
    }

    public void stopAll() {
        robot.stop();
    }

    @Override
    public void stop() {
        stopAll();
    }
}
