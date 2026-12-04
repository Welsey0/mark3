package org.firstinspires.ftc.teamcode.supersystems;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.framework.Supersystem;
import org.firstinspires.ftc.teamcode.robot.RobotContext;

/**
 * Autonomous convenience layer. The opmode owns the step switch and decides
 * when to call these methods; this class only coordinates selected subsystems.
 */
public final class AutonomousSupersystem implements Supersystem {

    private RobotContext robot;

    public AutonomousSupersystem(RobotContext robotcontext){
        robot = robotcontext;
    }
    public Pose2D target;
    public double timeForTask;

    public void makeDecisions() {

    }

    public void drive() {
        robot.drive.driveWithHeading(robot.autonomous.fb, robot.autonomous.lr, robot.autonomous.r robot.position);
    }
    public final Dynamic dynamic = new Dynamic();
    public class Dynamic {
        public Pose2D shootingPosition(){
            // where am i supposed to go to shoot?
            Pose2D output = new Pose2D(DistanceUnit.MM, 12.0, -24.0, AngleUnit.RADIANS, 1);
            return output;
        }
    }

    public void stopAll() {
        robot.stop();
    }

    @Override
    public void stop() {
        stopAll();
    }
}
