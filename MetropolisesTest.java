import junit.framework.TestCase;
import java.sql.ResultSet;

public class MetropolisesTest extends TestCase {
    private Metropolises cityDatabase;

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        cityDatabase = new Metropolises();
    }

    public void testPartialName() throws Exception {
        cityDatabase.search("Mu", "", "", true, false);
        assertEquals(1, cityDatabase.getRowCount());
        assertEquals(3, cityDatabase.getColumnCount());
    }

    public void testExactCity() throws Exception {
        cityDatabase.search("London", "", "", true, true);
        assertEquals(1, cityDatabase.getRowCount());
    }

    public void testAddNew() throws Exception {
        cityDatabase.search("", "North America", "", false, true);
        int initialCount = cityDatabase.getRowCount();
        cityDatabase.add("Rhode Island", "North America", "1097379");
        cityDatabase.search("", "North America", "", false, true);
        assertEquals(initialCount + 1, cityDatabase.getRowCount());
    }

    public void testContinentSearch() throws Exception {
        cityDatabase.search("", "Asia", "", true, false);
        assertEquals(1, cityDatabase.getRowCount());
    }

    public void testGreaterThan() throws Exception {
        cityDatabase.search("", "", "40000000", true, false);
        assertEquals(0, cityDatabase.getRowCount());
    }

    public void testCombined() throws Exception {
        cityDatabase.search("San", "North America", "5000000", true, false);
        assertEquals(2, cityDatabase.getRowCount());
    }

    public void testDataRetrieval() throws Exception {
        cityDatabase.search("", "", "", false, false);
        assertEquals("Europe", cityDatabase.getValueAt(4, 2));
        assertEquals("London", cityDatabase.getValueAt(4, 1));
        assertEquals("8580000", cityDatabase.getValueAt(4, 3));
    }

    public void testInvalidColumnAccess() {
        try {
            cityDatabase.search("", "", "", false, false);
            cityDatabase.getValueAt(0, 4);
            fail("IllegalArgumentException");
        } catch (Exception e) {
            assertTrue(e instanceof IllegalArgumentException);
        }
    }

    public void testNotExist() throws Exception {
        cityDatabase.search("notExist", "", "", true, true);
        assertEquals(0, cityDatabase.getRowCount());
        cityDatabase.search("", "", "", false, false);
        assertTrue(cityDatabase.getRowCount() > 0);
    }
}