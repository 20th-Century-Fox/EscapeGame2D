
	import java.util.*;

	/**
	 * Escape the Room Within Lights (console version)
	 * Controls:
	 *   W A S D = move
	 *   SPACE   = interact (toggle nearby lamp/switch)
	 *   Q       = quit
	 */
	public class EscapeGame2D {

	    // --- Level data (we can add more levels later) ---
	    static final String[] LEVEL1 = {
	            "###########",
	            "#..L....#..#",
	            "#.#####.#..#",
	            "#...@...#..#",
	            "#####.#####E",
	            "#.........##",
	            "###########"
	    };

	    // Symbols
	    static final char WALL = '#';
	    static final char FLOOR = '.';
	    static final char PLAYER = '@';
	    static final char EXIT = 'E';
	    static final char LAMP_OFF = 'L';
	    static final char LAMP_ON = '*';
	    static final char SWITCH = 'S';
	    static final char DOOR_LOCKED = 'D';
	    static final char DOOR_OPEN = '/';

	    static class Pos {
	        int r, c;
	        Pos(int r, int c) { this.r = r; this.c = c; }
	    }

	    static class Game {
	        char[][] grid;         // map symbols 
	        boolean[][] lit;       // lighting map
	        Pos player;
	        boolean running = true;

	        Game(String[] level) {
	            loadLevel(level);
	            recomputeLighting();
	        }

	        void loadLevel(String[] level) {
	            int rows = level.length;
	            int cols = level[0].length();
	            grid = new char[rows][cols];
	            lit = new boolean[rows][cols];

	            for (int r = 0; r < rows; r++) {
	                for (int c = 0; c < cols; c++) {
	                    char ch = level[r].charAt(c);
	                    if (ch == PLAYER) {
	                        player = new Pos(r, c);
	                        grid[r][c] = FLOOR; // store player separately
	                    } else {
	                        grid[r][c] = ch;
	                    }
	                }
	            }
	        }

	        void loop() {
	            Scanner sc = new Scanner(System.in);

	            while (running) {
	                render();
	                System.out.print("Move (WASD), interact (space), quit (Q): ");
	                String line = sc.nextLine();

	                if (line.isEmpty()) continue;

	                char cmd = line.charAt(0);

	                if (cmd == 'q' || cmd == 'Q') {
	                    running = false;
	                } else if (cmd == 'w' || cmd == 'W') {
	                    tryMove(-1, 0);
	                } else if (cmd == 's' || cmd == 'S') {
	                    tryMove(1, 0);
	                } else if (cmd == 'a' || cmd == 'A') {
	                    tryMove(0, -1);
	                } else if (cmd == 'd' || cmd == 'D') {
	                    tryMove(0, 1);
	                } else if (cmd == ' ') {
	                    interact();
	                } else {
	                    System.out.println("Unknown command.");
	                }

	                if (isOnExit()) {
	                    render();
	                    System.out.println("\n[Room Complete!]");
	                    running = false; 
	                }
	            }

	            System.out.println("Game ended.");
	        }

	        boolean isOnExit() {
	            return grid[player.r][player.c] == EXIT;
	        }

	        void tryMove(int dr, int dc) {
	            int nr = player.r + dr;
	            int nc = player.c + dc;
	            if (!inBounds(nr, nc)) return;

	            char t = grid[nr][nc];
	            if (blocksMovement(t)) return;

	            // rule: can only move onto LIT tiles
	            if (!lit[nr][nc]) return;

	            player.r = nr;
	            player.c = nc;
	        }

	        void interact() {
	            // interact with something on self or adjacent tiles
	            List<Pos> targets = neighborsPlusSelf(player.r, player.c);
	            for (Pos p : targets) {
	                char t = grid[p.r][p.c];
	                if (t == LAMP_OFF) {
	                    grid[p.r][p.c] = LAMP_ON;
	                    recomputeLighting();
	                    return;
	                } else if (t == LAMP_ON) {
	                    grid[p.r][p.c] = LAMP_OFF;
	                    recomputeLighting();
	                    return;
	                } else if (t == SWITCH) {
	                    toggleDoors();       // simple puzzle rule
	                    recomputeLighting(); // doors affect light
	                    return;
	                }
	            }
	        }

	        void toggleDoors() {
	            for (int r = 0; r < grid.length; r++) {
	                for (int c = 0; c < grid[0].length; c++) {
	                    if (grid[r][c] == DOOR_LOCKED) grid[r][c] = DOOR_OPEN;
	                    else if (grid[r][c] == DOOR_OPEN) grid[r][c] = DOOR_LOCKED;
	                }
	            }
	        }

	        void recomputeLighting() {
	            for (int r = 0; r < lit.length; r++) Arrays.fill(lit[r], false);

	            ArrayDeque<Pos> q = new ArrayDeque<>();

	            // Start BFS from every LAMP_ON
	            for (int r = 0; r < grid.length; r++) {
	                for (int c = 0; c < grid[0].length; c++) {
	                    if (grid[r][c] == LAMP_ON) {
	                        lit[r][c] = true;
	                        q.add(new Pos(r, c));
	                    }
	                }
	            }

	            // If no lamps are on, nothing is lit (except you could choose to light player tile)
	            // Optional: uncomment next two lines to always light the player tile:
	            // lit[player.r][player.c] = true;
	            // q.add(new Pos(player.r, player.c));

	            while (!q.isEmpty()) {
	                Pos cur = q.removeFirst();
	                for (Pos nb : neighbors4(cur.r, cur.c)) {
	                    if (!inBounds(nb.r, nb.c)) continue;
	                    if (lit[nb.r][nb.c]) continue;
	                    char t = grid[nb.r][nb.c];
	                    if (blocksLight(t)) continue;
	                    lit[nb.r][nb.c] = true;
	                    q.addLast(nb);
	                }
	            }
	        }

	        boolean blocksMovement(char t) {
	            return t == WALL || t == DOOR_LOCKED;
	        }

	        boolean blocksLight(char t) {
	            return t == WALL || t == DOOR_LOCKED;
	        }

	        boolean inBounds(int r, int c) {
	            return r >= 0 && r < grid.length && c >= 0 && c < grid[0].length;
	        }

	        List<Pos> neighbors4(int r, int c) {
	            return List.of(new Pos(r - 1, c), new Pos(r + 1, c), new Pos(r, c - 1), new Pos(r, c + 1));
	        }

	        List<Pos> neighborsPlusSelf(int r, int c) {
	            ArrayList<Pos> list = new ArrayList<>();
	            list.add(new Pos(r, c));
	            list.addAll(neighbors4(r, c));
	            return list;
	        }

	        void render() {
	            // simple screen clear
	            System.out.println("\n\n\n");

	            for (int r = 0; r < grid.length; r++) {
	                StringBuilder sb = new StringBuilder();
	                for (int c = 0; c < grid[0].length; c++) {
	                    if (player.r == r && player.c == c) {
	                        sb.append('@');
	                        continue;
	                    }
	                    if (!lit[r][c]) {
	                        sb.append(' '); // darkness hides tile
	                        continue;
	                    }
	                    sb.append(grid[r][c]);
	                }
	                System.out.println(sb);
	            }

	            System.out.println("\nLegend: # wall, @ player, L lamp(off), * lamp(on), E exit");
	            System.out.println("Rule: you can only move onto lit tiles (spaces are dark).");
	        }
	    }

	    public static void main(String[] args) {
	        Game g = new Game(LEVEL1);
	        g.loop();
	    }
	}
