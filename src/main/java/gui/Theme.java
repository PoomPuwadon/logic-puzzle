package gui;

/** Colours and style strings shared by every screen. */
public class Theme {
	public static final String BOARD = "#ffffff";
	public static final String GRID_DOT = "#c4c4c4";
	public static final String TEXT = "#111111";
	public static final String MUTED = "#555555";
	public static final String WIRE_OFF = "#1d2fd0";
	public static final String WIRE_ON = "#16a34a";
	public static final String OUTPUT_DOT = "#e11d1d";
	public static final String WANT = "#b45309";
	public static final String GOOD = "#15803d";
	public static final String BAD = "#dc2626";
	public static final String HINT = "#d4a106";

	public static final String GAME_STYLE = "-fx-background-color: #ececec; -fx-font-family: 'Segoe UI';";

	public static final String MENU_STYLE = "-fx-background-color: white; -fx-font-family: 'Segoe UI'; "
			+ "-fx-background-image: url('" + ClassLoader.getSystemResource("part/grid.png") + "');";
	public static final String BUTTON_STYLE = "-fx-font-size: 14px; -fx-cursor: hand;";
	public static final String CHECK_BUTTON_STYLE = BUTTON_STYLE + " -fx-base: #4ade80; -fx-font-weight: bold;";
	public static final String HINT_BUTTON_STYLE = BUTTON_STYLE + " -fx-base: #ffe9a8;";
	public static final String LEVEL_BUTTON_STYLE = "-fx-font-size: 18px; -fx-cursor: hand;";
	public static final String SELECTED_GATE_STYLE = BUTTON_STYLE
			+ " -fx-base: #ffe066; -fx-border-color: #b8860b; -fx-border-width: 2;";
}
