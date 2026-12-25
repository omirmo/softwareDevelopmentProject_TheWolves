package Model;

import org.junit.platform.suite.api.ExcludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

/**
 * The suite of all our unit tests. Running this one class runs all the test classes together.
 *
 * The suite finds the test classes by itself in the three packages of the project, so a new
 * test class runs here as soon as it is added, nobody has to add it to a list.
 * In Eclipse, right click this file and choose Run As, JUnit Test.
 */
@Suite
@SelectPackages({"Model", "View", "Controller"})
// The suite itself sits in the Model package too, this keeps it from running itself again
@ExcludeClassNamePatterns(".*AllTests")
public class AllTests {
    // The class stays empty. The packages above tell JUnit where the test classes are.
}
