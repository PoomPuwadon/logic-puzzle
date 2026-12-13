package entity.circuit;

import entity.base.BaseGate;
import entity.base.Evaluable;

/** A box in the circuit where the player puts a gate. Its inputs are switches or other boxes. */
public class GateSlot implements Evaluable {
	private Evaluable[] inputs;
	private BaseGate gate;
	private boolean isHinted;

	/** Creates an empty box with one input wire. */
	public GateSlot(Evaluable input) {
		this.inputs = new Evaluable[] { input };
		setGate(null);
	}

	/** Creates an empty box with two input wires. */
	public GateSlot(Evaluable input1, Evaluable input2) {
		this.inputs = new Evaluable[] { input1, input2 };
		setGate(null);
	}

	/** Returns the gate's output for the current wire values; an empty box gives 0. */
	@Override
	public boolean evaluate() {
		if (isEmpty()) {
			return false;
		}
		boolean[] values = new boolean[gate.getInputCount()];
		for (int i = 0; i < values.length; i++) {
			int wire = Math.min(i, inputs.length - 1);
			values[i] = inputs[wire].evaluate();
		}
		return gate.compute(values);
	}

	/** Empties the box and removes its hint mark. */
	public void reset() {
		setGate(null);
		setHinted(false);
	}

	/** Returns true if no gate is in the box. */
	public boolean isEmpty() {
		return gate == null;
	}

	/** Returns the wires going into the box. */
	public Evaluable[] getInputs() {
		return inputs;
	}

	/** Returns the gate in the box, or null. */
	public BaseGate getGate() {
		return gate;
	}

	/** Puts a gate in the box (null empties it). */
	public void setGate(BaseGate gate) {
		this.gate = gate;
	}

	/** Returns true if a hint placed this gate. */
	public boolean isHinted() {
		return isHinted;
	}

	/** Marks the box as placed by a hint. */
	public void setHinted(boolean isHinted) {
		this.isHinted = isHinted;
	}
}
