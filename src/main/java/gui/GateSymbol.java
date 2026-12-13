package gui;

import entity.base.BaseGate;
import entity.base.Inverting;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;

/** Picture of a gate with its input wires; NAND and NOT get an output circle. */
public class GateSymbol extends Pane {
	public static final int WIDTH = 90;
	public static final int HEIGHT = 60;

	private String bodyURL;
	private String bubbleURL;

	/** Draws the given gate with the given number of input wires. */
	public GateSymbol(BaseGate gate, int wireCount) {
		super();

		this.bodyURL = ClassLoader.getSystemResource(gate.getImagePath()).toString();
		this.bubbleURL = ClassLoader.getSystemResource("gate/bubble.png").toString();
		this.setPrefSize(WIDTH, HEIGHT);
		this.setMouseTransparent(true);

		for (int i = 0; i < wireCount; i++) {
			double y = HEIGHT * (i + 1) / (wireCount + 1);
			Line lead = new Line(0, y, 24, y);
			lead.setStroke(Color.BLACK);
			lead.setStrokeWidth(3.5);
			this.getChildren().add(lead);
		}

		this.getChildren().add(createImage(bodyURL, 0, 0, WIDTH, HEIGHT));

		if (gate instanceof Inverting) {
			this.getChildren().add(createImage(bubbleURL, 67, 21, 18, 18));
		}
	}

	private ImageView createImage(String url, double x, double y, double width, double height) {
		ImageView image = new ImageView(new Image(url));
		image.setFitWidth(width);
		image.setFitHeight(height);
		image.relocate(x, y);
		return image;
	}
}
