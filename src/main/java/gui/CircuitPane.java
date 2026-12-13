package gui;

import java.util.ArrayList;
import java.util.HashMap;

import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.Group;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.Text;
import entity.base.Evaluable;
import entity.circuit.GateSlot;
import entity.circuit.InputPin;
import logic.GameLogic;
import logic.Level;

/** Middle panel that draws the circuit: switches, boxes, wires and LEDs. */
public class CircuitPane extends Pane {
	private static final int COLUMN_WIDTH = 140;
	private static final int PANE_WIDTH = 680;
	private static final int PANE_HEIGHT = 640;

	private static final int GRID_SIZE = 20;

	private HashMap<Evaluable, Point2D> positions;
	private Group grid;
	private String ledOnURL;
	private String ledOffURL;

	/** Creates the board with its dot grid. */
	public CircuitPane() {
		super();
		this.positions = new HashMap<Evaluable, Point2D>();
		this.ledOnURL = ClassLoader.getSystemResource("part/led_on.png").toString();
		this.ledOffURL = ClassLoader.getSystemResource("part/led_off.png").toString();
		this.setPrefSize(PANE_WIDTH, PANE_HEIGHT);
		this.setBackground(new Background(new BackgroundFill(Color.web(Theme.BOARD), CornerRadii.EMPTY, Insets.EMPTY)));
		this.setBorder(new Border(new BorderStroke(Color.web("#a3a3a3"), BorderStrokeStyle.SOLID,
				CornerRadii.EMPTY, BorderWidths.DEFAULT)));
		initializeGrid();
	}

	private void initializeGrid() {
		grid = new Group();
		for (int x = GRID_SIZE; x < PANE_WIDTH; x += GRID_SIZE) {
			for (int y = GRID_SIZE; y < PANE_HEIGHT; y += GRID_SIZE) {
				grid.getChildren().add(new Circle(x, y, 1.2, Color.web(Theme.GRID_DOT)));
			}
		}
	}

	/** Redraws the whole circuit of the current level; wires are green when 1, blue when 0. */
	public void draw() {
		this.getChildren().clear();
		this.getChildren().add(grid);
		positions.clear();
		Level level = GameLogic.getInstance().getCurrentLevel();

		ArrayList<ArrayList<Evaluable>> columns = new ArrayList<ArrayList<Evaluable>>();
		columns.add(new ArrayList<Evaluable>(level.getInputs()));
		for (GateSlot slot : level.getSlots()) {
			int column = getColumn(slot);
			while (columns.size() <= column) {
				columns.add(new ArrayList<Evaluable>());
			}
			columns.get(column).add(slot);
		}
		for (int c = 0; c < columns.size(); c++) {
			ArrayList<Evaluable> column = columns.get(c);
			for (int i = 0; i < column.size(); i++) {
				positions.put(column.get(i), new Point2D(20 + c * COLUMN_WIDTH, rowY(i, column.size())));
			}
		}

		for (GateSlot slot : level.getSlots()) {
			Evaluable[] inputs = slot.getInputs();
			Point2D to = positions.get(slot);
			for (int i = 0; i < inputs.length; i++) {
				double endY = to.getY() + SlotCell.HEIGHT * (i + 1) / (inputs.length + 1);
				double turnX;
				if (inputs[i] instanceof InputPin) {
					int pinIndex = level.getInputs().indexOf(inputs[i]);
					turnX = positions.get(inputs[i]).getX() + SlotCell.WIDTH + 12 + 12 * pinIndex;
					drawWire(inputs[i], turnX, to.getX(), endY);
					drawJunction(inputs[i], turnX, endY);
				} else {
					turnX = to.getX() - 16 - 12 * i;
					drawWire(inputs[i], turnX, to.getX(), endY);
				}
			}
		}

		for (InputPin pin : level.getInputs()) {
			placeAt(new InputSwitch(pin), positions.get(pin));
		}
		for (GateSlot slot : level.getSlots()) {
			placeAt(new SlotCell(slot), positions.get(slot));
		}

		double lampX = 20 + columns.size() * COLUMN_WIDTH;
		for (int i = 0; i < level.getOutputs().size(); i++) {
			GateSlot output = level.getOutputs().get(i);
			double lampY = rowY(i, level.getOutputs().size()) + SlotCell.HEIGHT / 2;
			drawWire(output, lampX - 45 - 12 * i, lampX - 18, lampY);

			ImageView lamp;
			if (output.evaluate()) {
				lamp = new ImageView(new Image(ledOnURL));
			} else {
				lamp = new ImageView(new Image(ledOffURL));
			}
			lamp.setFitWidth(60);
			lamp.setFitHeight(60);
			lamp.relocate(lampX - 30, lampY - 30);
			Text name = new Text(lampX + 28, lampY + 11, level.getOutputNames().get(i));
			name.setFont(Font.font("Arial", FontPosture.ITALIC, 30));
			this.getChildren().addAll(lamp, name);
		}
	}

	private int getColumn(Evaluable e) {
		if (!(e instanceof GateSlot)) return 0;
		GateSlot slot = (GateSlot) e;
		int max = 0;
		for (Evaluable input : slot.getInputs()) {
			max = Math.max(max, getColumn(input));
		}
		return max + 1;
	}

	private double rowY(int index, int count) {
		double gap = (double) PANE_HEIGHT / (count + 1);
		return gap * (index + 1) - SlotCell.HEIGHT / 2;
	}

	private void drawWire(Evaluable from, double turnX, double endX, double endY) {
		Point2D start = positions.get(from);
		double startX = start.getX() + SlotCell.WIDTH;
		double startY = start.getY() + SlotCell.HEIGHT / 2;

		Polyline wire = new Polyline(startX, startY, turnX, startY, turnX, endY, endX, endY);
		wire.setStrokeWidth(4);
		wire.setStrokeLineJoin(StrokeLineJoin.MITER);
		if (from.evaluate()) {
			wire.setStroke(Color.web(Theme.WIRE_ON));
		} else {
			wire.setStroke(Color.web(Theme.WIRE_OFF));
		}
		this.getChildren().add(wire);
	}

	private void drawJunction(Evaluable from, double x, double y) {
		Circle dot = new Circle(x, y, 5.5);
		if (from.evaluate()) {
			dot.setFill(Color.web(Theme.WIRE_ON));
		} else {
			dot.setFill(Color.web(Theme.WIRE_OFF));
		}
		this.getChildren().add(dot);
	}

	private void placeAt(Node node, Point2D position) {
		node.relocate(position.getX(), position.getY());
		this.getChildren().add(node);
	}
}
