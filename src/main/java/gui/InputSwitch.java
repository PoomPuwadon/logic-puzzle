package gui;

import entity.circuit.InputPin;
import javafx.scene.Cursor;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.Text;
import logic.GameLogic;

/** Clickable switch on the board for one input. */
public class InputSwitch extends Pane {
	private InputPin pin;
	private String onURL;
	private String offURL;

	/** Draws the switch for this input; a click flips it. */
	public InputSwitch(InputPin pin) {
		super();
		this.pin = pin;
		this.onURL = ClassLoader.getSystemResource("part/switch_on.png").toString();
		this.offURL = ClassLoader.getSystemResource("part/switch_off.png").toString();
		this.setPrefSize(GateSymbol.WIDTH, GateSymbol.HEIGHT);
		this.setCursor(Cursor.HAND);

		Text name = new Text(0, 40, pin.getName());
		name.setFont(Font.font("Arial", FontPosture.ITALIC, 30));

		ImageView picture;
		if (pin.isOn()) {
			picture = new ImageView(new Image(onURL));
		} else {
			picture = new ImageView(new Image(offURL));
		}
		picture.setFitWidth(42);
		picture.setFitHeight(42);
		picture.relocate(39, 9);

		Line lead = new Line(78, 30, GateSymbol.WIDTH - 3, 30);
		lead.setStroke(Color.BLACK);
		lead.setStrokeWidth(3.5);
		Circle dot = new Circle(GateSymbol.WIDTH - 3, 30, 3.5, Color.web(Theme.OUTPUT_DOT));

		this.getChildren().addAll(name, lead, picture, dot);
		this.setOnMouseClicked(e -> onClickHandler());
	}

	private void onClickHandler() {
		GameLogic.getInstance().toggleInput(pin);
	}
}
