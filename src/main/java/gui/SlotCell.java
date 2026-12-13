package gui;

import javafx.scene.Cursor;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import logic.GameLogic;
import entity.circuit.GateSlot;

/** Clickable box on the board: a dashed "?" when empty, a gold frame when hinted. */
public class SlotCell extends StackPane {
	public static final int WIDTH = GateSymbol.WIDTH;
	public static final int HEIGHT = GateSymbol.HEIGHT;

	private GateSlot slot;

	/** Draws the box for this slot; a click places or removes a gate. */
	public SlotCell(GateSlot slot) {
		super();
		this.slot = slot;
		this.setPrefSize(WIDTH, HEIGHT);
		this.setCursor(Cursor.HAND);

		if (slot.isEmpty()) {
			Rectangle outline = new Rectangle(WIDTH, HEIGHT);
			outline.setArcWidth(14);
			outline.setArcHeight(14);
			outline.setFill(Color.web("#f5f7ff"));
			outline.setStroke(Color.web(Theme.WIRE_OFF));
			outline.setStrokeWidth(2);
			outline.getStrokeDashArray().addAll(8.0, 6.0);

			Text question = new Text("?");
			question.setFont(new Font(24));
			question.setFill(Color.web(Theme.WIRE_OFF));
			this.getChildren().addAll(outline, question);
		} else if (slot.isHinted()) {
			Rectangle frame = new Rectangle(WIDTH, HEIGHT);
			frame.setArcWidth(14);
			frame.setArcHeight(14);
			frame.setFill(Color.web("#fff7d6"));
			frame.setStroke(Color.web(Theme.HINT));
			frame.setStrokeWidth(2.5);
			this.getChildren().addAll(frame, new GateSymbol(slot.getGate(), slot.getInputs().length));
			this.setCursor(Cursor.DEFAULT);
		} else {
			this.getChildren().add(new GateSymbol(slot.getGate(), slot.getInputs().length));
		}

		this.setOnMouseClicked(e -> onClickHandler());
	}

	private void onClickHandler() {
		GameLogic.getInstance().clickSlot(slot);
	}
}
