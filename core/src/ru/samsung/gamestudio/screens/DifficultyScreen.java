package ru.samsung.gamestudio.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import ru.samsung.gamestudio.GameDifficulty;
import ru.samsung.gamestudio.GameResources;
import ru.samsung.gamestudio.GameSettings;
import ru.samsung.gamestudio.MyGdxGame;
import ru.samsung.gamestudio.components.ButtonView;
import ru.samsung.gamestudio.components.ImageView;
import ru.samsung.gamestudio.components.MovingBackgroundView;
import ru.samsung.gamestudio.components.TextView;

public class DifficultyScreen extends ScreenAdapter {

    MyGdxGame myGdxGame;

    MovingBackgroundView backgroundView;
    TextView titleView;
    TextView currentDifficultyView;
    ImageView blackoutView;
    ButtonView easyButtonView;
    ButtonView normalButtonView;
    ButtonView hardButtonView;
    ButtonView backButtonView;

    public DifficultyScreen(MyGdxGame myGdxGame) {
        this.myGdxGame = myGdxGame;

        backgroundView = new MovingBackgroundView(GameResources.BACKGROUND_IMG_PATH);
        titleView = new TextView(myGdxGame.largeWhiteFont, 178, 950, "Difficulty");
        currentDifficultyView = new TextView(myGdxGame.commonWhiteFont, 190, 880);
        blackoutView = new ImageView(85, 350, GameResources.BLACKOUT_MIDDLE_IMG_PATH);
        easyButtonView = new ButtonView(140, 690, 440, 70, myGdxGame.commonBlackFont, GameResources.BUTTON_LONG_BG_IMG_PATH, "easy");
        normalButtonView = new ButtonView(140, 595, 440, 70, myGdxGame.commonBlackFont, GameResources.BUTTON_LONG_BG_IMG_PATH, "normal");
        hardButtonView = new ButtonView(140, 500, 440, 70, myGdxGame.commonBlackFont, GameResources.BUTTON_LONG_BG_IMG_PATH, "hard");
        backButtonView = new ButtonView(280, 405, 160, 70, myGdxGame.commonBlackFont, GameResources.BUTTON_SHORT_BG_IMG_PATH, "back");
    }

    @Override
    public void show() {
        currentDifficultyView.setText("current: " + getDifficultyTitle(GameSettings.selectedDifficulty));
    }

    @Override
    public void render(float delta) {
        handleInput();

        myGdxGame.camera.update();
        myGdxGame.batch.setProjectionMatrix(myGdxGame.camera.combined);
        ScreenUtils.clear(Color.CLEAR);

        myGdxGame.batch.begin();
        backgroundView.draw(myGdxGame.batch);
        titleView.draw(myGdxGame.batch);
        blackoutView.draw(myGdxGame.batch);
        currentDifficultyView.draw(myGdxGame.batch);
        easyButtonView.draw(myGdxGame.batch);
        normalButtonView.draw(myGdxGame.batch);
        hardButtonView.draw(myGdxGame.batch);
        backButtonView.draw(myGdxGame.batch);
        myGdxGame.batch.end();
    }

    private void handleInput() {
        if (Gdx.input.justTouched()) {
            myGdxGame.touch = myGdxGame.camera.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));

            if (easyButtonView.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                startGame(GameDifficulty.EASY);
            }
            if (normalButtonView.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                startGame(GameDifficulty.NORMAL);
            }
            if (hardButtonView.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                startGame(GameDifficulty.HARD);
            }
            if (backButtonView.isHit(myGdxGame.touch.x, myGdxGame.touch.y)) {
                myGdxGame.setScreen(myGdxGame.menuScreen);
            }
        }
    }

    private void startGame(int difficulty) {
        GameSettings.applyDifficulty(difficulty);
        myGdxGame.setScreen(myGdxGame.gameScreen);
    }

    private String getDifficultyTitle(int difficulty) {
        switch (difficulty) {
            case GameDifficulty.EASY:
                return "easy";
            case GameDifficulty.HARD:
                return "hard";
            default:
                return "normal";
        }
    }
}
