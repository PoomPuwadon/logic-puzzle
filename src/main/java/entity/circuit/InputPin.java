package entity.circuit;

import entity.base.Evaluable;

/** An input switch of the circuit, such as A or B. */
public class InputPin implements Evaluable {
	private String name;
	private boolean isOn;

	/** Creates a switch with a name, turned off. */
	public InputPin(String name) {
		setName(name);
		setOn(false);
	}

	/** Returns true if the switch is on. */
	@Override
	public boolean evaluate() {
		return isOn;
	}

	/** Flips the switch. */
	public void toggle() {
		isOn = !isOn;
	}

	/** Returns true if the switch is on. */
	public boolean isOn() {
		return isOn;
	}

	/** Turns the switch off. */
	public void reset() {
		setOn(false);
	}

	/** Returns the switch name. */
	public String getName() {
		return name;
	}

	/** Sets the switch name. */
	public void setName(String name) {
		this.name = name;
	}

	/** Turns the switch on or off. */
	public void setOn(boolean isOn) {
		this.isOn = isOn;
	}

	/** Returns the name and value, such as "A = 1". */
	@Override
	public String toString() {
		return name + " = " + (isOn ? 1 : 0);
	}
}
