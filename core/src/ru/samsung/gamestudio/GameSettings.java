package ru.samsung.gamestudio;

public class GameSettings {

    public static final int SCREEN_WIDTH = 720;
    public static final int SCREEN_HEIGHT = 1280;

    public static final float STEP_TIME = 1f / 60f;
    public static final int VELOCITY_ITERATIONS = 6;
    public static final int POSITION_ITERATIONS = 6;
    public static final float SCALE = 0.05f;

    public static final float SHIP_FORCE_RATIO = 10;
    public static final float BONUS_FALL_VELOCITY = 14;
    public static final float BONUS_DROP_CHANCE = 0.2f;
    public static final long MULTI_SHOT_DURATION = 10000;
    public static final long RAPID_FIRE_DURATION = 10000;
    public static final int RAPID_FIRE_COOL_DOWN = 350;
    public static final int SHOT_SPREAD_SPEED = 55;

    public static float TRASH_VELOCITY = 20;
    public static long STARTING_TRASH_APPEARANCE_COOL_DOWN = 2000;
    public static int BULLET_VELOCITY = 200;
    public static int SHOOTING_COOL_DOWN = 1000;

    public static final short TRASH_BIT = 2;
    public static final short SHIP_BIT = 4;
    public static final short BULLET_BIT = 8;
    public static final short BONUS_BIT = 16;

    public static final int SHIP_WIDTH = 150;
    public static final int SHIP_HEIGHT = 150;
    public static final int TRASH_WIDTH = 140;
    public static final int TRASH_HEIGHT = 100;
    public static final int BULLET_WIDTH = 15;
    public static final int BULLET_HEIGHT = 45;
    public static final int BONUS_WIDTH = 110;
    public static final int BONUS_HEIGHT = 110;

    public static int selectedDifficulty = GameDifficulty.NORMAL;

    public static void applyDifficulty(int difficulty) {
        selectedDifficulty = difficulty;

        switch (difficulty) {
            case GameDifficulty.EASY:
                TRASH_VELOCITY = 14;
                STARTING_TRASH_APPEARANCE_COOL_DOWN = 2600;
                BULLET_VELOCITY = 220;
                SHOOTING_COOL_DOWN = 850;
                break;
            case GameDifficulty.HARD:
                TRASH_VELOCITY = 28;
                STARTING_TRASH_APPEARANCE_COOL_DOWN = 1500;
                BULLET_VELOCITY = 190;
                SHOOTING_COOL_DOWN = 1150;
                break;
            default:
                TRASH_VELOCITY = 20;
                STARTING_TRASH_APPEARANCE_COOL_DOWN = 2000;
                BULLET_VELOCITY = 200;
                SHOOTING_COOL_DOWN = 1000;
                break;
        }
    }
}
