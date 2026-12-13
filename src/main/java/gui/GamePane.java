package gui;

import java.util.HashMap;

import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.HBox;
import javafx.scene.media.AudioClip;
import main.Main;

/** Game screen: toolbox on the left, circuit in the middle, controls on the right. */
public class GamePane extends HBox {
	private ToolboxPane toolboxPane;
	private CircuitPane circuitPane;
	private ControlPane controlPane;
	private HashMap<String, AudioClip> sounds;

	/** Builds the three panels of the game screen. */
	public GamePane() {
		super();
		this.setPadding(new Insets(10));
		this.setSpacing(10);
		this.setStyle(Theme.GAME_STYLE);

		toolboxPane = new ToolboxPane();
		circuitPane = new CircuitPane();
		controlPane = new ControlPane();
		this.getChildren().addAll(toolboxPane, circuitPane, controlPane);

		sounds = new HashMap<String, AudioClip>();
	}

	/** Redraws the circuit, toolbox and controls. */
	public void update() {
		circuitPane.draw();
		toolboxPane.update();
		controlPane.update();
	}

	/** Redraws the clock and the controls. */
	public void updateTimer() {
		controlPane.update();
	}

	/** Shows a status message. */
	public void setStatus(String message) {
		controlPane.setStatus(message);
	}

	/** Shows a message window and waits for OK. */
	public void showPopup(String header, String message) {
		Alert alert = new Alert(AlertType.INFORMATION);
		alert.setTitle("Logic Gate Puzzle");
		alert.setHeaderText(header);
		alert.setContentText(message);
		alert.showAndWait();
	}

	/** Goes back to the home screen. */
	public void endGame() {
		Main.showHome();
	}

	/** Plays the sound audio/soundName.wav, loading it once. */
	public void playSound(String soundName) {
		if (!sounds.containsKey(soundName)) {
			String url = ClassLoader.getSystemResource("audio/" + soundName + ".wav").toString();
			sounds.put(soundName, new AudioClip(url));
		}
		sounds.get(soundName).play();
	}
}
