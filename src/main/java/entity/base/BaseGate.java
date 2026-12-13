package entity.base;

/** Parent class of every logic gate. Holds the gate's name and how many inputs it reads. */
public abstract class BaseGate {
	private String name;
	private int inputCount;

	/** Creates a gate with a name and a number of inputs. */
	protected BaseGate(String name, int inputCount) {
		setName(name);
		setInputCount(inputCount);
	}

	/** Works out this gate's output from its input values. */
	public abstract boolean compute(boolean[] inputs);

	/** Returns the resource path of this gate's picture. */
	public abstract String getImagePath();

	/** Returns the gate's name, such as "AND". */
	public String getName() {
		return name;
	}

	/** Sets the name; a null or blank name becomes "GATE". */
	public void setName(String name) {
		if (name == null || name.isBlank()) {
			name = "GATE";
		}
		this.name = name;
	}

	/** Returns how many inputs the gate reads. */
	public int getInputCount() {
		return inputCount;
	}

	/** Sets the number of inputs; anything below 1 becomes 1. */
	public void setInputCount(int inputCount) {
		if (inputCount < 1) {
			inputCount = 1;
		}
		this.inputCount = inputCount;
	}

	/** Returns the gate's name. */
	@Override
	public String toString() {
		return name;
	}
}
