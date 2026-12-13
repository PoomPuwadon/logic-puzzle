package entity.base;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class BaseGateTest {
	private class TestGate extends BaseGate {
		public TestGate(String name, int inputCount) {
			super(name, inputCount);
		}

		@Override
		public boolean compute(boolean[] inputs) {
			return true;
		}

		@Override
		public String getImagePath() {
			return "gate/and.png";
		}
	}

	@Test
	void testConstructor() {
		TestGate gate = new TestGate("XOR", 2);
		assertEquals("XOR", gate.getName());
		assertEquals(2, gate.getInputCount());
		assertEquals("XOR", gate.toString());
	}

	@Test
	void testBlankNameBecomesGate() {
		assertEquals("GATE", new TestGate("", 2).getName());
		assertEquals("GATE", new TestGate("   ", 2).getName());
	}

	@Test
	void testNullNameBecomesGate() {
		assertEquals("GATE", new TestGate(null, 2).getName());
		TestGate gate = new TestGate("AND", 2);
		gate.setName(null);
		assertEquals("GATE", gate.getName());
	}

	@Test
	void testSetName() {
		TestGate gate = new TestGate("AND", 2);
		gate.setName("NOR");
		assertEquals("NOR", gate.getName());
	}

	@Test
	void testInputCountAtLeastOne() {
		assertEquals(1, new TestGate("A", 0).getInputCount());
		assertEquals(1, new TestGate("A", -5).getInputCount());
		assertEquals(1, new TestGate("A", 1).getInputCount());
		assertEquals(3, new TestGate("A", 3).getInputCount());
	}

	@Test
	void testSetInputCount() {
		TestGate gate = new TestGate("A", 2);
		gate.setInputCount(0);
		assertEquals(1, gate.getInputCount());
		gate.setInputCount(4);
		assertEquals(4, gate.getInputCount());
	}
}
