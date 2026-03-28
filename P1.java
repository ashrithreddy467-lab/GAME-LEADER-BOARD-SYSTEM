import java.util.*;
import java.io.*;

// ---------- SLL NODE (MATCH HISTORY) ----------
class Node {

    int score;
    Node link;

    Node(int score) {
        this.score = score;
        link = null;
    }
}

// ---------- DLL NODE (ROUND RESULTS) ----------
class DNode {

    String result;
    DNode prev;
    DNode next;

    DNode(String result) {
        this.result = result;
        prev = null;
        next = null;
    }
}

// ---------- PLAYER CLASS ----------
class Player {

    int id;
    String name;
    int score;
    int rank;
    Node history;

    Player(int id, String name) {
        this.id = id;
        this.name = name;
        score = 0;
        rank = 0;
        history = null;
    }
}

public class P1 {

    static Player players[] = new Player[100];
    static int count = 0;

    static Scanner sc = new Scanner(System.in);
    static Random rand = new Random();

    static Queue<Player> readyQueue = new LinkedList<>();

    static DNode head = null, tail = null;

    static String FILE = "C:\\Players\\name.txt";

    // ---------- LOAD PLAYERS ----------
    static void loadPlayers() {

        try {

            File file = new File(FILE);

            if (!file.exists()) {
                System.out.println("name.txt file not found!");
                return;
            }

            Scanner fr = new Scanner(file);

            while (fr.hasNextLine()) {

                String line = fr.nextLine();

                if (line.trim().isEmpty())
                    continue;

                String data[] = line.split(",");

                int id = Integer.parseInt(data[0].trim());
                String name = data[1].trim();
                int score = Integer.parseInt(data[2].trim());

                Player p = new Player(id, name);
                p.score = score;

                players[count++] = p;
                readyQueue.add(p);
            }

            fr.close();

            mergeSort(players, 0, count - 1);
            assignRanks();

            System.out.println("Players Loaded Successfully!");

        } catch (Exception e) {

            System.out.println("Error loading file: " + e);
        }
    }

    // ---------- SAVE PLAYERS ----------
    static void savePlayers() {

        try {

            FileWriter fw = new FileWriter(FILE);

            for (int i = 0; i < count; i++) {

                fw.write(players[i].id + "," +
                        players[i].name + "," +
                        players[i].score + "\n");
            }

            fw.close();

        } catch (Exception e) {

            System.out.println("Error saving file");
        }
    }

    // ---------- REGISTER PLAYER ----------
    static void registerPlayer() {

        System.out.print("Enter ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        if (searchById(id) != -1) {

            System.out.println("ID already exists!");
            return;
        }

        System.out.print("Enter Name: ");
        String name = sc.nextLine();

        Player p = new Player(id, name);

        players[count++] = p;
        readyQueue.add(p);

        System.out.println("Player Registered Successfully!");
    }

    // ---------- SEARCH BY ID ----------
    static int searchById(int id) {

        for (int i = 0; i < count; i++)
            if (players[i].id == id)
                return i;

        return -1;
    }

    // ---------- PLAYER INFO ----------
    static void playerInfo() {

        System.out.print("Enter Player ID: ");
        int id = sc.nextInt();

        int index = searchById(id);

        if (index == -1) {

            System.out.println("Player not found!");
            return;
        }

        displayPlayer(players[index]);
    }

    // ---------- SEARCH BY NAME ----------
    static void searchByName() {

        sc.nextLine();
        System.out.print("Enter Player Name: ");
        String name = sc.nextLine();

        for (int i = 0; i < count; i++) {

            if (players[i].name.equalsIgnoreCase(name)) {

                displayPlayer(players[i]);
                return;
            }
        }

        System.out.println("Player not found!");
    }

    // ---------- SEARCH BY RANK ----------
    static void searchByRank() {

        System.out.print("Enter Rank: ");
        int r = sc.nextInt();

        int si = 0, ei = count - 1;

        while (si <= ei) {

            int mid = (si + ei) / 2;

            if (players[mid].rank == r) {

                displayPlayer(players[mid]);
                return;
            }

            else if (players[mid].rank < r)
                si = mid + 1;

            else
                ei = mid - 1;
        }

        System.out.println("Rank not found!");
    }

    // ---------- MATCH HISTORY ----------
    static void addHistory(Player p, int score) {

        Node n = new Node(score);
        n.link = p.history;
        p.history = n;
    }

    static void showHistory() {

        System.out.print("Enter Player ID: ");
        int id = sc.nextInt();

        int index = searchById(id);

        if (index == -1) {

            System.out.println("Player not found!");
            return;
        }

        Node temp = players[index].history;

        if (temp == null) {

            System.out.println("No match history!");
            return;
        }

        while (temp != null) {

            System.out.println("Score: " + temp.score);
            temp = temp.link;
        }
    }

   // ---------- COIN TOSS GAME WITH TIE BREAKER ----------
static void coinGame() {

    if (readyQueue.size() < 2) {
        System.out.println("Need 2 players to start!");
        return;
    }

    Player p1 = readyQueue.poll();
    Player p2 = readyQueue.poll();

    System.out.println("\n===== COIN TOSS MATCH =====");
    System.out.println(p1.name + " VS " + p2.name);

    int p1Wins = 0;
    int p2Wins = 0;

    // ---------- FIRST 3 ROUNDS ----------
    for (int round = 1; round <= 3; round++) {

        System.out.println("\n----- ROUND " + round + " -----");

        // Player1 choice
        System.out.println(p1.name + " choose:");
        System.out.println("1 Heads");
        System.out.println("2 Tails");
        int c1 = sc.nextInt();
        String p1Choice = (c1 == 1) ? "Heads" : "Tails";

        // Player2 choice
        System.out.println(p2.name + " choose:");
        System.out.println("1 Heads");
        System.out.println("2 Tails");
        int c2 = sc.nextInt();
        String p2Choice = (c2 == 1) ? "Heads" : "Tails";

        // Coin Toss
        String result = (rand.nextInt(2) == 0) ? "Heads" : "Tails";

        System.out.println("Coin Result: " + result);

        boolean p1Correct = result.equals(p1Choice);
        boolean p2Correct = result.equals(p2Choice);

        if (p1Correct && !p2Correct) {
            System.out.println("Round Winner: " + p1.name);
            p1Wins++;
        }
        else if (p2Correct && !p1Correct) {
            System.out.println("Round Winner: " + p2.name);
            p2Wins++;
        }
        else {
            System.out.println("Round Result: DRAW");
        }
    }

    // ---------- CHECK IF TIE BREAKER NEEDED ----------
    while (p1Wins == p2Wins) {

        System.out.println("\n===== TIE BREAKER ROUND =====");

        System.out.println(p1.name + " choose:");
        System.out.println("1 Heads");
        System.out.println("2 Tails");
        int c1 = sc.nextInt();
        String p1Choice = (c1 == 1) ? "Heads" : "Tails";

        System.out.println(p2.name + " choose:");
        System.out.println("1 Heads");
        System.out.println("2 Tails");
        int c2 = sc.nextInt();
        String p2Choice = (c2 == 1) ? "Heads" : "Tails";

        String result = (rand.nextInt(2) == 0) ? "Heads" : "Tails";

        System.out.println("Coin Result: " + result);

        boolean p1Correct = result.equals(p1Choice);
        boolean p2Correct = result.equals(p2Choice);

        if (p1Correct && !p2Correct) {
            System.out.println("Tie Breaker Winner: " + p1.name);
            p1Wins++;
        }
        else if (p2Correct && !p1Correct) {
            System.out.println("Tie Breaker Winner: " + p2.name);
            p2Wins++;
        }
        else {
            System.out.println("Tie Breaker Draw! Playing again...");
        }
    }

    Player winner = (p1Wins > p2Wins) ? p1 : p2;

    System.out.println("\n===== MATCH RESULT =====");
    System.out.println(p1.name + " Wins: " + p1Wins);
    System.out.println(p2.name + " Wins: " + p2Wins);
    System.out.println("\nMATCH WINNER: " + winner.name);

    winner.score += 10;

    addHistory(winner, 10);

    // Store result in Doubly Linked List
    String roundResult = p1.name + " vs " + p2.name + " -> Winner: " + winner.name;

    DNode n = new DNode(roundResult);

    if (head == null)
        head = tail = n;
    else {
        tail.next = n;
        n.prev = tail;
        tail = n;
    }

    mergeSort(players, 0, count - 1);
    assignRanks();

    readyQueue.add(p1);
    readyQueue.add(p2);
}
// ---------- LEADERBOARD ----------
static void showRounds() {

    if (count == 0) {
        System.out.println("No players available!");
        return;
    }

    mergeSort(players, 0, count - 1);
    assignRanks();

    System.out.println("\n╔══════════════════════════════════════════════════════╗");
    System.out.println("║                    LEADERBOARD                       ║");
    System.out.println("╠══════╦══════════╦══════════════════════╦═════════════╣");
    System.out.println("║ Rank ║ PlayerID ║ Player Name          ║ Score       ║");
    System.out.println("╠══════╬══════════╬══════════════════════╬═════════════╣");

    for (int i = 0; i < count; i++) {

        System.out.printf("║ %-4d ║ %-8d ║ %-20s ║ %-11d ║\n",
                players[i].rank,
                players[i].id,
                players[i].name,
                players[i].score);
    }

    System.out.println("╚══════╩══════════╩══════════════════════╩═════════════╝");

    // ---------- TOP 3 PODIUM ----------
    System.out.println("\n🏆 TOP PLAYERS");

    if (count >= 1)
        System.out.println("🥇 Rank 1 : " + players[0].name + " (Score: " + players[0].score + ")");

    if (count >= 2)
        System.out.println("🥈 Rank 2 : " + players[1].name + " (Score: " + players[1].score + ")");

    if (count >= 3)
        System.out.println("🥉 Rank 3 : " + players[2].name + " (Score: " + players[2].score + ")");
}

    // ---------- MERGE SORT ----------
    static void mergeSort(Player arr[], int si, int ei) {

        if (si < ei) {

            int mid = (si + ei) / 2;

            mergeSort(arr, si, mid);
            mergeSort(arr, mid + 1, ei);

            merge(arr, si, mid, ei);
        }
    }

    static void merge(Player arr[], int si, int mid, int ei) {

        Player temp[] = new Player[ei - si + 1];

        int i = si, j = mid + 1, k = 0;

        while (i <= mid && j <= ei) {

            if (arr[i].score >= arr[j].score)
                temp[k++] = arr[i++];
            else
                temp[k++] = arr[j++];
        }

        while (i <= mid)
            temp[k++] = arr[i++];

        while (j <= ei)
            temp[k++] = arr[j++];

        for (int x = si, y = 0; x <= ei; x++, y++)
            arr[x] = temp[y];
    }

    static void assignRanks() {

        for (int i = 0; i < count; i++)
            players[i].rank = i + 1;
    }

    // ---------- DISPLAY PLAYER ----------
    static void displayPlayer(Player p) {

        System.out.println("\nID: " + p.id);
        System.out.println("Name: " + p.name);
        System.out.println("Score: " + p.score);
        System.out.println("Rank: " + p.rank);
    }

    // ---------- MAIN ----------
    public static void main(String[] args) {

        loadPlayers();

        while (true) {

System.out.println("\n╔══════════════════════════════════════════════╗");
System.out.println("║           COIN TOSS GAMING SYSTEM            ║");
System.out.println("╠══════════════════════════════════════════════╣");
System.out.println("║ 1. Register Player        (Array)            ║");
System.out.println("║ 2. Player Information     (Linear Search)    ║");
System.out.println("║ 3. Search Player by Name  (Linear Search)    ║");
System.out.println("║ 4. Search Player by Rank  (Binary Search)    ║");
System.out.println("║ 5. Play Coin Toss Game    (Random + Queue)   ║");
System.out.println("║ 6. Match History          (Singly LinkedList)║");
System.out.println("║ 7. Leaderboard            (Merge Sort)       ║");
System.out.println("║ 8. Exit                   (File Handling)    ║");
System.out.println("╚══════════════════════════════════════════════╝");
System.out.println();
System.out.println("Enter Your Choice: ");
int ch=sc.nextInt();

            switch (ch) {

                case 1:
                    registerPlayer();
                    break;

                case 2:
                    playerInfo();
                    break;

                case 3:
                    searchByName();
                    break;

                case 4:
                    searchByRank();
                    break;

                case 5:
                    coinGame();
                    break;

                case 6:
                    showRounds();
                    break;

                case 7:
                    showHistory();
                    break;

                case 8:
                    savePlayers();
                    System.exit(0);
            }
        }
    }
}