package entity.gate;

import entity.base.BaseGate;

/** OR gate: outputs 1 when at least one input is 1. */
public class OrGate extends BaseGate {
	/** Creates an OR gate with 2 inputs. */
	public OrGate() {
		super("OR", 2);
	}

	/** Returns the OR picture. */
	@Override
	public String getImagePath() {
		return "gate/or.png";
	}

	/** Returns input 0 OR input 1. */
	@Override
	public boolean compute(boolean[] inputs) {
		return inputs[0] || inputs[1];
	}
}
