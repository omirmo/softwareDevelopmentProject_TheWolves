package Model;

import View.PiecePlacesTest;
import View.TextDirectionTest;
import View.UiScaleTest;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

/**
 * The suite of all our unit tests. Running this one class runs all the test classes together.
 * The tests of the screens are in the View package, so they are imported here.
 * In Eclipse, right click this file and choose Run As, JUnit Test.
 */
@Suite
@SelectClasses({AdminAccountTest.class, BoardTest.class, GameFlowTest.class, GameHistoryTest.class, MoveRulesTest.class,
        PiecePlacesTest.class, QuestionDatabaseTest.class, QuestionManagerTest.class, TextDirectionTest.class,
        UiScaleTest.class})
public class AllTests {
    // The class stays empty. It only holds the list of the test classes above.
}
