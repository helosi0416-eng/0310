import java.util.Random;
import java.util.Scanner;

public class hao {

    // 玩家類別
    static class Player {
        private int id;
        private String role;
        private boolean alive;

        public Player(int id, String role){
            this.id = id;
            this.role = role;
            this.alive = true;
        }

        public int getId(){
            return id;
        }

        public String getRole(){
            return role;
        }

        public boolean isAlive(){
            return alive;
        }

        public void kill(){
            alive = false;
        }

        public String getPublicInfo(){
            if (alive) {
                return "Player " + id + " [Alive]";
            } else {
                return "Player " + id + " [Dead]";
            }
        }
    }

    // --- 輔助函式 ---

    // 尋找存活的狼人 (回傳陣列索引)
    public static int findAliveWereWolf(Player[] players) {
        for (int i = 0; i < players.length; i++) {
            if (players[i].isAlive() && players[i].getRole().equals("Werewolf")) {
                return i;
            }
        }
        return -1;
    }

    // 印出存活玩家名單
    public static void printAlivePlayers(Player[] players) {
        for (Player p : players) {
            if (p.isAlive()) {
                System.out.print(p.getPublicInfo() + "  ");
            }
        }
        System.out.println();
    }

    // 檢查目標是否合法 (不能殺死人、不能超出範圍、不能殺自己)
    public static boolean isValidTarget(int targetId, Player[] players, int werewolfId) {
        if (targetId < 1 || targetId > players.length) return false;
        if (targetId == werewolfId) return false; 
        return players[targetId - 1].isAlive();
    }

    // 檢查村民是否獲勝 (所有狼人都死亡)
    public static boolean checkKillvillagerwin(Player[] players) {
        for (Player p : players) {
            if (p.isAlive() && p.getRole().equals("Werewolf")) {
                return false;
            }
        }
        return true;
    }

    // 檢查狼人是否獲勝 (狼人數 >= 村民數)
    public static boolean checkKillwerewolfwin(Player[] players) {
        int aliveVillagers = 0;
        int aliveWerewolves = 0;
        for (Player p : players) {
            if (p.isAlive()) {
                if (p.getRole().equals("Werewolf")) aliveWerewolves++;
                else aliveVillagers++;
            }
        }
        return aliveWerewolves >= aliveVillagers; 
    }

    // --- 主程式開始 ---
    public static void main(String[] args){
        Scanner sc = new Scanner(System.in);
        Random rand = new Random();

        System.out.println("====== WolfGame (Terminal Edition) ======");
        
        // 設定玩家人數
        System.out.print("Please enter number of players: ");
        int n = sc.nextInt();
        sc.nextLine();

        Player[] players = new Player[n];
        
        // 隨機抽選一位當狼人
        int werewolfIndex = rand.nextInt(n);

        // 初始化玩家陣列
        for(int i = 0; i < n; i++){
            if (i == werewolfIndex) {
                players[i] = new Player(i+1, "Werewolf");
            } else {
                players[i] = new Player(i+1, "Villager");
            }
        }

        System.out.println();
        System.out.println("Role assignment start.");
        System.out.println("Each player takes turn to check role.");

        // 輪流看身分階段
        for(int i = 0; i < n; i++){
            System.out.println();
            System.out.println("Player " + (i + 1) + " Please Enter.");
            sc.nextLine();
            System.out.println("Your Role : " + players[i].getRole());
            System.out.println("Memorize your role, then press enter to clear screen.");
            sc.nextLine();
            // 用換行來清空終端機畫面，防止下一個玩家偷看
            for (int line = 0; line < 30; line++){
                System.out.println();
            }
        }

        boolean gameOver = false;
        int round = 1;

        // 遊戲主迴圈
        while (!gameOver) {
            System.out.println("----- Round " + round + " -----");
            System.out.println();

            // === 夜晚階段 ===
            System.out.println("Night falls. Werewolf wakes up.");
            int aliveWereWolf = findAliveWereWolf(players);
            int targetId = -1;

            if (aliveWereWolf != -1){
                System.out.println("Werewolf is your turn.");
                System.out.println("Alive players: ");
                printAlivePlayers(players);

                while (true) {
                    System.out.println("Choose a player to kill:");
                    if (sc.hasNextInt()){
                        targetId = sc.nextInt();
                        sc.nextLine();
                        
                        if(isValidTarget(targetId, players, players[aliveWereWolf].getId())){
                            break;
                        } else {
                            System.out.println("Invalid target. Please choose a valid alive player.");
                        }
                    } else {
                        sc.nextLine();
                        System.out.println("Invalid input. Please enter a number.");
                    }
                }
                
                players[targetId - 1].kill();
                System.out.println("Night results: Player " + targetId + " has been killed.");
            } else {
                System.out.println("No werewolf alive. Skipping night phase.");
            }

            // 結算夜晚是否有人獲勝
            if (checkKillvillagerwin(players)){
                System.out.println("Villagers win! All werewolves have been killed.");
                gameOver = true;
            } else if (checkKillwerewolfwin(players)){
                System.out.println();
                System.out.println("Werewolf wins! All villagers have been killed.");
                gameOver = true;
            }

            if (gameOver){
                break;
            }

            // === 白天投票階段 ===
            System.out.println();
            System.out.println("Day breaks. Players discuss and vote.");
            int voteId = -1;

            while (true) {
                System.out.println("Alive players: ");
                printAlivePlayers(players);
                System.out.println("Choose a player to vote out (enter Player ID): ");
                
                if (sc.hasNextInt()) {
                    voteId = sc.nextInt();
                    sc.nextLine();
                    
                    if (voteId >= 1 && voteId <= n && players[voteId - 1].isAlive()) {
                        players[voteId - 1].kill();
                        System.out.println("Player " + voteId + " was voted out.");
                        break;
                    } else {
                        System.out.println("Invalid target. You can only vote for alive players.");
                    }
                } else {
                    sc.nextLine();
                    System.out.println("Invalid input. Please enter a number.");
                }
            }

            // 結算白天是否有人獲勝
            if (checkKillvillagerwin(players)){
                System.out.println("Villagers win! All werewolves have been killed.");
                gameOver = true;
            } else if (checkKillwerewolfwin(players)){
                System.out.println();
                System.out.println("Werewolf wins! All villagers have been killed.");
                gameOver = true;
            }

            round++;
        }
        
        System.out.println("Game Over!");
        sc.close();
    }
}