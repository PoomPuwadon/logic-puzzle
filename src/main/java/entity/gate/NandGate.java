package entity.gate;

import entity.base.Inverting;

/** NAND gate: an AND gate whose result is flipped. Reuses AndGate's compute and picture. */
public class NandGate extends AndGate implements Inverting {
	/** Creates a NAND gate with 2 inputs. */
	public NandGate() {
		super();
		setName("NAND");
	}

	/** Returns the AND result, before the flip. */
	@Override
	public boolean computeBeforeInvert(boolean[] inputs) {
		return super.compute(inputs);
	}

	/** Returns NOT (input 0 AND input 1). */
	@Override
	public boolean compute(boolean[] inputs) {
		return !computeBeforeInvert(inputs);
	}
}
