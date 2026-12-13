package logic;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import entity.base.BaseGate;
import entity.circuit.GateSlot;
import entity.circuit.InputPin;

public class GameLogicTest {
	private GameLogic logic;

	@BeforeEach
	void setUp() {
		logic = GameLogic.getInstance();
		logic.setGamePane(null);
		logic.newGame();
		logic.resetStars();
	}

	@AfterEach
	void tearDown() {
		logic.stopTimer();
	}

	private BaseGate gate(int index) {
		return logic.getCurrentLevel().getToolbox().get(index);
	}

	private GateSlot slot(int index) {
		return logic.getCurrentLevel().getSlots().get(index);
	}

	private void solveCurrentLevel() {
		LevelTest.fill(logic.getCurrentLevel(), LevelTest.getAnswer(logic.getLevelIndex()));
		logic.finishTest();
	}

	@Test
	void testNewGame() {
		assertEquals(0, logic.getLevelIndex());
		assertEquals(3, logic.getLives());
		assertEquals(9, logic.getLevelCount());
		assertNull(logic.getSelectedGate());
		assertFalse(logic.isTesting());
		assertFalse(logic.isLocked());
		assertEquals(30, logic.getTimer().getSeconds());
		for (int i = 0; i < logic.getLevelCount(); i++) {
			assertFalse(logic.isSolved(i));
		}
	}

	@Test
	void testGameState() {
		assertEquals(GameState.PLAYING, logic.getState());
		logic.finishTest();
		assertEquals(GameState.PLAYING, logic.getState());
		assertFalse(logic.isLocked());
		solveCurrentLevel();
		assertEquals(GameState.SOLVED, logic.getState());
		assertTrue(logic.isLocked());
		logic.changeLevel(1);
		assertEquals(GameState.PLAYING, logic.getState());
		logic.changeLevel(0);
		assertEquals(GameState.SOLVED, logic.getState());
	}

	@Test
	void testSingleton() {
		assertSame(logic, GameLogic.getInstance());
	}

	@Test
	void testSelectGate() {
		logic.selectGate(gate(0));
		assertSame(gate(0), logic.getSelectedGate());
		logic.selectGate(gate(1));
		assertSame(gate(1), logic.getSelectedGate());
	}

	@Test
	void testClickSelectedGateAgainDeselects() {
		logic.selectGate(gate(2));
		logic.selectGate(gate(2));
		assertNull(logic.getSelectedGate());
	}

	@Test
	void testPlaceGate() {
		logic.selectGate(gate(2));
		logic.clickSlot(slot(0));
		assertSame(gate(2), slot(0).getGate());
		assertNull(logic.getSelectedGate());
		assertFalse(logic.getCurrentLevel().getAvailableGates().contains(gate(2)));
	}

	@Test
	void testClickEmptyBoxWithNothingSelected() {
		logic.clickSlot(slot(0));
		assertTrue(slot(0).isEmpty());
	}

	@Test
	void testTakeGateBack() {
		logic.selectGate(gate(1));
		logic.clickSlot(slot(0));
		logic.clickSlot(slot(0));
		assertTrue(slot(0).isEmpty());
		assertEquals(logic.getCurrentLevel().getToolbox(), logic.getCurrentLevel().getAvailableGates());
	}

	@Test
	void testSwapGate() {
		logic.selectGate(gate(0));
		logic.clickSlot(slot(0));
		logic.selectGate(gate(2));
		logic.clickSlot(slot(0));
		assertSame(gate(2), slot(0).getGate());
		assertTrue(logic.getCurrentLevel().getAvailableGates().contains(gate(0)));
	}

	@Test
	void testToggleInput() {
		InputPin a = logic.getCurrentLevel().getInputs().get(0);
		logic.toggleInput(a);
		assertTrue(a.isOn());
		logic.toggleInput(a);
		assertFalse(a.isOn());
	}

	@Test
	void testResetBoardKeepsClock() {
		logic.getTimer().decrementTimer(7);
		logic.selectGate(gate(2));
		logic.clickSlot(slot(0));
		logic.resetBoard();
		assertTrue(slot(0).isEmpty());
		assertEquals(23, logic.getTimer().getSeconds());
	}

	@Test
	void testCheckNeedsEveryBoxFilled() {
		logic.checkAnswer();
		assertFalse(logic.isTesting());
	}

	@Test
	void testCorrectAnswerSolvesLevel() {
		solveCurrentLevel();
		assertTrue(logic.isSolved(0));
		assertTrue(logic.isLocked());
		assertFalse(logic.isTesting());
	}

	@Test
	void testWrongAnswerCostsTenSeconds() {
		LevelTest.fill(logic.getCurrentLevel(), "AND");
		logic.finishTest();
		assertFalse(logic.isSolved(0));
		assertEquals(20, logic.getTimer().getSeconds());
		assertEquals(3, logic.getLives());
	}

	@Test
	void testPenaltyCanCostALife() {
		logic.getTimer().decrementTimer(25);
		LevelTest.fill(logic.getCurrentLevel(), "AND");
		logic.finishTest();
		assertEquals(2, logic.getLives());
		assertTrue(slot(0).isEmpty());
		assertEquals(30, logic.getTimer().getSeconds());
	}

	@Test
	void testLosingLastLifeIsGameOver() {
		for (int i = 0; i < 3; i++) {
			logic.getTimer().decrementTimer(25);
			LevelTest.fill(logic.getCurrentLevel(), "AND");
			logic.finishTest();
		}
		assertEquals(3, logic.getLives());
		assertEquals(0, logic.getLevelIndex());
	}

	@Test
	void testSolvedLevelIsLocked() {
		solveCurrentLevel();
		BaseGate placed = slot(0).getGate();
		InputPin a = logic.getCurrentLevel().getInputs().get(0);

		logic.clickSlot(slot(0));
		assertSame(placed, slot(0).getGate());
		logic.toggleInput(a);
		assertFalse(a.isOn());
		logic.selectGate(gate(0));
		assertNull(logic.getSelectedGate());
		logic.resetBoard();
		assertFalse(slot(0).isEmpty());
		assertTrue(logic.isSolved(0));
	}

	@Test
	void testCannotSkipUnsolvedLevel() {
		logic.changeLevel(1);
		assertEquals(0, logic.getLevelIndex());
	}

	@Test
	void testCannotLeaveTheLevelList() {
		logic.changeLevel(-1);
		assertEquals(0, logic.getLevelIndex());
	}

	@Test
	void testNextAfterSolving() {
		solveCurrentLevel();
		logic.changeLevel(1);
		assertEquals(1, logic.getLevelIndex());
		assertEquals(45, logic.getTimer().getSeconds());
		assertFalse(logic.isLocked());
	}

	@Test
	void testPrevNextKeepsTime() {
		solveCurrentLevel();
		logic.changeLevel(1);
		logic.getTimer().decrementTimer(15);
		logic.changeLevel(0);
		logic.changeLevel(1);
		assertEquals(30, logic.getTimer().getSeconds());
	}

	@Test
	void testTimeUsed() {
		logic.getTimer().decrementTimer(4);
		solveCurrentLevel();
		assertEquals(4, logic.getTimeUsed());
	}

	@Test
	void testWinningStartsNewGame() {
		for (int i = 0; i < 9; i++) {
			assertEquals(i, logic.getLevelIndex());
			solveCurrentLevel();
			if (i < 8) {
				logic.changeLevel(i + 1);
			}
		}
		assertEquals(0, logic.getLevelIndex());
		assertFalse(logic.isSolved(0));
		assertEquals(3, logic.getLives());
		assertEquals(logic.getLevelCount() * 3, logic.getTotalStars());
	}

	@Test
	void testThreeStars() {
		assertEquals(0, logic.getStars(0));
		solveCurrentLevel();
		assertEquals(3, logic.getStars(0));
	}

	@Test
	void testHintCostsAStar() {
		logic.useHint();
		logic.finishTest();
		assertEquals(2, logic.getStars(0));
	}

	@Test
	void testSlowCostsAStar() {
		logic.getTimer().decrementTimer(15);
		solveCurrentLevel();
		assertEquals(3, logic.getStars(0));

		logic.openLevel(0);
		logic.resetStars();
		logic.getTimer().decrementTimer(16);
		solveCurrentLevel();
		assertEquals(2, logic.getStars(0));
	}

	@Test
	void testSlowWithHintIsOneStar() {
		logic.useHint();
		logic.getTimer().decrementTimer(20);
		logic.finishTest();
		assertEquals(1, logic.getStars(0));
	}

	@Test
	void testReplayKeepsBestStars() {
		logic.useHint();
		logic.finishTest();
		logic.openLevel(0);
		solveCurrentLevel();
		assertEquals(3, logic.getStars(0));
		logic.openLevel(0);
		logic.useHint();
		logic.finishTest();
		assertEquals(3, logic.getStars(0));
		assertEquals(3, logic.getTotalStars());
	}

	@Test
	void testOnlyLevelOneIsUnlockedAtFirst() {
		assertTrue(logic.isUnlocked(0));
		for (int i = 1; i < logic.getLevelCount(); i++) {
			assertFalse(logic.isUnlocked(i));
		}
		assertFalse(logic.isUnlocked(-1));
		assertFalse(logic.isUnlocked(logic.getLevelCount()));
	}

	@Test
	void testSolvingUnlocksOnlyTheNextLevel() {
		solveCurrentLevel();
		assertTrue(logic.isUnlocked(1));
		assertFalse(logic.isUnlocked(2));
		assertEquals(1, logic.getNextUnsolvedLevel());
	}

	@Test
	void testCannotOpenLockedLevel() {
		logic.openLevel(3);
		assertEquals(0, logic.getLevelIndex());
	}

	@Test
	void testOpeningSolvedLevelStartsItAgain() {
		logic.getTimer().decrementTimer(5);
		solveCurrentLevel();
		logic.openLevel(0);
		assertFalse(logic.isLocked());
		assertTrue(slot(0).isEmpty());
		assertEquals(30, logic.getTimer().getSeconds());
		assertTrue(logic.isUnlocked(1));
	}

	@Test
	void testLeavingAnUnsolvedLevelKeepsIt() {
		logic.getTimer().decrementTimer(12);
		logic.selectGate(gate(0));
		logic.clickSlot(slot(0));
		logic.leaveLevel();
		assertTrue(logic.getTimer().isStop());
		logic.openLevel(0);
		assertEquals(18, logic.getTimer().getSeconds());
		assertSame(gate(0), slot(0).getGate());
	}

	@Test
	void testGameOverWipesStarsAndLocksLevels() {
		solveCurrentLevel();
		logic.changeLevel(1);
		for (int i = 0; i < 3; i++) {
			logic.getTimer().decrementTimer(40);
			LevelTest.fill(logic.getCurrentLevel(), "OR", "NOT");
			logic.finishTest();
		}
		assertEquals(3, logic.getLives());
		assertEquals(0, logic.getTotalStars());
		assertFalse(logic.isUnlocked(1));
		assertFalse(logic.isSolved(0));
	}

	@Test
	void testHintPlacesRightGate() {
		logic.useHint();
		assertEquals("NOT", slot(0).getGate().getName());
		assertTrue(slot(0).isHinted());
		assertEquals(2, logic.getLives());
	}

	@Test
	void testHintFixesWrongGate() {
		logic.selectGate(gate(0));
		logic.clickSlot(slot(0));
		logic.useHint();
		assertEquals("NOT", slot(0).getGate().getName());
		assertTrue(logic.getCurrentLevel().getAvailableGates().contains(gate(0)));
	}

	@Test
	void testHintsCanSolveALevel() {
		solveCurrentLevel();
		logic.changeLevel(1);
		logic.useHint();
		logic.useHint();
		assertTrue(logic.getCurrentLevel().isAllCorrect());
		assertEquals(1, logic.getLives());
	}

	@Test
	void testHintNeverCostsLastHeart() {
		solveCurrentLevel();
		logic.changeLevel(1);
		logic.useHint();
		logic.useHint();
		logic.getCurrentLevel().reset();
		assertFalse(logic.canUseHint());
		logic.useHint();
		assertEquals(1, logic.getLives());
	}

	@Test
	void testHintWhenEverythingIsRightIsFree() {
		LevelTest.fill(logic.getCurrentLevel(), "NOT");
		logic.useHint();
		assertEquals(3, logic.getLives());
		assertFalse(slot(0).isHinted());
	}

	@Test
	void testHintedGateStaysPut() {
		logic.useHint();
		logic.clickSlot(slot(0));
		assertTrue(slot(0).isHinted());
		logic.resetBoard();
		assertEquals("NOT", slot(0).getGate().getName());
	}

	@Test
	void testNoHintOnSolvedLevel() {
		solveCurrentLevel();
		assertFalse(logic.canUseHint());
		logic.useHint();
		assertEquals(3, logic.getLives());
	}

	@Test
	void testHintKeptAfterLosingALife() {
		logic.useHint();
		slot(0).setGate(gate(0));
		logic.getTimer().decrementTimer(25);
		logic.finishTest();
		assertEquals(1, logic.getLives());
		assertTrue(slot(0).isHinted());
	}
}
