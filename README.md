Who Wants to Be a Millionaire? - Ignacio, Inocencio, Mendoza

A desktop quiz game built with Java and JavaFX inspired by the trivia game show, Who Wants to Be a Millionaire. This features three playable game modes, four lifelines, and leaderboard display for the special game mode.

Features & How They Work

1. Core Gameplay & Prize Ladder
- Challenges players with 15 multiple-choice questions climbing from ₱100 to ₱1,000,000, with Safe Havens at Q5 (₱1,000), Q10 (₱32,000), and Q15 (₱1,000,000).
- QuestionBank pulls a randomized set of 15 questions ordered across three difficulty tiers: Easy (Q1-Q5), Intermediate (Q6-Q10), and Hard (Q11-Q15).
  Answering incorrectly ends the game and drops the player's prize back to their last cleared Safe Haven prize, while a confirmation dialog prevents accidental answer lock-ins.

3. Three Game Modes
- Classic Mode: Traditional untimed progression where players can take as long as needed to answer all 15 questions.
- Time Trial Mode: Displays a pre-question intro banner before starting a per-question countdown timer (30s for Easy, 45s for Intermediate, 60s for Hard). Letting the timer run out ends the game immediately, while activating any lifeline grants a +5 second bonus.
- Ranked Mode: Tracks total completion time from the first question until Final Prize using a continuous stopwatch. Clearing the game automatically saves
  the run to the leaderboard in order of fastest clear time.

3. Four Lifelines
   50:50: Randomly disables two incorrect choices on the current question.
   Phone a Friend: Generates a random realistic hint whose accuracy scales with the current question's difficulty tier.
   Ask the Audience: Simulates audience poll percentages across the active choices, weighted toward the correct answer based on difficulty.
   Double Dip: Gives the player two attempts on a single question. If the first guess is wrong, that option is eliminated in red and the player picks again. Combining this with 50:50 guarantees a correct answer to a question.

4. Ranked Leaderboards
   Displays all Ranked Mode Final Prize clears directly inside the start screen, ordered from fastest to slowest.
   It automatically saves a runtime memory list wherein each clear is recorded based on elapsed seconds. The list is then automatically ranked
   and rendered in the leaderboards.

5. Audio and SFX
   Plays background music, countdown ticks, and victory/wrong sound effects controllable by a SFX: ON / OFF toggle button.

AudioClip for instant sfx playback, MediaPlayer and Timeline for continuous transition for clean
crossfades between gameplay, lifelines, and answer reveals.

6. Project File Overview:

Launcher.java                  # Main launcher wrapper (avoids JavaFX runtime path errors)
HelloApplication.java       # JavaFX Application class, scene switching, and shared GameState

StartController.java          # Home menu, mode selection, and in-screen Leaderboards
GameController.java        # Question flow, timers, lifelines, and audio engine
EndController.java           # Win/Game Over summary and Ranked clear time display

GameState.java              # Prize ladder, game mode state, lifelines, and leaderboard
Question.java                  # Question prompt, choices, and answer validation
QuestionBank.java          # Question pool and randomized 15-question generator
LifelineService.java         # Probability and elimination logic for all 4 lifelines
StudioBackdrop.java       # Custom studio backdrop UI component


start-view.fxml                # Title screen, mode selector, and leaderboard panel
game-view.fxml              # Main quiz board, timers, lifelines, and prize ladder
end-view.fxml                 # End-of-run results screen. Customized when player loses due to time
styles.css                       # Custom UI stylesheet imitating the original theme of the game show

7. HOW TO RUN THE GAME
- Ensure JDK 21+ and JavaFX are installed.
- You need the internet if you still don't have the javafx-media dependencies.
- Make sure the javafx.media module/extension is included in your project setup (for AudioClip and MediaPlayer):
  It is already set up, just download the extension when it pops up or Run the Launcher immediately to load and download the dependency.
- If it doesn't work, double check the following:
  In pom.xml, include the javafx-media dependency alongside javafx-controls and javafx-fxml.
  In module-info.java (if modular), add requires javafx.media;.
- Open the project in IntelliJ IDEA and reload Maven to resolve dependencies.
- Run Launcher.java (recommended) or HelloApplication.java to launch the game.

ENJOY THE GAME!
