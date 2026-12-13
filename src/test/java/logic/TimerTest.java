package logic;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class TimerTest {
	@Test
	void testStartsStopped() {
		Timer timer = new Timer(30);
		assertEquals(30, timer.getSeconds());
		assertTrue(timer.isStop());
		assertFalse(timer.isTimerEmpty());
	}

	@Test
	void testSetStop() {
		Timer timer = new Timer(30);
		timer.setStop(false);
		assertFalse(timer.isStop());
		timer.setStop(true);
		assertTrue(timer.isStop());
	}

	@Test
	void testDecrement() {
		Timer timer = new Timer(30);
		timer.decrementTimer(1);
		assertEquals(29, timer.getSeconds());
		timer.decrementTimer(10);
		assertEquals(19, timer.getSeconds());
	}

	@Test
	void testDecrementToExactlyZero() {
		Timer timer = new Timer(10);
		timer.decrementTimer(10);
		assertEquals(0, timer.getSeconds());
		assertTrue(timer.isTimerEmpty());
	}

	@Test
	void testNeverBelowZero() {
		Timer timer = new Timer(2);
		timer.decrementTimer(10);
		assertEquals(0, timer.getSeconds());
		timer.decrementTimer(1);
		assertEquals(0, timer.getSeconds());
	}

	@Test
	void testZeroTimerIsEmpty() {
		assertTrue(new Timer(0).isTimerEmpty());
	}

	@Test
	void testToString() {
		assertEquals("0:02", new Timer(2).toString());
		assertEquals("0:30", new Timer(30).toString());
		assertEquals("1:00", new Timer(60).toString());
		assertEquals("1:05", new Timer(65).toString());
		assertEquals("0:00", new Timer(0).toString());
	}
}
