package gui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import logic.GameLogic;
import main.Main;

/** Level select screen: a grid of levels with stars, locked ones greyed out. */
public class LevelSelectPane extends VBox {
	private static final int COLUMNS = 3;

	/** Builds the level select screen. */
	public LevelSelectPane() {
		super();
		this.setAlignment(Pos.CENTER);
		this.setSpacing(24);
		this.setStyle(Theme.MENU_STYLE);

		Text title = new Text("Select Level");
		title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 44));
		title.setFill(Color.web(Theme.TEXT));

		GridPane grid = new GridPane();
		grid.setAlignment(Pos.CENTER);
		grid.setHgap(16);
		grid.setVgap(16);
		for (int i = 0; i < GameLogic.getInstance().getLevelCount(); i++) {
			grid.add(createLevelButton(i), i % COLUMNS, i / COLUMNS);
		}

		Button backButton = new Button("Back");
		backButton.setPrefSize(240, 46);
		backButton.setStyle(Theme.BUTTON_STYLE);
		backButton.setOnAction(e -> Main.showHome());

		this.getChildren().addAll(title, grid, backButton);
	}

	private Button createLevelButton(int index) {
		GameLogic logic = GameLogic.getInstance();
		Button button = new Button();
		button.setPrefSize(220, 110);
		button.setTextAlignment(TextAlignment.CENTER);
		button.setStyle(Theme.LEVEL_BUTTON_STYLE);
		button.setOnAction(e -> Main.showGame(index));

		String name = "Level " + (index + 1) + "\n" + logic.getLevel(index).getName();
		if (logic.isUnlocked(index)) {
			button.setText(name + "\n" + getStarText(logic.getStars(index)));
		} else {
			button.setText(name + "\nLocked");
			button.setDisable(true);
		}
		return button;
	}

	private String getStarText(int stars) {
		String text = "";
		for (int i = 0; i < GameLogic.getInstance().getMaxStars(); i++) {
			if (i < stars) {
				text += "★";
			} else {
				text += "☆";
			}
		}
		return text;
	}
}
