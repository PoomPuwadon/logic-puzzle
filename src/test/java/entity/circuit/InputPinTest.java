package entity.circuit;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import entity.base.Evaluable;

public class InputPinTest {
	@Test
	void testStartsOff() {
		InputPin pin = new InputPin("A");
		assertEquals("A", pin.getName());
		assertFalse(pin.isOn());
		assertFalse(pin.evaluate());
	}

	@Test
	void testToggle() {
		InputPin pin = new InputPin("A");
		pin.toggle();
		assertTrue(pin.isOn());
		assertTrue(pin.evaluate());
		pin.toggle();
		assertFalse(pin.isOn());
	}

	@Test
	void testSetOn() {
		InputPin pin = new InputPin("A");
		pin.setOn(true);
		assertTrue(pin.evaluate());
		pin.setOn(true);
		assertTrue(pin.evaluate());
	}

	@Test
	void testResetTurnsPinOff() {
		InputPin pin = new InputPin("A");
		pin.setOn(true);
		pin.reset();
		assertFalse(pin.isOn());
		pin.reset();
		assertFalse(pin.isOn());
	}

	@Test
	void testToString() {
		InputPin pin = new InputPin("B");
		assertEquals("B = 0", pin.toString());
		pin.toggle();
		assertEquals("B = 1", pin.toString());
	}

	@Test
	void testThroughInterface() {
		InputPin pin = new InputPin("A");
		Evaluable wireView = pin;
		pin.toggle();
		assertTrue(wireView.evaluate());
	}
}
