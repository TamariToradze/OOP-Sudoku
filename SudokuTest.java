import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class SudokuTest {
    private Sudoku easy;
    private Sudoku medium;
    private Sudoku hard;
    private Sudoku empty;

    @Before
    public void setUp() {
        easy = new Sudoku(Sudoku.easyGrid);
        medium = new Sudoku(Sudoku.mediumGrid);
        hard = new Sudoku(Sudoku.hardGrid);
        empty = new Sudoku(Sudoku.emptyGrid);
    }

    private static boolean forValidation(int[][] grid) {
        for (int i = 0; i < 9; i++) {
            boolean[] forRow = new boolean[9];
            boolean[] forCol = new boolean[9];
            for (int j = 0; j < 9; j++) {
              if(!checkRow(forRow, i,j, grid))
                  return false;
                if(!checkCol(forCol, i,j, grid))
                    return false;
            }
        }
       // for box
        if (!forbox(grid))
            return false;
        return true;
    }

    private static boolean checkRow(boolean[] forRow, int i,int j , int[][] grid) {
        if (grid[i][j] != 0) {
            int rowvalue = grid[i][j];
            if (rowvalue < 1 || rowvalue > 9 || forRow[rowvalue - 1]) {
                return false;
            }
            forRow[rowvalue - 1] = true;
        }
        return true;
    }

    private static boolean checkCol(boolean[] forCol, int i,int j , int[][] grid) {
        if (grid[j][i] != 0) {
            int colvalue = grid[j][i];
            if (colvalue < 1 || colvalue > 9 || forCol[colvalue - 1]) {
                return false;
            }
            forCol[colvalue - 1] = true;
        }
        return true;
    }
    private static boolean forbox(int[][] grid) {
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                boolean[] ind = new boolean[9];
                for (int i = 0; i < 3; i++) {
                    for (int j = 0; j < 3; j++) {
                        int value = grid[r * 3 + i][c * 3 + j];
                        if (value != 0) {
                            if (value < 1 || value > 9 || ind[value - 1]) {
                                return false;
                            }
                            ind[value - 1] = true;
                        }
                    }
                }
            }
        }
        return true;
    }

    @Test
    public void testConstructor() {
        assertNotNull(easy);
        assertNotNull(medium);
        assertNotNull(hard);
    }

    @Test
    public void testSolveEasyGrid() {
        String solved = easy.getSolutionText();
        int[][] gr = Sudoku.textToGrid(solved);
        assertTrue(forValidation(gr));
        assertTrue(easy.getElapsed() >= 0);
    }

    @Test
    public void testSolveMediumGrid() {
        int sol = medium.solve();
        String solved = medium.getSolutionText();
        int[][] gr = Sudoku.textToGrid(solved);
        assertTrue(forValidation(gr));
        assertTrue(medium.getElapsed() >= 0);
        assertTrue(medium.getElapsed() <5);
        assertEquals(sol, 1);

    }

    @Test
    public void testSolveHardGrid() {
        int sol = hard.solve();
        String solved = hard.getSolutionText();
        int[][] gr = Sudoku.textToGrid(solved);
        assertTrue(forValidation(gr));
        assertTrue(hard.getElapsed() >= 0);
        assertTrue(medium.getElapsed() <20);
        assertEquals(sol, 1);
    }

    @Test
    public void testSolveEmptyGrid() {
        int sol = empty.solve();
        assertEquals(Sudoku.MAX_sol, sol);
    }

    @Test
    public void testGetSolutionText() {
        String sol = hard.getSolutionText();
        assertTrue(sol.length() > 0);
        int[][] gr = Sudoku.textToGrid(sol);
        assertTrue(forValidation(gr));
    }

    @Test
    public void testToString() {
        String expectedHard =
                        "3 7 0 0 0 0 0 8 0 \n" +
                        "0 0 1 0 9 3 0 0 0 \n" +
                        "0 4 0 7 8 0 0 0 3 \n" +
                        "0 9 3 8 0 0 0 1 2 \n" +
                        "0 0 0 0 4 0 0 0 0 \n" +
                        "5 2 0 0 0 6 7 9 0 \n" +
                        "6 0 0 0 2 1 0 4 0 \n" +
                        "0 0 0 5 3 0 9 0 0 \n" +
                        "0 3 0 0 0 0 0 5 1 \n";

        String gridString = hard.toString();
        assertNotNull(gridString);
        assertEquals(expectedHard, gridString);
    }


    @Test
    public void testExtreme() {
        Sudoku hardestSudoku = new Sudoku(Sudoku.extreme);
        int sol = hardestSudoku.solve();
        String solved = hardestSudoku.getSolutionText();
        int[][] gr = Sudoku.textToGrid(solved);
        assertTrue(forValidation(gr));
        assertTrue(sol > 0);
    }


    @Test
    public void testGetNumbers() {
        int[][] gr = new int[Sudoku.SIZE][Sudoku.SIZE];
        for (int i = 0; i < 8; i++) {
            gr[0][i] = i + 1;
        }
        Sudoku sudoku = new Sudoku(gr);
        int sol = sudoku.solve();
        String solved = sudoku.getSolutionText();
        assertTrue(forValidation(Sudoku.textToGrid(solved)));
        assertTrue(sol > 0);

    }

    @Test
    public void testComparison() {
        String s = "530070000600195000098000060800060003400803001700020006060000280000419005000080079";
        Sudoku sudoku = new Sudoku(s);
        int sol = sudoku.solve();
        String solved = sudoku.getSolutionText();
        assertTrue(forValidation(Sudoku.textToGrid(solved)));
        assertTrue(sol > 0);
    }
}