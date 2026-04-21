package ru.samsung.gamestudio.objects;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import ru.samsung.gamestudio.GameSettings;

public class BonusObject extends GameObject {

    public final int bonusType;
    private boolean collected;

    public BonusObject(int x, int y, String texturePath, int bonusType, World world) {
        super(
                texturePath,
                x,
                y,
                GameSettings.BONUS_WIDTH,
                GameSettings.BONUS_HEIGHT,
                GameSettings.BONUS_BIT,
                world,
                true,
                GameSettings.SHIP_BIT,
                true
        );
        this.bonusType = bonusType;
        body.setLinearVelocity(new Vector2(0, -GameSettings.BONUS_FALL_VELOCITY));
    }

    public boolean isCollected() {
        return collected;
    }

    public boolean isInFrame() {
        return getY() + height / 2 > 0;
    }

    @Override
    public void hit() {
        collected = true;
    }
}
