package ru.samsung.gamestudio.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import ru.samsung.gamestudio.BonusType;
import ru.samsung.gamestudio.GameResources;
import ru.samsung.gamestudio.GameSession;
import ru.samsung.gamestudio.GameSettings;
import ru.samsung.gamestudio.GameState;
import ru.samsung.gamestudio.MyGdxGame;
import ru.samsung.gamestudio.components.ButtonView;
import ru.samsung.gamestudio.components.ImageView;
import ru.samsung.gamestudio.components.LiveView;
import ru.samsung.gamestudio.components.MovingBackgroundView;
import ru.samsung.gamestudio.components.RecordsListView;
import ru.samsung.gamestudio.components.TextView;
import ru.samsung.gamestudio.managers.ContactManager;
import ru.samsung.gamestudio.managers.MemoryManager;
import ru.samsung.gamestudio.objects.BonusObject;
import ru.samsung.gamestudio.objects.BulletObject;
import ru.samsung.gamestudio.objects.ShipObject;
import ru.samsung.gamestudio.objects.TrashObject;

import java.util.ArrayList;

public class GameScreen extends ScreenAdapter {

    MyGdxGame myGdxGame;
    GameSession gameSession;
    ShipObject shipObject;

    ArrayList<TrashObject> trashArray;
    ArrayList<BulletObject> bulletArray;
    ArrayList<BonusObject> bonusArray;

    ContactManager contactManager;

    MovingBackgroundView backgroundView;
    ImageView topBlackoutView;
    LiveView liveView;
    TextView scoreTextView;
    TextView bonusStateTextView;
    ButtonView pauseButton;

    ImageView fullBlackoutView;
    TextView pauseTextView;
    ButtonView homeButton;
    ButtonView continueButton;

    TextView recordsTextView;
    RecordsListView recordsListView;
    ButtonView homeButton2;

    public GameScreen(MyGdxGame myGdxGame) {
        this.myGdxGame = myGdxGame;
        gameSession = new GameSession();

        contactManager = new ContactManager(myGdxGame.world);

        trashArray = new ArrayList<>();
        bulletArray = new ArrayList<>();
        bonusArray = new ArrayList<>();

        shipObject = new ShipObject(
                GameSettings.SCREEN_WIDTH / 2, 150,
                GameSettings.SHIP_WIDTH, GameSettings.SHIP_HEIGHT,
                GameResources.SHIP_IMG_PATH,
                myGdxGame.world
        );

        backgroundView = new MovingBackgroundView(GameResources.BACKGROUND_IMG_PATH);
        topBlackoutView = new ImageView(0, 1180, GameResources.BLACKOUT_TOP_IMG_PATH);
        liveView = new LiveView(305, 1215);
        scoreTextView = new TextView(myGdxGame.commonWhiteFont, 50, 1215);
        bonusStateTextView = new TextView(myGdxGame.commonWhiteFont, 50, 1168);
        pauseButton = new ButtonView(605, 1200, 46, 54, GameResources.PAUSE_IMG_PATH);

        fullBlackoutView = new ImageView(0, 0, GameResources.BLACKOUT_FULL_IMG_PATH);
        pauseTextView = new TextView(myGdxGame.largeWhiteFont, 282, 842, "Pause");
        homeButton = new ButtonView(138, 695, 200, 70, myGdxGame.commonBlackFont, GameResources.BUTTON_SHORT_BG_IMG_PATH, "Home");
        continueButton = new ButtonView(393, 695, 200, 70, myGdxGame.commonBlackFont, GameResources.BUTTON_SHORT_BG_IMG_PATH, "Continue");

        recordsListView = new RecordsListView(myGdxGame.commonWhiteFont, 690);
        recordsTextView = new TextView(myGdxGame.largeWhiteFont, 206, 842, "Last records");
        homeButton2 = new ButtonView(280, 365, 160, 70, myGdxGame.commonBlackFont, GameResources.BUTTON_SHORT_BG_IMG_PATH, "Home");
    }

    @Override
    public void show() {
        restartGame();
    }

    @Override
    public void render(float delta) {
        handleInput();

        if (gameSession.state == GameState.PLAYING) {
            if (gameSession.shouldSpawnTrash()) {
                TrashObject trashObject = new TrashObject(
                        GameSettings.TRASH_WIDTH, GameSettings.TRASH_HEIGHT,
                        GameResources.TRASH_IMG_PATH,
                        myGdxGame.world
                );
                trashArray.add(trashObject);
            }

            if (shipObject.needToShoot()) {
                spawnShot();
                if (myGdxGame.audioManager.isSoundOn) {
                    myGdxGame.audioManager.shootSound.play();
                }
            }

            myGdxGame.stepWorld();

            updateTrash();
            updateBonuses();
            updateBullets();

            if (!shipObject.isAlive()) {
                gameSession.endGame();
                recordsListView.setRecords(MemoryManager.loadRecordsTable());
            }

            backgroundView.move();
            gameSession.updateScore();
            scoreTextView.setText("Score: " + gameSession.getScore());
            bonusStateTextView.setText(getBonusStateText());
            liveView.setLeftLives(shipObject.getLiveLeft());
        }

        draw();
    }

    private void handleInput() {
        if (Gdx.input.isTouched()) {
            myGdxGame.touch = myGdxGame.camera.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));

            switch (gameSession.state) {
                case GameState.PLAYING:
                    if (pauseButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                        gameSession.pauseGame();
                    }
                    shipObject.move(myGdxGame.touch);
                    break;
                case GameState.PAUSED:
                    if (continueButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                        gameSession.resumeGame();
                    }
                    if (homeButton.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                        myGdxGame.setScreen(myGdxGame.menuScreen);
                    }
                    break;
                case GameState.ENDED:
                    if (homeButton2.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                        myGdxGame.setScreen(myGdxGame.menuScreen);
                    }
                    break;
            }
        }
    }

    private void draw() {
        myGdxGame.camera.update();
        myGdxGame.batch.setProjectionMatrix(myGdxGame.camera.combined);
        ScreenUtils.clear(Color.CLEAR);

        myGdxGame.batch.begin();
        backgroundView.draw(myGdxGame.batch);
        for (TrashObject trash : trashArray) {
            trash.draw(myGdxGame.batch);
        }
        for (BonusObject bonus : bonusArray) {
            bonus.draw(myGdxGame.batch);
        }
        shipObject.draw(myGdxGame.batch);
        for (BulletObject bullet : bulletArray) {
            bullet.draw(myGdxGame.batch);
        }
        topBlackoutView.draw(myGdxGame.batch);
        scoreTextView.draw(myGdxGame.batch);
        bonusStateTextView.draw(myGdxGame.batch);
        liveView.draw(myGdxGame.batch);
        pauseButton.draw(myGdxGame.batch);

        if (gameSession.state == GameState.PAUSED) {
            fullBlackoutView.draw(myGdxGame.batch);
            pauseTextView.draw(myGdxGame.batch);
            homeButton.draw(myGdxGame.batch);
            continueButton.draw(myGdxGame.batch);
        } else if (gameSession.state == GameState.ENDED) {
            fullBlackoutView.draw(myGdxGame.batch);
            recordsTextView.draw(myGdxGame.batch);
            recordsListView.draw(myGdxGame.batch);
            homeButton2.draw(myGdxGame.batch);
        }

        myGdxGame.batch.end();
    }

    private void updateTrash() {
        for (int i = 0; i < trashArray.size(); i++) {
            TrashObject trashObject = trashArray.get(i);
            boolean destroyed = !trashObject.isAlive();
            boolean hasToBeDestroyed = destroyed || !trashObject.isInFrame();

            if (destroyed) {
                gameSession.destructionRegistration();
                trySpawnBonus(trashObject);
                if (myGdxGame.audioManager.isSoundOn) {
                    myGdxGame.audioManager.explosionSound.play(0.2f);
                }
            }

            if (hasToBeDestroyed) {
                myGdxGame.world.destroyBody(trashObject.body);
                trashArray.remove(i--);
            }
        }
    }

    private void updateBonuses() {
        for (int i = 0; i < bonusArray.size(); i++) {
            BonusObject bonusObject = bonusArray.get(i);

            if (bonusObject.isCollected()) {
                applyBonus(bonusObject.bonusType);
            }

            if (bonusObject.isCollected() || !bonusObject.isInFrame()) {
                myGdxGame.world.destroyBody(bonusObject.body);
                bonusArray.remove(i--);
            }
        }
    }

    private void updateBullets() {
        for (int i = 0; i < bulletArray.size(); i++) {
            if (bulletArray.get(i).hasToBeDestroyed()) {
                myGdxGame.world.destroyBody(bulletArray.get(i).body);
                bulletArray.remove(i--);
            }
        }
    }

    private void restartGame() {
        for (int i = 0; i < trashArray.size(); i++) {
            myGdxGame.world.destroyBody(trashArray.get(i).body);
            trashArray.remove(i--);
        }

        for (int i = 0; i < bonusArray.size(); i++) {
            myGdxGame.world.destroyBody(bonusArray.get(i).body);
            bonusArray.remove(i--);
        }

        for (int i = 0; i < bulletArray.size(); i++) {
            myGdxGame.world.destroyBody(bulletArray.get(i).body);
            bulletArray.remove(i--);
        }

        if (shipObject != null) {
            myGdxGame.world.destroyBody(shipObject.body);
        }

        shipObject = new ShipObject(
                GameSettings.SCREEN_WIDTH / 2, 150,
                GameSettings.SHIP_WIDTH, GameSettings.SHIP_HEIGHT,
                GameResources.SHIP_IMG_PATH,
                myGdxGame.world
        );

        scoreTextView.setText("Score: 0");
        bonusStateTextView.setText(getBonusStateText());
        gameSession.startGame();
    }

    private void spawnShot() {
        createBullet(shipObject.getX(), shipObject.getY() + shipObject.height / 2);

        if (shipObject.getMultiShotLevel() >= 1) {
            createBullet(shipObject.getX() - shipObject.width / 3, shipObject.getY() + shipObject.height / 2);
            createBullet(shipObject.getX() + shipObject.width / 3, shipObject.getY() + shipObject.height / 2);
        }
        if (shipObject.getMultiShotLevel() >= 2) {
            createBullet(shipObject.getX() - shipObject.width * 2 / 3, shipObject.getY() + shipObject.height / 2);
            createBullet(shipObject.getX() + shipObject.width * 2 / 3, shipObject.getY() + shipObject.height / 2);
        }
    }

    private void createBullet(int x, int y) {
        BulletObject laserBullet = new BulletObject(
                x,
                y,
                GameSettings.BULLET_WIDTH,
                GameSettings.BULLET_HEIGHT,
                GameResources.BULLET_IMG_PATH,
                myGdxGame.world
        );
        bulletArray.add(laserBullet);
    }

    private void trySpawnBonus(TrashObject trashObject) {
        if (MathUtils.random() > GameSettings.BONUS_DROP_CHANCE) {
            return;
        }

        int bonusType = MathUtils.random(BonusType.COUNT - 1);
        BonusObject bonusObject = new BonusObject(
                trashObject.getX(),
                trashObject.getY(),
                getBonusTexturePath(bonusType),
                bonusType,
                myGdxGame.world
        );
        bonusArray.add(bonusObject);
    }

    private void applyBonus(int bonusType) {
        switch (bonusType) {
            case BonusType.MULTI_SHOT:
                shipObject.activateMultiShot();
                break;
            case BonusType.SHIELD:
                shipObject.addShieldCharge();
                break;
            case BonusType.RAPID_FIRE:
                shipObject.activateRapidFire();
                break;
        }
    }

    private String getBonusStateText() {
        StringBuilder text = new StringBuilder();

        if (shipObject.getShieldCharges() > 0) {
            text.append("Shield x").append(shipObject.getShieldCharges());
        }
        if (shipObject.isMultiShotActive()) {
            if (text.length() > 0) {
                text.append("  ");
            }
            text.append("Multi-shot x").append(shipObject.getMultiShotLevel());
        }
        if (shipObject.isRapidFireActive()) {
            if (text.length() > 0) {
                text.append("  ");
            }
            text.append("Rapid fire");
        }
        if (text.length() == 0) {
            return "Bonuses: none";
        }
        return text.toString();
    }

    private String getBonusTexturePath(int bonusType) {
        switch (bonusType) {
            case BonusType.MULTI_SHOT:
                return GameResources.MULTI_BONUS_IMG_PATH;
            case BonusType.SHIELD:
                return GameResources.SHIELD_BONUS_IMG_PATH;
            case BonusType.RAPID_FIRE:
                return GameResources.RAPID_BONUS_IMG_PATH;
            default:
                return GameResources.TRASH_IMG_PATH;
        }
    }
}
