import java.util.*;

public class onitama {
    // board size for the game
    static final int SIZE = 5;
    static char[][] board = new char[SIZE][SIZE];
    static boolean playeroneturn = true;
    static String player1captured = "", player2captured = "";
    // pattern cards and their moves
    static String[] cards = {
            "monkey", "mantis", "horse", "ox",
            "boar", "eel", "crane", "cobra"
    };

    static int[][] monkey = { { 1, 1 }, { 1, -1 }, { -1, 1 }, { -1, -1 } };
    static int[][] horse = { { 1, 0 }, { -1, 0 }, { 0, -1 } };
    static int[][] ox = { { 1, 0 }, { -1, 0 }, { 0, 1 } };
    static int[][] boar = { { -1, 0 }, { 0, -1 }, { 0, 1 } };
    static int[][] crane = { { -1, 0 }, { 1, -1 }, { 1, 1 } };
    static int[][] mantis = { { -1, -1 }, { -1, 1 }, { 1, 0 } };
    static int[][] eel = { { -1, -1 }, { 1, -1 }, { 0, 1 } };
    static int[][] cobra = { { 0, -1 }, { -1, 1 }, { 1, 1 } };
    static String chosen;
    static int turns = 0;

    public static void main(String[] args) {
        initializeboard();
        Scanner sc = new Scanner(System.in);
        boolean finished = false;

        while (!finished) {
            displayboard();
            System.out.println("available pattern cards: " + cards[0] + ", " + cards[1]);
            System.out.print("player " + (playeroneturn ? "one (M)" : "two (m)") + ", choose your pattern: ");

            chosen = sc.nextLine().trim();
            boolean valid = false;
            for (int i = 0; i < 2; i++) {
                if (chosen.equalsIgnoreCase(cards[i])) {
                    chosen = cards[i];
                    valid = true;
                    break;
                }
            }
            if (!valid) {
                System.out.println("invalid card!");
                continue;
            }

            int[] move = pickmove(sc);
            if (move == null)
                continue;

            int r1 = move[0], c1 = move[1], r2 = move[2], c2 = move[3];
            char p = board[r1][c1];
            char t = board[r2][c2];
            if (validmove(r1, c1, r2, c2, p, t)) {
                movepiece(r1, c1, r2, c2);

                if (checkwin(r2, c2, t, p)) {
                    finished = true;
                } else {
                    playeroneturn = !playeroneturn;
                    rotatecards();
                }
            } else {
                System.out.println("invalid move, try again.");
            }

            if (++turns >= 30) {
                System.out.println("draw! no winner after 30 turns.");
                finished = true;
            }
        }
        sc.close();
    }

    static void rotatecards() {
        String tmp = cards[0];
        for (int i = 1; i < cards.length; i++) {
            cards[i - 1] = cards[i];
        }
        cards[cards.length - 1] = tmp;
    }

    static void initializeboard() {
        for (int i = 0; i < SIZE; i++) {
            Arrays.fill(board[i], '.');
        }
        board[0][0] = 'S';
        board[0][2] = 'M';
        board[0][4] = 'S';

        board[4][0] = 's';
        board[4][2] = 'm';
        board[4][4] = 's';
    }

    static void displayboard() {
        System.out.println("\nTurn " + (turns + 1) + ":");
        System.out.println(" 0 1 2 3 4");
        System.out.println(" _ _ _ _ _");

        for (int i = 0; i < SIZE; i++) {
            System.out.print(i + " |");
            for (int j = 0; j < SIZE; j++) {
                System.out.print(board[i][j] + " ");
            }
            System.out.println();
        }
        System.out.println("captured by player one: " + player1captured);
        System.out.println("captured by player two: " + player2captured);
    }

    static int[] pickmove(Scanner sc) {
        while (true) {
            System.out.print("select piece : ");
            String pos = sc.nextLine().trim().replaceAll("\\s+", "");

            if (pos.length() != 2 ||
                    !Character.isDigit(pos.charAt(0)) ||
                    !Character.isDigit(pos.charAt(1))) {

                System.out.println("invalid format!");
                continue;
            }

            int r = Character.getNumericValue(pos.charAt(0));
            int c = Character.getNumericValue(pos.charAt(1));
            if (r < 0 || r >= SIZE || c < 0 || c >= SIZE) {
                System.out.println("out of range.");
                continue;
            }
            char piece = board[r][c];

            if (piece == '.') {
                System.out.println("no piece there.");
                continue;
            }

            if ((playeroneturn && (piece == 's' || piece == 'm')) ||
                    (!playeroneturn && (piece == 'S' || piece == 'M'))) {

                System.out.println("not your piece.");
                continue;
            }
            char[][] temp = buildtemp(r, c);

            System.out.println("\npossible moves for (" + r + "," + c + ") using " + chosen + ":");
            System.out.println(" 0 1 2 3 4");
            System.out.println(" _ _ _ _ _");

            for (int i = 0; i < SIZE; i++) {
                System.out.print(i + " |");

                for (int j = 0; j < SIZE; j++) {
                    System.out.print(temp[i][j] + " ");
                }
                System.out.println();
            }

            while (true) {
                System.out.print("enter destination or 'back': ");
                String next = sc.nextLine().trim().replaceAll("\\s+", "");

                if (next.equalsIgnoreCase("back"))
                    return null;

                if (next.length() != 2 ||
                        !Character.isDigit(next.charAt(0)) ||
                        !Character.isDigit(next.charAt(1))) {

                    System.out.println("invalid format!");
                    continue;
                }

                int tr = Character.getNumericValue(next.charAt(0));
                int tc = Character.getNumericValue(next.charAt(1));
                if (tr < 0 || tr >= SIZE || tc < 0 || tc >= SIZE) {
                    System.out.println("out of range.");
                    continue;
                }

                if (temp[tr][tc] != '*') {
                    System.out.println("not a valid target.");
                    continue;
                }
                return new int[] { r, c, tr, tc };
            }
        }
    }

    static char[][] buildtemp(int r1, int c1) {
        char[][] temp = new char[SIZE][SIZE];

        for (int i = 0; i < SIZE; i++)
            temp[i] = Arrays.copyOf(board[i], SIZE);

        int[][] pattern = getpattern();
        for (int[] p : pattern) {
            int nr = r1 + p[0];
            int nc = c1 + p[1];

            if (nr >= 0 && nr < SIZE && nc >= 0 && nc < SIZE) {
                char target = board[nr][nc];
                if ((playeroneturn && (target == 'S' || target == 'M')) ||
                        (!playeroneturn && (target == 's' || target == 'm')))
                    continue;
                temp[nr][nc] = '*';
            }
        }
        return temp;
    }

    static int[][] getpattern() {
        switch (chosen) {
            case "monkey":
                return monkey;
            case "mantis":
                return mantis;
            case "horse":
                return horse;
            case "ox":
                return ox;
            case "boar":
                return boar;
            case "eel":
                return eel;
            case "crane":
                return crane;
            case "cobra":
                return cobra;
            default:
                return new int[][] {};
        }
    }

    static boolean validmove(int r1, int c1, int r2, int c2, char piece, char target) {
        if (r1 < 0 || r1 >= SIZE ||
                c1 < 0 || c1 >= SIZE ||
                r2 < 0 || r2 >= SIZE ||
                c2 < 0 || c2 >= SIZE)
            return false;

        if ((playeroneturn && (piece == 's' || piece == 'm')) ||
                (!playeroneturn && (piece == 'S' || piece == 'M')))
            return false;

        int[][] pattern = getpattern();

        for (int[] p : pattern) {
            if (p[0] == (r2 - r1) && p[1] == (c2 - c1)) {
                if ((playeroneturn && (target == 'S' || target == 'M'))
                        || (!playeroneturn && (target == 's' || target == 'm'))) {
                    return false;
                }
                return true;
            }
        }
        return false;
    }

    static void movepiece(int r1, int c1, int r2, int c2) {
        char piece = board[r1][c1];
        if (board[r2][c2] != '.') {
            if (playeroneturn)
                player1captured += board[r2][c2] + " ";
            else
                player2captured += board[r2][c2] + " ";
        }

        board[r2][c2] = piece;
        board[r1][c1] = '.';
    }

    static boolean checkwin(int r2, int c2, char target, char piece) {
        if (playeroneturn && piece == 'M' && r2 == 4 && c2 == 2) {
            System.out.println("player 1 wins by reaching the temple!");
            return true;
        }

        if (!playeroneturn && piece == 'm' && r2 == 0 && c2 == 2) {
            System.out.println("player 2 wins by reaching the temple!");
            return true;
        }

        if (target == 'm') {
            System.out.println("player 1 wins by capturing the master!");
            return true;

        }

        if (target == 'M') {
            System.out.println("player 2 wins by capturing the master!");
            return true;
        }
        return false;
    }
}