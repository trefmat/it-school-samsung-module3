package ru.samsung.gamestudio.objects;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import ru.samsung.gamestudio.GameSettings;

public class BulletObject extends GameObject {

    public boolean wasHit;

    public BulletObject(int x, int y, int width, int height, String texturePath, World world) {
        this(x, y, width, height, texturePath, world, 0, GameSettings.BULLET_VELOCITY);
    }

    public BulletObject(int x, int y, int width, int height, String texturePath, World world, int velocityX, int velocityY) {
        super(texturePath, x, y, width, height, GameSettings.BULLET_BIT, world);
        body.setLinearVelocity(new Vector2(velocityX, velocityY));
        body.setBullet(true);
        wasHit = false;
    }

    public boolean hasToBeDestroyed() {
        return wasHit || getY() - height / 2 > GameSettings.SCREEN_HEIGHT
                || getX() + width / 2 < 0 || getX() - width / 2 > GameSettings.SCREEN_WIDTH;
    }

    @Override
    public void hit() {
        wasHit = true;
    }
}
