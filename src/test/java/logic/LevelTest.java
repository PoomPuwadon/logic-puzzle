package logic;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;

import entity.base.BaseGate;
import entity.circuit.GateSlot;

public class LevelTest {
	private static final String[][] ANSWERS = {
			{ "NOT" },
			{ "AND", "NOT" },
			{ "NAND", "NAND", "NAND" },
			{ "OR", "NAND", "AND" },
			{ "OR", "AND", "NOT", "AND" },
			{ "OR", "NAND", "NAND" },
			{ "NOT", "OR", "AND" },
			{ "NOT", "AND", "AND", "OR" },
			{ "NAND", "NAND", "AND", "NAND", "OR" } };

	private Level getLevel(int index) {
		return LevelMakeHere.createLevels().get(index);
	}

	static void fill(Level level, String... gateNames) {
		for (int i = 0; i < gateNames.length; i++) {
			BaseGate found = null;
			for (BaseGate gate : level.getAvailableGates()) {
				if (found == null && gate.getName().equals(gateNames[i])) found = gate;
			}
			assertNotNull(found, "toolbox has no free " + gateNames[i]);
			level.getSlots().get(i).setGate(found);
		}
	}

	static String[] getAnswer(int index) {
		return ANSWERS[index];
	}

	@Test
	void testInputRowsTwoInputs() {
		Level level = getLevel(1);
		assertArrayEquals(new boolean[] { false, false }, level.getInputRow(0));
		assertArrayEquals(new boolean[] { false, true }, level.getInputRow(1));
		assertArrayEquals(new boolean[] { true, false }, level.getInputRow(2));
		assertArrayEquals(new boolean[] { true, true }, level.getInputRow(3));
	}

	@Test
	void testInputRowsOneInput() {
		Level level = getLevel(0);
		assertArrayEquals(new boolean[] { false }, level.getInputRow(0));
		assertArrayEquals(new boolean[] { true }, level.getInputRow(1));
	}

	@Test
	void testSetInputRow() {
		Level level = getLevel(1);
		level.setInputRow(2);
		assertTrue(level.getInputs().get(0).isOn());
		assertFalse(level.getInputs().get(1).isOn());
	}

	@Test
	void testComputeRowKeepsSwitches() {
		Level level = getLevel(1);
		fill(level, "AND", "NOT");
		level.getInputs().get(0).setOn(true);
		assertArrayEquals(new boolean[] { false }, level.computeRow(3));
		assertTrue(level.getInputs().get(0).isOn());
		assertFalse(level.getInputs().get(1).isOn());
	}

	@Test
	void testNineLevels() {
		assertEquals(9, LevelMakeHere.createLevels().size());
		assertEquals(9, ANSWERS.length);
	}

	@Test
	void testTruthTableSizes() {
		for (Level level : LevelMakeHere.createLevels()) {
			int rows = 1 << level.getInputs().size();
			assertEquals(rows, level.getRowCount(), level.getName());
			assertEquals(level.getOutputs().size(), level.getOutputNames().size(), level.getName());
			for (int[] row : level.getExpected()) {
				assertEquals(level.getOutputs().size(), row.length, level.getName());
			}
		}
	}

	@Test
	void testEveryLevelHasDecoys() {
		for (Level level : LevelMakeHere.createLevels()) {
			assertTrue(level.getToolbox().size() > level.getSlots().size(), level.getName());
		}
	}

	@Test
	void testNewLevelState() {
		for (Level level : LevelMakeHere.createLevels()) {
			assertEquals(level.getTimeLimit(), level.getTimeLeft());
			assertFalse(level.isAllFilled());
			assertEquals(level.getToolbox().size(), level.getAvailableGates().size());
		}
	}

	@Test
	void testHalfAdderHasTwoOutputs() {
		Level level = getLevel(4);
		assertEquals(2, level.getOutputs().size());
		assertEquals("S", level.getOutputNames().get(0));
		assertEquals("C", level.getOutputNames().get(1));
	}

	@Test
	void testEveryLevelHasAnAnswer() {
		for (int i = 0; i < ANSWERS.length; i++) {
			Level level = getLevel(i);
			fill(level, ANSWERS[i]);
			assertTrue(level.isAllFilled(), "level " + (i + 1));
			assertTrue(level.isAllCorrect(), "level " + (i + 1));
		}
	}

	@Test
	void testEmptyLevelIsWrong() {
		for (Level level : LevelMakeHere.createLevels()) {
			assertFalse(level.isAllFilled());
			assertFalse(level.isAllCorrect(), level.getName());
		}
	}

	@Test
	void testWrongAnswerRows() {
		Level level = getLevel(1);
		fill(level, "OR", "NOT");
		assertTrue(level.isRowCorrect(0));
		assertFalse(level.isRowCorrect(1));
		assertFalse(level.isRowCorrect(2));
		assertTrue(level.isRowCorrect(3));
		assertFalse(level.isAllCorrect());
	}

	@Test
	void testSwappedAnswerIsWrong() {
		Level level = getLevel(1);
		fill(level, "NOT", "AND");
		assertFalse(level.isAllCorrect());
	}

	@Test
	void testDecoyIsWrong() {
		Level level = getLevel(0);
		fill(level, "AND");
		assertFalse(level.isAllCorrect());
	}

	@Test
	void testHalfAdderNeedsBothOutputs() {
		Level level = getLevel(4);
		fill(level, "OR", "AND", "NOT", "OR");
		assertFalse(level.isRowCorrect(3));
		assertTrue(level.isRowCorrect(1));
		assertFalse(level.isAllCorrect());
	}

	@Test
	void testPartlyFilled() {
		Level level = getLevel(2);
		fill(level, "NAND", "NAND");
		assertFalse(level.isAllFilled());
		assertFalse(level.isAllCorrect());
	}

	@Test
	void testGateInUseLeavesToolbox() {
		Level level = getLevel(0);
		BaseGate not = level.getToolbox().get(2);
		level.getSlots().get(0).setGate(not);
		assertTrue(level.isInUse(not));
		assertFalse(level.getAvailableGates().contains(not));
		assertEquals(2, level.getAvailableGates().size());
	}

	@Test
	void testTakenBackGateKeepsItsPlace() {
		Level level = getLevel(3);
		ArrayList<BaseGate> before = level.getAvailableGates();
		GateSlot slot = level.getSlots().get(0);
		slot.setGate(before.get(0));
		slot.reset();
		assertEquals(before, level.getAvailableGates());
	}

	@Test
	void testToolboxNeverChanges() {
		Level level = getLevel(2);
		ArrayList<BaseGate> before = new ArrayList<BaseGate>(level.getToolbox());
		fill(level, ANSWERS[2]);
		assertEquals(before, level.getToolbox());
		assertEquals(2, level.getAvailableGates().size());
	}

	@Test
	void testReset() {
		Level level = getLevel(2);
		fill(level, ANSWERS[2]);
		level.getInputs().get(0).toggle();
		level.getInputs().get(1).toggle();
		level.reset();
		assertFalse(level.isAllFilled());
		for (GateSlot slot : level.getSlots()) {
			assertTrue(slot.isEmpty());
		}
		assertFalse(level.getInputs().get(0).isOn());
		assertFalse(level.getInputs().get(1).isOn());
		assertEquals(level.getToolbox(), level.getAvailableGates());
	}

	@Test
	void testTimeLeft() {
		Level level = getLevel(0);
		level.setTimeLeft(12);
		assertEquals(12, level.getTimeLeft());
		assertEquals(30, level.getTimeLimit());
	}

	@Test
	void testFindSolutionForEveryLevel() {
		for (Level level : LevelMakeHere.createLevels()) {
			String[] solution = HintUtil.findSolution(level);
			assertNotNull(solution, level.getName());
			assertEquals(level.getSlots().size(), solution.length, level.getName());
			fill(level, solution);
			assertTrue(level.isAllCorrect(), level.getName());
		}
	}

	@Test
	void testFindSolutionKeepsBoard() {
		Level level = getLevel(3);
		fill(level, "AND");
		BaseGate placed = level.getSlots().get(0).getGate();
		HintUtil.findSolution(level);
		assertSame(placed, level.getSlots().get(0).getGate());
		assertTrue(level.getSlots().get(1).isEmpty());
		assertTrue(level.getSlots().get(2).isEmpty());
	}

	@Test
	void testSwappedXorIsAlsoRight() {
		Level level = getLevel(3);
		fill(level, "NAND", "OR", "AND");
		assertTrue(level.isAllCorrect());
		assertNull(HintUtil.giveHint(level));
	}

	@Test
	void testHintFollowsPlayersAnswer() {
		Level level = getLevel(3);
		fill(level, "NAND");
		GateSlot hinted = HintUtil.giveHint(level);
		assertSame(level.getSlots().get(1), hinted);
		assertEquals("OR", hinted.getGate().getName());
		assertEquals("NAND", level.getSlots().get(0).getGate().getName());
		assertFalse(level.getSlots().get(0).isHinted());

		level = getLevel(3);
		fill(level, "OR");
		hinted = HintUtil.giveHint(level);
		assertSame(level.getSlots().get(1), hinted);
		assertEquals("NAND", hinted.getGate().getName());
		assertEquals("OR", level.getSlots().get(0).getGate().getName());
	}

	@Test
	void testHintOnEmptyLevel4() {
		Level level = getLevel(3);
		HintUtil.giveHint(level);
		HintUtil.giveHint(level);
		HintUtil.giveHint(level);
		assertTrue(level.isAllCorrect());
	}

	@Test
	void testHintsAloneSolveEveryLevel() {
		for (Level level : LevelMakeHere.createLevels()) {
			for (int i = 0; i < level.getSlots().size(); i++) {
				assertNotNull(HintUtil.giveHint(level), level.getName());
			}
			assertNull(HintUtil.giveHint(level), level.getName());
			assertTrue(level.isAllCorrect(), level.getName());
		}
	}

	@Test
	void testExpectedXnor() {
		Level level = getLevel(5);
		for (int row = 0; row < level.getRowCount(); row++) {
			boolean[] in = level.getInputRow(row);
			assertEquals(in[0] == in[1] ? 1 : 0, level.getExpected()[row][0], "row " + row);
		}
	}

	@Test
	void testExpectedAlarm() {
		Level level = getLevel(6);
		for (int row = 0; row < level.getRowCount(); row++) {
			boolean[] in = level.getInputRow(row);
			assertEquals(!in[0] && (in[1] || in[2]) ? 1 : 0, level.getExpected()[row][0], "row " + row);
		}
	}

	@Test
	void testExpectedSelector() {
		Level level = getLevel(7);
		for (int row = 0; row < level.getRowCount(); row++) {
			boolean[] in = level.getInputRow(row);
			boolean picked = in[2] ? in[1] : in[0];
			assertEquals(picked ? 1 : 0, level.getExpected()[row][0], "row " + row);
		}
	}

	@Test
	void testExpectedMajority() {
		Level level = getLevel(8);
		for (int row = 0; row < level.getRowCount(); row++) {
			int ones = 0;
			for (boolean value : level.getInputRow(row)) {
				if (value) ones++;
			}
			assertEquals(ones >= 2 ? 1 : 0, level.getExpected()[row][0], "row " + row);
		}
	}

	@Test
	void testRestart() {
		Level level = getLevel(1);
		assertFalse(level.isHintUsed());
		HintUtil.giveHint(level);
		assertTrue(level.isHintUsed());
		level.setTimeLeft(3);
		level.restart();
		assertFalse(level.isHintUsed());
		assertTrue(level.getSlots().get(0).isEmpty());
		assertEquals(level.getTimeLimit(), level.getTimeLeft());
	}

	@Test
	void testHintBorrowsFromWrongBox() {
		Level level = getLevel(1);
		fill(level, "NOT", "AND");
		GateSlot hinted = HintUtil.giveHint(level);
		assertSame(level.getSlots().get(0), hinted);
		assertEquals("AND", hinted.getGate().getName());
		assertTrue(level.getSlots().get(1).isEmpty());
		HintUtil.giveHint(level);
		assertEquals("NOT", level.getSlots().get(1).getGate().getName());
		assertTrue(level.isAllCorrect());
	}

	@Test
	void testLaterHintsKeepEarlierHints() {
		Level level = getLevel(4);
		GateSlot first = HintUtil.giveHint(level);
		BaseGate firstGate = first.getGate();
		for (int i = 1; i < level.getSlots().size(); i++) {
			HintUtil.giveHint(level);
		}
		assertSame(firstGate, first.getGate());
		assertTrue(level.isAllCorrect());
	}

	@Test
	void testResetKeepsHintedBoxes() {
		Level level = getLevel(1);
		HintUtil.giveHint(level);
		level.getSlots().get(1).setGate(level.getAvailableGates().get(0));
		level.reset();
		assertFalse(level.getSlots().get(0).isEmpty());
		assertTrue(level.getSlots().get(1).isEmpty());
	}
}
