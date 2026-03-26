
import java.util.Scanner;

// Constants
final String NOT_OVER = "The race is not over yet!";
final String QUIT_COM = "quit";
final String ACCEL_COM = "accel";
final String SHOW_COM = "show";
final String STATUS_COM = "status";
final String INVALID_CMD = "Invalid command";
final String NOT_EXIST = " does not exist!";
final String RACE_END = "Race ended: ";
final String WIN_MSG = " won the race!";
final String STATUS_PLAYER = "Player ";
final String STATUS_CELL = ": cell ";
final String STATUS_LAPS = ", laps ";
final String EXC_POINT = "!";
final String SUM_SYMBOL = "+";
final String MINUS_SYMBOL = "-";
final String ENDED = "ended";
final String ONGOING = "ongoing";
final String PARENTHESIS_R = " (";
final String PARENTHESIS_L = ")";
final char PLAYER = 'P';
final int SPEED_VARIATION = 1;

// Global Variables
int playerSpeed;
int playerLaps;
int playerPos;
int maxSpeed;
int raceLaps;
int numOpponents;
int sPos;
char raceWinner;
boolean pLapCounterBegin;
String[] track;
char[] oppID;
int[] oppPos;
int [] oppSpeed;
int[] oppLaps;
boolean[] oppLapCounterBegin;

// Methods related to the domain

// initState initializes all the global variables
void initState() {
    // Initializing Player
    int i = 0;
    // Finding S position
    while (i < track.length && !track[i].equals("S")) {
        i++;
    }
    sPos = i;
    playerPos = (sPos - 1 + track.length) % track.length;
    playerSpeed = 1;
    playerLaps = 0;
    pLapCounterBegin = false;
    // Initializing Opponents
    oppPos = new int[numOpponents];
    oppSpeed = new int[numOpponents];
    oppLaps = new int[numOpponents];
    oppLapCounterBegin = new boolean[numOpponents];
    for (int d = 0; d < numOpponents; d++) {
        oppPos[d] = (sPos -(2 + d) + track.length) % track.length;
        oppSpeed[d] = 1;
        oppLaps[d] = 0;
    }
}

// Find oppID
int findOppID (char playerID) {
    for (int i = 0; i < numOpponents; i++) {
        if (oppID[i] == playerID) {
            return i;
        }
    }
    return -1;
}

// At the beginning of the round, updates opponents speed. This process do not move them.
void updateOppSpeed () {
    // First loop so all opponents' speed are updated
    for (int i = 0; i < numOpponents; i++) {
        int posOpp = oppPos[i];
        int speedOpp = oppSpeed[i];
        boolean foundSumSymbol = false;
        boolean foundExcSymbol = false;
        // Second loop to check the three positions in front of each one
        for (int d = 1; d <= 3; d++) {
            int trackPos = (posOpp + d) % track.length;
            String pos = track[trackPos];
            if (pos.equals(SUM_SYMBOL)) {
                foundSumSymbol = true;
            }
            if (pos.equals(EXC_POINT)) {
                foundExcSymbol = true;
            }
        }
        if (foundSumSymbol && speedOpp < maxSpeed) {
            speedOpp++;
        }
        else if (foundExcSymbol && speedOpp > 0) {
            speedOpp--;
        }
        oppSpeed[i] = speedOpp;
    }
}

// Method that apply track effects to the Player
void applyEffectsPlayer() {
    String pos = track[playerPos];
    switch (pos) {
        case SUM_SYMBOL -> playerSpeed = Math.min((playerSpeed + SPEED_VARIATION), maxSpeed);
        case MINUS_SYMBOL -> playerSpeed = Math.max((playerSpeed - SPEED_VARIATION), 0);
        case EXC_POINT -> playerSpeed = 0;
    }
}

// Method that checks the collision for Player
boolean resolveCollisionPlayer (boolean[] isOccupied, int endCell, int cellAdvance) {
    boolean collision = false;
    boolean isPlaced = false;
    isOccupied[playerPos] = false;
    if(isOccupied[endCell]) {
        collision = true;
        int i = 1;
        // If the position is occupied, then the player goes back until he finds a free place
        while (i <= cellAdvance && !isPlaced) {
            int freePlace = (endCell - i + track.length) % track.length;
            if (!isOccupied[freePlace]) {
                playerPos = freePlace;
                isOccupied[freePlace] = true;
                isPlaced = true;
            }
            i++;
        }
    }
    else {
        playerPos = endCell;
        isOccupied[endCell] = true;
        isPlaced = true;
    }
    if(!isPlaced) {
        isOccupied[playerPos] = true;
    }
    return collision;
}

// Method that updates the player's movements
boolean movePlayer(boolean isYellow, boolean[] isOccupied) {
    int startPosRound = playerPos;
    int cellAdvance;
    if (isYellow)
        cellAdvance = Math.min(playerSpeed, 1);
    else
        cellAdvance = playerSpeed;
    int endCell = (playerPos + cellAdvance) % track.length;
    boolean collision = resolveCollisionPlayer(isOccupied, endCell, cellAdvance);
    int actualAdvance =(playerPos - startPosRound + track.length) % track.length;

    boolean crossedS = false;
    for(int d = 1; d <= actualAdvance; d++) {
        if (((startPosRound + d) % track.length) == sPos) {
            crossedS = true;
            break;
        }
    }
    boolean crossedSOrLandedS = (actualAdvance > 0 && (crossedS || playerPos == sPos));
    if(crossedSOrLandedS) {
        if(pLapCounterBegin)
            playerLaps++;
        else
            pLapCounterBegin = true; // First time reaching S, so it doesn't count and the counter begins
    }
    applyEffectsPlayer();
    return collision;
    }

// Method that applies track effects on opponents
void applyEffectsOpp(int i){
    String posOpp = track[oppPos[i]];
    switch (posOpp) {
        case SUM_SYMBOL -> oppSpeed[i] = Math.min((oppSpeed[i] + SPEED_VARIATION), maxSpeed);
        case MINUS_SYMBOL -> oppSpeed[i] = Math.max((oppSpeed[i] - SPEED_VARIATION), 0);
        case EXC_POINT -> oppSpeed[i] = 0;
    }
}

// Method that checks collision for Opponents
boolean resolveCollisionOpp(int oppEndCell, int i, boolean[] isOccupied, int oppCellAdvance) {
    boolean oppCollision = false;
    boolean oppIsPlaced = false;
    isOccupied[oppPos[i]] = false;
    if(isOccupied[oppEndCell]){
        oppCollision = true;
        int d = 1;
        // If the position is occupied, then the opponent backtracks until he finds a free one
        while (d <= oppCellAdvance && !oppIsPlaced) {
            int oppFreePlace = (oppEndCell - d + track.length) % track.length;
            if (!isOccupied[oppFreePlace]) {
                oppPos[i] = oppFreePlace;
                isOccupied[oppFreePlace] = true;
                oppIsPlaced = true;
            }
            d++;
        }
    }
    else {
        oppPos[i] = oppEndCell;
        isOccupied[oppEndCell] = true;
        oppIsPlaced = true;
    }
    if (!oppIsPlaced){
        isOccupied[oppPos[i]] = true;
    }
    return oppCollision;
}

// Method that checks laps for opponents
void checkLapOpp(boolean oppS, int i, int oppActualAdvance) {
    boolean oppCrossedOrLandedS = (oppActualAdvance > 0) && (oppS || oppPos[i] == sPos);
    if(oppCrossedOrLandedS) {
        if(oppLapCounterBegin[i]) {
            oppLaps[i]++;
        }
        else {
            oppLapCounterBegin[i] = true; // First time opponent pass through S, do not count
        }
    }
}

// Method that updates opponents movements
boolean moveOpp(int i, boolean isYellow, boolean[] isOccupied) {
    int startPosOpp = oppPos[i];
    int oppEndCell;
    int oppCellAdvance;
    if (isYellow) {
        oppCellAdvance = Math.min(oppSpeed[i],1);
    }
    else
        oppCellAdvance = oppSpeed[i];
    oppEndCell = (oppPos[i] + oppCellAdvance) % track.length;
    boolean didCollide = resolveCollisionOpp(oppEndCell, i, isOccupied, oppCellAdvance);
    int oppActualAdvance =(oppPos[i] - startPosOpp + track.length) % track.length;
    boolean oppS = false;
    int d = 1;
    while (d <= oppActualAdvance && !oppS) {
        if (((startPosOpp + d) % track.length) == sPos) {
            oppS = true;
        }
        d++;
    }
    checkLapOpp(oppS, i, oppActualAdvance);
    applyEffectsOpp(i);
    return didCollide;
}

// Method that checks if the race is over
boolean isRaceOver() {
    // Checking for opponents
    for (int i = 0; i < numOpponents; i++){
        if (oppLaps[i]>=raceLaps){
            raceWinner = oppID[i];
            return true;
        }

    }
    // Checking for Player
    if (playerLaps>=raceLaps){
        raceWinner = PLAYER;
        return true;
    }
    return false;
}

// Methods for user interaction

// Method that process the command Status
void showStatus(char playerID) {
    if (playerID == PLAYER) {
        if (PLAYER == raceWinner && isRaceOver()) {
            System.out.println(RACE_END + PLAYER + WIN_MSG);
        }
        else
            System.out.println(STATUS_PLAYER + PLAYER + STATUS_CELL + playerPos + STATUS_LAPS + playerLaps + EXC_POINT);
    }
    else {  //playerID is an opponent ID
        int opponentID = findOppID(playerID);
        if (opponentID != -1) {
            if (playerID == raceWinner && isRaceOver()) {
                System.out.println(RACE_END + playerID + WIN_MSG);
            }
            else {
                System.out.println(STATUS_PLAYER + playerID + STATUS_CELL + oppPos[opponentID] + STATUS_LAPS + oppLaps[opponentID] + EXC_POINT);
            }
        }
        else  { //If opponentID do not exist (opponentID = -1)
            System.out.println(STATUS_PLAYER + playerID + NOT_EXIST);
        }
    }
}

// Method that process the command Show
void showTrack() {
    // Build the String of the Track to be displayed
    String trackDisplay = "";
    for (int i = 0; i < track.length; i++) {
        char carInPos = 0;
        boolean isThereACar = false;
        // Check player's position on the track
        if(i == playerPos) {
            carInPos = PLAYER;
            isThereACar = true;
        }
        // Check if there are any opponents in position i of the track
        if (!isThereACar) {
            int j = 0;
            while (j < numOpponents && !isThereACar) {
                if (oppPos[j] == i) {
                    carInPos = oppID[j];
                    isThereACar = true;
                }
                j++;
            }}
        if (isThereACar)
            trackDisplay += carInPos;
        else
            trackDisplay += track[i];
    }
    // Check if race is over
    String raceStatus;
    if (isRaceOver())
        raceStatus = ENDED;
    else
        raceStatus = ONGOING;
    System.out.println(trackDisplay + PARENTHESIS_R + raceStatus + PARENTHESIS_L);
}

// Method that process the acceleration command
void processAccel(Scanner sc) {
    int accelValue = sc.nextInt();
    //Updates player speed with regard to the boundaries
    playerSpeed += accelValue;
    if (playerSpeed > maxSpeed) {
        playerSpeed = maxSpeed;
    }
    if (playerSpeed < 0) {
        playerSpeed = 0;
    }
    updateOppSpeed();
    // Checking occupied cells in the track
    boolean[] isOccupied = new boolean[track.length];
    isOccupied[playerPos] = true;
    for (int i = 0; i < numOpponents; i++) {
        isOccupied[oppPos[i]] = true;
    }
    boolean isYellow = false;
    // Moving Player and Checking for YellowFlag
    isYellow |= movePlayer(isYellow, isOccupied);
    if (isRaceOver())
        return;
    // Moving Opponents and Checking for YellowFlag
    for(int i = 0; i < numOpponents; i++) {
        isYellow |= moveOpp(i,isYellow, isOccupied);
        if (isRaceOver())
            return;
    }
    // Print Status
    showStatus(PLAYER);
}

// Method that handles the command Quit output
void handleQuitMessage() {
    if (isRaceOver()) {
            System.out.println(RACE_END + raceWinner + WIN_MSG);
    }
    else if (!isRaceOver()) {
        System.out.println(NOT_OVER);
    }
}

// Method that handles possible outputs from the Accel command
boolean handleAccelRound(Scanner sc, boolean winnerAnnounced) {
    boolean wasOverBefore = isRaceOver();
    if(wasOverBefore) {
        if(sc.hasNextInt()) {
            sc.nextInt();
        }
        System.out.println(RACE_END + raceWinner + WIN_MSG);
        return true;
    }
    processAccel(sc);
    if (isRaceOver()) {
        System.out.println(STATUS_PLAYER + raceWinner + WIN_MSG);
        return true;
    }
    return winnerAnnounced;
}

// Method below reads the input and validates the input
void readAndValidate (Scanner sc) {
    String trackModel = sc.nextLine();
    // Assign each character of trackModel to a position in the array track
    track = new String[trackModel.length()];
    for (int i = 0; i < trackModel.length(); i++) {
        track[i] = String.valueOf(trackModel.charAt(i));
    }
    raceLaps = sc.nextInt();
    maxSpeed = sc.nextInt();
    numOpponents = sc.nextInt();
    sc.nextLine();
    // Assign opponents to characters in the array
    oppID = new char[numOpponents];
    for (int i = 0; i < numOpponents; i++) {
        oppID[i] = (char) ('a' + i);
    }
}

// Method that launches the game
void launchGame(Scanner sc) {
    readAndValidate(sc);
    initState();
}

// Method that process the commands in order to run the game
void runGame(Scanner sc) {
    boolean winnerAnnounced = false;
    String command;
    do {
        command = sc.next();
        switch (command){
            case ACCEL_COM -> winnerAnnounced = handleAccelRound(sc, winnerAnnounced);
            case SHOW_COM -> showTrack();
            case STATUS_COM -> {
                char playerID = sc.next().charAt(0);
                showStatus(playerID);
            }
            case QUIT_COM -> {
                handleQuitMessage();
                return;
            }
            default -> {
                System.out.println(INVALID_CMD);
                sc.nextLine();
            }
        }

    }
    while(true);
}

void main () {
    Scanner sc = new Scanner(System.in);
    launchGame(sc);
    runGame(sc);
    sc.close();
}