# ADR 002: Spielleiter Authentication (Google Sign-In & Email/Password Fallback)

## Status
Accepted

## Context
The Android app is designed for the Spielleiter (Game Master/Moderator) to create and manage game lobbies. A public repository is used for the project, meaning no hardcoded passwords, tokens, or configuration secrets can be checked into Git.
In addition:
- The Spielleiter needs a persistent identity so that they can manage (edit/delete) lobbies they create, even after app reinstalls or emulator restarts.
- Google Sign-In provides a convenient Single Sign-On (SSO) experience for the user.
- Emulators running Google APIs often run into verification loops or require phone verification when attempting to sign in with Google.
- Players joining the game via the web application must not be forced to create accounts (they should join anonymously).

## Decision
We implemented a dual-auth system for the Spielleiter on the Android app, while keeping the web app players authentication-free:
1. **Primary Auth (Google Sign-In):** Integrates Google Play Services Auth API (`play-services-auth`) to sign in with Google accounts and authenticate them to Firebase.
2. **Fallback Auth (Email & Password):** Integrates Firebase Email/Password provider for registration and login. This is a developer-friendly fallback to allow logging in inside emulators where Google Play Services logins are restricted or fail.
3. **UID-based Lobby Ownership:** When a lobby is created, the authenticated user's UID is recorded as the owner. Firebase Security Rules can then enforce that only the owner of a lobby can delete it, preventing accidental or malicious room deletions.
4. **No Hardcoded Secrets:** Credentials are typed dynamically by the user and verified directly with Firebase, keeping the public repository clean and secure.

## Consequences
- **Pros:**
  - Secure authentication without hardcoding keys or credentials.
  - Testability on emulators via Email/Password credentials.
  - Secure room management (lobby owners can delete their own lobbies; admin screen can query and delete them).
- **Cons:**
  - Requires maintaining two authentication providers in the Firebase Console.
