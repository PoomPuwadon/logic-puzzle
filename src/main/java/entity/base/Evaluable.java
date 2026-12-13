package entity.base;

/** Anything that has a 0/1 value in the circuit: a switch or a gate box. */
public interface Evaluable {
	/** Returns the current value (true = 1). */
	boolean evaluate();
}
