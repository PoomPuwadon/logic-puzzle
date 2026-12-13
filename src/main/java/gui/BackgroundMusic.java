package gui;

import javafx.scene.control.Button;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

/** Loops the background music and lets the player mute it. */
public class BackgroundMusic {
	private static final double VOLUME = 0.25;

	private static MediaPlayer player;
	private static boolean isOn;

	/** Starts playing the music on a loop. */
	public static void start() {
		player = new MediaPlayer(new Media(ClassLoader.getSystemResource("audio/music.mp3").toString()));
		player.setCycleCount(MediaPlayer.INDEFINITE);
		player.setVolume(VOLUME);
		player.play();
		isOn = true;
	}

	/** Pauses or resumes the music. */
	public static void toggle() {
		isOn = !isOn;
		if (isOn) {
			player.play();
		} else {
			player.pause();
		}
	}

	/** Returns a button that turns the music on and off. */
	public static Button createButton() {
		Button button = new Button(getButtonText());
		button.setStyle(Theme.BUTTON_STYLE);
		button.setOnAction(e -> {
			toggle();
			button.setText(getButtonText());
		});
		return button;
	}

	private static String getButtonText() {
		if (isOn) {
			return "Music: On";
		}
		return "Music: Off";
	}
}
