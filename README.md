# ChessCoach

Offline Android chess coach app (Kotlin + Jetpack Compose).

## Plan
1. Board, rules, 2-player, undo (done: basic version)
2. Chess clock and time controls, undo limit of 3 per user
3. Stockfish bot with adjustable rating
4. Multiple user profiles (name, avatar, starting rating)
5. Glicko-2 ratings per time control (bullet / blitz / rapid), see glicko.net
6. Engine bar and hint button
7. Post-game coach review (offline, rule-based)
8. Lessons, 21 famous puzzles, play-with-coach mode
9. Offline stats and progress insights

## Build
Push to `main`; GitHub Actions builds the debug APK (Actions tab > latest run > Artifacts).
