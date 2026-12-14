package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.rev.RevColorSensorV3;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.ColorSensor;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;

@TeleOp(name="TeleopBlue", group="Linear OpMode")
public class TeleopBlue extends LinearOpMode {
    //Electronic Variables
    //Extras
    private Limelight3A limelight;
    //Motors
    private DcMotorEx Shooter;
    private DcMotorEx turret;
    private DcMotor intake;
    private DcMotor LFront;
    private DcMotor RFront;
    private DcMotor LBack;
    private DcMotor RBack;
    private DcMotor Transfer;
    private RevColorSensorV3 ballreader;

    private Servo Backboard;

    @Override
    public void runOpMode() throws InterruptedException {
        //References to Electronics
        ballreader = hardwareMap.get(RevColorSensorV3.class, "ballreader");
        //Servos
        Backboard = hardwareMap.get(Servo.class, "Backboard");
        //Motors
        intake = hardwareMap.get(DcMotor.class, "intake");
        LFront = hardwareMap.get(DcMotor.class, "leftfront");
        RFront = hardwareMap.get(DcMotor.class, "rightfront");
        LBack = hardwareMap.get(DcMotor.class, "leftback");
        RBack = hardwareMap.get(DcMotor.class, "rightback");
        turret = hardwareMap.get(DcMotorEx.class, "turret");
        Shooter = hardwareMap.get(DcMotorEx.class, "Shooter");
        Transfer = hardwareMap.get(DcMotor.class, "Transfer");
        //LimeLight3A
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.pipelineSwitch(0);
        limelight.start();
        //Variables
        //Booleans
        boolean shooterOn = false;
        boolean OnOffShooter = false;
        boolean autoAiming = false;
        boolean turretdirection = true;
        boolean autoaimingtoggle = true;
        boolean autoaimingavailability = true;
        boolean turrettoggle = true;
//        true means forward
        //Modes
        //Numbers
        double velocity = 1000;
        //Setup for Electronics
        //Motors
        LFront.setDirection(DcMotor.Direction.FORWARD);
        LBack.setDirection(DcMotor.Direction.FORWARD);
        RFront.setDirection(DcMotor.Direction.REVERSE);
        RBack.setDirection(DcMotor.Direction.FORWARD);
        Backboard.setDirection(Servo.Direction.REVERSE);
        turret.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        waitForStart();
        //PIDF Coefficients
        Shooter.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(8.075, 0, 0, 14));
        //Do turret PIDF Later
        //Opmode rules
        while (opModeIsActive()) {
            int turretposition = turret.getCurrentPosition();
//            Color Sensor Variables
            int r = ballreader.red();
            int g = ballreader.green();
            int b = ballreader.blue();
            int rgb = r+g+b;
            double rPercent = (double) r /rgb;
            double gPercent = (double) g /rgb;
            double bPercent = (double) b /rgb;
            ApplyInputToMotors(gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x, LFront, RFront, LBack, RBack);
            //LimeLight3A Uses
            LLResult result = limelight.getLatestResult();
            if (result != null && autoaimingavailability) {
                if (result.isValid()) {
                    //Goes through all the Tags
                    for (LLResultTypes.FiducialResult tag : result.getFiducialResults()) {
                        int tagId = tag.getFiducialId();
                        //Checks if the tag is not the Obelisk
                        if (tagId == 38 || tagId == 39 || tagId == 40 || tagId == 41 || tagId == 42 || tagId == 43 || tagId == 44 || tagId == 45) {
                            double x = result.getTx();//Tag X Position
                            double a = result.getTa();//Tag Area
                            autoAiming = true;
                            //Auto Aiming Code
                            if (autoAiming) {
                                if (turretposition < 0.4 && turretposition > -0.4) {
                                    if (turretdirection && turrettoggle) {
                                        turret.setDirection(DcMotor.Direction.REVERSE);
                                        turretdirection = false;
                                        turrettoggle = false;
                                    } else if (!turretdirection && turrettoggle) {
                                        turret.setDirection(DcMotorSimple.Direction.FORWARD);
                                        turretdirection = true;
                                        turrettoggle = false;
                                    } else {
                                        turrettoggle = true;
                                    }
                                } else if (x > 1.1) {
                                    TurretLeft(turret);
                                } else if (x < -1.1) {
                                    TurretRight(turret);
                                } else if (x > -0.5 && x < 0.5){
                                    TurretStop(turret);
                                    autoAiming = false;
                                }
                            }
//                            Auto-Velocity Code
                            velocity = 1325 - ((195 * a) - 30);
                        } else {
                            //Stops if there is no April Tag
                            autoAiming = false;
                        }
                    }
                }
            }

            if (autoaimingavailability && gamepad2.b && autoaimingtoggle) {
                autoaimingavailability = false;
                autoAiming = false;
                autoaimingtoggle = false;
            } else if (!autoaimingavailability && gamepad2.b && autoaimingtoggle) {
                autoaimingavailability = true;
                autoAiming = true;
                autoaimingtoggle = false;
            } else{
                autoaimingtoggle = true;
            }

                if (turretdirection) {
                    if (gamepad2.dpad_left) {
                        turret.setPower(-0.4);
                    } else if (gamepad2.dpad_right) {
                        turret.setPower(0.4);
                    } else {
                        turret.setPower(0);
                    }
                }
                if (!turretdirection) {
                    if (gamepad2.dpad_left) {
                        turret.setPower(0.4);
                    } else if (gamepad2.dpad_right) {
                        turret.setPower(-0.4);
                    } else {
                        turret.setPower(0);
                    }
                }

            if (gamepad2.right_trigger != 0 || rPercent > 0.4 && rPercent < 0.55 || bPercent > 0.67 && bPercent < 0.69) {
                Backboard.setPosition(0);
                if (!autoAiming){
                velocity = 1250;
                }
            } else if (gamepad2.right_trigger == 0 || gPercent > 0.28 && gPercent < 0.33) {
                Backboard.setPosition(0.35);
                if (!autoAiming) {
                    velocity = 1000;
                }
            }
            if (gamepad2.right_bumper) {
                Transfer.setPower(0.75);
            } else if (gamepad2.left_bumper) {
                Transfer.setPower(-0.75);
            } else {
                Transfer.setPower(0);
            }


            //Driving

            //Shooter On Off
                if (!OnOffShooter) {
                    if (gamepad2.x) {
                        OnOffShooter = true;
                        shooterOn = !shooterOn;
                    }
                } else {
                    if (!gamepad2.x) {
                        OnOffShooter = false;
                    }
                }
                //Intake
                if (gamepad1.right_trigger > 0) {
                    intake.setPower(1);
                } else if (gamepad1.left_trigger > 0) {
                    intake.setPower(1);
                } else if (gamepad1.right_bumper) {
                    intake.setPower(-1);
                } else if (gamepad1.left_bumper) {
                    intake.setPower(-1);
                } else {
                    intake.setPower(0);
                }

                //Change Drive Mode

                //Apply Powers
                //Applies power to the shooter
                if (shooterOn) {
                    Shooter.setVelocity(getVelocity(velocity));
                } else {//Turn off shooter
                    if (OnOffShooter) {
                        Shooter.setVelocity(0);
                        Shooter.setVelocity(-10);
                        sleep(400);
                        Shooter.setVelocity(0);
                    }
                }


                //Telemetry
                //Shooter
                telemetry.addData("Velocity: ", velocity);
                telemetry.addData("Shooter On: ", shooterOn);
                telemetry.addData("Turret Position", turretposition);
                telemetry.addData("rpercent", rPercent);
                telemetry.addData("bpercent", bPercent);
                telemetry.addData("gpercent", gPercent);
                telemetry.update();

        }
    }

    private static double getVelocity(double velocity) {
        return velocity;
    }

    //Applies input to the Drive Motors
    public static void ApplyInputToMotors(double Ly, double Lx, double Rx, DcMotor LFront, DcMotor RFront, DcMotor LBack, DcMotor RBack) {
        // Deleted this line which was previously "double Rx, String;" 2 indents forward
        {
            //Inputs
            //Computing Powers
            double LeftFrontWheel = Ly - Lx - Rx;
            double RightFrontWheel = Ly + Lx + Rx;
            double LeftBackWheel = Ly + Lx - Rx;
            double RightBackWheel = Ly - Lx + Rx;

            //Applying Power the Drive Train
            LFront.setPower(LeftFrontWheel);
            RFront.setPower(RightFrontWheel);
            LBack.setPower(LeftBackWheel);
            RBack.setPower(RightBackWheel);
        }
    }

    //Turn turret right
    public static void TurretRight(DcMotorEx turret) {
        double power = .35;
        //Applying Power the turret
        turret.setPower(power);
    }

    //Turn turret left
    public static void TurretLeft(DcMotorEx turret) {
        double power = .35;
        //Applying Power the turret
        turret.setPower(-power);
    }

    //Stop turret
    public static void TurretStop(DcMotorEx turret) {
        //Applying Power the turret
        turret.setPower(0);
    }
}


