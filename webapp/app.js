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
    serverTimestamp,
    query,
    collection,
    where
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
let unsubscribePublicLobbies = null;

// Standard-Zugangspasswort für die private Instanz
const ACCESS_PASSWORD = "Anne";

// UI Elements
const screenAuth = document.getElementById("screen-auth");
const screenJoin = document.getElementById("screen-join");
const screenLobby = document.getElementById("screen-lobby");
const screenGame = document.getElementById("screen-game");

const authForm = document.getElementById("auth-form");
const inputPasscode = document.getElementById("input-passcode");
const authError = document.getElementById("auth-error");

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

const publicLobbiesSection = document.getElementById("public-lobbies-section");
const publicLobbiesList = document.getElementById("public-lobbies-list");

// Screen transitions
function showScreen(screen) {
    [screenAuth, screenJoin, screenLobby, screenGame].forEach(s => s.classList.remove("active"));
    screen.classList.add("active");
    if (screen !== screenJoin) {
        if (unsubscribePublicLobbies) {
            unsubscribePublicLobbies();
            unsubscribePublicLobbies = null;
        }
        publicLobbiesSection.classList.add("hidden");
    }
}

// Authentication Check Helper
function isAccessGranted() {
    return localStorage.getItem("appAccessGranted") === "true";
}

// Auth Form Handler
authForm.addEventListener("submit", (e) => {
    e.preventDefault();
    authError.classList.add("hidden");
    const entered = inputPasscode.value.trim();
    if (entered.toLowerCase() === ACCESS_PASSWORD.toLowerCase()) {
        localStorage.setItem("appAccessGranted", "true");
        inputPasscode.value = "";
        initSessionAfterAuth();
    } else {
        authError.innerText = "Falsches Passwort. Bitte erneut versuchen.";
        authError.classList.remove("hidden");
    }
});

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

// UUID Generator Helper
function generateUUID() {
    if (typeof crypto !== "undefined" && typeof crypto.randomUUID === "function") {
        return crypto.randomUUID();
    }
    // Fallback generator
    return "sec-" + Math.random().toString(36).substring(2, 15) + Math.random().toString(36).substring(2, 15);
}

// Check and join a player from their lobby & player IDs
async function checkAndJoinFromUrl(lobbyId, playerId) {
    try {
        clearError();
        // Sign in anonymously first to authenticate
        await signInAnonymously(auth);

        const lobbyRef = doc(db, "lobbies", lobbyId);
        const lobbySnap = await getDoc(lobbyRef);

        const playerRef = doc(db, "lobbies", lobbyId, "players", playerId);
        const playerSnap = await getDoc(playerRef);

        if (!lobbySnap.exists() || !playerSnap.exists()) {
            // Clean up session and redirect to clean home page
            localStorage.removeItem("lobbyId");
            localStorage.removeItem("playerId");
            window.history.replaceState({}, document.title, window.location.pathname);
            showScreen(screenJoin);
            showError("Spieler oder Lobby existiert nicht mehr.");
            listenToPublicLobbies();
            return;
        }

        const playerData = playerSnap.data();
        currentLobbyId = lobbyId;
        currentPlayerId = playerId;

        // Persist session
        localStorage.setItem("lobbyId", lobbyId);
        localStorage.setItem("playerId", playerId);

        // Update URL search parameters
        const newUrl = `${window.location.pathname}?lobby=${lobbyId}&player=${playerId}`;
        window.history.replaceState({}, document.title, newUrl);

        lobbyPlayerName.innerText = playerData.name;
        lobbyRoomCode.innerText = lobbyId;
        showScreen(screenLobby);

        // Listen for updates
        listenToGame();
    } catch (err) {
        console.error(err);
        // Clean up session and redirect to clean home page on errors (like permission denied for deleted documents)
        localStorage.removeItem("lobbyId");
        localStorage.removeItem("playerId");
        window.history.replaceState({}, document.title, window.location.pathname);
        showScreen(screenJoin);
        showError("Spieler oder Lobby existiert nicht mehr.");
        listenToPublicLobbies();
    }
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
        await signInAnonymously(auth);

        // Check if lobby exists
        const lobbyRef = doc(db, "lobbies", code);
        const lobbySnap = await getDoc(lobbyRef);

        if (!lobbySnap.exists()) {
            showError("Raum existiert nicht. Bitte Code prüfen.");
            return;
        }

        // Check if lobby is locked
        if (lobbySnap.data().locked) {
            showError("Der Beitritt zu dieser Lobby wurde vom Spielleiter gesperrt.");
            return;
        }

        // Generate a new unique player ID
        const newPlayerId = generateUUID();

        // Add player to the lobby subcollection
        const playerRef = doc(db, "lobbies", code, "players", newPlayerId);
        await setDoc(playerRef, {
            name: name,
            joinedAt: serverTimestamp(),
            roleId: null,
            status: "LEBENDIG"
        });

        // Persist player name and session
        localStorage.setItem("playerName", name);
        currentLobbyId = code;
        currentPlayerId = newPlayerId;
        localStorage.setItem("lobbyId", code);
        localStorage.setItem("playerId", newPlayerId);

        // Update URL search parameters
        const newUrl = `${window.location.pathname}?lobby=${code}&player=${newPlayerId}`;
        window.history.replaceState({}, document.title, newUrl);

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
            exitToJoin("Du wurde aus der Lobby entfernt.");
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

function cleanListeners() {
    if (unsubscribeLobby) unsubscribeLobby();
    if (unsubscribePlayer) unsubscribePlayer();
    unsubscribeLobby = null;
    unsubscribePlayer = null;
}

async function exitToJoin(message = "") {
    cleanListeners();
    // Do NOT delete player from DB anymore - they should only be deleted by host
    localStorage.removeItem("lobbyId");
    localStorage.removeItem("playerId");
    currentLobbyId = "";
    currentPlayerId = "";
    // Reset browser URL
    window.history.replaceState({}, document.title, window.location.pathname);
    showScreen(screenJoin);
    if (message) showError(message);
    listenToPublicLobbies();
}

btnLeaveLobby.addEventListener("click", () => exitToJoin());
btnExitGame.addEventListener("click", () => exitToJoin());

// Listen for active public lobbies in Firestore
function listenToPublicLobbies() {
    if (unsubscribePublicLobbies) {
        unsubscribePublicLobbies();
    }
    const q = query(collection(db, "lobbies"), where("visibility", "==", "PUBLIC"));
    unsubscribePublicLobbies = onSnapshot(q, (snapshot) => {
        publicLobbiesList.innerHTML = "";
        
        // Filter out in-game or locked lobbies
        const activeLobbies = snapshot.docs.filter(docSnap => {
            const data = docSnap.data();
            return data.phase === "SETUP" && !data.locked;
        });

        if (activeLobbies.length === 0) {
            publicLobbiesSection.classList.add("hidden");
            return;
        }

        publicLobbiesSection.classList.remove("hidden");
        activeLobbies.forEach(docSnap => {
            const code = docSnap.id;
            
            const btn = document.createElement("button");
            btn.type = "button";
            btn.className = "btn btn-secondary";
            btn.style.width = "100%";
            btn.style.marginTop = "8px";
            btn.style.padding = "10px";
            btn.style.fontSize = "0.95rem";
            btn.style.fontWeight = "bold";
            btn.style.borderColor = "#b71c1c";
            btn.style.borderRadius = "8px";
            
            btn.innerHTML = `<span>Raum ${code} beitreten</span>`;
            btn.addEventListener("click", () => {
                inputCode.value = code;
                const name = inputName.value.trim();
                if (name) {
                    // Trigger submit directly if name is filled
                    joinForm.requestSubmit();
                } else {
                    inputName.focus();
                }
            });
            publicLobbiesList.appendChild(btn);
        });
    }, (error) => {
        console.error("Error listening to public lobbies:", error);
    });
}

// Initialize Session on Load
async function initSessionAfterAuth() {
    const savedName = localStorage.getItem("playerName");
    if (savedName) {
        inputName.value = savedName;
    }

    const urlParams = new URLSearchParams(window.location.search);
    const urlLobby = urlParams.get('lobby');
    const urlPlayer = urlParams.get('player');

    if (urlLobby && urlPlayer) {
        await checkAndJoinFromUrl(urlLobby, urlPlayer);
    } else {
        const savedLobby = localStorage.getItem("lobbyId");
        const savedPlayer = localStorage.getItem("playerId");
        if (savedLobby && savedPlayer) {
            await checkAndJoinFromUrl(savedLobby, savedPlayer);
        } else {
            showScreen(screenJoin);
            listenToPublicLobbies();
        }
    }
}

function initSession() {
    if (isAccessGranted()) {
        initSessionAfterAuth();
    } else {
        showScreen(screenAuth);
    }
}

initSession();
