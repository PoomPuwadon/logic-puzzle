package gui;

import entity.base.BaseGate;
import entity.gate.AndGate;
import entity.gate.NandGate;
import entity.gate.NotGate;
import entity.gate.OrGate;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import logic.GameLogic;
import main.Main;

/** Home screen: title, total stars, and the Play, Select Level, Music and Exit buttons. */
public class HomePane extends VBox {
	/** Builds the home screen. */
	public HomePane() {
		super();
		this.setAlignment(Pos.CENTER);
		this.setSpacing(14);
		this.setStyle(Theme.MENU_STYLE);

		HBox gates = new HBox(30);
		gates.setAlignment(Pos.CENTER);
		BaseGate[] shown = { new AndGate(), new OrGate(), new NandGate(), new NotGate() };
		for (BaseGate gate : shown) {
			gates.getChildren().add(new GateSymbol(gate, gate.getInputCount()));
		}

		Text title = new Text("Logic Gate Puzzle");
		title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 60));
		title.setFill(Color.web(Theme.TEXT));

		GameLogic logic = GameLogic.getInstance();
		Text starText = new Text("Stars: " + logic.getTotalStars() + " / " + logic.getLevelCount() * logic.getMaxStars());
		starText.setFont(new Font(20));
		starText.setFill(Color.web(Theme.WANT));

		Button playButton = new Button("Play");
		playButton.setStyle(Theme.CHECK_BUTTON_STYLE);
		playButton.setOnAction(e -> Main.showGame(logic.getNextUnsolvedLevel()));

		Button levelsButton = new Button("Select Level");
		levelsButton.setStyle(Theme.BUTTON_STYLE);
		levelsButton.setOnAction(e -> Main.showLevelSelect());

		Button musicButton = BackgroundMusic.createButton();

		Button exitButton = new Button("Exit");
		exitButton.setStyle(Theme.BUTTON_STYLE);
		exitButton.setOnAction(e -> Platform.exit());

		this.getChildren().addAll(gates, title, starText);
		Button[] buttons = { playButton, levelsButton, musicButton, exitButton };
		for (Button button : buttons) {
			button.setPrefSize(240, 46);
			this.getChildren().add(button);
		}
	}
}
