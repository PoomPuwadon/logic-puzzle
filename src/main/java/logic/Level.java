package logic;

import java.util.ArrayList;

import entity.base.BaseGate;
import entity.circuit.GateSlot;
import entity.circuit.InputPin;

/** One puzzle: input switches, gate boxes, outputs, the wanted truth table and the toolbox. */
public class Level {
	private String name;
	private String description;
	private int timeLimit;
	private int timeLeft;
	private int[][] expected;

	private ArrayList<InputPin> inputs;
	private ArrayList<GateSlot> slots;
	private ArrayList<GateSlot> outputs;
	private ArrayList<String> outputNames;
	private ArrayList<BaseGate> toolbox;

	/** Creates an empty level with a name, description, time limit in seconds and wanted outputs. */
	public Level(String name, String description, int timeLimit, int[][] expected) {
		this.name = name;
		this.description = description;
		this.timeLimit = timeLimit;
		this.timeLeft = timeLimit;
		this.expected = expected;
		this.inputs = new ArrayList<InputPin>();
		this.slots = new ArrayList<GateSlot>();
		this.outputs = new ArrayList<GateSlot>();
		this.outputNames = new ArrayList<String>();
		this.toolbox = new ArrayList<BaseGate>();
	}

	/** Adds an input switch and returns it. */
	public InputPin addInput(String name) {
		InputPin pin = new InputPin(name);
		inputs.add(pin);
		return pin;
	}

	/** Adds a gate box and returns it. */
	public GateSlot addSlot(GateSlot slot) {
		slots.add(slot);
		return slot;
	}

	/** Makes a box an output (LED) with the given name. */
	public void addOutput(String name, GateSlot slot) {
		outputNames.add(name);
		outputs.add(slot);
	}

	/** Adds a gate the player can use. */
	public void addToToolbox(BaseGate gate) {
		toolbox.add(gate);
	}

	/** Returns the switch values for a truth-table row (row number in binary). */
	public boolean[] getInputRow(int row) {
		boolean[] values = new boolean[inputs.size()];
		for (int i = 0; i < inputs.size(); i++) {
			int shift = inputs.size() - 1 - i;
			values[i] = ((row >> shift) & 1) == 1;
		}
		return values;
	}

	/** Sets the switches to a truth-table row. */
	public void setInputRow(int row) {
		boolean[] values = getInputRow(row);
		for (int i = 0; i < inputs.size(); i++) {
			inputs.get(i).setOn(values[i]);
		}
	}

	/** Returns the outputs for a row without changing the switches on screen. */
	public boolean[] computeRow(int row) {
		boolean[] saved = new boolean[inputs.size()];
		boolean[] rowValues = getInputRow(row);
		for (int i = 0; i < inputs.size(); i++) {
			saved[i] = inputs.get(i).isOn();
			inputs.get(i).setOn(rowValues[i]);
		}

		boolean[] result = new boolean[outputs.size()];
		for (int i = 0; i < outputs.size(); i++) {
			result[i] = outputs.get(i).evaluate();
		}

		for (int i = 0; i < inputs.size(); i++) {
			inputs.get(i).setOn(saved[i]);
		}
		return result;
	}

	/** Returns true if this gate is sitting in a box. */
	public boolean isInUse(BaseGate gate) {
		for (GateSlot slot : slots) {
			if (slot.getGate() == gate) return true;
		}
		return false;
	}

	/** Returns the toolbox gates that are not in a box, in toolbox order. */
	public ArrayList<BaseGate> getAvailableGates() {
		ArrayList<BaseGate> available = new ArrayList<BaseGate>();
		for (BaseGate gate : toolbox) {
			if (!isInUse(gate)) {
				available.add(gate);
			}
		}
		return available;
	}

	/** Empties every box except hinted ones and turns the switches off. */
	public void reset() {
		for (GateSlot slot : slots) {
			if (!slot.isHinted()) {
				slot.reset();
			}
		}
		for (InputPin pin : inputs) {
			pin.reset();
		}
	}

	/** Empties every box, hinted ones too, and refills the clock. */
	public void restart() {
		for (GateSlot slot : slots) {
			slot.reset();
		}
		reset();
		setTimeLeft(timeLimit);
	}

	/** Returns true if any box was placed by a hint. */
	public boolean isHintUsed() {
		for (GateSlot slot : slots) {
			if (slot.isHinted()) return true;
		}
		return false;
	}

	/** Returns true if the circuit gives the wanted outputs for this row. */
	public boolean isRowCorrect(int row) {
		boolean[] result = computeRow(row);
		for (int i = 0; i < result.length; i++) {
			boolean want = expected[row][i] == 1;
			if (result[i] != want) return false;
		}
		return true;
	}

	/** Returns true if every row of the truth table is correct. */
	public boolean isAllCorrect() {
		for (int row = 0; row < getRowCount(); row++) {
			if (!isRowCorrect(row)) return false;
		}
		return true;
	}

	/** Returns true if no box is empty. */
	public boolean isAllFilled() {
		for (GateSlot slot : slots) {
			if (slot.isEmpty()) return false;
		}
		return true;
	}

	/** Returns the number of truth-table rows. */
	public int getRowCount() {
		return expected.length;
	}

	/** Returns the level name. */
	public String getName() {
		return name;
	}

	/** Returns the level description. */
	public String getDescription() {
		return description;
	}

	/** Returns the full time of the level in seconds. */
	public int getTimeLimit() {
		return timeLimit;
	}

	/** Returns the saved time left in seconds. */
	public int getTimeLeft() {
		return timeLeft;
	}

	/** Saves the time left in seconds. */
	public void setTimeLeft(int timeLeft) {
		this.timeLeft = timeLeft;
	}

	/** Returns the wanted outputs, expected[row][output]. */
	public int[][] getExpected() {
		return expected;
	}

	/** Returns the input switches. */
	public ArrayList<InputPin> getInputs() {
		return inputs;
	}

	/** Returns the gate boxes. */
	public ArrayList<GateSlot> getSlots() {
		return slots;
	}

	/** Returns the boxes that drive the outputs. */
	public ArrayList<GateSlot> getOutputs() {
		return outputs;
	}

	/** Returns the output names. */
	public ArrayList<String> getOutputNames() {
		return outputNames;
	}

	/** Returns every toolbox gate, used or not. */
	public ArrayList<BaseGate> getToolbox() {
		return toolbox;
	}
}
