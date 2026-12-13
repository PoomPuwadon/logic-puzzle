package gui;

import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import entity.base.BaseGate;
import logic.GameLogic;

/** Left panel listing the gates the player can still use. */
public class ToolboxPane extends VBox {
	private Text titleText;
	private VBox gateButtons;
	private Text helpText;

	/** Creates the toolbox panel and its help text. */
	public ToolboxPane() {
		super();
		this.setAlignment(Pos.TOP_CENTER);
		this.setPrefWidth(170);
		this.setSpacing(15);

		titleText = new Text("Toolbox");
		titleText.setFont(new Font(24));
		titleText.setFill(Color.web(Theme.TEXT));

		gateButtons = new VBox();
		gateButtons.setSpacing(6);
		gateButtons.setAlignment(Pos.CENTER);

		helpText = new Text("Click a gate, then a box.\nClick it again to drop it.\nClick a full box to undo.\nClick a switch to flip it.");
		helpText.setFont(new Font(13));
		helpText.setFill(Color.web(Theme.MUTED));

		this.getChildren().addAll(titleText, gateButtons, helpText);
	}

	/** Rebuilds the gate buttons from the current level. */
	public void update() {
		gateButtons.getChildren().clear();
		BaseGate selected = GameLogic.getInstance().getSelectedGate();
		for (BaseGate gate : GameLogic.getInstance().getCurrentLevel().getAvailableGates()) {
			GateSymbol icon = new GateSymbol(gate, gate.getInputCount());
			icon.setScaleX(0.6);
			icon.setScaleY(0.6);

			Button button = new Button(gate.getName());
			button.setGraphic(new Group(icon));
			button.setPrefWidth(150);
			button.setAlignment(Pos.CENTER_LEFT);
			if (gate == selected) {
				button.setStyle(Theme.SELECTED_GATE_STYLE);
			} else {
				button.setStyle(Theme.BUTTON_STYLE);
			}
			button.setDisable(GameLogic.getInstance().isLocked());
			button.setOnAction(e -> GameLogic.getInstance().selectGate(gate));
			gateButtons.getChildren().add(button);
		}
	}
}
