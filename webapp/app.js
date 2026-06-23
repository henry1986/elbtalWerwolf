// Firebase CDN imports (v10)
import { initializeApp } from "https://www.gstatic.com/firebasejs/10.8.0/firebase-app.js";
import { getAuth, signInAnonymously } from "https://www.gstatic.com/firebasejs/10.8.0/firebase-auth.js";
import { 
    getFirestore, 
    doc, 
    setDoc, 
    getDoc, 
    onSnapshot, 
    deleteDoc, 
    serverTimestamp 
} from "https://www.gstatic.com/firebasejs/10.8.0/firebase-firestore.js";

// HIER DEINE FIREBASE CONFIG EINTRAGEN
// Diese Daten wurden automatisch aus deiner google-services.json ausgelesen.
// Du musst nur noch die 'appId' für deine Web-App im Firebase-Console-Dashboard anpassen.
const firebaseConfig = {
    apiKey: "AIzaSyB6os_vZ83dOYMJOZpE9G7flnzyfOJ4mZg",
    authDomain: "elbtalwerwolf.firebaseapp.com",
    projectId: "elbtalwerwolf",
    storageBucket: "elbtalwerwolf.firebasestorage.app",
    messagingSenderId: "835656112453",
    appId: "1:835656112453:web:9ad638708bb8746dc8c62c" // Ersetze dies mit deiner Web-App-ID falls abweichend
};

// Initialize Firebase
const app = initializeApp(firebaseConfig);
const auth = getAuth(app);
const db = getFirestore(app);

// State management
let currentLobbyId = "";
let currentPlayerId = "";
let unsubscribeLobby = null;
let unsubscribePlayer = null;

// UI Elements
const screenJoin = document.getElementById("screen-join");
const screenLobby = document.getElementById("screen-lobby");
const screenGame = document.getElementById("screen-game");

const joinForm = document.getElementById("join-form");
const inputCode = document.getElementById("input-code");
const inputName = document.getElementById("input-name");
const joinError = document.getElementById("join-error");

const lobbyPlayerName = document.getElementById("lobby-player-name");
const lobbyRoomCode = document.getElementById("lobby-room-code");
const btnLeaveLobby = document.getElementById("btn-leave-lobby");

const gameRoomCode = document.getElementById("game-room-code");
const gamePhaseBadge = document.getElementById("game-phase-badge");
const playerRoleName = document.getElementById("player-role-name");
const playerTeamBadge = document.getElementById("player-team-badge");
const playerStatusText = document.getElementById("player-status-text");
const playerAliveStatus = document.getElementById("player-alive-status");
const gameNightCount = document.getElementById("game-night-count");
const btnExitGame = document.getElementById("btn-exit-game");
const roleCard = document.getElementById("role-card");

// Screen transitions
function showScreen(screen) {
    [screenJoin, screenLobby, screenGame].forEach(s => s.classList.remove("active"));
    screen.classList.add("active");
}

// Show error helper
function showError(msg) {
    joinError.innerText = msg;
    joinError.classList.remove("hidden");
}

function clearError() {
    joinError.innerText = "";
    joinError.classList.add("hidden");
}

// Map role IDs to beautiful names and team styles
const ROLE_MAPPING = {
    "WERWOLF": { name: "Werwolf", team: "werwolf" },
    "VAMPIR": { name: "Vampir", team: "vampire" },
    "DORFBEWOHNER": { name: "Dorfbewohner", team: "dorf" },
    "SEHERIN": { name: "Seherin", team: "dorf" },
    "HEXE": { name: "Hexe", team: "dorf" },
    "JAEGER": { name: "Jäger", team: "dorf" },
    "LEIBWAECHTER": { name: "Leibwächter", team: "dorf" },
    "AMOR": { name: "Amor", team: "dorf" },
    "VIRUS": { name: "Virus", team: "sonstige" }
};

function formatRole(roleId) {
    if (!roleId) return { name: "Wird zugewiesen...", team: "dorf" };
    const cleanId = roleId.toUpperCase();
    return ROLE_MAPPING[cleanId] || { name: roleId, team: "sonstige" };
}

// JOIN LOBBY ACTION
joinForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    clearError();

    const code = inputCode.value.trim();
    const name = inputName.value.trim();

    if (!code || !name) return;

    try {
        // Sign in anonymously first
        const userCredential = await signInAnonymously(auth);
        currentPlayerId = userCredential.user.uid;

        // Check if lobby exists
        const lobbyRef = doc(db, "lobbies", code);
        const lobbySnap = await getDoc(lobbyRef);

        if (!lobbySnap.exists()) {
            showError("Raum existiert nicht. Bitte Code prüfen.");
            return;
        }

        // Add player to the lobby subcollection
        const playerRef = doc(db, "lobbies", code, "players", currentPlayerId);
        await setDoc(playerRef, {
            name: name,
            joinedAt: serverTimestamp(),
            roleId: null,
            status: "LEBENDIG"
        });

        currentLobbyId = code;
        lobbyPlayerName.innerText = name;
        lobbyRoomCode.innerText = code;
        showScreen(screenLobby);

        // Listen for lobby updates
        listenToGame();

    } catch (err) {
        console.error(err);
        showError("Verbindung fehlgeschlagen: " + err.message);
    }
});

// LISTEN TO REAL-TIME LOBBY & PLAYER DATA
function listenToGame() {
    // 1. Listen to Room state (for phase changes and starting)
    unsubscribeLobby = onSnapshot(doc(db, "lobbies", currentLobbyId), (docSnap) => {
        if (!docSnap.exists()) {
            // Lobby was deleted by host
            exitToJoin("Lobby wurde geschlossen.");
            return;
        }
        
        const data = docSnap.data();
        const phase = data.phase || "SETUP";
        gameNightCount.innerText = data.nightCount || "0";
        gamePhaseBadge.innerText = phase === "SETUP" ? "Lobby" : phase;
        
        if (phase !== "SETUP") {
            gameRoomCode.innerText = currentLobbyId;
            showScreen(screenGame);
        }
    });

    // 2. Listen to current Player's role assignment and status
    unsubscribePlayer = onSnapshot(doc(db, "lobbies", currentLobbyId, "players", currentPlayerId), (docSnap) => {
        if (!docSnap.exists()) {
            // Host kicked player or lobby reset
            exitToJoin("Du wurdest aus der Lobby entfernt.");
            return;
        }

        const data = docSnap.data();
        const roleData = formatRole(data.roleId);
        
        playerRoleName.innerText = roleData.name;
        playerTeamBadge.innerText = roleData.team;
        playerTeamBadge.className = `role-badge team-${roleData.team}`;
        
        // Status: LEBENDIG, GEIST, TOT
        const status = data.status || "LEBENDIG";
        playerAliveStatus.innerText = status;
        
        if (status === "LEBENDIG") {
            playerStatusText.innerText = "Du bist am Leben";
            playerStatusText.className = "status-alive";
            playerAliveStatus.className = "status-alive";
        } else if (status === "GEIST") {
            playerStatusText.innerText = "Du bist ein Geist (Zuschauer)";
            playerStatusText.className = "status-geist";
            playerAliveStatus.className = "status-geist";
        } else {
            playerStatusText.innerText = "Du bist gestorben 💀";
            playerStatusText.className = "status-dead";
            playerAliveStatus.className = "status-dead";
        }
    });
}

// TAP & HOLD REVEAL LOGIC
// Mobile friendly touch events and desktop click/mouse events
let revealTimer = null;

function revealRole() {
    roleCard.classList.add("revealed");
}

function hideRole() {
    roleCard.classList.remove("revealed");
}

// Add touch events
roleCard.addEventListener("touchstart", (e) => {
    e.preventDefault();
    revealRole();
});

roleCard.addEventListener("touchend", () => {
    hideRole();
});

// Add mouse events for desktop testing
roleCard.addEventListener("mousedown", () => {
    revealRole();
});

roleCard.addEventListener("mouseup", () => {
    hideRole();
});

roleCard.addEventListener("mouseleave", () => {
    hideRole();
});

// LEAVE LOBBY / EXIT
async function leaveLobbyFromDb() {
    if (currentLobbyId && currentPlayerId) {
        try {
            await deleteDoc(doc(db, "lobbies", currentLobbyId, "players", currentPlayerId));
        } catch (err) {
            console.error("Failed to delete player from DB", err);
        }
    }
}

function cleanListeners() {
    if (unsubscribeLobby) unsubscribeLobby();
    if (unsubscribePlayer) unsubscribePlayer();
    unsubscribeLobby = null;
    unsubscribePlayer = null;
}

async function exitToJoin(message = "") {
    cleanListeners();
    await leaveLobbyFromDb();
    currentLobbyId = "";
    showScreen(screenJoin);
    if (message) showError(message);
}

btnLeaveLobby.addEventListener("click", () => exitToJoin());
btnExitGame.addEventListener("click", () => exitToJoin());
