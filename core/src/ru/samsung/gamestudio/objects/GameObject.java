package ru.samsung.gamestudio.objects;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.CircleShape;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.World;

import static ru.samsung.gamestudio.GameSettings.SCALE;

public class GameObject {

    public short cBits;

    public int width;
    public int height;

    public Body body;
    Texture texture;

    GameObject(String texturePath, int x, int y, int width, int height, short cBits, World world) {
        this(texturePath, x, y, width, height, cBits, world, false, (short) -1);
    }

    GameObject(String texturePath, int x, int y, int width, int height, short cBits, World world, boolean sensor, short maskBits) {
        this(texturePath, x, y, width, height, cBits, world, sensor, maskBits, false);
    }

    GameObject(String texturePath, int x, int y, int width, int height, short cBits, World world, boolean sensor, short maskBits, boolean keepAspectRatio) {
        this.cBits = cBits;

        texture = new Texture(texturePath);
        if (keepAspectRatio) {
            int[] fittedSize = fitInside(texture.getWidth(), texture.getHeight(), width, height);
            this.width = fittedSize[0];
            this.height = fittedSize[1];
        } else {
            this.width = width;
            this.height = height;
        }
        body = createBody(x, y, world, sensor, maskBits);
    }

    public void draw(SpriteBatch batch) {
        batch.draw(texture,
                getX() - (width / 2f),
                getY() - (height / 2f),
                width,
                height);
    }

    public void hit() {
    }

    public int getX() {
        return (int) (body.getPosition().x / SCALE);
    }

    public int getY() {
        return (int) (body.getPosition().y / SCALE);
    }

    public void setX(int x) {
        body.setTransform(x * SCALE, body.getPosition().y, 0);
    }

    public void setY(int y) {
        body.setTransform(body.getPosition().x, y * SCALE, 0);
    }

    private Body createBody(float x, float y, World world, boolean sensor, short maskBits) {
        BodyDef def = new BodyDef();
        def.type = BodyDef.BodyType.DynamicBody;
        def.fixedRotation = true;
        Body body = world.createBody(def);

        CircleShape circleShape = new CircleShape();
        circleShape.setRadius(Math.max(width, height) * SCALE / 2f);

        FixtureDef fixtureDef = new FixtureDef();
        fixtureDef.shape = circleShape;
        fixtureDef.density = 0.1f;
        fixtureDef.friction = 1f;
        fixtureDef.isSensor = sensor;
        fixtureDef.filter.categoryBits = cBits;
        fixtureDef.filter.maskBits = maskBits;

        Fixture fixture = body.createFixture(fixtureDef);
        fixture.setUserData(this);
        circleShape.dispose();

        body.setTransform(x * SCALE, y * SCALE, 0);
        return body;
    }

    private int[] fitInside(int textureWidth, int textureHeight, int maxWidth, int maxHeight) {
        float textureRatio = (float) textureWidth / textureHeight;
        float maxRatio = (float) maxWidth / maxHeight;

        int fittedWidth;
        int fittedHeight;

        if (textureRatio > maxRatio) {
            fittedWidth = maxWidth;
            fittedHeight = Math.max(1, Math.round(maxWidth / textureRatio));
        } else {
            fittedHeight = maxHeight;
            fittedWidth = Math.max(1, Math.round(maxHeight * textureRatio));
        }

        return new int[]{fittedWidth, fittedHeight};
    }
}
