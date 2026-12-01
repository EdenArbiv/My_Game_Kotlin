# My Game Kotlin 🪳🩴

You're a cockroach in a kitchen, and flip-flops are falling from above. Move left and right to dodge them for as long as you can.

A small Android arcade game built in Kotlin for the User Interface Development course at Afeka College.

## How to play

- Tap the **left** and **right** arrows to move across three lanes.
- Watch the **6 × 3** grid. Flip-flops move down one row every second, and new ones can appear at the top.
- Each hit costs a heart and briefly shows a squished cockroach, a toast message, and vibration on supported devices.
- After the third hit, your hearts refill and play continues.

## Run locally

1. Clone the repository:

   ```bash
   git clone https://github.com/EdenArbiv/My_Game_Kotlin.git
   ```

2. Open the cloned folder in **Android Studio** and let Gradle sync. Install **Android SDK 37** if prompted.
3. Select the `app` run configuration and an emulator or device running **Android 15 (API 35)** or newer, then click **Run ▶**.

## Project structure

| File | Role |
| --- | --- |
| [MainActivity.kt](app/src/main/java/com/example/my_game/MainActivity.kt) | Handles arrow taps, draws the board and hearts, and saves and restores the game state when Android recreates the activity. |
| [GameManager.kt](app/src/main/java/com/example/my_game/logic/GameManager.kt) | Tracks the player, obstacles, and lives, and handles movement and collisions. |
| [GameTimer.kt](app/src/main/java/com/example/my_game/GameTimer.kt) | Schedules game ticks with a `Handler` and a `Runnable`. |
| [SignalManager.kt](app/src/main/java/com/example/my_game/utilities/SignalManager.kt) | Shows toast messages and triggers vibration on impact. |
| [Constants.kt](app/src/main/java/com/example/my_game/utilities/Constants.kt) | Keeps board dimensions, starting lives, and tick timing in one place. |
| [activity_main.xml](app/src/main/res/layout/activity_main.xml) | Defines the game screen, including the kitchen background, board, hearts, and arrow buttons. |
