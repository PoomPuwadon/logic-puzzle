package logic;

/** Countdown clock of a level. Written by the timer thread and read by the JavaFX thread. */
public class Timer {
	private volatile int seconds;
	private volatile boolean isStop;

	/** Creates a stopped clock with the given seconds. */
	public Timer(int seconds) {
		this.seconds = seconds;
		this.isStop = true;
	}

	/** Takes seconds off the clock, never going below 0. */
	public void decrementTimer(int amount) {
		seconds -= amount;
		if (seconds < 0) {
			seconds = 0;
		}
	}

	/** Returns true when no time is left. */
	public boolean isTimerEmpty() {
		return seconds <= 0;
	}

	/** Returns the seconds left. */
	public int getSeconds() {
		return seconds;
	}

	/** Returns true if the clock is stopped. */
	public boolean isStop() {
		return isStop;
	}

	/** Stops or starts the clock. */
	public void setStop(boolean isStop) {
		this.isStop = isStop;
	}

	/** Returns the time as m:ss. */
	@Override
	public String toString() {
		return String.format("%d:%02d", seconds / 60, seconds % 60);
	}
}
