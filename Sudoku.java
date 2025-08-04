import java.util.*;



/*
 * Encapsulates a Sudoku grid to be solved.
 * CS108 Stanford.
 */
public class Sudoku {
	// Provided grid data for main/testing
	// The instance variable strategy is up to you.
	
	// Provided easy 1 6 grid
	// (can paste this text into the GUI too)
	public static final int[][] easyGrid = Sudoku.stringsToGrid(
	"1 6 4 0 0 0 0 0 2",
	"2 0 0 4 0 3 9 1 0",
	"0 0 5 0 8 0 4 0 7",
	"0 9 0 0 0 6 5 0 0",
	"5 0 0 1 0 2 0 0 8",
	"0 0 8 9 0 0 0 3 0",
	"8 0 9 0 4 0 2 0 0",
	"0 7 3 5 0 9 0 0 1",
	"4 0 0 0 0 0 6 7 9");
	
	
	// Provided medium 5 3 grid
	public static final int[][] mediumGrid = Sudoku.stringsToGrid(
	 "530070000",
	 "600195000",
	 "098000060",
	 "800060003",
	 "400803001",
	 "700020006",
	 "060000280",
	 "000419005",
	 "000080079");
	
	// Provided hard 3 7 grid
	// 1 solution this way, 6 sol if the 7 is changed to 0
	public static final int[][] hardGrid = Sudoku.stringsToGrid(
	"3 7 0 0 0 0 0 8 0",
	"0 0 1 0 9 3 0 0 0",
	"0 4 0 7 8 0 0 0 3",
	"0 9 3 8 0 0 0 1 2",
	"0 0 0 0 4 0 0 0 0",
	"5 2 0 0 0 6 7 9 0",
	"6 0 0 0 2 1 0 4 0",
	"0 0 0 5 3 0 9 0 0",
	"0 3 0 0 0 0 0 5 1");


	public static final int[][] emptyGrid = Sudoku.stringsToGrid(
			"0 0 0 0 0 0 0 0 0",
			"0 0 0 0 0 0 0 0 0",
			"0 0 0 0 0 0 0 0 0",
			"0 0 0 0 0 0 0 0 0",
			"0 0 0 0 0 0 0 0 0",
			"0 0 0 0 0 0 0 0 0",
			"0 0 0 0 0 0 0 0 0",
			"0 0 0 0 0 0 0 0 0",
			"0 0 0 0 0 0 0 0 0");


	public static final int[][] extreme = Sudoku.stringsToGrid(
			"0 0 0 0 0 4 0 0 0",
			"0 0 0 5 0 0 0 0 6",
			"0 3 0 0 0 0 0 0 0",
			"5 0 0 0 0 0 0 0 0",
			"0 0 0 7 0 0 5 0 0",
			"0 0 0 0 0 8 0 0 0",
			"0 0 0 0 0 0 0 4 0",
			"0 0 0 0 6 0 0 0 0",
			"0 0 0 0 0 0 0 0 1");

	public static final int SIZE = 9;  // size of the whole 9x9 puzzle
	public static final int PART = 3;  // size of each 3x3 part
	public static final int MAX_sol = 100;

	private final int[][] grid;
	private int sol = 0;
	private int[][] ans;
	private Vector<location> locations;
	private long elapsed = 0;

	// Provided various static utility methods to
	// convert data formats to int[][] grid.
	
	/**
	 * Returns a 2-d grid parsed from strings, one string per r.
	 * The "..." is a Java 5 feature that essentially
	 * makes "rs" a String[] array.
	 * (provided utility)
	 * @param rs array of r strings
	 * @return grid
	 */
	public static int[][] stringsToGrid(String... rs) {
		int[][] result = new int[rs.length][];
		for (int r = 0; r<rs.length; r++) {
			result[r] = stringToInts(rs[r]);
		}
		return result;
	}
	
	
	/**
	 * Given a single string containing 81 numbers, returns a 9x9 grid.
	 * Skips all the non-numbers in the text.
	 * (provided utility)
	 * @param text string of 81 numbers
	 * @return grid
	 */
	public static int[][] textToGrid(String text) {
		int[] nums = stringToInts(text);
		if (nums.length != SIZE*SIZE) {
			throw new RuntimeException("Needed 81 numbers, but got:" + nums.length);
		}
		
		int[][] result = new int[SIZE][SIZE];
		int count = 0;
		for (int r = 0; r<SIZE; r++) {
			for (int c=0; c<SIZE; c++) {
				result[r][c] = nums[count];
				count++;
			}
		}
		return result;
	}
	
	
	/**
	 * Given a string containing digits, like "1 23 4",
	 * returns an int[] of those digits {1 2 3 4}.
	 * (provided utility)
	 * @param string string containing ints
	 * @return array of ints
	 */
	public static int[] stringToInts(String string) {
		int[] a = new int[string.length()];
		int found = 0;
		for (int i=0; i<string.length(); i++) {
			if (Character.isDigit(string.charAt(i))) {
				a[found] = Integer.parseInt(string.substring(i, i+1));
				found++;
			}
		}
		int[] result = new int[found];
		System.arraycopy(a, 0, result, 0, found);
		return result;
	}


	// Provided -- the deliverable main().
	// You can edit to do easier cases, but turn in
	// solving hardGrid.
	public static void main(String[] args) {
		Sudoku sudoku;
		sudoku = new Sudoku(hardGrid);
		
		System.out.println(sudoku); // print the raw problem
		int count = sudoku.solve();
		System.out.println("sol:" + count);
		System.out.println("elapsed:" + sudoku.getElapsed() + "ms");
		System.out.println(sudoku.getSolutionText());
	}
	
	
	

	/**
	 * Sets up based on the given ints.
	 */
	public Sudoku(int[][] ints) {
		grid = ints;
		ans = new int[SIZE][SIZE];
		locations = new Vector<>();
		for(int i = 0; i < SIZE; i++)
			for(int j = 0; j < SIZE; j++)
				if(grid[i][j] == 0){
					location newSp = new location(i, j);
					locations.add(newSp);
				}
		Collections.sort(locations);
	}

	private class location implements Comparable<location> {
		private int r;
		private int c;
		private int nums;

		public location(int r, int c) {
			this.c = c;
			this.r= r;
			this.nums = getNumbers().size();
		}

		public void setVal(int val) {
			grid[r][c] = val;
		}

		public Set<Integer> getNumbers() {
			Set<Integer> used = new HashSet<>();
			Set<Integer> notUsed = new HashSet<>();

			for(int i = 0; i < SIZE; i++){
				if(grid[i][c] != 0)
					used.add(grid[i][c]);
				if(grid[r][i] != 0)
					used.add(grid[r][i]);

				int newr=r/PART * PART + i/PART;
				int newc=c/PART * PART + i%PART;
				if(grid[newr][newc] != 0)
					used.add(grid[newr][newc]);
			}
			check(used, notUsed);
			return notUsed;
			}
			private void check(	Set<Integer> used,Set<Integer> notUsed  ) {
				for(int i = 1; i <= SIZE; i++){
					if(!used.contains(i)) {
						notUsed.add(i);
					}
			}


		}
		@Override
		public int compareTo(location o) {
			return this.nums - o.nums;
		}
	}


	/**
	 * Solves the puzzle, invoking the underlying recursive search.
	 */
	public int solve() {
		long start = System.currentTimeMillis();
		forRes(0);
		long end = System.currentTimeMillis();
		elapsed = end - start;
		return sol;
	}

	public String getSolutionText() {
		String res = "";
		for(int i = 0; i < SIZE; i++) {
			for(int j = 0; j < SIZE; j++)
				res += (ans[i][j]) + " ";
			res += "\n";
		}
		return res;
	}

	public long getElapsed() {
		return elapsed;
	}

	public void forRes(int k){
		if(baseCase(k))
			return ;
		location tmp = locations.get(k);
		Set<Integer> tmpNum = tmp.getNumbers();

		for(int suggestedNumber : tmpNum){
			tmp.setVal(suggestedNumber);
			forRes(k + 1);
			tmp.setVal(0);
		}
	}
	private boolean baseCase(int k){
		if(sol == MAX_sol) return true;

		if(k == locations.size()){
			if(sol == 0) {
				for (int i = 0; i < SIZE; i++) {
					System.arraycopy(grid[i], 0, ans[i], 0, SIZE);
				}
			}
			sol++;
			return true;
		}
		return false;
	}

	public String toString(){
		String res = "";
		for(int i = 0; i < SIZE; i++) {
			for(int j = 0; j < SIZE; j++)
				res += (grid[i][j]) + " ";
			res += "\n";
		}
		return res;
	}

	public Sudoku(String text){
		this(textToGrid(text));
	}

}
