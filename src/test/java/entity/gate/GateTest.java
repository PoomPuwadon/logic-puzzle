package entity.gate;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import entity.base.BaseGate;
import entity.base.Inverting;

public class GateTest {
	private boolean[] in(boolean a, boolean b) {
		return new boolean[] { a, b };
	}

	@Test
	void testAndTruthTable() {
		AndGate and = new AndGate();
		assertFalse(and.compute(in(false, false)));
		assertFalse(and.compute(in(false, true)));
		assertFalse(and.compute(in(true, false)));
		assertTrue(and.compute(in(true, true)));
	}

	@Test
	void testOrTruthTable() {
		OrGate or = new OrGate();
		assertFalse(or.compute(in(false, false)));
		assertTrue(or.compute(in(false, true)));
		assertTrue(or.compute(in(true, false)));
		assertTrue(or.compute(in(true, true)));
	}

	@Test
	void testNotTruthTable() {
		NotGate not = new NotGate();
		assertTrue(not.compute(new boolean[] { false }));
		assertFalse(not.compute(new boolean[] { true }));
	}

	@Test
	void testNandTruthTable() {
		NandGate nand = new NandGate();
		assertTrue(nand.compute(in(false, false)));
		assertTrue(nand.compute(in(false, true)));
		assertTrue(nand.compute(in(true, false)));
		assertFalse(nand.compute(in(true, true)));
	}

	@Test
	void testNandIsOppositeOfAnd() {
		boolean[][] rows = { in(false, false), in(false, true), in(true, false), in(true, true) };
		for (boolean[] row : rows) {
			assertEquals(!new AndGate().compute(row), new NandGate().compute(row));
		}
	}

	@Test
	void testComputeBeforeInvert() {
		NandGate nand = new NandGate();
		assertTrue(nand.computeBeforeInvert(in(true, true)));
		assertFalse(nand.computeBeforeInvert(in(true, false)));
		NotGate not = new NotGate();
		assertTrue(not.computeBeforeInvert(new boolean[] { true }));
		assertFalse(not.computeBeforeInvert(new boolean[] { false }));
	}

	@Test
	void testPolymorphicCompute() {
		BaseGate[] gates = { new AndGate(), new OrGate(), new NandGate() };
		boolean[] expected = { false, true, true };
		for (int i = 0; i < gates.length; i++) {
			assertEquals(expected[i], gates[i].compute(in(true, false)), gates[i].getName());
		}
	}

	@Test
	void testNamesAndInputCounts() {
		assertEquals("AND", new AndGate().getName());
		assertEquals("OR", new OrGate().getName());
		assertEquals("NOT", new NotGate().getName());
		assertEquals("NAND", new NandGate().getName());
		assertEquals(2, new AndGate().getInputCount());
		assertEquals(2, new OrGate().getInputCount());
		assertEquals(1, new NotGate().getInputCount());
		assertEquals(2, new NandGate().getInputCount());
	}

	@Test
	void testNandIsAnAndGate() {
		assertTrue(new NandGate() instanceof AndGate);
		assertFalse(new AndGate() instanceof NandGate);
	}

	@Test
	void testOnlyNotAndNandAreInverting() {
		assertTrue(new NotGate() instanceof Inverting);
		assertTrue(new NandGate() instanceof Inverting);
		assertFalse(new AndGate() instanceof Inverting);
		assertFalse(new OrGate() instanceof Inverting);
	}

	@Test
	void testImagePaths() {
		assertEquals("gate/and.png", new AndGate().getImagePath());
		assertEquals("gate/or.png", new OrGate().getImagePath());
		assertEquals("gate/not.png", new NotGate().getImagePath());
		assertEquals("gate/and.png", new NandGate().getImagePath());
	}

	@Test
	void testImagesExist() {
		BaseGate[] gates = { new AndGate(), new OrGate(), new NotGate(), new NandGate() };
		for (BaseGate gate : gates) {
			assertNotNull(ClassLoader.getSystemResource(gate.getImagePath()), gate.getName());
		}
		assertNotNull(ClassLoader.getSystemResource("gate/bubble.png"));
	}
}
