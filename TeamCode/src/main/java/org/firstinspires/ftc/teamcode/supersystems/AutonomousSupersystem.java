package org.firstinspires.ftc.teamcode.supersystems;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.framework.Supersystem;
import org.firstinspires.ftc.teamcode.opmode.Autonymous;
import org.firstinspires.ftc.teamcode.robot.Constants;
import org.firstinspires.ftc.teamcode.robot.RobotContext;
import org.firstinspires.ftc.teamcode.subsystems.AutoDriveSubsystem;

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
    public String[] dfActive = new String[] {};
    public enum Decisions {
        nothing,
        next,
        abortToPark
    }
    public final DecisionFactors decisionFactors = new DecisionFactors();
    public Decisions makeDecisions() {
        // 1. Default values for data gathered by active factors
        boolean isCompleted = false;
        boolean isTimedOut = false;
        DecisionFactors.Intent deadlineIntent = DecisionFactors.Intent.nothing;

        // 2. Execute ONLY the active factors to gather data
        for (String factor : dfActive) {
            switch (factor) {
                case "completed":
                    isCompleted = decisionFactors.completed();
                    break;

                case "timeToTask":
                    isTimedOut = decisionFactors.timeToTask();
                    break;

                case "deadline":
                    deadlineIntent = decisionFactors.deadline();
                    break;
            }
        }

        return Decisions.nothing;
    }

    public static class DecisionFactors {
        public enum Intent {
            abortToPark,
            nothing
        }
        public boolean completed() {
            // Logic to check if current action finished
            return false;
        }
        public boolean timeToTask() {
            // Logic to check if current action exceeded its time limit
            return false;
        }
        public Intent deadline() {
            // Logic to compare match time left vs. time needed for remaining tasks
            return Intent.nothing;
        }
    }

    public void drive() {
        robot.drive.driveWithHeading(robot.autodrive.fb, robot.autodrive.lr, robot.autodrive.r, /*TODO: fix me */robot.position.getHeading());
    }
    public final Navigation navigation = new Navigation();
    public class Navigation {
        public Pose2D shootingPosition(){
            // where am i supposed to go to shoot?
            Pose2D output = new Pose2D(DistanceUnit.MM, 12.0, -24.0, AngleUnit.RADIANS, 1);
            return output;
        }
        public void buildPath() {
            AutoDriveSubsystem.Point start = new AutoDriveSubsystem.Point(robot.position.x, robot.position.y);
            AutoDriveSubsystem.Point end = new AutoDriveSubsystem.Point(target.getX(DistanceUnit.MM), target.getY(DistanceUnit.MM));
            AutoDriveSubsystem.Point control1 = end;
            AutoDriveSubsystem.Point control2 = end;
            robot.autodrive.followPath(new AutoDriveSubsystem.Path(start, control1, control2, end), Constants.Drive.MOTION_PROFILE, target.getHeading(AngleUnit.RADIANS));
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
