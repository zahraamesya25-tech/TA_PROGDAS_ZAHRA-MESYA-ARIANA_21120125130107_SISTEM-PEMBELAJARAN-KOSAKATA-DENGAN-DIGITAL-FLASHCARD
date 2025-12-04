import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.io.*;

public class DigitalFlashcard extends JFrame {

    static class FlashCard {
        String language;
        String front;
        String back;
        FlashCard(String language, String front, String back) {
            this.language = language;
            this.front = front;
            this.back = back;
        }
    }

    java.util.List<FlashCard> cards = new ArrayList<>();

    java.util.List<FlashCard> studyList = new ArrayList<>();

    int currentIndex = 0;
    boolean showingFront = true;

    JPanel mainPanel, studyPanel;
    JComboBox<String> languageBox;
    JTextField frontField, backField;
    JLabel cardDisplay;
    JButton previousBtn, flipBtn, nextBtn, shuffleBtn;
    JButton editBtn, deleteBtn;
    JButton backBtn;

    File saveFile = new File("flashcards.txt");

    public DigitalFlashcard() {
        setTitle("Digital Flashcard");
        setSize(500, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new CardLayout());

        loadCardsFromFile();

        createMainPanel();
        createStudyPanel();
        add(mainPanel, "MAIN");
        add(studyPanel, "STUDY");

        setVisible(true);
    }

    private void saveCardsToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(saveFile))) {
            for (FlashCard c : cards) {
                pw.println(c.language + "|" + c.front + "|" + c.back);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving cards!");
        }
    }

    private void loadCardsFromFile() {
        if (!saveFile.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(saveFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 3) {
                    cards.add(new FlashCard(parts[0], parts[1], parts[2]));
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error loading cards!");
        }
    }

    private void createMainPanel() {
        mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(new Color(255, 230, 240));

        languageBox = new JComboBox<>(new String[]{"English", "Arabic", "Spain", "Add +"});
        languageBox.setMaximumSize(new Dimension(350, 40));

        languageBox.addActionListener(e -> {
            if ("Add +".equals(languageBox.getSelectedItem())) {
                String newLang = JOptionPane.showInputDialog(this, "Enter new language:");

                if (newLang != null && !newLang.trim().isEmpty()) {
                    languageBox.insertItemAt(newLang, languageBox.getItemCount() - 1);
                    languageBox.setSelectedItem(newLang);
                } else {
                    languageBox.setSelectedIndex(0);
                }
            }
        });

        frontField = new JTextField();
        frontField.setMaximumSize(new Dimension(350, 40));
        frontField.setBorder(BorderFactory.createTitledBorder("Front"));

        backField = new JTextField();
        backField.setMaximumSize(new Dimension(350, 40));
        backField.setBorder(BorderFactory.createTitledBorder("Back"));

        JButton addCardBtn = new JButton("Add Card");
        addCardBtn.setBackground(new Color(255, 240, 180));
        addCardBtn.addActionListener(e -> addCard());

        JButton studyBtn = new JButton("Study");
        studyBtn.setBackground(new Color(255, 240, 180));
        studyBtn.addActionListener(e -> switchToStudy());

        mainPanel.add(Box.createVerticalStrut(30));
        mainPanel.add(languageBox);
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(frontField);
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(backField);
        mainPanel.add(Box.createVerticalStrut(40));
        mainPanel.add(addCardBtn);
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(studyBtn);
    }

    private void createStudyPanel() {
        studyPanel = new JPanel(new BorderLayout());
        studyPanel.setBackground(new Color(255, 230, 240));
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(new Color(255, 230, 240));

        backBtn = new JButton("Back");
        backBtn.addActionListener(e -> switchToMain());
        topPanel.add(backBtn);
        studyPanel.add(topPanel, BorderLayout.NORTH);

        cardDisplay = new JLabel("No Cards Yet", SwingConstants.CENTER);
        cardDisplay.setFont(new Font("Arial", Font.BOLD, 22));
        cardDisplay.setOpaque(true);
        cardDisplay.setBackground(new Color(255, 240, 180));
        cardDisplay.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        cardDisplay.setPreferredSize(new Dimension(350, 250));

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(new Color(255, 230, 240));
        centerPanel.add(cardDisplay);
        studyPanel.add(centerPanel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(new Color(255, 230, 240));

        previousBtn = new JButton("Previous");
        flipBtn = new JButton("Flip");
        nextBtn = new JButton("Next");
        shuffleBtn = new JButton("Shuffle");
        editBtn = new JButton("Edit");
        deleteBtn = new JButton("Delete");

        previousBtn.addActionListener(e -> prevCard());
        flipBtn.addActionListener(e -> flipCard());
        nextBtn.addActionListener(e -> nextCard());
        shuffleBtn.addActionListener(e -> shuffleCards());
        editBtn.addActionListener(e -> editCard());
        deleteBtn.addActionListener(e -> deleteCard());

        btnPanel.add(previousBtn);
        btnPanel.add(flipBtn);
        btnPanel.add(nextBtn);
        btnPanel.add(shuffleBtn);
        btnPanel.add(editBtn);
        btnPanel.add(deleteBtn);

        studyPanel.add(btnPanel, BorderLayout.SOUTH);
    }

    private void addCard() {
        String lang = (String) languageBox.getSelectedItem();
        String front = frontField.getText().trim();
        String back = backField.getText().trim();

        if (front.isEmpty() || back.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Front and Back cannot be empty!");
            return;
        }

        cards.add(new FlashCard(lang, front, back));
        saveCardsToFile();

        frontField.setText("");
        backField.setText("");

        JOptionPane.showMessageDialog(this, "Card added!");
    }

    private void switchToStudy() {
        String selectedLang = (String) languageBox.getSelectedItem();

        studyList.clear();
        for (FlashCard c : cards) {
            if (c.language.equals(selectedLang)) {
                studyList.add(c);
            }
        }

        if (studyList.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No cards available for: " + selectedLang);
            return;
        }

        currentIndex = 0;
        showingFront = true;
        updateCardDisplay();

        ((CardLayout) getContentPane().getLayout()).show(getContentPane(), "STUDY");
    }

    private void switchToMain() {
        ((CardLayout) getContentPane().getLayout()).show(getContentPane(), "MAIN");
    }

    private void prevCard() {
        currentIndex = (currentIndex - 1 + studyList.size()) % studyList.size();
        showingFront = true;
        updateCardDisplay();
    }

    private void nextCard() {
        currentIndex = (currentIndex + 1) % studyList.size();
        showingFront = true;
        updateCardDisplay();
    }

    private void shuffleCards() {
        Collections.shuffle(studyList);
        currentIndex = 0;
        showingFront = true;
        updateCardDisplay();
        saveCardsToFile();
    }

    private void flipCard() {
        showingFront = !showingFront;
        updateCardDisplay();
    }

    private void deleteCard() {
        if (studyList.isEmpty()) return;

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete this card?",
                "Confirm",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        FlashCard card = studyList.get(currentIndex);

        cards.remove(card);
        studyList.remove(card);

        if (studyList.isEmpty()) {
            cardDisplay.setText("No Cards Yet");
        } else {
            currentIndex = Math.max(0, currentIndex - 1);
            showingFront = true;
            updateCardDisplay();
        }
        saveCardsToFile();
    }

    private void editCard() {
        if (studyList.isEmpty()) return;

        FlashCard card = studyList.get(currentIndex);

        String newFront = JOptionPane.showInputDialog(this, "Edit Front:", card.front);
        if (newFront == null) return;

        String newBack = JOptionPane.showInputDialog(this, "Edit Back:", card.back);
        if (newBack == null) return;

        card.front = newFront.trim();
        card.back = newBack.trim();

        saveCardsToFile();
        updateCardDisplay();
    }

    private void updateCardDisplay() {
        if (studyList.isEmpty()) {
            cardDisplay.setText("No Cards Yet");
            return;
        }

        FlashCard card = studyList.get(currentIndex);
        cardDisplay.setText(showingFront ? card.front : card.back);
    }

    public static void main(String[] args) {
        new DigitalFlashcard();
    }
}