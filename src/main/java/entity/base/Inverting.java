package entity.base;

/** A gate that flips its result at the end, drawn with a small circle at its output. */
public interface Inverting {
	/** Returns the result before it is flipped. */
	boolean computeBeforeInvert(boolean[] inputs);
}
