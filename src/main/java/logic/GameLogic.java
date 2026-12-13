package logic;

import java.util.ArrayList;

import entity.base.BaseGate;
import entity.circuit.GateSlot;
import entity.circuit.InputPin;
import gui.GamePane;
import javafx.application.Platform;

/** The game's rules and state (singleton). Runs the timer thread and the check thread and tells the GamePane to redraw. */
public class GameLogic {
	private static final int MAX_LIVES = 3;
	private static final int WRONG_PENALTY = 10;
	private static final int HINT_COST = 1;
	private static final int MAX_STARS = 3;

	private static GameLogic instance = null;

	private ArrayList<Level> levels;
	private boolean[] solved;
	private int[] stars;
	private int levelIndex;
	private BaseGate selectedGate;
	private int lives;

	private Timer timer;
	private GameState state;
	private int testedRows;

	private GamePane gamePane;

	private GameLogic() {
		newGame();
		resetStars();
	}

	/** Returns the only GameLogic, creating it the first time. */
	public static GameLogic getInstance() {
		if (instance == null) {
			instance = new GameLogic();
		}
		return instance;
	}

	/** Starts a new game: fresh levels, full lives, level 1. */
	public void newGame() {
		stopTimer();
		this.levels = LevelMakeHere.createLevels();
		this.solved = new boolean[levels.size()];
		this.levelIndex = 0;
		this.lives = MAX_LIVES;
		this.selectedGate = null;
		this.state = GameState.PLAYING;
		this.testedRows = 0;
		this.timer = new Timer(getCurrentLevel().getTimeLeft());
	}

	/** Clears every star, which locks levels 2 onward again. */
	public void resetStars() {
		this.stars = new int[levels.size()];
	}

	/** Opens a level from the menu. A solved level is restarted. */
	public void openLevel(int index) {
		if (state == GameState.TESTING || !isUnlocked(index)) {
			return;
		}
		stopTimer();
		levelIndex = index;
		if (isCurrentSolved()) {
			solved[index] = false;
			getCurrentLevel().restart();
		}
		enterLevel();
	}

	/** Pauses the clock and saves the time left of the current level. */
	public void leaveLevel() {
		stopTimer();
		getCurrentLevel().setTimeLeft(timer.getSeconds());
	}

	/** Returns true if the level can be played (the one before it has stars). */
	public boolean isUnlocked(int index) {
		if (index < 0 || index >= levels.size()) {
			return false;
		}

		if (index == 0){
			return true;
		}

		else{
			return stars[index-1] > 0;
		}
	}

	/** Returns the first level with no stars, or 0. */
	public int getNextUnsolvedLevel() {
		for (int i = 0; i < stars.length; i++) {
			if (stars[i] == 0) {
				return i;
			}
		}
		return 0;
	}

	/** Sets up the current level on screen and starts its clock if it is not solved. */
	public void enterLevel() {
		selectedGate = null;
		testedRows = 0;
		timer = new Timer(getCurrentLevel().getTimeLeft());
		if (isCurrentSolved()) {
			state = GameState.SOLVED;
		} else {
			state = GameState.PLAYING;
			startTimer();
		}
		setStatus("");
		boardChanged();
	}

	/** Moves to another level with Prev/Next, keeping each level's clock. */
	public void changeLevel(int newIndex) {
		if (state == GameState.TESTING || !isUnlocked(newIndex)) {
			return;
		}
		leaveLevel();
		levelIndex = newIndex;
		playSound("select");
		enterLevel();
	}

	/** Empties the boxes (not hinted ones) and turns the switches off. */
	public void resetBoard() {
		if (isLocked()) {
			return;
		}
		getCurrentLevel().reset();
		selectedGate = null;
		testedRows = 0;
		setStatus("");
		playSound("remove");
		boardChanged();
	}

	/** Selects a toolbox gate, or deselects it if it is already selected. */
	public void selectGate(BaseGate gate) {
		if (isLocked()) {
			return;
		}
		if (gate == selectedGate) {
			selectedGate = null;
		} else {
			selectedGate = gate;
		}
		playSound("select");
		boardChanged();
	}

	/** Handles a click on a box: takes out its gate and/or puts in the selected gate. */
	public void clickSlot(GateSlot slot) {
		if (isLocked()) {
			return;
		}
		if (slot.isHinted() || (slot.isEmpty() && selectedGate == null)) {
			return;
		}
		if (!slot.isEmpty()) {
			slot.reset();
			playSound("remove");
		}
		if (selectedGate != null) {
			slot.setGate(selectedGate);
			selectedGate = null;
			playSound("place");
		}
		testedRows = 0;
		boardChanged();
	}

	/** Flips an input switch. */
	public void toggleInput(InputPin input) {
		if (isLocked()) {
			return;
		}
		input.toggle();
		playSound("toggle");
		boardChanged();
	}

	/** Spends a heart to put one correct gate on the board. */
	public void useHint() {
		if (!canUseHint()) {
			return;
		}
		GateSlot hinted = HintUtil.giveHint(getCurrentLevel());
		if (hinted == null) {
			setStatus("Every box is already right. Press Check!");
			return;
		}
		lives -= HINT_COST;
		selectedGate = null;
		testedRows = 0;
		playSound("place");
		setStatus("Hint: that " + hinted.getGate().getName() + " is right. -" + HINT_COST + " heart");
		boardChanged();
	}

	/** Returns true if a hint is allowed now (the board is not locked and more than 1 heart is left). */
	public boolean canUseHint() {
		return !isLocked() && lives > HINT_COST;
	}

	/** Returns true if the board can't be changed (checking or solved). */
	public boolean isLocked() {
		return state != GameState.PLAYING;
	}

	private void startTimer() {
		Timer myTimer = new Timer(timer.getSeconds());
		timer = myTimer;
		myTimer.setStop(false);

		new Thread(() -> {
			try {
				runCountDownTimer(myTimer);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}).start();
	}

	private void runCountDownTimer(Timer myTimer) throws InterruptedException {
		while (!myTimer.isStop() && !myTimer.isTimerEmpty()) {
			Thread.sleep(1000);
			if (myTimer.isStop()) {
				return;
			}
			myTimer.decrementTimer(1);
			Platform.runLater(() -> timerTicked());
		}
		if (myTimer.isTimerEmpty()) {
			Platform.runLater(() -> timeUp(myTimer));
		}
	}

	private void timeUp(Timer myTimer) {
		if (myTimer != timer || myTimer.isStop()) {
			return;
		}
		loseLife();
	}

	private void loseLife() {
		stopTimer();
		lives--;
		boardChanged();

		if (lives > 0) {
			playSound("wrong");
			showPopup("Time's up!", "You lost a life. Lives left: " + lives
					+ "\nThe board was cleared and the clock starts again.");
			Level level = getCurrentLevel();
			level.reset();
			level.setTimeLeft(level.getTimeLimit());
			enterLevel();
		} else {
			playSound("lose");
			showPopup("GAME OVER", "You ran out of lives on level " + (levelIndex + 1)
					+ ".\nAll your stars are gone. Start again from level 1!");
			newGame();
			resetStars();
			gameEnded();
		}
	}

	/** Stops the timer thread. */
	public void stopTimer() {
		if (timer != null) {
			timer.setStop(true);
		}
	}

	/** Starts the check thread, which shows one truth-table row every 700 ms and then grades the answer. */
	public void checkAnswer() {
		if (isLocked()) {
			return;
		}
		Level level = getCurrentLevel();
		if (!level.isAllFilled()) {
			setStatus("Fill every ? box first.");
			return;
		}
		stopTimer();
		selectedGate = null;
		state = GameState.TESTING;
		testedRows = 0;
		setStatus("Testing...");
		boardChanged();

		new Thread(() -> {
			try {
				for (int row = 0; row < level.getRowCount(); row++) {
					Thread.sleep(700);
					int currentRow = row;
					Platform.runLater(() -> showTestRow(currentRow));
				}
				Thread.sleep(700);
				Platform.runLater(() -> finishTest());
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}).start();
	}

	private void showTestRow(int row) {
		getCurrentLevel().setInputRow(row);
		testedRows = row + 1;
		playSound("tick");
		boardChanged();
	}

	/** Grades the answer after the check: solved and stars if right, a time penalty if wrong. */
	void finishTest() {
		Level level = getCurrentLevel();
		if (level.isAllCorrect()) {
			state = GameState.SOLVED;
			solved[levelIndex] = true;
			level.setTimeLeft(timer.getSeconds());
			int earned = calculateStars(level);
			stars[levelIndex] = Math.max(stars[levelIndex], earned);
			boardChanged();
			if (levelIndex == levels.size() - 1) {
				winGame();
			} else {
				playSound("correct");
				setStatus("Level complete! " + earned + " / " + MAX_STARS + " stars. Press Next.");
			}
			return;
		}

		state = GameState.PLAYING;
		timer.decrementTimer(WRONG_PENALTY);
		if (timer.isTimerEmpty()) {
			loseLife();
			return;
		}
		playSound("wrong");
		setStatus("Wrong output in the X rows. -" + WRONG_PENALTY + " seconds!");
		startTimer();
		boardChanged();
	}

	private int calculateStars(Level level) {
		int result = MAX_STARS;
		if (level.isHintUsed()) {
			result--;
		}
		if (level.getTimeLeft() < level.getTimeLimit() / 2) {
			result--;
		}
		return result;
	}

	private void winGame() {
		playSound("win");
		showPopup("You win!", "You beat all " + levels.size() + " levels with " + lives + " / " + MAX_LIVES
				+ " lives left.\nStars: " + getTotalStars() + " / " + levels.size() * MAX_STARS
				+ "\nClock time used: " + getTimeUsed() + " seconds.");
		newGame();
		gameEnded();
	}

	/** Returns the clock seconds used over all levels. */
	public int getTimeUsed() {
		int used = 0;
		for (Level level : levels) {
			used += level.getTimeLimit() - level.getTimeLeft();
		}
		return used;
	}

	private void boardChanged() {
		if (gamePane != null) {
			gamePane.update();
		}
	}

	private void timerTicked() {
		if (gamePane != null) {
			gamePane.updateTimer();
		}
	}

	private void setStatus(String message) {
		if (gamePane != null) {
			gamePane.setStatus(message);
		}
	}

	private void showPopup(String header, String message) {
		if (gamePane != null) {
			gamePane.showPopup(header, message);
		}
	}

	private void gameEnded() {
		if (gamePane != null) {
			gamePane.endGame();
		}
	}

	private void playSound(String soundName) {
		if (gamePane != null) {
			gamePane.playSound(soundName);
		}
	}

	/** Returns the level being played. */
	public Level getCurrentLevel() {
		return levels.get(levelIndex);
	}

	/** Returns the level at an index. */
	public Level getLevel(int index) {
		return levels.get(index);
	}

	/** Returns the index of the current level. */
	public int getLevelIndex() {
		return levelIndex;
	}

	/** Returns the number of levels. */
	public int getLevelCount() {
		return levels.size();
	}

	/** Returns true if the level was solved in this game. */
	public boolean isSolved(int index) {
		return solved[index];
	}

	/** Returns true if the current level is solved. */
	public boolean isCurrentSolved() {
		return solved[levelIndex];
	}

	/** Returns the best stars of a level (0 to 3). */
	public int getStars(int index) {
		return stars[index];
	}

	/** Returns the stars of all levels added up. */
	public int getTotalStars() {
		int total = 0;
		for (int i = 0; i < stars.length; i++) {
			total += stars[i];
		}
		return total;
	}

	/** Returns the most stars one level can give. */
	public int getMaxStars() {
		return MAX_STARS;
	}

	/** Returns the selected toolbox gate, or null. */
	public BaseGate getSelectedGate() {
		return selectedGate;
	}

	/** Returns the lives left. */
	public int getLives() {
		return lives;
	}

	/** Returns the lives at the start of a game. */
	public int getMaxLives() {
		return MAX_LIVES;
	}

	/** Returns the clock of the current level. */
	public Timer getTimer() {
		return timer;
	}

	/** Returns the state of the current level. */
	public GameState getState() {
		return state;
	}

	/** Returns true while the check thread is running. */
	public boolean isTesting() {
		return state == GameState.TESTING;
	}

	/** Returns how many truth-table rows the check has shown so far. */
	public int getTestedRows() {
		return testedRows;
	}

	/** Sets the screen to update; null runs the game without a GUI (used by the tests). */
	public void setGamePane(GamePane gamePane) {
		this.gamePane = gamePane;
	}
}
