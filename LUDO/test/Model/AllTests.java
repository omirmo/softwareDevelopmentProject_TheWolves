package Model;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

/**
 * The suite of all our unit tests. Running this one class runs the four test classes together,
 * one class for every member of the team.
 * In Eclipse, right click this file and choose Run As, JUnit Test.
 */
@Suite
@SelectClasses({AdminAccountTest.class, BoardTest.class, GameHistoryTest.class, MoveRulesTest.class})
public class AllTests {
    // The class stays empty. It only holds the list of the test classes above.
}
