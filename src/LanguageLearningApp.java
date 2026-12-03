import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.io.*;
import java.nio.file.*;
import java.util.Random;
import javax.sound.sampled.*;
public class LanguageLearningApp {
      private JFrame applicationWindow;
      private JPanel   homeScreenPanel;
      private JPanel languageSelectionPanel;
      private JPanel categorySelectionPanel;
      private JPanel flashcardStudyPanel;
       private JPanel quizTestPanel;
      private JPanel  quizResultsPanel;
      private JPanel imageMatchingGamePanel;
      private JPanel gameCompletionPanel;
      private JButton chooseLanguageButton;
       private JButton chooseCategoryButton;
       private JButton beginStudyingButton;
      private JButton startQuizButton;
      private JButton playGameButton;
     private JComboBox<String> availableLanguagesDropdown;
      private JComboBox<String> availableCategoriesDropdown;
     private JComboBox<String> difficultyLevelsDropdown;
     private JButton  confirmLanguageSelectionButton;
      private JButton confirmCategorySelectionButton;
      private JLabel userCoinsDisplayLabel;
      private JPanel flashcardDisplayPanel;
      private JLabel currentWordLabel;
       private JButton moveToNextCardButton;
      private JButton moveToPreviousCardButton;
    private JButton markWordAsLearnedButton;
      private JButton flipCardButton;
    private JButton returnToHomeFromStudyButton;
    private JLabel currentQuestionLabel;
    private JButton[]  multipleChoiceButtons;
     private JButton proceedToNextQuestionButton;
     private JButton returnToHomeFromQuizButton;
      private JLabel quizProgressIndicatorLabel;
    private JLabel answerFeedbackLabel;
    private JLabel finalScoreLabel;
    private  JLabel coinsEarnedFromQuizLabel;
    private   JButton returnToHomeFromResultsButton;
       private JPanel imageButtonsContainerPanel;
     private JPanel wordButtonsContainerPanel;
    private JButton[] clickableImageButtons;
     private JButton[] clickableWordButtons;
    private JLabel gameInstructionsLabel;
    private JLabel currentGameScoreLabel;
    private  JLabel gameStatusMessageLabel;
    private JButton returnToHomeFromGameButton;
    private JLabel gameCompletionMessageLabel;
    private JLabel coinsEarnedFromGameLabel;
    private JButton returnToHomeFromGameCompletionButton;
    private JButton   returnToHomeFromLanguageSelectionButton;
    private JButton returnToHomeFromCategorySelectionButton;
    private   String  currentlySelectedLanguage = "";
    private String currentlySelectedCategory = "";
      private String currentlySelectedDifficultyLevel = "";
    private List<String[]> loadedFlashcardPairs = new ArrayList<>();
    private Set<String> wordsMarkedAsLearned = new HashSet<>();
    private int  currentFlashcardIndex = 0;
    private boolean isCurrentlyShowingTranslation = false;
     private   int userTotalCoins = 0;
    private List<QuizQuestionData> currentQuizQuestions = new ArrayList<>();
      private int currentQuestionIndex = 0;
    private int numberOfCorrectAnswers = 0;
    private boolean hasUserSelectedAnswer = false;
    private List<ImageAndWordPair> gameImageWordPairs = new ArrayList<>();
    private int indexOfSelectedImage = -1;
    private int indexOfSelectedWord = -1;
      private boolean[]  imageButtonsAlreadyMatched;
    private boolean [] wordButtonsAlreadyMatched;
    private int currentGameScore = 0;
    private int totalPossibleMatches = 0;
    private boolean isGameCurrentlyInProgress = false;
    private final  String[]  supported_languages = {"Spanish", "French", "German", "Italian", "Japanese", "Chinese", "Russian"};
    private final String[] available_categories = {"Food", "Travel", "Phrases"};
    private final String[] difficulty_levels = {"Level 1", "Level 2", "Level 3", "Level 4", "Level 5"};
      private final  String learned_words_file = "learned_words.txt";
    private final String coins_file = "coins.txt";
    private final String flashcard_data_directory= "data";
    private final String quiz_data_directory = "quizzes";
    private final  String game_images_directory = "images";
    private final String game_data_directory = "images_data";
    private Dimension initialWindowSize;
    private Dimension standardButtonSize;
     private float currentScalingFactor = 1.0f;

     private static class QuizQuestionData { // inner class 1
        String englishWordToTranslate;
        String correctTranslation;
        String[] allAnswerOptions;
           QuizQuestionData(String englishWord, String correctAnswer, String[] options) {
             this.englishWordToTranslate = englishWord;
             this.correctTranslation = correctAnswer;
             this.allAnswerOptions = options;
        }
    }

    private static class ImageAndWordPair { // inner class 2
         String  englishWord;
          String translatedWord;
        String imageFileName;
        ImageIcon scaledImageIcon;
         ImageAndWordPair(String english, String translation, String filename) {
            this.englishWord = english;
            this.translatedWord = translation;
            this.imageFileName = filename;
        }
    }


    public LanguageLearningApp() { // Constructor
        setupMainApplicationWindow(); //make the window
        initializeAllUserInterfacePanels();//make the screens
        loadUserProgressFromFiles(); //loads saved data from files(how many coins or mark as learned words)
        displayApplicationWindow();
    }
    private void setupMainApplicationWindow() {
        applicationWindow = new JFrame("Language Quest");
        applicationWindow.setSize(800, 600);
        initialWindowSize = new Dimension(800, 600);
        standardButtonSize = new Dimension(200, 40);
        applicationWindow.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        applicationWindow.setLayout(new CardLayout());
        applicationWindow.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                handleWindowResizing();
            }
        });
    }
    private void  initializeAllUserInterfacePanels() {
        createHomeScreenPanel();
        createLanguageSelectionPanel();
        createCategorySelectionPanel();
        createFlashcardStudyPanel();
        createQuizTestPanel();
        createQuizResultsPanel();
        createImageMatchingGamePanel();
        createGameCompletionPanel();

        applicationWindow. add(homeScreenPanel, "home");
        applicationWindow.add(languageSelectionPanel, "language");
        applicationWindow.add(categorySelectionPanel, "category");
        applicationWindow.add(flashcardStudyPanel, "study");
        applicationWindow.add(quizTestPanel, "quiz");
        applicationWindow.add(quizResultsPanel, "results");
        applicationWindow.add(imageMatchingGamePanel, "game");
        applicationWindow.add(gameCompletionPanel, "gameComplete");
    }

    private void  loadUserProgressFromFiles() {
         loadPreviouslyLearnedWords();
        loadUserCoinsFromFile();
    }

    private void displayApplicationWindow() {
        CardLayout cardLayoutManager = (CardLayout) applicationWindow.getContentPane().getLayout();
        cardLayoutManager.show(applicationWindow.getContentPane(), "home");
        applicationWindow.setLocationRelativeTo(null);
        applicationWindow.setVisible(true);
    }


    private void handleWindowResizing() {
        int newWindowWidth = applicationWindow.getWidth();
        int newWindowHeight = applicationWindow.getHeight();
        float   widthScalingRatio = (float) newWindowWidth / initialWindowSize.width;
        float heightScalingRatio = (float) newWindowHeight / initialWindowSize.height;
        currentScalingFactor =   Math.min(widthScalingRatio, heightScalingRatio);
        updateAllComponentSizes();
    }

    private void updateAllComponentSizes() {
        int scaledButtonWidth = (int) (standardButtonSize.width * currentScalingFactor);
        int scaledButtonHeight = (int) (standardButtonSize.height * currentScalingFactor);
        Dimension newButtonSize = new Dimension(scaledButtonWidth, scaledButtonHeight);
        chooseLanguageButton.setPreferredSize(newButtonSize);
        chooseCategoryButton.setPreferredSize(newButtonSize);
        beginStudyingButton.setPreferredSize(newButtonSize);
        startQuizButton.setPreferredSize(newButtonSize);
        playGameButton.setPreferredSize(newButtonSize);
        if  (availableLanguagesDropdown != null) {
            int scaledDropdownWidth = (int) (200 * currentScalingFactor);
            int scaledDropdownHeight = (int) (30 * currentScalingFactor);
            Dimension newDropdownSize = new  Dimension(scaledDropdownWidth, scaledDropdownHeight);
            availableLanguagesDropdown.setPreferredSize(newDropdownSize);
            availableCategoriesDropdown.setPreferredSize(newDropdownSize);
            difficultyLevelsDropdown.setPreferredSize(newDropdownSize);
            int scaledSelectionButtonWidth = (int) (100 * currentScalingFactor);
            int scaledSelectionButtonHeight = (int) (30 * currentScalingFactor);
            Dimension newSelectionButtonSize = new Dimension(scaledSelectionButtonWidth, scaledSelectionButtonHeight);
            confirmLanguageSelectionButton. setPreferredSize(newSelectionButtonSize);
            confirmCategorySelectionButton.setPreferredSize(newSelectionButtonSize);
            if (returnToHomeFromLanguageSelectionButton != null) {
                returnToHomeFromLanguageSelectionButton.setPreferredSize(newSelectionButtonSize);
            }
            if (returnToHomeFromCategorySelectionButton != null) {
                returnToHomeFromCategorySelectionButton.setPreferredSize(newSelectionButtonSize);
            }
        }
        float baseFontSize = 14 * currentScalingFactor;
        updateFontsInContainer (homeScreenPanel, baseFontSize);
        updateFontsInContainer (languageSelectionPanel, baseFontSize);
        updateFontsInContainer(categorySelectionPanel, baseFontSize);
        updateFontsInContainer(flashcardStudyPanel, baseFontSize);
        updateFontsInContainer (quizTestPanel, baseFontSize);
        updateFontsInContainer(quizResultsPanel,baseFontSize);
        updateFontsInContainer(imageMatchingGamePanel, baseFontSize);
          updateFontsInContainer(gameCompletionPanel,  baseFontSize);
        if (flashcardDisplayPanel != null)
        {
            int scaledCardWidth = (int) (400 * currentScalingFactor);
            int scaledCardHeight = (int)  (250 * currentScalingFactor);
              flashcardDisplayPanel.setPreferredSize (new Dimension(scaledCardWidth, scaledCardHeight));
        }
        applicationWindow.revalidate();
    }
    private void updateFontsInContainer(Container container, float baseFontSize)
    {
        for (Component component : container.getComponents()) {
            if   (component instanceof JLabel) {
                JLabel label = (JLabel) component;
                Font currentFont = label.getFont();
                float   fontSizeRatio = (float) currentFont.getSize() / 14.0f;
                float newFontSize = baseFontSize * fontSizeRatio;
                Font   updatedFont = currentFont.deriveFont(newFontSize);
                label.setFont(updatedFont);
            } else if  (component instanceof JButton) {
                  JButton button = (JButton) component;
                Font currentFont = button.getFont();
                  float newFontSize = baseFontSize;
                Font updatedFont = currentFont.deriveFont(newFontSize);
                button.setFont(updatedFont);
            } else if (component instanceof JComboBox) { // Added JComboBox to font update
                JComboBox<?> comboBox = (JComboBox<?>) component;
                  Font currentFont = comboBox.getFont();
                float newFontSize = baseFontSize; // Use baseFontSize for dropdowns
                  Font updatedFont = currentFont.deriveFont(newFontSize);
                comboBox.setFont(updatedFont);
            }     else if (component instanceof Container) {
                updateFontsInContainer((Container) component, baseFontSize);
            }
        }
    }
    private void createHomeScreenPanel() {
        homeScreenPanel = new JPanel();
        homeScreenPanel.setLayout(new GridBagLayout());
        homeScreenPanel.setBackground(new Color(240, 248, 255));
        JPanel titleAndCoinsPanel = new JPanel(new BorderLayout());
        titleAndCoinsPanel.setBackground(new Color(240, 248, 255));
        JLabel applicationTitleLabel = new JLabel("Language Quest", SwingConstants.CENTER);
        applicationTitleLabel.setFont (new Font("Arial", Font.BOLD, 28));
        userCoinsDisplayLabel = new JLabel ("Coins: 0", SwingConstants.RIGHT);
        userCoinsDisplayLabel.setFont(new Font("Arial", Font.BOLD, 16));
        userCoinsDisplayLabel.setForeground(new Color(255, 165, 0)); // Orange color for coins
        titleAndCoinsPanel.add (applicationTitleLabel, BorderLayout.CENTER);
        titleAndCoinsPanel.add(userCoinsDisplayLabel, BorderLayout.EAST);
        chooseLanguageButton =  new JButton("Select Language");
        chooseCategoryButton = new JButton("Select Category");
        beginStudyingButton = new JButton("Start Learning");
        startQuizButton = new JButton("Take Quiz");
        playGameButton = new JButton("Play Mini Game");
        chooseLanguageButton. setPreferredSize(new Dimension(200, 40));
        chooseCategoryButton.setPreferredSize(new Dimension(200, 40));
        beginStudyingButton.setPreferredSize(new Dimension(200, 40));
        startQuizButton.setPreferredSize(new Dimension(200, 40));
        playGameButton.setPreferredSize(new Dimension(200, 40));
         chooseCategoryButton.setEnabled(false);
        beginStudyingButton.setEnabled(false);
        startQuizButton.setEnabled(false);
        playGameButton.setEnabled(false);
        setupHomeScreenButtonHandlers();
        GridBagConstraints layoutConstraints = new GridBagConstraints();
        layoutConstraints.gridwidth = GridBagConstraints.REMAINDER;
        layoutConstraints.fill = GridBagConstraints.HORIZONTAL;
        layoutConstraints.insets = new Insets(10, 10, 10, 10);
        homeScreenPanel.add(titleAndCoinsPanel, layoutConstraints);
        layoutConstraints.insets = new Insets(5, 50, 5, 50);
        homeScreenPanel.add(chooseLanguageButton, layoutConstraints);
        homeScreenPanel.add(chooseCategoryButton, layoutConstraints);
        homeScreenPanel.add(beginStudyingButton, layoutConstraints);
        homeScreenPanel.add(startQuizButton, layoutConstraints);
        homeScreenPanel.add (playGameButton, layoutConstraints);
         createUserSelectionStatusPanel(layoutConstraints);
    }
    private void setupHomeScreenButtonHandlers() {
        chooseLanguageButton.addActionListener(e -> navigateToLanguageSelection());
        chooseCategoryButton.addActionListener(e -> navigateToCategorySelection());
        beginStudyingButton.addActionListener(e -> startFlashcardStudySession());
        startQuizButton.addActionListener(e -> startQuizSession());
        playGameButton.addActionListener(e -> startImageMatchingGame());
    }

    private void createUserSelectionStatusPanel(GridBagConstraints layoutConstraints) {
        JPanel userStatusPanel = new JPanel();
        userStatusPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        userStatusPanel.setBackground(new Color(240, 248, 255));
        JLabel languageStatusDisplay = new JLabel("Language: None");
        JLabel categoryStatusDisplay = new JLabel("Category: None");
        JLabel levelStatusDisplay = new JLabel("Level: None");
        userStatusPanel.add(languageStatusDisplay);
        userStatusPanel.add(new JLabel(" | "));
        userStatusPanel.add(categoryStatusDisplay);
        userStatusPanel.add(new JLabel(" | "));
        userStatusPanel.add(levelStatusDisplay);
        layoutConstraints.insets = new Insets(20, 10, 10, 10);
        homeScreenPanel.add(userStatusPanel, layoutConstraints);
        homeScreenPanel.addComponentListener(new ComponentAdapter() { //for e.g. this language category and level is selectd ei info gula updated hoy homescreen e ashle
            @Override
            public void componentShown(ComponentEvent e) {
                updateHomeScreenStatus(languageStatusDisplay, categoryStatusDisplay, levelStatusDisplay);
            }
        });
    }
    private void updateHomeScreenStatus(JLabel languageStatus, JLabel categoryStatus, JLabel levelStatus) {
        languageStatus.setText("Language: " + (currentlySelectedLanguage.isEmpty() ? "None" : currentlySelectedLanguage));
        categoryStatus.setText("Category: " + (currentlySelectedCategory.isEmpty() ? "None" : currentlySelectedCategory));
        levelStatus.setText("Level: " + (currentlySelectedDifficultyLevel.isEmpty() ? "None" : currentlySelectedDifficultyLevel));
        boolean hasSelectedLanguage = !currentlySelectedLanguage.isEmpty();
        boolean hasSelectedCategory = !currentlySelectedCategory.isEmpty();
        boolean hasSelectedLevel = !currentlySelectedDifficultyLevel.isEmpty();
        chooseCategoryButton.setEnabled(hasSelectedLanguage);
        beginStudyingButton.setEnabled(hasSelectedLanguage && hasSelectedCategory && hasSelectedLevel);
        startQuizButton.setEnabled(hasSelectedLanguage && hasSelectedCategory && hasSelectedLevel);
        // The matching game needs pictures, so it is only available for Food and Travel
        boolean gameSupported = !currentlySelectedCategory.equals("Phrases");
        playGameButton.setEnabled(hasSelectedLanguage && hasSelectedCategory && hasSelectedLevel && gameSupported);
        playGameButton.setToolTipText(gameSupported ? null : "The matching game is not available for Phrases");
        userCoinsDisplayLabel.setText("Coins: " + userTotalCoins);
    }

    private void navigateToLanguageSelection() {
        CardLayout cardManager = (CardLayout) applicationWindow.getContentPane().getLayout();
        cardManager.show(applicationWindow.getContentPane(), "language");
    }
    private void navigateToCategorySelection() {
        CardLayout cardManager = (CardLayout) applicationWindow.getContentPane().getLayout();
        cardManager.show(applicationWindow.getContentPane(), "category");
    }
    private void startFlashcardStudySession() {
        if  (loadFlashcardsFromFile()) {
            currentFlashcardIndex = 0;
            isCurrentlyShowingTranslation = false;
            updateFlashcardDisplay();
            CardLayout cardManager = (CardLayout) applicationWindow.getContentPane().getLayout();
            cardManager.show(applicationWindow.getContentPane(), "study");
        }
    }
    private void startQuizSession() {
        if (loadQuizQuestionsFromFile()) {
            currentQuestionIndex = 0;
            numberOfCorrectAnswers = 0;
            hasUserSelectedAnswer = false;
            updateQuizQuestionDisplay();
            CardLayout cardManager = (CardLayout) applicationWindow.getContentPane().getLayout();
            cardManager.show(applicationWindow.getContentPane(), "quiz");
        }
    }
    private void startImageMatchingGame() {
        if (loadGameDataFromFile()) {
            initializeImageMatchingGame();
            CardLayout cardManager = (CardLayout) applicationWindow.getContentPane().getLayout();
            cardManager.show(applicationWindow.getContentPane(), "game");
        }
    }

    private void createLanguageSelectionPanel() {
        languageSelectionPanel = new JPanel();
        languageSelectionPanel.setLayout(new GridBagLayout());
        languageSelectionPanel.setBackground(new Color(240, 248, 255));
        JLabel selectionTitleLabel = new JLabel("Select a Language");
        selectionTitleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        availableLanguagesDropdown = new JComboBox<>(supported_languages);
        availableLanguagesDropdown.setPreferredSize(new Dimension(200, 30));
        availableLanguagesDropdown.setFont(new Font("Arial", Font.PLAIN, 16));
        confirmLanguageSelectionButton = new JButton("Confirm");
        returnToHomeFromLanguageSelectionButton = new JButton("Back");
        confirmLanguageSelectionButton.setPreferredSize(new Dimension(100, 30));
        returnToHomeFromLanguageSelectionButton.setPreferredSize(new Dimension(100, 30)); // Made consistent with confirm button
        confirmLanguageSelectionButton.addActionListener(e -> {
            currentlySelectedLanguage = (String) availableLanguagesDropdown.getSelectedItem();
            currentlySelectedCategory = ""; // Reset dependent selections
            currentlySelectedDifficultyLevel = "";
            navigateToHomeScreen();
        });

        returnToHomeFromLanguageSelectionButton.addActionListener(e -> navigateToHomeScreen());
        GridBagConstraints layoutConstraints = new GridBagConstraints();
        layoutConstraints.gridwidth = GridBagConstraints.REMAINDER;
        layoutConstraints.fill = GridBagConstraints.HORIZONTAL;
        layoutConstraints.insets = new Insets(10, 10, 10, 10);
        languageSelectionPanel.add(selectionTitleLabel, layoutConstraints);
        layoutConstraints.insets = new Insets(5, 50, 5, 50);
        languageSelectionPanel.add(availableLanguagesDropdown, layoutConstraints);
        JPanel buttonContainer = new JPanel();
        buttonContainer.setLayout(new FlowLayout(FlowLayout.CENTER));
        buttonContainer.setBackground(new Color(240, 248, 255));
        buttonContainer.add(confirmLanguageSelectionButton);
        buttonContainer.add(returnToHomeFromLanguageSelectionButton); // Use class member

        languageSelectionPanel.add(buttonContainer, layoutConstraints);
    }

    private void createCategorySelectionPanel() {
        categorySelectionPanel = new JPanel();
        categorySelectionPanel.setLayout(new GridBagLayout());
        categorySelectionPanel.setBackground(new Color(240, 248, 255));
        JLabel selectionTitleLabel = new JLabel("Select Category and Level");
        selectionTitleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        availableCategoriesDropdown = new JComboBox<>(available_categories);
        difficultyLevelsDropdown = new JComboBox<>(difficulty_levels);
        availableCategoriesDropdown.setPreferredSize(new Dimension(200, 30));
        difficultyLevelsDropdown.setPreferredSize(new Dimension(200, 30));
        availableCategoriesDropdown.setFont(new Font("Arial", Font.PLAIN, 16));
        difficultyLevelsDropdown.setFont(new Font("Arial", Font.PLAIN, 16));
        confirmCategorySelectionButton = new JButton("Confirm");
        returnToHomeFromCategorySelectionButton = new JButton("Back");
        confirmCategorySelectionButton.setPreferredSize(new Dimension(100, 30));
        returnToHomeFromCategorySelectionButton.setPreferredSize(new Dimension(100, 30)); // Made consistent with confirm button
        confirmCategorySelectionButton.addActionListener(e -> {
            currentlySelectedCategory = (String) availableCategoriesDropdown.getSelectedItem();
            currentlySelectedDifficultyLevel = (String) difficultyLevelsDropdown.getSelectedItem();
            navigateToHomeScreen();
        });
        returnToHomeFromCategorySelectionButton.addActionListener(e -> navigateToHomeScreen());

        GridBagConstraints layoutConstraints = new GridBagConstraints();
        layoutConstraints.gridwidth = GridBagConstraints.REMAINDER;
        layoutConstraints.fill = GridBagConstraints.HORIZONTAL;
        layoutConstraints.insets = new Insets(10, 10, 10, 10);
        categorySelectionPanel.add(selectionTitleLabel, layoutConstraints);
        layoutConstraints.insets = new Insets(5, 50, 5, 50);
        JLabel categoryInstructionLabel = new JLabel("Category:");
        categorySelectionPanel.add(categoryInstructionLabel, layoutConstraints);
        categorySelectionPanel.add(availableCategoriesDropdown, layoutConstraints);
        JLabel levelInstructionLabel = new JLabel("Level:");
        categorySelectionPanel.add(levelInstructionLabel, layoutConstraints);
        categorySelectionPanel.add(difficultyLevelsDropdown, layoutConstraints);
        JPanel buttonContainer = new JPanel();
        buttonContainer.setLayout(new FlowLayout(FlowLayout.CENTER));
        buttonContainer.setBackground(new Color(240, 248, 255));
        buttonContainer.add(confirmCategorySelectionButton);
        buttonContainer.add(returnToHomeFromCategorySelectionButton); // Use class member
        categorySelectionPanel.add(buttonContainer, layoutConstraints);
    }

    private void navigateToHomeScreen() {
        CardLayout cardManager = (CardLayout) applicationWindow.getContentPane().getLayout();
        cardManager.show(applicationWindow.getContentPane(), "home");
    }

    private void createFlashcardStudyPanel() {
        flashcardStudyPanel = new JPanel();
        flashcardStudyPanel.setLayout(new BorderLayout());
        flashcardStudyPanel.setBackground(new Color(240, 248, 255));
        JPanel topSectionPanel = new JPanel();
        topSectionPanel.setLayout(new BorderLayout());
        topSectionPanel.setBackground(new Color(240, 248, 255));
        JLabel studyTitleLabel = new JLabel("Flashcards", SwingConstants.CENTER);
        studyTitleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        returnToHomeFromStudyButton = new JButton("Back to Main Menu");
        returnToHomeFromStudyButton.addActionListener(e -> navigateToHomeScreen());
        topSectionPanel.add(studyTitleLabel, BorderLayout.CENTER);
        topSectionPanel.add(returnToHomeFromStudyButton, BorderLayout.WEST);
        createFlashcardDisplayArea();
        createFlashcardNavigationControls();
        JPanel statusDisplayPanel = new JPanel();
        statusDisplayPanel.setBackground(new Color(240, 248, 255));
        JLabel cardPositionLabel = new JLabel("Card 0/0");
        cardPositionLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        statusDisplayPanel.add(cardPositionLabel);
        flashcardStudyPanel.add(topSectionPanel, BorderLayout.NORTH);
        JPanel centerContainer = new JPanel();
        centerContainer.setLayout(new GridBagLayout());
        centerContainer.setBackground(new Color(240, 248, 255));
        centerContainer.add(flashcardDisplayPanel);
        flashcardStudyPanel.add(centerContainer, BorderLayout.CENTER);
        JPanel bottomContainer = new JPanel(new BorderLayout());
        bottomContainer.setBackground(new Color(240, 248, 255));
        bottomContainer.add(createFlashcardNavigationControls(), BorderLayout.CENTER);
        bottomContainer.add(statusDisplayPanel, BorderLayout.SOUTH);
        flashcardStudyPanel.add(bottomContainer, BorderLayout.SOUTH);
        flashcardStudyPanel.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                updateFlashcardDisplay();
                if (!loadedFlashcardPairs.isEmpty()) {
                    cardPositionLabel.setText("Card " + (currentFlashcardIndex + 1) + "/" + loadedFlashcardPairs.size());
                }
            }
        });
    }
    private void createFlashcardDisplayArea() {
        flashcardDisplayPanel = new JPanel();
        flashcardDisplayPanel.setLayout(new BorderLayout());
        flashcardDisplayPanel.setBackground(new Color(200, 200, 200));
        flashcardDisplayPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 2),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        flashcardDisplayPanel.setPreferredSize(new Dimension(400, 250));
        currentWordLabel = new JLabel("", SwingConstants.CENTER);
         currentWordLabel.setFont(new Font("Arial", Font.BOLD, 22));
        currentWordLabel.setForeground(new Color(50, 50, 50));
        flashcardDisplayPanel.add(currentWordLabel, BorderLayout.CENTER);
        flashcardDisplayPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                performCardFlipAnimation();
            }
        });
    }
    private JPanel createFlashcardNavigationControls() {
        JPanel navigationControlsPanel = new JPanel();
        navigationControlsPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        navigationControlsPanel.setBackground(new Color(240, 248, 255));
        moveToPreviousCardButton = new JButton("Previous");
        flipCardButton = new JButton("Flip");
        moveToNextCardButton = new JButton("Next");
        markWordAsLearnedButton = new JButton("Mark as Learned");
        moveToPreviousCardButton.setPreferredSize(new Dimension(100, 30));
        flipCardButton.setPreferredSize(new Dimension(100, 30));
        moveToNextCardButton.setPreferredSize(new Dimension(100, 30));
        markWordAsLearnedButton.setPreferredSize(new Dimension(140, 30));
        moveToPreviousCardButton.addActionListener(e -> navigateToPreviousCard());
        flipCardButton.addActionListener(e -> performCardFlipAnimation());
        moveToNextCardButton.addActionListener(e -> navigateToNextCard());
        markWordAsLearnedButton.addActionListener(e -> markCurrentWordAsLearned());
        navigationControlsPanel.add(moveToPreviousCardButton);
        navigationControlsPanel.add(flipCardButton);
        navigationControlsPanel.add(moveToNextCardButton);
        navigationControlsPanel.add(markWordAsLearnedButton);

        return navigationControlsPanel;
    }
    private void navigateToPreviousCard() {
        if (currentFlashcardIndex > 0) {
            currentFlashcardIndex--;
            isCurrentlyShowingTranslation = false;
            updateFlashcardDisplay();
        }
    }

    private void navigateToNextCard() {
        if (currentFlashcardIndex < loadedFlashcardPairs.size() - 1) {
            currentFlashcardIndex++;
            isCurrentlyShowingTranslation = false;
            updateFlashcardDisplay();
        }
    }

    private void markCurrentWordAsLearned() {
        if (!loadedFlashcardPairs.isEmpty()) {
            String wordToMark = loadedFlashcardPairs.get(currentFlashcardIndex)[0];
            wordsMarkedAsLearned.add(wordToMark);
            saveLearnedWordsToFile();
            markWordAsLearnedButton.setText("Word Learned ✓");
            markWordAsLearnedButton.setEnabled(false);
        }
    }

    private void updateFlashcardDisplay() {
        if (loadedFlashcardPairs.isEmpty()) {
            currentWordLabel.setText("No flashcards available");
            moveToPreviousCardButton.setEnabled(false);
            moveToNextCardButton.setEnabled(false);
            flipCardButton.setEnabled(false);
            markWordAsLearnedButton.setEnabled(false);
            return;
        }
        String[] currentFlashcard = loadedFlashcardPairs.get(currentFlashcardIndex);
        if (isCurrentlyShowingTranslation) {
            currentWordLabel.setText(currentFlashcard[1]);
        } else {
            currentWordLabel.setText(currentFlashcard[0]);
        }
        moveToPreviousCardButton.setEnabled(currentFlashcardIndex > 0);
        moveToNextCardButton.setEnabled(currentFlashcardIndex < loadedFlashcardPairs.size() - 1);
        flipCardButton.setEnabled(true);
        if (wordsMarkedAsLearned.contains(currentFlashcard[0])) {
            markWordAsLearnedButton.setText("Word Learned ✓");
            markWordAsLearnedButton.setEnabled(false);
        } else {
            markWordAsLearnedButton.setText("Mark as Learned");
            markWordAsLearnedButton.setEnabled(true);
        }
    }
    private void performCardFlipAnimation() {
        playCardFlipSoundEffect();
        moveToPreviousCardButton.setEnabled(false);
        moveToNextCardButton.setEnabled(false);
        flipCardButton.setEnabled(false);
        markWordAsLearnedButton.setEnabled(false);
        Timer animationTimer = new Timer(15, new ActionListener() {
            private int totalAnimationSteps = 14;
            private int currentAnimationStep = 0;

            @Override
            public void actionPerformed(ActionEvent e) {
                currentAnimationStep++;
                if (currentAnimationStep <= totalAnimationSteps / 2) {
                    int currentWidth = (int) (400 * currentScalingFactor) - (currentAnimationStep * (int) (37 * currentScalingFactor));
                    flashcardDisplayPanel.setPreferredSize(new Dimension(currentWidth, (int) (250 * currentScalingFactor))); // Use new height
                    float alphaValue = 1.0f - (currentAnimationStep / (float) (totalAnimationSteps / 2));
                    currentWordLabel.setForeground(new Color(
                            currentWordLabel.getForeground().getRed(),
                            currentWordLabel.getForeground().getGreen(),
                            currentWordLabel.getForeground().getBlue(),
                            (int) (alphaValue * 255)
                    ));
                    flashcardDisplayPanel.revalidate();
                } else if (currentAnimationStep == (totalAnimationSteps / 2) + 1) {
                    isCurrentlyShowingTranslation = !isCurrentlyShowingTranslation;
                    updateFlashcardDisplay();
                    currentWordLabel.setForeground(new Color(
                            currentWordLabel.getForeground().getRed(),
                            currentWordLabel.getForeground().getGreen(),
                            currentWordLabel.getForeground().getBlue(),
                            0
                    ));
                } else {
                    int currentWidth = (int) (140 * currentScalingFactor) + ((currentAnimationStep - (totalAnimationSteps / 2)) * (int) (37 * currentScalingFactor));
                    flashcardDisplayPanel.setPreferredSize(new Dimension(currentWidth, (int) (250 * currentScalingFactor))); // Use new height
                    float alphaValue = (currentAnimationStep - totalAnimationSteps / 2) / (float) (totalAnimationSteps / 2);
                    currentWordLabel.setForeground(new Color(
                            currentWordLabel.getForeground().getRed(),
                            currentWordLabel.getForeground().getGreen(),
                            currentWordLabel.getForeground().getBlue(),
                            (int) (alphaValue * 255)
                    ));
                    flashcardDisplayPanel.revalidate();
                }
                if (currentAnimationStep >= totalAnimationSteps) {
                    flashcardDisplayPanel.setPreferredSize(new Dimension((int) (400 * currentScalingFactor), (int) (250 * currentScalingFactor)));
                    currentWordLabel.setForeground(new Color(50, 50, 50, 255));
                    flashcardDisplayPanel.revalidate();
                    moveToPreviousCardButton.setEnabled(currentFlashcardIndex > 0);
                    moveToNextCardButton.setEnabled(currentFlashcardIndex < loadedFlashcardPairs.size() - 1);
                    flipCardButton.setEnabled(true);
                    if (!loadedFlashcardPairs.isEmpty()) {
                        String[] currentCard = loadedFlashcardPairs.get(currentFlashcardIndex);
                        if (wordsMarkedAsLearned.contains(currentCard[0])) {
                            markWordAsLearnedButton.setText("Word Learned ✓");
                            markWordAsLearnedButton.setEnabled(false);
                        } else {
                            markWordAsLearnedButton.setText("Mark as Learned");
                            markWordAsLearnedButton.setEnabled(true);
                        }
                    }
                    ((Timer) e.getSource()).stop();
                }
            }
        });
        animationTimer.start();
    }
    private void createQuizTestPanel() {
        quizTestPanel = new JPanel();
        quizTestPanel.setLayout(new BorderLayout());
        quizTestPanel.setBackground(new Color(240, 248, 255));
        JPanel topSectionPanel = new JPanel(new BorderLayout());
        topSectionPanel.setBackground(new Color(240, 248, 255));
        JLabel quizTitleLabel = new JLabel("Quiz", SwingConstants.CENTER);
        quizTitleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        returnToHomeFromQuizButton = new JButton("Back to Main Menu");
        returnToHomeFromQuizButton.addActionListener(e -> navigateToHomeScreen());
        quizProgressIndicatorLabel = new JLabel("Question 1/10", SwingConstants.RIGHT);
        quizProgressIndicatorLabel.setFont(new Font("Arial", Font.BOLD, 14));
        topSectionPanel.add(returnToHomeFromQuizButton, BorderLayout.WEST);
        topSectionPanel.add(quizTitleLabel, BorderLayout.CENTER);
        topSectionPanel.add(quizProgressIndicatorLabel, BorderLayout.EAST);
        JPanel questionAndAnswersPanel = new JPanel();
        questionAndAnswersPanel.setLayout(new GridBagLayout());
        questionAndAnswersPanel.setBackground(new Color(240, 248, 255));
        currentQuestionLabel = new JLabel("", SwingConstants.CENTER);
        currentQuestionLabel.setFont(new Font("Arial", Font.BOLD, 18));
        currentQuestionLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        multipleChoiceButtons = new JButton[4];
        for (int i = 0; i < 4; i++) {
            multipleChoiceButtons[i] = new JButton("");
            multipleChoiceButtons[i].setPreferredSize(new Dimension(300, 40));
            multipleChoiceButtons[i].setFont(new Font("Arial", Font.PLAIN, 14));
            final int buttonIndex = i;
            multipleChoiceButtons[i].addActionListener(e -> handleAnswerSelection(buttonIndex));
        }
        GridBagConstraints layoutConstraints = new GridBagConstraints();
        layoutConstraints.gridwidth = GridBagConstraints.REMAINDER;
        layoutConstraints.fill = GridBagConstraints.HORIZONTAL;
        layoutConstraints.insets = new Insets(10, 50, 10, 50);
        questionAndAnswersPanel.add(currentQuestionLabel, layoutConstraints);
        for (JButton answerButton : multipleChoiceButtons) {
            questionAndAnswersPanel.add(answerButton, layoutConstraints);
        }
        JPanel feedbackAndNavigationPanel = new JPanel(new BorderLayout());
        feedbackAndNavigationPanel.setBackground(new Color(240, 248, 255));
        answerFeedbackLabel = new JLabel("", SwingConstants.CENTER);
        answerFeedbackLabel.setFont(new Font("Arial", Font.BOLD, 16));
        answerFeedbackLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        proceedToNextQuestionButton = new JButton("Next Question");
        proceedToNextQuestionButton.setEnabled(false);
        proceedToNextQuestionButton.addActionListener(e -> proceedToNextQuestion());
        feedbackAndNavigationPanel.add(answerFeedbackLabel, BorderLayout.CENTER);
        feedbackAndNavigationPanel.add(proceedToNextQuestionButton, BorderLayout.EAST);
        quizTestPanel.add(topSectionPanel, BorderLayout.NORTH);
        quizTestPanel.add(questionAndAnswersPanel, BorderLayout.CENTER);
        quizTestPanel.add(feedbackAndNavigationPanel, BorderLayout.SOUTH);
    }
    private void updateQuizQuestionDisplay() {
        if (currentQuizQuestions.isEmpty()) {
            currentQuestionLabel.setText("No quiz questions available");
            return;
        }
        QuizQuestionData currentQuestion = currentQuizQuestions.get(currentQuestionIndex);
        currentQuestionLabel.setText("What is the translation of: " + currentQuestion.englishWordToTranslate);
        for (int i = 0; i < multipleChoiceButtons.length; i++) {
            if (i < currentQuestion.allAnswerOptions.length) {
                multipleChoiceButtons[i].setText(currentQuestion.allAnswerOptions[i]);
                multipleChoiceButtons[i].setVisible(true);
                multipleChoiceButtons[i].setEnabled(true);
                multipleChoiceButtons[i].setBackground(null);
            } else {
                multipleChoiceButtons[i].setVisible(false);
            }
        }

        quizProgressIndicatorLabel.setText("Question " + (currentQuestionIndex + 1) + "/" + currentQuizQuestions.size());
        answerFeedbackLabel.setText("");
        proceedToNextQuestionButton.setEnabled(false);
        hasUserSelectedAnswer = false;
    }
    private void handleAnswerSelection(int selectedButtonIndex) {
        if (hasUserSelectedAnswer) return;
        hasUserSelectedAnswer = true;
        QuizQuestionData currentQuestion = currentQuizQuestions.get(currentQuestionIndex);
        String selectedAnswer = currentQuestion.allAnswerOptions[selectedButtonIndex];
        if (selectedAnswer.equals(currentQuestion.correctTranslation)) {
            numberOfCorrectAnswers++;
            answerFeedbackLabel.setText("Correct!");
            answerFeedbackLabel.setForeground(Color.GREEN);
            multipleChoiceButtons[selectedButtonIndex].setBackground(Color.GREEN);
            playCorrectAnswerSoundEffect();
        } else {  // wrong answer handling
            answerFeedbackLabel.setText("Wrong! Correct answer: " + currentQuestion.correctTranslation);
            answerFeedbackLabel.setForeground(Color.RED);
            multipleChoiceButtons[selectedButtonIndex].setBackground(Color.RED);
            playWrongAnswerSoundEffect();
            for (int i = 0; i < multipleChoiceButtons.length; i++) {
                if (multipleChoiceButtons[i].getText().equals(currentQuestion.correctTranslation)) {
                    multipleChoiceButtons[i].setBackground(Color.GREEN);
                    break;
                }
            }
        }
        for (JButton answerButton : multipleChoiceButtons) {
            answerButton.setEnabled(false);
        }

        proceedToNextQuestionButton.setEnabled(true);
    }
    private void proceedToNextQuestion() {
        if (currentQuestionIndex < currentQuizQuestions.size() - 1) {
            currentQuestionIndex++;
            updateQuizQuestionDisplay();
        } else {
            int coinsEarnedFromQuiz = numberOfCorrectAnswers * 10;
            userTotalCoins += coinsEarnedFromQuiz;
            saveUserCoinsToFile();
            finalScoreLabel.setText("You scored " + numberOfCorrectAnswers + "/" + currentQuizQuestions.size() + "!");
            coinsEarnedFromQuizLabel.setText("You earned " + coinsEarnedFromQuiz + " coins!");

            CardLayout cardManager = (CardLayout) applicationWindow.getContentPane().getLayout();
            cardManager.show(applicationWindow.getContentPane(), "results");
        }
    }
    private void createQuizResultsPanel() {
        quizResultsPanel = new JPanel();
        quizResultsPanel.setLayout(new GridBagLayout());
        quizResultsPanel.setBackground(new Color(240, 248, 255));
        JLabel resultsTitleLabel = new JLabel("Quiz Results");
        resultsTitleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        finalScoreLabel = new JLabel("You scored 0/0!");
        finalScoreLabel.setFont(new Font("Arial", Font.BOLD, 18));
        coinsEarnedFromQuizLabel = new JLabel("You earned 0 coins!");
        coinsEarnedFromQuizLabel.setFont(new Font("Arial", Font.BOLD, 16));
        coinsEarnedFromQuizLabel.setForeground(new Color(255, 165, 0));
        returnToHomeFromResultsButton = new JButton("Back to Main Menu");
        returnToHomeFromResultsButton.addActionListener(e -> navigateToHomeScreen());
        GridBagConstraints layoutConstraints = new GridBagConstraints();
        layoutConstraints.gridwidth = GridBagConstraints.REMAINDER;
        layoutConstraints.fill = GridBagConstraints.HORIZONTAL;
        layoutConstraints.insets = new Insets(20, 50, 20, 50);
        quizResultsPanel.add(resultsTitleLabel, layoutConstraints);
        quizResultsPanel.add(finalScoreLabel, layoutConstraints);
        quizResultsPanel.add(coinsEarnedFromQuizLabel, layoutConstraints);
        quizResultsPanel.add(returnToHomeFromResultsButton, layoutConstraints);
    }
    private void createImageMatchingGamePanel() {
        imageMatchingGamePanel = new JPanel();
        imageMatchingGamePanel.setLayout(new BorderLayout());
        imageMatchingGamePanel.setBackground(new Color(240, 248, 255));
        JPanel topSectionPanel = new JPanel(new BorderLayout());
        topSectionPanel.setBackground(new Color(240, 248, 255));
        JLabel gameTitleLabel = new JLabel("Image & Word Matching Game", SwingConstants.CENTER);
        gameTitleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        returnToHomeFromGameButton = new JButton("Back to Main Menu");
        returnToHomeFromGameButton.addActionListener(e -> navigateToHomeScreen());
        currentGameScoreLabel = new JLabel("Score: 0", SwingConstants.RIGHT);
        currentGameScoreLabel.setFont(new Font("Arial", Font.BOLD, 16));
        currentGameScoreLabel.setForeground(new Color(255, 165, 0));
        topSectionPanel.add(returnToHomeFromGameButton, BorderLayout.WEST);
        topSectionPanel.add(gameTitleLabel, BorderLayout.CENTER);
        topSectionPanel.add(currentGameScoreLabel, BorderLayout.EAST);
        JPanel gameContentPanel = new JPanel(new BorderLayout());
        gameContentPanel.setBackground(new Color(240, 248, 255));
        gameInstructionsLabel = new JLabel("Click an image, then click the matching word!", SwingConstants.CENTER);
        gameInstructionsLabel.setFont(new Font("Arial", Font.BOLD, 16));
        gameInstructionsLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel gamePlayAreaPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        gamePlayAreaPanel.setBackground(new Color(240, 248, 255));
        gamePlayAreaPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JPanel imagesSection = new JPanel(new BorderLayout());
        imagesSection.setBackground(new Color(240, 248, 255));
        JLabel imagesSectionTitle = new JLabel("Images", SwingConstants.CENTER);
        imagesSectionTitle.setFont(new Font("Arial", Font.BOLD, 16));
        imagesSectionTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        imageButtonsContainerPanel = new JPanel(new GridLayout(5, 1, 10, 10));
        imageButtonsContainerPanel.setBackground(new Color(240, 248, 255));
        imagesSection.add(imagesSectionTitle, BorderLayout.NORTH);
        imagesSection.add(imageButtonsContainerPanel, BorderLayout.CENTER);
        JPanel wordsSection = new JPanel(new BorderLayout());
        wordsSection.setBackground(new Color(240, 248, 255));
        JLabel wordsSectionTitle = new JLabel("Words", SwingConstants.CENTER);
        wordsSectionTitle.setFont(new Font("Arial", Font.BOLD, 16));
        wordsSectionTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        wordButtonsContainerPanel = new JPanel(new GridLayout(5, 1, 10, 10));
        wordButtonsContainerPanel.setBackground(new Color(240, 248, 255));
        wordsSection.add(wordsSectionTitle, BorderLayout.NORTH);
        wordsSection.add(wordButtonsContainerPanel, BorderLayout.CENTER);
        gamePlayAreaPanel.add(imagesSection);
        gamePlayAreaPanel.add(wordsSection);
        gameContentPanel.add(gameInstructionsLabel, BorderLayout.NORTH);
        gameContentPanel.add(gamePlayAreaPanel, BorderLayout.CENTER);
        JPanel gameStatusPanel = new JPanel();
        gameStatusPanel.setBackground(new Color(240, 248, 255));
        gameStatusMessageLabel = new JLabel("Select an image first!", SwingConstants.CENTER);
        gameStatusMessageLabel.setFont(new Font("Arial", Font.BOLD, 14));
        gameStatusMessageLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        gameStatusPanel.add(gameStatusMessageLabel);
        imageMatchingGamePanel.add(topSectionPanel, BorderLayout.NORTH);
        imageMatchingGamePanel.add(gameContentPanel, BorderLayout.CENTER);
        imageMatchingGamePanel.add(gameStatusPanel, BorderLayout.SOUTH);
    }
    private void createGameCompletionPanel() {
        gameCompletionPanel = new JPanel();
        gameCompletionPanel.setLayout(new GridBagLayout());
        gameCompletionPanel.setBackground(new Color(240, 248, 255));
        JLabel completionTitleLabel = new JLabel("Game Complete!");
        completionTitleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        gameCompletionMessageLabel = new JLabel("You matched 0/0 pairs!");
        gameCompletionMessageLabel.setFont(new Font("Arial", Font.BOLD, 18));
        coinsEarnedFromGameLabel = new JLabel("You earned 0 coins!");
        coinsEarnedFromGameLabel.setFont(new Font("Arial", Font.BOLD, 16));
        coinsEarnedFromGameLabel.setForeground(new Color(255, 165, 0));
        returnToHomeFromGameCompletionButton = new JButton("Back to Main Menu");
        returnToHomeFromGameCompletionButton.addActionListener(e -> navigateToHomeScreen());
        GridBagConstraints layoutConstraints = new GridBagConstraints();
        layoutConstraints.gridwidth = GridBagConstraints.REMAINDER;
        layoutConstraints.fill = GridBagConstraints.HORIZONTAL;
        layoutConstraints.insets = new Insets(20, 50, 20, 50);
        gameCompletionPanel.add(completionTitleLabel, layoutConstraints);
        gameCompletionPanel.add(gameCompletionMessageLabel, layoutConstraints);
        gameCompletionPanel.add(coinsEarnedFromGameLabel, layoutConstraints);
        gameCompletionPanel.add(returnToHomeFromGameCompletionButton, layoutConstraints);
    }
    private void initializeImageMatchingGame() {
        indexOfSelectedImage = -1;
        indexOfSelectedWord = -1;
        currentGameScore = 0;
        totalPossibleMatches = gameImageWordPairs.size();
        isGameCurrentlyInProgress = true;
        imageButtonsAlreadyMatched = new boolean[gameImageWordPairs.size()];
        wordButtonsAlreadyMatched = new boolean[gameImageWordPairs.size()];
        imageButtonsContainerPanel.removeAll();
        wordButtonsContainerPanel.removeAll();
        clickableImageButtons = new JButton[gameImageWordPairs.size()];
        for (int i = 0; i < gameImageWordPairs.size(); i++) {
            ImageAndWordPair currentPair = gameImageWordPairs.get(i);
            clickableImageButtons[i] = new JButton();
            clickableImageButtons[i].setPreferredSize(new Dimension(100, 100));
            clickableImageButtons[i].setMinimumSize(new Dimension(100, 100));
            clickableImageButtons[i].setMaximumSize(new Dimension(100, 100));
            if (currentPair.scaledImageIcon != null) {
                Image imageToScale = currentPair.scaledImageIcon.getImage();
                Image scaledImage = imageToScale.getScaledInstance(90, 90, Image.SCALE_SMOOTH);
                ImageIcon finalScaledIcon = new ImageIcon(scaledImage);
                clickableImageButtons[i].setIcon(finalScaledIcon);
            }

            clickableImageButtons[i].setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
            clickableImageButtons[i].setContentAreaFilled(true);
            clickableImageButtons[i].setFocusPainted(false);
            final int buttonIndex = i;
            clickableImageButtons[i].addActionListener(e -> handleImageSelection(buttonIndex));

            imageButtonsContainerPanel.add(clickableImageButtons[i]);
        }
        List<ImageAndWordPair> shuffledWordPairs = createShuffledWordList();

        clickableWordButtons = new JButton[gameImageWordPairs.size()];
        for (int i = 0; i < shuffledWordPairs.size(); i++) {
            ImageAndWordPair currentPair = shuffledWordPairs.get(i);
            clickableWordButtons[i] = new JButton(currentPair.translatedWord);
            clickableWordButtons[i].setPreferredSize(new Dimension(100, 100));
            clickableWordButtons[i].setMinimumSize(new Dimension(100, 100));
            clickableWordButtons[i].setMaximumSize(new Dimension(100, 100));
            clickableWordButtons[i].setFont(new Font("Arial", Font.BOLD, 12));
            clickableWordButtons[i].setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
            clickableWordButtons[i].setFocusPainted(false);
            final int buttonIndex = i;
            final String wordText = currentPair.translatedWord;
            clickableWordButtons[i].addActionListener(e -> handleWordSelection(buttonIndex, wordText));

              wordButtonsContainerPanel.add(clickableWordButtons[i]);
        }
        updateGameScoreDisplay();
        imageButtonsContainerPanel.revalidate();
        imageButtonsContainerPanel.repaint();
        wordButtonsContainerPanel.revalidate();
        wordButtonsContainerPanel.repaint();
    }
    private List<ImageAndWordPair> createShuffledWordList() {
        List<ImageAndWordPair> shuffledWords = new ArrayList<>(gameImageWordPairs);
        boolean isValidShuffle = false;
        int shuffleAttempts = 0;
        while (!isValidShuffle && shuffleAttempts < 100) {
            Collections.shuffle(shuffledWords);
            isValidShuffle = true;
            for (int i = 0; i < gameImageWordPairs.size(); i++) {
                if (gameImageWordPairs.get(i).translatedWord.equals(shuffledWords.get(i).translatedWord)) {
                    isValidShuffle = false;
                    break;
                }
            }
            shuffleAttempts++;
        }
        if (!isValidShuffle && gameImageWordPairs.size() > 1) {
            if (gameImageWordPairs.get(0).translatedWord.equals(shuffledWords.get(0).translatedWord)) {
                Collections.swap(shuffledWords, 0, 1);
            }
            if (gameImageWordPairs.get(1).translatedWord.equals(shuffledWords.get(1).translatedWord)) {
                Collections.swap(shuffledWords, 1, 0);
            }
        }

        return shuffledWords;
    }
    private void handleImageSelection(int selectedImageIndex) {
        if (!isGameCurrentlyInProgress || imageButtonsAlreadyMatched[selectedImageIndex]) return;
        if (indexOfSelectedImage != -1 && indexOfSelectedImage != selectedImageIndex) {
            clickableImageButtons[indexOfSelectedImage].setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
        }
        indexOfSelectedImage = selectedImageIndex;
        clickableImageButtons[selectedImageIndex].setBorder(BorderFactory.createLineBorder(Color.BLUE, 3));

        gameStatusMessageLabel.setText("Now select the matching word!");
        gameStatusMessageLabel.setForeground(Color.BLUE);
    }
    private void handleWordSelection(int selectedWordButtonIndex, String selectedWord) {
        if (!isGameCurrentlyInProgress || indexOfSelectedImage == -1) {
            gameStatusMessageLabel.setText("Select an image first!");
            gameStatusMessageLabel.setForeground(Color.RED);
            return;
        }
        ImageAndWordPair selectedImagePair = gameImageWordPairs.get(indexOfSelectedImage);

        if (selectedWord.equals(selectedImagePair.translatedWord)) {
            // Correct match found!
            handleCorrectMatch(selectedWordButtonIndex);
        } else {
            // Incorrect match
            handleIncorrectMatch();
        }

        updateGameScoreDisplay();
    }
    private void handleCorrectMatch(int wordButtonIndex) {
        currentGameScore += 3;
        userTotalCoins += 3;
        imageButtonsAlreadyMatched[indexOfSelectedImage] = true;
        wordButtonsAlreadyMatched[wordButtonIndex] = true;
        clickableImageButtons[indexOfSelectedImage].setBorder(BorderFactory.createLineBorder(Color.GREEN, 3));
        clickableImageButtons[indexOfSelectedImage].setEnabled(false);
        clickableWordButtons[wordButtonIndex].setBorder(BorderFactory.createLineBorder(Color.GREEN, 3));
        clickableWordButtons[wordButtonIndex].setEnabled(false);
        gameStatusMessageLabel.setText("Correct! +3 coins");
        gameStatusMessageLabel.setForeground(Color.GREEN);
        playCorrectAnswerSoundEffect();
        if (areAllMatchesComplete()) {
            handleGameCompletion();
        } else {
            Timer resetTimer = new Timer(1000, e -> resetSelectionForNextMatch());
            resetTimer.setRepeats(false);
            resetTimer.start();
        }
    }
    private void handleIncorrectMatch() {
        gameStatusMessageLabel.setText("Try again! That's not the correct match.");
        gameStatusMessageLabel.setForeground(Color.RED);
        playWrongAnswerSoundEffect();
        Timer resetTimer = new Timer(1500, e -> {
            if (indexOfSelectedImage != -1) {
                clickableImageButtons[indexOfSelectedImage].setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
            }
            indexOfSelectedImage = -1;
            indexOfSelectedWord = -1;
            gameStatusMessageLabel.setText("Select an image!");
            gameStatusMessageLabel.setForeground(Color.BLACK);
        });
        resetTimer.setRepeats(false);
        resetTimer.start();
    }
    private boolean areAllMatchesComplete() {
        for (boolean isMatched : imageButtonsAlreadyMatched) {
            if (!isMatched) {
                return false;
            }
        }
        return true;
    }
    private void handleGameCompletion() {
        isGameCurrentlyInProgress = false;
        saveUserCoinsToFile();
        Timer completionTimer = new Timer(1500, e -> {
            gameCompletionMessageLabel.setText("You matched " + totalPossibleMatches + "/" + totalPossibleMatches + " pairs!");
            coinsEarnedFromGameLabel.setText("You earned " + currentGameScore + " coins!");

            CardLayout cardManager = (CardLayout) applicationWindow.getContentPane().getLayout();
            cardManager.show(applicationWindow.getContentPane(), "gameComplete");
        });
        completionTimer.setRepeats(false);
        completionTimer.start();
    }

    private void resetSelectionForNextMatch() {
        indexOfSelectedImage = -1;
        indexOfSelectedWord = -1;
        gameStatusMessageLabel.setText("Select an image!");
        gameStatusMessageLabel.setForeground(Color.BLACK);
    }
    private void updateGameScoreDisplay() {
        currentGameScoreLabel.setText("Score: " + currentGameScore);
    }
    private boolean loadFlashcardsFromFile() {
        loadedFlashcardPairs.clear();
        try {
            String flashcardFileName = flashcard_data_directory + "/" + currentlySelectedLanguage.toLowerCase() + "_" +
                    currentlySelectedCategory.toLowerCase() + ".txt";
            File flashcardFile = new File(flashcardFileName);
            if (!flashcardFile.exists()) {
                JOptionPane.showMessageDialog(applicationWindow, "File not found: " + flashcardFileName);
                return false;
            }
            List<String> fileLines = Files.readAllLines(flashcardFile.toPath());
            boolean foundRequestedLevel = false;
            boolean currentlyReadingLevel = false;
            for (String currentLine : fileLines) {
                currentLine = currentLine.trim();
                // Check if this line indicates the requested difficulty level
                if (currentLine.equalsIgnoreCase(currentlySelectedDifficultyLevel)) {
                    foundRequestedLevel = true;
                    currentlyReadingLevel = true;
                    continue;
                }
                if (currentLine.matches("Level \\d+")) {
                    if (foundRequestedLevel) {
                        break;
                    }
                    currentlyReadingLevel = false;
                    continue;
                }
                if (currentlyReadingLevel && !currentLine.isEmpty()) {
                    String[] wordParts = currentLine.split("\\|"); // Format: English|Translation
                    if (wordParts.length >= 2) {
                        loadedFlashcardPairs.add(new String[]{wordParts[0].trim(), wordParts[1].trim()});
                    }
                }
            }
            if (!foundRequestedLevel) {
                JOptionPane.showMessageDialog(applicationWindow, "Level '" + currentlySelectedDifficultyLevel + "' not found in file: " + flashcardFileName);
                return false;
            }
            return !loadedFlashcardPairs.isEmpty();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(applicationWindow, "Error loading flashcards: " + e.getMessage());
            return false;
        }
    }

    private boolean loadQuizQuestionsFromFile() {
        currentQuizQuestions.clear();
        try {
            String quizFileName = quiz_data_directory + "/" + currentlySelectedLanguage.toLowerCase() + "_" +
                    currentlySelectedCategory.toLowerCase() + ".txt";
            File quizFile = new File(quizFileName);
            if (!quizFile.exists()) {
                File quizDirectory = new File(quiz_data_directory);//if file doesnt exist
                if (!quizDirectory.exists()) {
                    quizDirectory.mkdirs();
                }
                JOptionPane.showMessageDialog(applicationWindow,
                        "Quiz file not found: " + quizFileName + "\n\n");

                return false;
            }
            List<String> fileLines = Files.readAllLines(quizFile.toPath());
            boolean foundRequestedLevel = false;
            boolean currentlyReadingLevel = false;
            for (String currentLine : fileLines) {
                currentLine = currentLine.trim();
                // Check if this line indicates the requested difficulty level
                if (currentLine.equalsIgnoreCase(currentlySelectedDifficultyLevel)) {
                    foundRequestedLevel = true;
                    currentlyReadingLevel = true;
                    continue;
                }
                if (currentLine.matches("Level \\d+")) {
                    if (foundRequestedLevel && currentlyReadingLevel) {
                        break;
                    }
                    currentlyReadingLevel = false;
                    continue;
                }
                if (currentlyReadingLevel && !currentLine.isEmpty()) {
                    String[] questionParts = currentLine.split("\\|"); // Format: English|Correct|Wrong1|Wrong2|Wrong3
                    if (questionParts.length >= 5) {
                        String englishWord = questionParts[0].trim();
                        String correctAnswer = questionParts[1].trim();
                        String[] answerOptions = new String[4];
                        answerOptions[0] = correctAnswer;
                        answerOptions[1] = questionParts[2].trim();
                        answerOptions[2] = questionParts[3].trim();
                        answerOptions[3] = questionParts[4].trim();

                        Random randomGenerator = new Random(System.currentTimeMillis() + englishWord.hashCode());
                        //  Fisher-Yates algorithm
                        for (int i = answerOptions.length - 1; i > 0; i--) {
                            int randomIndex = randomGenerator.nextInt(i + 1);
                            String temporaryOption = answerOptions[i];
                            answerOptions[i] = answerOptions[randomIndex];
                            answerOptions[randomIndex] = temporaryOption;
                        }
                        currentQuizQuestions.add(new QuizQuestionData(englishWord, correctAnswer, answerOptions));
                    }
                }
            }
            if (!foundRequestedLevel) {
                JOptionPane.showMessageDialog(applicationWindow,
                        "Level '" + currentlySelectedDifficultyLevel + "' not found in quiz file: " + quizFileName + "\n\n" +
                                "Make sure your quiz file contains a line with exactly: " + currentlySelectedDifficultyLevel);
                return false;
            }
            if (currentQuizQuestions.isEmpty()) {
                JOptionPane.showMessageDialog(applicationWindow,
                        "No quiz questions found for " + currentlySelectedDifficultyLevel + " in file: " + quizFileName + "\n\n");

                return false;
            }
            return true;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(applicationWindow, "Error loading quiz questions: " + e.getMessage());
            return false;
        }
    }
    private boolean loadGameDataFromFile() {
        gameImageWordPairs.clear();
        try {
            String gameDataFileName = game_data_directory + "/" + currentlySelectedLanguage.toLowerCase() + "_" +
                    currentlySelectedCategory.toLowerCase() + ".txt";
            File gameDataFile = new File(gameDataFileName);
            if (!gameDataFile.exists()) {
                // Create the game data directory if it doesn't exist
                File gameDataDirectory = new File(game_data_directory);
                if (!gameDataDirectory.exists()) {
                    gameDataDirectory.mkdirs();
                }
                JOptionPane.showMessageDialog(applicationWindow,
                        "Game data file not found: " + gameDataFileName + "\n\n");
                return false;
            }
            List<String> fileLines = Files.readAllLines(gameDataFile.toPath());
            boolean foundRequestedLevel = false;
            boolean currentlyReadingLevel = false;
            for (String currentLine : fileLines) {
                currentLine = currentLine.trim();
                // Check if this line indicates the requested difficulty level
                if (currentLine.equalsIgnoreCase(currentlySelectedDifficultyLevel)) {
                    foundRequestedLevel = true;
                    currentlyReadingLevel = true;
                    continue;
                }
                if (currentLine.matches("Level \\d+")) {
                    if (foundRequestedLevel && currentlyReadingLevel) {
                        break;
                    }
                    currentlyReadingLevel = false;
                    continue;
                }
                if (currentlyReadingLevel && !currentLine.isEmpty()) {
                    String[] dataParts = currentLine.split(",");
                    if (dataParts.length >= 3) {
                        String englishWord = dataParts[0].trim();
                        String translatedWord = dataParts[1].trim();
                        String imageFileName = dataParts[2].trim();
                        ImageAndWordPair newPair = new ImageAndWordPair(englishWord, translatedWord, imageFileName);
                        File imageFile = new File(game_images_directory + "/" + imageFileName);
                        if (imageFile.exists()) {
                            try {
                                ImageIcon originalImageIcon = new ImageIcon(imageFile.getAbsolutePath());
                                Image originalImage = originalImageIcon.getImage();
                                int originalWidth = originalImage.getWidth(null);
                                int originalHeight = originalImage.getHeight(null);
                                int targetSize = 90; // Target size for button display
                                double scalingRatio = Math.min((double) targetSize / originalWidth, (double) targetSize / originalHeight);
                                int scaledWidth = (int) (originalWidth * scalingRatio);
                                int scaledHeight = (int) (originalHeight * scalingRatio);
                                Image scaledImage = originalImage.getScaledInstance(scaledWidth, scaledHeight, Image.SCALE_SMOOTH);
                                newPair.scaledImageIcon = new ImageIcon(scaledImage);
                                gameImageWordPairs.add(newPair);
                            } catch (Exception e) {
                                System.err.println("Error loading image: " + imageFileName + " - " + e.getMessage());
                            }
                        } else {
                            System.err.println("Image file not found: " + imageFile.getAbsolutePath());
                        }
                    }
                }
            }
            if (!foundRequestedLevel) {
                JOptionPane.showMessageDialog(applicationWindow,
                        "Level '" + currentlySelectedDifficultyLevel + "' not found in game data file: " + gameDataFileName + "\n\n" );
                return false;
            }
            if (gameImageWordPairs.isEmpty()) {
                JOptionPane.showMessageDialog(applicationWindow,
                        "No valid game data found for " + currentlySelectedDifficultyLevel + " in: " + gameDataFileName + "\n\n");

                return false;
            }
            if (gameImageWordPairs.size() > 5) {
                gameImageWordPairs = gameImageWordPairs.subList(0, 5);
            }
            return true;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(applicationWindow, "Error loading game data: " + e.getMessage());
            return false;
        }
    }

    private void loadPreviouslyLearnedWords() {
        try {
            File learnedWordsFile = new File(learned_words_file);
            if (learnedWordsFile.exists()) {
                List<String> savedWords = Files.readAllLines(learnedWordsFile.toPath());
                wordsMarkedAsLearned.addAll(savedWords);
            }
        } catch (Exception e) {
            wordsMarkedAsLearned.clear();
        }
    }

    private void saveLearnedWordsToFile() {
        try {
            Files.write(Paths.get(learned_words_file), wordsMarkedAsLearned,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (Exception e) {
            System.err.println("Error" + e.getMessage());
        }
    }


    private void loadUserCoinsFromFile() {
        try {
            File coinsFile = new File(coins_file);
            if (coinsFile.exists()) {
                String fileContent = new String(Files.readAllBytes(coinsFile.toPath())).trim();
                userTotalCoins = Integer.parseInt(fileContent);
            }
        } catch (Exception e) {
            userTotalCoins = 0;
        }
    }

    private void saveUserCoinsToFile() {
        try {
            Files.write(Paths.get(coins_file), String.valueOf(userTotalCoins).getBytes(),
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (Exception e) {
            System.err.println("Error " + e.getMessage());
        }
    }

    private void playCardFlipSoundEffect() {
        try {
            new Thread(() -> {
                try {
                    AudioFormat audioFormat = new AudioFormat(44100, 16, 1, true, false);
                    DataLine.Info audioInfo = new DataLine.Info(SourceDataLine.class, audioFormat);
                    SourceDataLine audioLine = (SourceDataLine) AudioSystem.getLine(audioInfo);
                    audioLine.open(audioFormat);
                    audioLine.start();
                    byte[] audioBuffer = new byte[4410]; // 0.1 second duration
                    for (int i = 0; i < audioBuffer.length; i++) {
                        double frequency = 400 + (i * 200.0 / audioBuffer.length);
                        double angle = 2.0 * Math.PI * frequency * i / 44100;
                        audioBuffer[i] = (byte) (Math.sin(angle) * 127);
                    }
                    audioLine.write(audioBuffer, 0, audioBuffer.length);
                    audioLine.drain();
                    audioLine.close();
                } catch (Exception e) {
                    // Fallback to system beep if audio generation fails
                    Toolkit.getDefaultToolkit().beep();
                }
            }).start();
        } catch (Exception e) {
            // Fallback to system beep
            Toolkit.getDefaultToolkit().beep();
        }
    }

    private void playCorrectAnswerSoundEffect() {
        try {
            new Thread(() -> {
                try {
                    AudioFormat audioFormat = new AudioFormat(44100, 16, 1, true, false);
                    DataLine.Info audioInfo = new DataLine.Info(SourceDataLine.class, audioFormat);
                    SourceDataLine audioLine = (SourceDataLine) AudioSystem.getLine(audioInfo);
                    audioLine.open(audioFormat);
                    audioLine.start();
                    byte[] audioBuffer = new byte[8820]; // 0.2 second duration
                    for (int i = 0; i < audioBuffer.length; i++) {
                        double cNoteAngle = 2.0 * Math.PI * 523 * i / 44100; // C note
                        double eNoteAngle = 2.0 * Math.PI * 659 * i / 44100; // E note
                        double gNoteAngle = 2.0 * Math.PI * 784 * i / 44100; // G note
                        double combinedSample = (Math.sin(cNoteAngle) + Math.sin(eNoteAngle) + Math.sin(gNoteAngle)) / 3;
                        audioBuffer[i] = (byte) (combinedSample * 100);
                    }
                    audioLine.write(audioBuffer, 0, audioBuffer.length);
                    audioLine.drain();
                    audioLine.close();
                } catch (Exception e) {
                    Toolkit.getDefaultToolkit().beep();
                    try { Thread.sleep(100); } catch (InterruptedException ie) {}
                    Toolkit.getDefaultToolkit().beep();
                }
            }).start();
        } catch (Exception e) {
            Toolkit.getDefaultToolkit().beep();
        }
    }
    private void playWrongAnswerSoundEffect() {
        try {
            new Thread(() -> {
                try {
                      AudioFormat audioFormat = new AudioFormat(44100, 16, 1, true, false);
                     DataLine.Info audioInfo = new DataLine.Info(SourceDataLine.class, audioFormat);
                      SourceDataLine audioLine = (SourceDataLine) AudioSystem.getLine(audioInfo);
                     audioLine.open(audioFormat);
                     audioLine.start();
                     byte[] audioBuffer = new byte[8820];
                    for (int i = 0; i < audioBuffer.length; i++) {
                         double frequency = 300 - (i * 100.0 / audioBuffer.length);
                         double angle = 2.0 * Math.PI * frequency * i / 44100;
                          audioBuffer[i] = (byte) (Math.sin(angle) * 100);
                    }
                    audioLine.write(audioBuffer, 0, audioBuffer.length);
                      audioLine.drain();
                        audioLine.close();
                } catch (Exception e) {
                    Toolkit.getDefaultToolkit().beep();
                }
            }).start();
        } catch (Exception e) {
            Toolkit.getDefaultToolkit().beep();
        }
    }
    public static void main(String[] args) {

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {

        }
        SwingUtilities.invokeLater(() -> new LanguageLearningApp());
    }
}
