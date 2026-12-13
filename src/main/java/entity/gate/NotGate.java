package entity.gate;

import entity.base.BaseGate;
import entity.base.Inverting;

/** NOT gate: flips its single input. */
public class NotGate extends BaseGate implements Inverting {
	/** Creates a NOT gate with 1 input. */
	public NotGate() {
		super("NOT", 1);
	}

	/** Returns the input unchanged, before the flip. */
	@Override
	public boolean computeBeforeInvert(boolean[] inputs) {
		return inputs[0];
	}

	/** Returns the NOT picture. */
	@Override
	public String getImagePath() {
		return "gate/not.png";
	}

	/** Returns the flipped input. */
	@Override
	public boolean compute(boolean[] inputs) {
		return !computeBeforeInvert(inputs);
	}
}
