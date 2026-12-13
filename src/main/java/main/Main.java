package main;

import gui.BackgroundMusic;
import gui.GamePane;
import gui.HomePane;
import gui.LevelSelectPane;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import logic.GameLogic;

/** Starts the JavaFX application and switches between the screens. */
public class Main extends Application {
	private static final int WIDTH = 1200;
	private static final int HEIGHT = 660;

	private static Stage primaryStage;

	/** Creates the window, starts the music and shows the home screen. */
	@Override
	public void start(Stage stage) {
		primaryStage = stage;
		primaryStage.setScene(new Scene(new Pane(), WIDTH, HEIGHT));
		primaryStage.setTitle("Logic Gate Puzzle");
		primaryStage.setResizable(false);

		BackgroundMusic.start();
		showHome();
		primaryStage.show();
	}

	/** Shows the home screen. */
	public static void showHome() {
		primaryStage.getScene().setRoot(new HomePane());
	}

	/** Shows the level select screen. */
	public static void showLevelSelect() {
		primaryStage.getScene().setRoot(new LevelSelectPane());
	}

	/** Shows the game screen and opens the given level. */
	public static void showGame(int levelIndex) {
		GamePane gamePane = new GamePane();
		primaryStage.getScene().setRoot(gamePane);
		GameLogic.getInstance().setGamePane(gamePane);
		GameLogic.getInstance().openLevel(levelIndex);
	}

	/** Stops the timer thread when the window closes. */
	@Override
	public void stop() throws Exception {
		GameLogic.getInstance().stopTimer();
	}

	/** Launches the game. */
	public static void main(String[] args) {
		launch(args);
	}
}
