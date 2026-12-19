# Project Plan

Universal Exports: A spy toolkit Q would make for 007, disguised as a calculator. Features include disguise calculator, agent setup (PIN & duress PIN), burn notice (wipe data on duress/triple shake), mission briefings (encrypted, self-destructing), dead drops (GPS location-locked, maplibre), gadget lab (compass, spirit level, laser watch/flashlight, morse translator), martini mode (shake for random cocktail), Q's voice copy, dark MI6 design. Architecture: multi-module app (:app, :core:data, :core:security, :core:designsystem, :feature:calculator, :feature:briefings, :feature:deaddrops, :feature:gadgets, :feature:martini). Delivery in 8 steps.

## Project Brief

# Project Brief: Universal Exports (Spy Toolkit MVP)

## Features
1. **Disguise Calculator**: A fully functional arithmetic calculator interface acting as a stealth UI mask, unlocking the secure agent vault when the secret PIN is entered.
2. **Agent Setup & Duress Security**: Secure PIN configuration supporting both standard access and a duress PIN for emergency lockdown.
3. **Mission Briefings**: Secure viewer for encrypted, self-destructing operational briefings.
4. **Gadget Lab**: Essential field tools including a digital compass, spirit level, and tactical flashlight/laser simulation.

## High-Level Tech Stack
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose with Dark MI6 Design System
- **Navigation & Adaptive Strategy**: Jetpack Navigation 3 (state-driven) & Compose Material Adaptive library for multi-pane and responsive layouts
- **Concurrency**: Kotlin Coroutines & Flow
- **Architecture**: Multi-module architecture (`:app`, `:core:designsystem`, `:core:security`, `:feature:calculator`, `:feature:briefings`, `:feature:gadgets`)

## Implementation Steps

### Task_1_CalculatorAndAgentSetup: Implement disguised calculator with math engine, secret PIN code entry, wrong code fallback, and Agent Setup (PIN and duress PIN storage with DataStore/EncryptedSharedPreferences).
- **Status:** IN_PROGRESS
- **Acceptance Criteria:**
  - Calculator performs basic math operations
  - Secret PIN unlocks agent dashboard
  - Wrong code shows fake calculator error or standard result
  - Project builds successfully
- **StartTime:** 2026-12-16 10:53:36 EET

### Task_2_BurnNoticeAndWipe: Implement Burn Notice feature triggered by duress PIN entry or triple shake plus 3-second hold, wiping all Room databases and DataStore preferences with a burn animation.
- **Status:** PENDING
- **Acceptance Criteria:**
  - Duress PIN and triple shake gesture trigger wipe action
  - Room database and DataStore are completely cleared
  - Burn animation renders correctly
  - Project builds successfully

### Task_3_MissionBriefings: Implement Mission Briefings module supporting creation of briefings with self-destruct timers (5s/30s/1m) and Keystore AES-GCM encrypted bodies.
- **Status:** PENDING
- **Acceptance Criteria:**
  - Briefings can be created and stored securely with AES-GCM
  - Self-destruct timer destroys briefing upon expiration
  - Project builds successfully

### Task_4_DeadDrops: Implement Dead Drops module with GPS location dropping, <50m proximity check on open, MapLibre markers, blurred locked drop previews, and encrypted storage.
- **Status:** PENDING
- **Acceptance Criteria:**
  - GPS location drops recorded and verified with <50m proximity check
  - MapLibre displays drop markers correctly
  - Locked drops appear blurred until unlocked
  - Project builds successfully

### Task_5_GadgetLabAndSensors: Implement Gadget Lab tools (compass, spirit level, laser watch flashlight modes, morse translator), Martini mode (shake for cocktail animation), and Q's voice dry strings.
- **Status:** PENDING
- **Acceptance Criteria:**
  - Compass, spirit level, flashlight, and morse translator function correctly
  - Martini mode shake triggers cocktail animation
  - Q's voice quotes available in resources
  - Project builds successfully

### Task_6_RunAndVerify: Run and verify application stability, confirm alignment with user requirements, ensure no crashes, make sure all existing tests pass, and build pass. Instruct critic_agent to verify stability and report critical issues.
- **Status:** PENDING
- **Acceptance Criteria:**
  - Project builds successfully
  - App does not crash
  - Make sure all existing tests pass
  - Critic agent verifies stability and alignment with user requirements

