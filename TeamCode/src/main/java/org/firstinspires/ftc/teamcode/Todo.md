TODO - Add section to Robot.java that differentiates
two different controllers and have two gamepad objects
to be able to be grabbed from Robot.java.
Then rewrite TestGamepadInput using the new Robot.java
changes.

TODO - Rewrite TestAprilTag troubleshoot why only one april tag is detected each image.

TODO - Calibrate odometry once the Pinpoint and both dead wheels are on the robot:
1. Add the Pinpoint to the robot configuration with the name in Constants.PINPOINT.
2. TestOdometry: check directions, then push 48 in to measure ODOMETRY_TICKS_PER_MM.
3. TuneOdometry: measure the pod offsets (the robot spins by itself).
4. TestOdometry again: drive around and come back to the start.
