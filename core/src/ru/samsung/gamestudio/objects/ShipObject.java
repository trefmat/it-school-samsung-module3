package ru.samsung.gamestudio.objects;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.TimeUtils;
import ru.samsung.gamestudio.GameSettings;

public class ShipObject extends GameObject {

    long lastShotTime;
    long multiShotEndTime;
    long rapidFireEndTime;
    int livesLeft;
    int shieldCharges;
    int multiShotLevel;

    public ShipObject(int x, int y, int width, int height, String texturePath, World world) {
        super(texturePath, x, y, width, height, GameSettings.SHIP_BIT, world);
        body.setLinearDamping(10);
        livesLeft = 3;
    }

    public int getLiveLeft() {
        return livesLeft;
    }

    public int getShieldCharges() {
        return shieldCharges;
    }

    public int getMultiShotLevel() {
        if (multiShotEndTime <= TimeUtils.millis()) {
            multiShotLevel = 0;
        }
        return multiShotLevel;
    }

    @Override
    public void draw(SpriteBatch batch) {
        putInFrame();
        super.draw(batch);
    }

    public void move(Vector3 vector3) {
        body.applyForceToCenter(new Vector2(
                        (vector3.x - getX()) * GameSettings.SHIP_FORCE_RATIO,
                        (vector3.y - getY()) * GameSettings.SHIP_FORCE_RATIO),
                true
        );
    }

    public boolean needToShoot() {
        if (TimeUtils.millis() - lastShotTime >= getCurrentShootingCoolDown()) {
            lastShotTime = TimeUtils.millis();
            return true;
        }
        return false;
    }

    public void addShieldCharge() {
        shieldCharges += 1;
    }

    public void activateMultiShot() {
        multiShotLevel = Math.min(2, getMultiShotLevel() + 1);
        multiShotEndTime = TimeUtils.millis() + GameSettings.MULTI_SHOT_DURATION;
    }

    public void activateRapidFire() {
        rapidFireEndTime = TimeUtils.millis() + GameSettings.RAPID_FIRE_DURATION;
    }

    public boolean isMultiShotActive() {
        return getMultiShotLevel() > 0;
    }

    public boolean isRapidFireActive() {
        return rapidFireEndTime > TimeUtils.millis();
    }

    @Override
    public void hit() {
        if (shieldCharges > 0) {
            shieldCharges -= 1;
            return;
        }
        livesLeft -= 1;
    }

    public boolean isAlive() {
        return livesLeft > 0;
    }

    private void putInFrame() {
        if (getY() > GameSettings.SCREEN_HEIGHT / 2f - height / 2f) {
            setY((int) (GameSettings.SCREEN_HEIGHT / 2f - height / 2f));
        }
        if (getY() <= height / 2f) {
            setY(height / 2);
        }
        if (getX() < -width / 2f) {
            setX(GameSettings.SCREEN_WIDTH);
        }
        if (getX() > GameSettings.SCREEN_WIDTH + width / 2f) {
            setX(0);
        }
    }

    private int getCurrentShootingCoolDown() {
        if (isRapidFireActive()) {
            return GameSettings.RAPID_FIRE_COOL_DOWN;
        }
        return GameSettings.SHOOTING_COOL_DOWN;
    }
}
