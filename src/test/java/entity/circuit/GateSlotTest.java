package entity.circuit;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import entity.gate.AndGate;
import entity.gate.NandGate;
import entity.gate.NotGate;
import entity.gate.OrGate;

public class GateSlotTest {
	private InputPin pin(String name, boolean on) {
		InputPin pin = new InputPin(name);
		pin.setOn(on);
		return pin;
	}

	@Test
	void testStartsEmpty() {
		GateSlot slot = new GateSlot(pin("A", true));
		assertTrue(slot.isEmpty());
		assertNull(slot.getGate());
	}

	@Test
	void testEmptySlotIsFalse() {
		GateSlot slot = new GateSlot(pin("A", true), pin("B", true));
		assertFalse(slot.evaluate());
	}

	@Test
	void testWireCount() {
		assertEquals(1, new GateSlot(pin("A", false)).getInputs().length);
		assertEquals(2, new GateSlot(pin("A", false), pin("B", false)).getInputs().length);
	}

	@Test
	void testUsesItsGate() {
		InputPin a = pin("A", true);
		InputPin b = pin("B", false);
		GateSlot slot = new GateSlot(a, b);
		slot.setGate(new AndGate());
		assertFalse(slot.evaluate());
		slot.setGate(new OrGate());
		assertTrue(slot.evaluate());
		slot.setGate(new NandGate());
		assertTrue(slot.evaluate());
	}

	@Test
	void testFollowsTheSwitches() {
		InputPin a = pin("A", false);
		InputPin b = pin("B", false);
		GateSlot slot = new GateSlot(a, b);
		slot.setGate(new AndGate());
		assertFalse(slot.evaluate());
		a.toggle();
		b.toggle();
		assertTrue(slot.evaluate());
	}

	@Test
	void testTwoInputGateInOneWireBox() {
		InputPin a = pin("A", true);
		GateSlot slot = new GateSlot(a);
		slot.setGate(new AndGate());
		assertTrue(slot.evaluate());
		a.toggle();
		assertFalse(slot.evaluate());
		slot.setGate(new NandGate());
		assertTrue(slot.evaluate());
	}

	@Test
	void testNotInTwoWireBox() {
		GateSlot slot = new GateSlot(pin("A", true), pin("B", false));
		slot.setGate(new NotGate());
		assertFalse(slot.evaluate());
		GateSlot other = new GateSlot(pin("A", false), pin("B", true));
		other.setGate(new NotGate());
		assertTrue(other.evaluate());
	}

	@Test
	void testChainedSlots() {
		InputPin a = pin("A", true);
		InputPin b = pin("B", true);
		GateSlot first = new GateSlot(a, b);
		GateSlot second = new GateSlot(first);
		first.setGate(new AndGate());
		second.setGate(new NotGate());
		assertFalse(second.evaluate());
		b.toggle();
		assertTrue(second.evaluate());
	}

	@Test
	void testEmptySlotInChain() {
		GateSlot first = new GateSlot(pin("A", true));
		GateSlot second = new GateSlot(first);
		second.setGate(new NotGate());
		assertTrue(second.evaluate());
	}

	@Test
	void testReset() {
		GateSlot slot = new GateSlot(pin("A", true));
		slot.setGate(new AndGate());
		assertFalse(slot.isEmpty());
		slot.reset();
		assertTrue(slot.isEmpty());
		assertFalse(slot.evaluate());
	}

	@Test
	void testHintedFlag() {
		GateSlot slot = new GateSlot(pin("A", true));
		assertFalse(slot.isHinted());
		slot.setGate(new NotGate());
		slot.setHinted(true);
		assertTrue(slot.isHinted());
		slot.reset();
		assertFalse(slot.isHinted());
		assertTrue(slot.isEmpty());
	}
}
