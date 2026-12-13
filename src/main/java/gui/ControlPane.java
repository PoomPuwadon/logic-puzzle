package gui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import logic.GameLogic;
import logic.Level;
import main.Main;

/** Right panel: level info, clock, hearts, truth table, status and buttons. */
public class ControlPane extends VBox {
	private Text levelText;
	private Text descriptionText;
	private Text timerText;
	private HBox livesBox;
	private String heartFullURL;
	private String heartEmptyURL;
	private GridPane truthTable;
	private Text statusText;
	private Button checkButton;
	private Button resetButton;
	private Button hintButton;
	private Button prevButton;
	private Button nextButton;
	private Button menuButton;
	private Button musicButton;

	/** Builds the control panel. */
	public ControlPane() {
		super();
		this.setAlignment(Pos.TOP_CENTER);
		this.setPrefWidth(300);
		this.setSpacing(14);

		levelText = createText(22, Theme.TEXT);
		descriptionText = createText(14, Theme.MUTED);
		descriptionText.setWrappingWidth(280);

		timerText = createText(30, Theme.TEXT);
		heartFullURL = ClassLoader.getSystemResource("part/heart_full.png").toString();
		heartEmptyURL = ClassLoader.getSystemResource("part/heart_empty.png").toString();
		livesBox = new HBox(4);
		livesBox.setAlignment(Pos.CENTER);
		HBox clockRow = new HBox(30, timerText, livesBox);
		clockRow.setAlignment(Pos.CENTER);

		truthTable = new GridPane();
		truthTable.setHgap(14);
		truthTable.setVgap(4);
		truthTable.setAlignment(Pos.CENTER);

		statusText = createText(15, Theme.TEXT);
		statusText.setWrappingWidth(280);

		initializeButtons();
		HBox mainButtons = new HBox(10, checkButton, resetButton);
		mainButtons.setAlignment(Pos.CENTER);
		HBox hintRow = new HBox(hintButton);
		hintRow.setAlignment(Pos.CENTER);
		HBox levelButtons = new HBox(10, prevButton, nextButton);
		levelButtons.setAlignment(Pos.CENTER);

		HBox menuButtons = new HBox(10, menuButton, musicButton);
		menuButtons.setAlignment(Pos.CENTER);

		this.getChildren().addAll(levelText, descriptionText, clockRow, truthTable, mainButtons, hintRow,
				statusText, levelButtons, menuButtons);
	}

	private void initializeButtons() {
		checkButton = new Button("Check");
		checkButton.setPrefWidth(110);
		checkButton.setStyle(Theme.CHECK_BUTTON_STYLE);
		checkButton.setOnAction(e -> GameLogic.getInstance().checkAnswer());

		resetButton = new Button("Reset");
		resetButton.setPrefWidth(110);
		resetButton.setStyle(Theme.BUTTON_STYLE);
		resetButton.setOnAction(e -> GameLogic.getInstance().resetBoard());

		hintButton = new Button("Hint  (-1 heart)");
		hintButton.setPrefWidth(230);
		hintButton.setStyle(Theme.HINT_BUTTON_STYLE);
		hintButton.setOnAction(e -> GameLogic.getInstance().useHint());

		prevButton = new Button("< Prev");
		prevButton.setPrefWidth(110);
		prevButton.setStyle(Theme.BUTTON_STYLE);
		prevButton.setOnAction(e -> GameLogic.getInstance().changeLevel(GameLogic.getInstance().getLevelIndex() - 1));

		nextButton = new Button("Next >");
		nextButton.setPrefWidth(110);
		nextButton.setStyle(Theme.BUTTON_STYLE);
		nextButton.setOnAction(e -> GameLogic.getInstance().changeLevel(GameLogic.getInstance().getLevelIndex() + 1));

		menuButton = new Button("Levels");
		menuButton.setPrefWidth(110);
		menuButton.setStyle(Theme.BUTTON_STYLE);
		menuButton.setOnAction(e -> menuButtonHandler());

		musicButton = BackgroundMusic.createButton();
		musicButton.setPrefWidth(110);
	}

	private void menuButtonHandler() {
		GameLogic.getInstance().leaveLevel();
		Main.showLevelSelect();
	}

	/** Refreshes everything on the panel from GameLogic. */
	public void update() {
		GameLogic logic = GameLogic.getInstance();
		Level level = logic.getCurrentLevel();
		int index = logic.getLevelIndex();
		boolean testing = logic.isTesting();
		boolean locked = logic.isLocked();

		levelText.setText("Level " + (index + 1) + " / " + logic.getLevelCount() + ": " + level.getName());
		descriptionText.setText(level.getDescription());
		updateTimer();
		updateLives();

		checkButton.setDisable(locked);
		resetButton.setDisable(locked);
		hintButton.setDisable(!logic.canUseHint());
		prevButton.setDisable(testing || index == 0);
		nextButton.setDisable(testing || !logic.isUnlocked(index + 1));
		menuButton.setDisable(testing);
		updateTruthTable(level);
	}

	private void updateTimer() {
		GameLogic logic = GameLogic.getInstance();
		if (logic.isSolved(logic.getLevelIndex())) {
			timerText.setText("SOLVED");
			timerText.setFill(Color.web(Theme.GOOD));
			return;
		}
		timerText.setText(logic.getTimer().toString());
		if (logic.getTimer().getSeconds() <= 10) {
			timerText.setFill(Color.web(Theme.BAD));
		} else {
			timerText.setFill(Color.web(Theme.TEXT));
		}
	}

	private void updateLives() {
		GameLogic logic = GameLogic.getInstance();
		livesBox.getChildren().clear();
		for (int i = 0; i < logic.getMaxLives(); i++) {
			ImageView heart;
			if (i < logic.getLives()) {
				heart = new ImageView(new Image(heartFullURL));
			} else {
				heart = new ImageView(new Image(heartEmptyURL));
			}
			heart.setFitWidth(28);
			heart.setFitHeight(28);
			livesBox.getChildren().add(heart);
		}
	}

	private void updateTruthTable(Level level) {
		truthTable.getChildren().clear();
		int inputCount = level.getInputs().size();
		int outputCount = level.getOutputs().size();
		int testedRows = GameLogic.getInstance().getTestedRows();

		for (int i = 0; i < inputCount; i++) {
			truthTable.add(createText(level.getInputs().get(i).getName(), Theme.MUTED), i, 0);
		}
		for (int i = 0; i < outputCount; i++) {
			String name = level.getOutputNames().get(i);
			truthTable.add(createText("want " + name, Theme.MUTED), inputCount + i, 0);
			truthTable.add(createText("your " + name, Theme.MUTED), inputCount + outputCount + i, 0);
		}

		for (int row = 0; row < level.getRowCount(); row++) {
			boolean[] inputs = level.getInputRow(row);
			boolean[] yours = level.computeRow(row);
			boolean tested = row < testedRows;
			int gridRow = row + 1;

			for (int i = 0; i < inputCount; i++) {
				truthTable.add(createText(inputs[i] ? "1" : "0", Theme.TEXT), i, gridRow);
			}
			for (int i = 0; i < outputCount; i++) {
				truthTable.add(createText("" + level.getExpected()[row][i], Theme.WANT), inputCount + i, gridRow);
				String value = "?";
				if (tested) {
					value = yours[i] ? "1" : "0";
				}
				truthTable.add(createText(value, Theme.TEXT), inputCount + outputCount + i, gridRow);
			}
			if (tested && level.isRowCorrect(row)) {
				truthTable.add(createText("O", Theme.GOOD), inputCount + 2 * outputCount, gridRow);
			} else if (tested) {
				truthTable.add(createText("X", Theme.BAD), inputCount + 2 * outputCount, gridRow);
			}
		}
	}

	private Text createText(String value, String color) {
		Text text = new Text(value);
		text.setFont(new Font(16));
		text.setFill(Color.web(color));
		return text;
	}

	private Text createText(int size, String color) {
		Text text = new Text();
		text.setFont(new Font(size));
		text.setFill(Color.web(color));
		return text;
	}

	/** Shows a status message under the truth table. */
	public void setStatus(String status) {
		statusText.setText(status);
	}
}
