Language Quest

Language Quest is a desktop language-learning application built using Java Swing. It helps users learn vocabulary in 7 different languages through interactive flashcards, multiple-choice quizzes, and a fun image-matching game.

The app also includes a coin reward system that makes learning a little more engaging. Users can track their progress, mark words as learned, and continue where they left off.


Application Demo:

https://github.com/user-attachments/assets/53dc7450-46e8-4693-bf29-b7afb61a8c50


Features

1.7 Languages:Learn Spanish, French, German, Italian, Japanese, Chinese, and Russian.
2.3 Learning Categories: Choose from Food, Travel, and Phrases.
3.5 Difficulty Levels:Each category has 5 levels, with 15 vocabulary words per level.
4.Interactive Flashcards:Flip cards to reveal translations, with sound effects and a button to mark words as learned.
5.Multiple-Choice Quizzes: Test your knowledge and get instant feedback. Correct answers are highlighted when you choose incorrectly.
6.Image-Matching Game: Match pictures with their corresponding translated words.
7. Coin Reward System:Earn 10 coins for each correct quiz answer and 3 coins for each correct match.
8. Saved Progress: Your coin balance and learned words are saved, so your progress remains available between sessions.
9. Resizable Interface: Buttons, fonts, and flashcards adjust when the application window is resized.
10.Generated Sound Effects:Flashcard flips and quiz feedback sounds are generated directly in Java, so no external audio files are required.
 
Tech Stack:
Area	            Details
Language	        Java
UI	              Swing / AWT (CardLayout, GridBagLayout, BorderLayout)
Audio	            javax.sound.sampled (programmatically generated tones)
Storage	          Plain-text files (.txt) read with java.nio.file.Files
IDE              	IntelliJ IDEA (project files included)

Getting Started:
Prerequisites:
- JDK 8 or newer
- IntelliJ IDEA (recommended)

Running the Application:
1. Clone or download this repository.
2. Open IntelliJ IDEA.
3. Select File → Open and choose the project folder.
4. Make sure your JDK is configured.
5. Open `src/LanguageLearningApp.java`.
6. Run the application using the Run button.

 How to Use:
 Getting started with Language Quest is simple:

1. Select a language from the home screen and confirm your choice.
2. Choose a learning category: Food, Travel, or Phrases.
3. Select a difficulty level.
4. Choose how you want to learn:
   - Start Learning: Go through flashcards, flip them to see translations, and mark words you have learned.
   - Take Quiz: Answer multiple-choice questions to test your vocabulary and earn coins.
   - Play Mini Game: Match pictures with their correct translated words.
5. Return to the home screen and check your coin balance and learning progress.

Project Structure
LanguageQuest/
├── src/
│   └── LanguageLearningApp.java  Entire application (UI, game logic, file I/O, audio)
├── data/                          Flashcard vocabulary:  <language>_<category>.txt
├── quizzes/                       Quiz questions:        <language>_<category>.txt
├── images_data/                   Image-game word lists: <language>_<category>.txt
├── images/                        Pictures used by the matching game
├── coins.txt                      Saved coin balance (auto-generated)
└── learned_words.txt              Saved learned words (auto-generated)

The main application logic, user interface, game functionality, file handling, and sound generation are currently managed in LanguageLearningApp.java.
The vocabulary and quiz content are stored separately in text files, making it easier to update learning materials without changing the main application code.

 Data File Formats
Language Quest uses simple text files to store vocabulary, quiz questions, and image-matching data.
Each file is organised by difficulty level.

1. Flashcards (data/spanish_food.txt)

Level 1:
Bread | Pan
Water | Agua

2. Quiz Questions (quizzes/spanish_food.txt)

The correct answer is listed first, followed by three incorrect options. The answer choices are shuffled when the quiz runs.

Level 1:
Water | Agua | Pan | Leche | Arroz

3. Image-Matching Game (images_data/spanish_food.txt)

Each entry contains the English word, its translation, and the corresponding image filename.

Level 1:
Bread,Pan,bread.jpg

Adding a New Language

The application is designed to make adding new vocabulary relatively simple.
1. Add the new language to the supported_languages array in LanguageLearningApp.java.
2. Create the corresponding vocabulary files inside the data/ folder.
3. Add quiz and image-matching data if needed.
4. Follow the existing file formats and use lowercase filenames.

 What I Learned

Building Language Quest gave me practical experience with Java and desktop application development.

Some of the main things I worked on include:

- Creating a multi-screen application using Java Swing and `CardLayout`.
- Handling user interactions through event listeners.
- Implementing flashcard animations using `javax.swing.Timer`.
- Reading and organising data from external text files.
- Saving user progress using file-based storage.
- Shuffling quiz answers using the Fisher-Yates algorithm.
- Implementing a shuffle approach that prevents matching game words from starting next to their corresponding images.
- Generating sound effects programmatically using `javax.sound.sampled`.
- Making the interface adjust dynamically when the window is resized.

 Future Improvements

There are still a few things I'd like to improve and add to Language Quest:

- Add quiz and image-matching data for the Phrases category.
- Save learned words and progress separately for each language.
- Include native writing systems (日本語, 中文, Русский) alongside romanisation.
-  Add more images for different languages and categories.
-  Refactor the main class into separate Model, View, and Controller components.
-  Introduce a shop or achievement system using the earned coins.

 Screenshots

Home Screen

<img width="1916" height="1020" alt="Home screen" src="https://github.com/user-attachments/assets/42dd6162-f273-4cab-8423-7a4dd277bcc1" />

Flashcards
<img width="1907" height="1016" alt="flashcard" src="https://github.com/user-attachments/assets/54f166eb-b36f-43e5-8345-e62b0cba8aa7" />

Quiz

<img width="1916" height="1010" alt="quiz" src="https://github.com/user-attachments/assets/238ab1dd-c95d-4fa2-bf0c-7d792eb9d470" />

Image-Matching Game

<img width="1917" height="1013" alt="matching game" src="https://github.com/user-attachments/assets/5a2fb957-9c15-4724-adac-ac454033ea80" />



 Author

Fabiha Bushra

- GitHub: https://github.com/Bushra910
  
