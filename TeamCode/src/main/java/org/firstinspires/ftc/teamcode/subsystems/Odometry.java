package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.Constants;

/**
 * Tracks where the robot is on the field using two dead wheels and the
 * goBILDA Pinpoint Odometry Computer.
 * <p>
 * The dead wheels plug into the Pinpoint (not the Control Hub), and the Pinpoint has
 * its own IMU for heading. It does the position math itself about 1500 times a second
 * and we read the result over I2C.
 * <p>
 * Coordinate system (same as the Pinpoint):
 * <ul>
 *     <li>The robot starts at (0, 0) with heading 0.</li>
 *     <li>+X is the direction the robot was facing at the start (forward).</li>
 *     <li>+Y is to the robot's left at the start.</li>
 *     <li>Heading is in degrees, counter-clockwise (turning left) is positive, from -180 to 180.</li>
 * </ul>
 * Units: x and y are in inches, heading is in degrees.
 * <p>
 * The numbers that describe our pods (ticks per mm, pod offsets, encoder directions)
 * live in Constants. Setup order (it matters, each step needs the one before it):
 * <ol>
 *     <li>TestOdometry: check that X goes up when pushed forward and Y goes up when pushed
 *         left. Flip X_POD_DIRECTION / Y_POD_DIRECTION in Constants if not.</li>
 *     <li>TestOdometry: push the robot 48 in to measure ODOMETRY_TICKS_PER_MM.
 *         If this is wrong, the offsets in the next step come out wrong too.</li>
 *     <li>TuneOdometry: the robot spins in place and measures the pod offsets.
 *         Copy them into X_POD_OFFSET_MM / Y_POD_OFFSET_MM in Constants.</li>
 *     <li>TestOdometry again: turning in place should barely change X and Y.</li>
 * </ol>
 * The Pinpoint is optional: Robot.odometry is null without one. When something is unplugged the
 * position just stops changing, so check {@link #isReady()} before trusting it.
 */
public class Odometry {
    private final GoBildaPinpointDriver pinpoint;

    // Latest position, updated by update(). Inches and degrees.
    private double x = 0;
    private double y = 0;
    private double heading = 0;

    public Odometry(GoBildaPinpointDriver pinpoint) {
        this.pinpoint = pinpoint;
        configure();
    }

    /**
     * Tells the Pinpoint about our dead wheels. Runs once, from the constructor.
     * They are sent every time the robot starts, so the Pinpoint always matches Constants.
     */
    private void configure() {
        pinpoint.setEncoderResolution(Constants.ODOMETRY_TICKS_PER_MM, DistanceUnit.MM);
        pinpoint.setEncoderDirections(Constants.X_POD_DIRECTION, Constants.Y_POD_DIRECTION);
        setPodOffsets(Constants.X_POD_OFFSET_MM, Constants.Y_POD_OFFSET_MM);
    }

    /**
     * Tells the Pinpoint where the dead wheels are. Normally only configure() calls this
     * with the numbers from Constants; TuneOdometry sets them to 0 while it measures.
     *
     * @param xOffsetMm How far LEFT of center the X (forward) pod is. Right of center is negative.
     * @param yOffsetMm How far FORWARD of center the Y (strafe) pod is. Behind center is negative.
     */
    public void setPodOffsets(double xOffsetMm, double yOffsetMm) {
        pinpoint.setOffsets(xOffsetMm, yOffsetMm, DistanceUnit.MM);
    }

    /**
     * Sets the position to (0, 0) heading 0 and recalibrates the Pinpoint's IMU.
     * The robot MUST be completely still while this runs (about 0.25 seconds).
     * Call it during init, never while driving.
     */
    public void reset() {
        pinpoint.resetPosAndIMU();
        x = 0;
        y = 0;
        heading = 0;
    }

    /**
     * Tells the odometry where the robot is. Use for an autonomous starting
     * position that isn't (0, 0), or to correct the position from an AprilTag.
     *
     * @param x       Inches.
     * @param y       Inches.
     * @param heading Degrees, counter-clockwise positive.
     */
    public void setPose(double x, double y, double heading) {
        pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, x, y, AngleUnit.DEGREES, heading));
        // Also save it here so getX/getY/getHeading are right before the next update().
        this.x = x;
        this.y = y;
        this.heading = heading;
    }

    /**
     * Reads the newest data from the Pinpoint. Call this once at the top of every loop,
     * before using getX(), getY(), getHeading() or any of the diagnostic getters.
     */
    public void update() {
        // Reads position, encoders and status from the Pinpoint in one I2C read.
        pinpoint.update();

        // The Pinpoint already did the odometry math; we just copy its answer.
        Pose2D position = pinpoint.getPosition();
        x = position.getX(DistanceUnit.INCH);
        y = position.getY(DistanceUnit.INCH);
        heading = position.getHeading(AngleUnit.DEGREES);
    }

    // ----- Position -----

    /** @return Inches forward from the starting point. */
    public double getX() {
        return x;
    }

    /** @return Inches left of the starting point. */
    public double getY() {
        return y;
    }

    /** @return Degrees, counter-clockwise positive, -180 to 180. */
    public double getHeading() {
        return heading;
    }

    /** @return The position as one object (useful later for path following). */
    public Pose2D getPose() {
        return new Pose2D(DistanceUnit.INCH, x, y, AngleUnit.DEGREES, heading);
    }

    // ----- Diagnostics ----- (values only change after update() has been called)

    /**
     * @return True if the last update() got good data. False while calibrating, when a dead wheel
     * is unplugged, or when the Pinpoint does not answer; the position is not reliable then.
     */
    public boolean isReady() {
        return getStatus() == GoBildaPinpointDriver.DeviceStatus.READY;
    }

    /** @return READY when working. CALIBRATING right after reset. FAULT_... names the problem (e.g. a pod unplugged). */
    public GoBildaPinpointDriver.DeviceStatus getStatus() {
        return pinpoint.getDeviceStatus();
    }

    /** @return Raw encoder count of the X (forward) dead wheel. Should go up when the robot moves forward. */
    public int getRawX() {
        return pinpoint.getEncoderX();
    }

    /** @return Raw encoder count of the Y (strafe) dead wheel. Should go up when the robot moves left. */
    public int getRawY() {
        return pinpoint.getEncoderY();
    }

    /** @return How many times per second the Pinpoint does its own math (normally 900 to 2000). */
    public double getFrequency() {
        return pinpoint.getFrequency();
    }
}
