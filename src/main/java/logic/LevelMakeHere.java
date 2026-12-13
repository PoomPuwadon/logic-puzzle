package logic;

import java.util.ArrayList;

import entity.circuit.GateSlot;
import entity.circuit.InputPin;
import entity.gate.AndGate;
import entity.gate.NandGate;
import entity.gate.NotGate;
import entity.gate.OrGate;

/** Builds the 9 levels of the game. */
public class LevelMakeHere {
	/** Returns a fresh list of all levels, in order. */
	public static ArrayList<Level> createLevels() {
		ArrayList<Level> levels = new ArrayList<Level>();
		levels.add(createInverter());
		levels.add(createNand());
		levels.add(createOrFromNand());
		levels.add(createXor());
		levels.add(createHalfAdder());
		levels.add(createXnor());
		levels.add(createAlarm());
		levels.add(createSelector());
		levels.add(createMajority());
		return levels;
	}

	private static Level createInverter() {
		Level level = new Level("Inverter", "Make Q the opposite of A.", 30, new int[][] { { 1 }, { 0 } });
		InputPin a = level.addInput("A");
		GateSlot s1 = level.addSlot(new GateSlot(a));
		level.addOutput("Q", s1);
		level.addToToolbox(new AndGate());
		level.addToToolbox(new OrGate());
		level.addToToolbox(new NotGate());
		return level;
	}

	private static Level createNand() {
		Level level = new Level("Build a NAND", "Q is 0 only when A and B are both 1.", 45,
				new int[][] { { 1 }, { 1 }, { 1 }, { 0 } });
			InputPin a = level.addInput("A");
			InputPin b = level.addInput("B");
			GateSlot s1 = level.addSlot(new GateSlot(a, b));
			GateSlot s2 = level.addSlot(new GateSlot(s1));
			level.addOutput("Q", s2);
			level.addToToolbox(new OrGate());
			level.addToToolbox(new NotGate());
			level.addToToolbox(new AndGate());
			level.addToToolbox(new OrGate());
			return level;
	}

	private static Level createOrFromNand() {
		Level level = new Level("OR from NANDs", "Make Q = A OR B. Hint: NAND(A, A) = NOT A.", 60,
				new int[][] { { 0 }, { 1 }, { 1 }, { 1 } });
		InputPin a = level.addInput("A");
		InputPin b = level.addInput("B");
		GateSlot s1 = level.addSlot(new GateSlot(a, a));
		GateSlot s2 = level.addSlot(new GateSlot(b, b));
		GateSlot s3 = level.addSlot(new GateSlot(s1, s2));
		level.addOutput("Q", s3);
		level.addToToolbox(new NandGate());
		level.addToToolbox(new NandGate());
		level.addToToolbox(new NandGate());
		level.addToToolbox(new AndGate());
		level.addToToolbox(new AndGate());
		return level;
	}

	private static Level createXor() {
		Level level = new Level("Exclusive OR", "Q is 1 when exactly one of A and B is 1.", 60,
				new int[][] { { 0 }, { 1 }, { 1 }, { 0 } });
		InputPin a = level.addInput("A");
		InputPin b = level.addInput("B");
		GateSlot s1 = level.addSlot(new GateSlot(a, b));
		GateSlot s2 = level.addSlot(new GateSlot(a, b));
		GateSlot s3 = level.addSlot(new GateSlot(s1, s2));
		level.addOutput("Q", s3);
		level.addToToolbox(new AndGate());
		level.addToToolbox(new NandGate());
		level.addToToolbox(new NotGate());
		level.addToToolbox(new OrGate());
		level.addToToolbox(new AndGate());
		return level;
	}

	private static Level createHalfAdder() {
		Level level = new Level("Half Adder", "Add A + B. S is the sum bit, C is the carry bit.", 90,
				new int[][] { { 0, 0 }, { 1, 0 }, { 1, 0 }, { 0, 1 } });
		InputPin a = level.addInput("A");
		InputPin b = level.addInput("B");
		GateSlot s1 = level.addSlot(new GateSlot(a, b));
		GateSlot s2 = level.addSlot(new GateSlot(a, b));
		GateSlot s3 = level.addSlot(new GateSlot(s2));
		GateSlot s4 = level.addSlot(new GateSlot(s1, s3));
		level.addOutput("S", s4);
		level.addOutput("C", s2);
		level.addToToolbox(new OrGate());
		level.addToToolbox(new AndGate());
		level.addToToolbox(new AndGate());
		level.addToToolbox(new NotGate());
		level.addToToolbox(new NandGate());
		level.addToToolbox(new OrGate());
		return level;
	}

	private static Level createXnor() {
		Level level = new Level("Same or Not", "Q is 1 when A and B are the same.", 60,
				new int[][] { { 1 }, { 0 }, { 0 }, { 1 } });
		InputPin a = level.addInput("A");
		InputPin b = level.addInput("B");
		GateSlot s1 = level.addSlot(new GateSlot(a, b));
		GateSlot s2 = level.addSlot(new GateSlot(a, b));
		GateSlot s3 = level.addSlot(new GateSlot(s1, s2));
		level.addOutput("Q", s3);
		level.addToToolbox(new AndGate());
		level.addToToolbox(new NandGate());
		level.addToToolbox(new OrGate());
		level.addToToolbox(new NotGate());
		level.addToToolbox(new NandGate());
		return level;
	}

	private static Level createAlarm() {
		Level level = new Level("Alarm", "B and C are sensors: either one sets off Q. A = 1 mutes the alarm.", 75,
				new int[][] { { 0 }, { 1 }, { 1 }, { 1 }, { 0 }, { 0 }, { 0 }, { 0 } });
		InputPin a = level.addInput("A");
		InputPin b = level.addInput("B");
		InputPin c = level.addInput("C");
		GateSlot s1 = level.addSlot(new GateSlot(a));
		GateSlot s2 = level.addSlot(new GateSlot(b, c));
		GateSlot s3 = level.addSlot(new GateSlot(s1, s2));
		level.addOutput("Q", s3);
		level.addToToolbox(new AndGate());
		level.addToToolbox(new AndGate());
		level.addToToolbox(new OrGate());
		level.addToToolbox(new NandGate());
		level.addToToolbox(new NotGate());
		return level;
	}

	private static Level createSelector() {
		Level level = new Level("Selector", "S picks the input: Q = A when S is 0, Q = B when S is 1.", 90,
				new int[][] { { 0 }, { 0 }, { 0 }, { 1 }, { 1 }, { 0 }, { 1 }, { 1 } });
		InputPin a = level.addInput("A");
		InputPin b = level.addInput("B");
		InputPin s = level.addInput("S");
		GateSlot s1 = level.addSlot(new GateSlot(s));
		GateSlot s2 = level.addSlot(new GateSlot(s1, a));
		GateSlot s3 = level.addSlot(new GateSlot(b, s));
		GateSlot s4 = level.addSlot(new GateSlot(s2, s3));
		level.addOutput("Q", s4);
		level.addToToolbox(new OrGate());
		level.addToToolbox(new AndGate());
		level.addToToolbox(new NotGate());
		level.addToToolbox(new NandGate());
		level.addToToolbox(new AndGate());
		level.addToToolbox(new OrGate());
		return level;
	}

	private static Level createMajority() {
		Level level = new Level("Majority Vote", "Q is 1 when at least two of A, B and C are 1.", 120,
				new int[][] { { 0 }, { 0 }, { 0 }, { 1 }, { 0 }, { 1 }, { 1 }, { 1 } });
		InputPin a = level.addInput("A");
		InputPin b = level.addInput("B");
		InputPin c = level.addInput("C");
		GateSlot s1 = level.addSlot(new GateSlot(a, b));
		GateSlot s2 = level.addSlot(new GateSlot(b, c));
		GateSlot s3 = level.addSlot(new GateSlot(a, c));
		GateSlot s4 = level.addSlot(new GateSlot(s1, s2));
		GateSlot s5 = level.addSlot(new GateSlot(s4, s3));
		level.addOutput("Q", s5);
		level.addToToolbox(new NandGate());
		level.addToToolbox(new OrGate());
		level.addToToolbox(new NandGate());
		level.addToToolbox(new AndGate());
		level.addToToolbox(new NandGate());
		level.addToToolbox(new NotGate());
		level.addToToolbox(new OrGate());
		return level;
	}
}
