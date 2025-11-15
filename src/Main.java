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
    final char SEA = '@', LAND = '#', UNKNOWN = '0';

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

    char[][] imprintMap(char[][] grid, int row, int col, List<Integer[]> surrounding) {
        if (grid[row][col] <= 0x31)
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

    char[][] deepCopy(char[][] input) {
        char[][] rv = new char[ROWS][COLS];

        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                rv[i][j] = GRID[i][j];
            }
        }

        return rv;
    }

    void printGrid(char[][] grid) {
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
        printGrid(grid);

        // populate list of numbers
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                if  (grid[i][j] > 0x30 && grid[i][j] < 0x40) {
                    numbers.add(new Integer[]{i, j});
                    System.out.printf("%c: %d, %d\n", grid[i][j], i, j);
                }
            }
        }
        System.out.println();

        // 1's surrounded by sea
        for (Integer[] coords : numbers) {
            int row = coords[0], col = coords[1];
            if (grid[row][col] == '1') {
                grid[row][col] = LAND;
                grid = setNear(grid, ADJACENT, row, col, SEA);
            }
        }
        printGrid(grid);

        // multiple numbers touching same cell
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                if (grid[i][j] < 0x30 && grid[i][j] > 0x40) {
                    break;
                }
                int nearby = 0;
                for (Integer[] coords : getNear(SURROUNDING, i, j)) {
                    int row = coords[0], col = coords[1];
                    if (grid[row][col] > 0x30 && grid[row][col] < 0x40) {
                        nearby++;
                    }
                }
                if (nearby > 1) {
                    grid[i][j] = SEA;
                }
            }
        }
        printGrid(grid);

        // untouchable cell
        char[][] mapGrid = deepCopy(GRID);
        for (Integer[] coords : numbers) {
            int row = coords[0], col = coords[1];
            mapGrid = imprintMap(mapGrid, row, col, getNear(ADJACENT, row, col));
        }
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                if (mapGrid[i][j] == 0x30) {
                    grid[i][j] = SEA;
                }
            }
        }
        printGrid(grid);

        boolean readyForFinal = false;
        while (readyForFinal) {
            // sea connections - connect isolated bits of sea together


            // pool prevention - prevent 2x2 sea blocks


            // land connection prevention - make sure that islands couldn't possibly touch


            // island trials - generate islands, see if it works
            // if trial successful, final islands

        }

        // final islands
    }
}