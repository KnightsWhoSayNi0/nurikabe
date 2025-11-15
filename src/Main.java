/**
 * Nurikabe Puzzle Solver
 *
 * @author John Godman
 * @author Alex Hatziyannis
 * @author Jaila O'Connor
 * @author Will Sellerberg
 */

import java.util.ArrayList;
import java.util.List;

class Main {
    final short ROWS = 6, COLS = 6;
    final char[][] GRID = {
        {'0', '3', '0', '0', '0', '0'},
        {'0', '0', '0', '0', '0', '3'},
        {'0', '0', '0', '0', '2', '0'},
        {'1', '0', '1', '0', '0', '0'},
        {'0', '0', '0', '0', '0', '0'},
        {'2', '0', '0', '2', '0', '0'}
    };
    final char SEA = '@', LAND = '#', UNKNOWN = '0', ONE='1';
    final char DIGIT_MIN = 0x30, DIGIT_MAX = 0x40;

    final int[][] ADJACENT = {
        {1, 0},
        {-1, 0},
        {0, 1},
        {0, -1}
    };

    final int[][] SURROUNDING = {
        {1, 0},
        {1, 1},
        {-1, 0},
        {-1, 1},
        {0, 1},
        {1, -1},
        {0, -1},
        {-1, -1}
    };

    final int[][][] POOLS = {{
        {-1, 0},
        {-1, -1},
        {0, -1},
    },{
        {-1, 0},
        {-1, 1},
        {0, 1},
    },{
        {1, 0},
        {1, -1},
        {0, -1},
    },{
        {1, 0},
        {1, 1},
        {0, 1},
    }};

    /**
     * Set nearby grid cells
     * @param grid          char grid
     * @param directions    direction modifiers
     * @param row           center row
     * @param col           center column
     * @param value         value to set
     * @return              modified char grid
     */
    char[][] setNear(char[][] grid, int[][] directions, int row, int col, char value) {
        for (int[] d : directions) {
            int nr = row + d[0],
                nc = col + d[1];

            if  (nr >= 0 && nr < ROWS && nc >= 0 && nc < COLS) {
                grid[nr][nc] = value;
            }
        }
        return grid;
    }

    /**
     * Get nearby cells
     * @param directions    direction modifiers
     * @param row           center row
     * @param col           center column
     * @return              list of coordinates
     */
    List<Integer[]> getNear(int[][] directions, int row, int col) {
        List<Integer[]> rv = new ArrayList<>();
        for (int[] d : directions) {
            int nr = row + d[0],
                    nc = col + d[1];

            if  (nr >= 0 && nr < ROWS && nc >= 0 && nc < COLS) {
                rv.add(new Integer[] {nr, nc});
            }
        }
        return rv;
    }

    /**
     * Recursively imprint a pattern of reachable cells from a starting point
     * @param grid          char grid
     * @param row           starting row
     * @param col           starting column
     * @param surrounding   surrounding cells
     * @return              modified char grid
     */
    char[][] imprintMap(char[][] grid, int row, int col, List<Integer[]> surrounding) {
        if (grid[row][col] <= ONE)
            return grid;

        for (Integer[] c : surrounding) {
            int nr = c[0], nc = c[1];

            if (grid[nr][nc] >= grid[row][col]) {
                continue;
            }

            grid[nr][nc] = (char) (grid[row][col] - 1);

            grid = imprintMap(grid, nr, nc, getNear(ADJACENT, nr, nc));
        }

        return grid;
    }

    /**
     * Deep copy a 2D char array
     * @param input char array
     * @return      copied array
     */
    char[][] deepCopy(char[][] input) {
        char[][] rv = new char[ROWS][COLS];

        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                rv[i][j] = GRID[i][j];
            }
        }

        return rv;
    }

    /**
     * Print out the char grid with a message preceding
     * @param grid  char grid
     * @param msg   message
     */
    void printGrid(char[][] grid, String msg) {
        System.out.println(msg);
        for (char[] row : grid) {
            for (char c : row) {
                System.out.printf("%c ", c);
            }
            System.out.println();
        }
        System.out.println();
    }

    void main(String[] args) {
        // TODO actually read from csv
        char[][] grid = deepCopy(GRID);
        List<Integer[]> numbers = new ArrayList<>();
        printGrid(grid, "Start:");

        // populate list of numbers
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                if  (grid[i][j] > DIGIT_MIN && grid[i][j] < DIGIT_MAX) {
                    numbers.add(new Integer[]{i, j});
                    System.out.printf("%c: %d, %d\n", grid[i][j], i, j);
                }
            }
        }
        System.out.println();

        // 1's surrounded by sea
        for (Integer[] coords : numbers) {
            int row = coords[0], col = coords[1];
            if (grid[row][col] == ONE) {
                grid[row][col] = LAND;
                grid = setNear(grid, ADJACENT, row, col, SEA);
            }
        }
        printGrid(grid, "1's:");

        // multiple numbers touching same cell
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                if (grid[i][j] < DIGIT_MIN && grid[i][j] > DIGIT_MAX) {
                    break;
                }
                int nearby = 0;
                for (Integer[] coords : getNear(SURROUNDING, i, j)) {
                    int row = coords[0], col = coords[1];
                    if (grid[row][col] > DIGIT_MIN && grid[row][col] < DIGIT_MAX) {
                        nearby++;
                    }
                }
                if (nearby > 1) {
                    grid[i][j] = SEA;
                }
            }
        }
        printGrid(grid, "Multiple numbers same cell:");

        // unreachable cell
        char[][] mapGrid = deepCopy(GRID);
        for (Integer[] coords : numbers) {
            int row = coords[0], col = coords[1];
            mapGrid = imprintMap(mapGrid, row, col, getNear(ADJACENT, row, col));
        }
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                if (mapGrid[i][j] == UNKNOWN) {
                    grid[i][j] = SEA;
                }
            }
        }
        printGrid(grid, "Unreachable cell:");

        boolean working = true;
        while (working) {
            // sea connections - connect isolated bits of sea together
            for (int i = 0; i < ROWS; i++) {
                for (int j = 0; j < COLS; j++) {
                    if (grid[i][j] == SEA) {
                        List<Integer[]> near = getNear(ADJACENT, i, j);
                        boolean sea_adjacent = false;
                        for (Integer[] coords : near) {
                            if (grid[coords[0]][coords[1]] == SEA) {
                                sea_adjacent = true;
                                break;
                            }
                        }
                        if  (sea_adjacent) {
                            continue;
                        }
                        for (Integer[] coords : near) {
                            int k = coords[0], l = coords[1];
                            boolean sea_nearby = false;
                            if (grid[k][l] != UNKNOWN) {
                                continue;
                            }
                            for (Integer[] coords2 : getNear(ADJACENT, k, l)) {
                                int m = coords2[0] , n = coords2[1];
                                if (grid[m][n] == SEA && m != i && n != j) {
                                    sea_nearby = true;
                                    break;
                                }
                            }
                            if (sea_nearby) {
                                grid[k][l] = SEA;
                                break;
                            }
                        }
                    }
                }
            }
            printGrid(grid, "Sea connections:");

            // pool prevention - prevent 2x2 sea blocks
            // don't include edges; we already search those
            for (int i = 1; i < ROWS - 1; i++) {
                for (int j = 1; j < COLS - 1; j++) {
                    if (grid[i][j] != SEA) {
                        continue;
                    }
                    for (int poolSelect = 0; poolSelect < 4; poolSelect++) {
                        int count = 0;
                        List<Integer[]> pool = getNear(POOLS[poolSelect], i, j);
                        for (Integer[] coords : pool) {
                            if (grid[coords[0]][coords[1]] == SEA) {
                                count++;
                            }
                        }
                        if (count == 2) {
                            for (Integer[] coords : pool) {
                                if (grid[coords[0]][coords[1]] == UNKNOWN) {
                                    grid[coords[0]][coords[1]] = LAND;
                                }
                            }
                        }
                    }
                }
            }
            printGrid(grid, "Pool prevention:");

            // land connection prevention - make sure that islands couldn't possibly touch

            // island trials - generate islands, see if it works
            // if trial successful, final islands
            working = false;
        }

        // final islands
    }
}