package entity.gate;

import entity.base.BaseGate;

/** AND gate: outputs 1 only when both inputs are 1. */
public class AndGate extends BaseGate {
	/** Creates an AND gate with 2 inputs. */
	public AndGate() {
		super("AND", 2);
	}

	/** Returns the AND picture. */
	@Override
	public String getImagePath() {
		return "gate/and.png";
	}

	/** Returns input 0 AND input 1. */
	@Override
	public boolean compute(boolean[] inputs) {
		return inputs[0] && inputs[1];
	}
}
