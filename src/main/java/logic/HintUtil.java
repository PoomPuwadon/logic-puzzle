package logic;

import java.util.ArrayList;

import entity.base.BaseGate;
import entity.circuit.GateSlot;

/** Static methods that find a working answer for a level and give hints. */
public class HintUtil {
	/** Tries every way to fill the boxes with toolbox gates and returns the gate names of a correct answer closest to the player's board, or null. */
	public static String[] findSolution(Level level) {
		ArrayList<GateSlot> slots = level.getSlots();
		BaseGate[] current = new BaseGate[slots.size()];
		ArrayList<BaseGate> used = new ArrayList<BaseGate>();
		for (int i = 0; i < slots.size(); i++) {
			current[i] = slots.get(i).getGate();
			if (slots.get(i).isHinted()) {
				used.add(current[i]);
			}
		}

		String[] best = tryEveryGate(level, 0, current, used, null);

		for (int i = 0; i < slots.size(); i++) {
			slots.get(i).setGate(current[i]);
		}
		return best;
	}

	private static String[] tryEveryGate(Level level, int index, BaseGate[] current, ArrayList<BaseGate> used,
			String[] best) {
		ArrayList<GateSlot> slots = level.getSlots();
		if (index == slots.size()) {
			if (!level.isAllCorrect()) {
				return best;
			}
			String[] names = new String[slots.size()];
			for (int i = 0; i < slots.size(); i++) {
				names[i] = slots.get(i).getGate().getName();
			}
			if (best == null || countMatches(names, current) > countMatches(best, current)) {
				return names;
			}
			return best;
		}

		GateSlot slot = slots.get(index);
		if (slot.isHinted()) {
			return tryEveryGate(level, index + 1, current, used, best);
		}
		for (BaseGate gate : level.getToolbox()) {
			if (!used.contains(gate)) {
				slot.setGate(gate);
				used.add(gate);
				best = tryEveryGate(level, index + 1, current, used, best);
				used.remove(gate);
			}
		}
		return best;
	}

	private static int countMatches(String[] names, BaseGate[] current) {
		int matches = 0;
		for (int i = 0; i < names.length; i++) {
			if (current[i] != null && current[i].getName().equals(names[i])) {
				matches++;
			}
		}
		return matches;
	}

	/** Puts the right gate into the first wrong or empty box and returns that box, or null if every box is already right. */
	public static GateSlot giveHint(Level level) {
		ArrayList<GateSlot> slots = level.getSlots();
		String[] solution = findSolution(level);
		if (solution == null) {
			return null;
		}
		for (int i = 0; i < slots.size(); i++) {
			if (isSlotRight(slots.get(i), solution[i])) {
				continue;
			}
			BaseGate gate = findGateForHint(level, i, solution);
			if (gate == null) {
				return null;
			}
			GateSlot slot = slots.get(i);
			slot.reset();
			slot.setGate(gate);
			slot.setHinted(true);
			return slot;
		}
		return null;
	}

	private static boolean isSlotRight(GateSlot slot, String gateName) {
		if (slot.isEmpty()) {
			return false;
		}
		String placed = slot.getGate().getName();
		return placed.equals(gateName);
	}

	private static BaseGate findGateForHint(Level level, int target, String[] solution) {
		ArrayList<GateSlot> slots = level.getSlots();
		String name = solution[target];
		for (BaseGate gate : level.getAvailableGates()) {
			if (gate.getName().equals(name)) {
				return gate;
			}
		}
		for (int i = 0; i < slots.size(); i++) {
			GateSlot other = slots.get(i);
			if (i != target && !isSlotRight(other, solution[i]) && !other.isEmpty()
					&& other.getGate().getName().equals(name)) {
				BaseGate gate = other.getGate();
				other.reset();
				return gate;
			}
		}
		return null;
	}
}
