import java.io.*;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        QuestionBank bank = new QuestionBank();

        // Load all question types
        bank.loadYesNoQuestions("yesno.txt");
        bank.loadMultipleChoiceQuestions("multiple.txt");
        bank.loadNumericQuestions("number.txt");

        char again;
        do {
            System.out.print("How many questions would you like to take? ");
            int n;
            while (true) {
                String line = scanner.nextLine().trim();
                try {
                    n = Integer.parseInt(line);
                    if (n <= 0) throw new NumberFormatException();
                    break;
                } catch (NumberFormatException e) {
                    System.out.print("Please enter a valid positive number: ");
                }
            }

            TestPaper test = new TestPaper(bank.getAllQuestions(), n);
            test.takeTest(scanner);

            System.out.print("Would you like to take another test? (Y/N): ");
            String line = scanner.nextLine().trim();
            again = line.isEmpty() ? 'N' : line.charAt(0);
        } while (again == 'Y' || again == 'y');

        System.out.println("Goodbye!");
        scanner.close();
    }
}

// -------------------- Abstract class --------------------
abstract class Question {
    protected String questionText;
    protected String correctAnswer;

    public Question(String questionText, String correctAnswer) {
        this.questionText = questionText;
        this.correctAnswer = correctAnswer.trim();
    }

    public abstract void askQuestion();
    public abstract boolean checkAnswer(String userAnswer);
}

// -------------------- Subclasses --------------------
class YesNoQuestion extends Question {
    public YesNoQuestion(String questionText, String correctAnswer) {
        super(questionText, correctAnswer);
    }

    @Override
    public void askQuestion() {
        System.out.println(questionText + " (Y/N)");
    }

    @Override
    public boolean checkAnswer(String userAnswer) {
        // Accept y/n or yes/no (case-insensitive)
        userAnswer = userAnswer.trim().toLowerCase();
        String correct = correctAnswer.trim().toLowerCase();

        if (correct.equals("y") || correct.equals("yes")) {
            return userAnswer.equals("y") || userAnswer.equals("yes");
        } else if (correct.equals("n") || correct.equals("no")) {
            return userAnswer.equals("n") || userAnswer.equals("no");
        }
        return false;
    }

}

class MultipleChoiceQuestion extends Question {
    private String[] options;

    public MultipleChoiceQuestion(String questionText, String[] options, String correctAnswer) {
        super(questionText, correctAnswer);
        this.options = options;
    }

    @Override
    public void askQuestion() {
        System.out.println(questionText);
        for (String opt : options) {
            System.out.println(opt);
        }
    }

    @Override
    public boolean checkAnswer(String userAnswer) {
        // Compare just the letter (A/B/C/D), case-insensitive
        return userAnswer.trim().equalsIgnoreCase(correctAnswer.trim());
    }
}

class NumericQuestion extends Question {
    public NumericQuestion(String questionText, String correctAnswer) {
        super(questionText, correctAnswer);
    }

    @Override
    public void askQuestion() {
        System.out.println(questionText);
    }

    @Override
    public boolean checkAnswer(String userAnswer) {
        return userAnswer.trim().equals(correctAnswer);
    }
}

// -------------------- QuestionBank --------------------
class QuestionBank {
    private List<Question> questions;

    public QuestionBank() {
        questions = new ArrayList<>();
    }

    public void loadYesNoQuestions(String filename) {
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String question;
            while ((question = br.readLine()) != null) {
                String answer = br.readLine();
                if (answer != null) {
                    questions.add(new YesNoQuestion(question, answer));
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading Yes/No questions: " + e.getMessage());
        }
    }

    public void loadMultipleChoiceQuestions(String filename) {
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String question;
            while ((question = br.readLine()) != null) {
                String[] options = new String[4];
                for (int i = 0; i < 4; i++) {
                    options[i] = br.readLine();
                }
                String answer = br.readLine();
                if (answer != null) {
                    questions.add(new MultipleChoiceQuestion(question, options, answer));
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading Multiple Choice questions: " + e.getMessage());
        }
    }

    public void loadNumericQuestions(String filename) {
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String question;
            while ((question = br.readLine()) != null) {
                String answer = br.readLine();
                if (answer != null) {
                    questions.add(new NumericQuestion(question, answer));
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading Numeric questions: " + e.getMessage());
        }
    }

    public List<Question> getAllQuestions() {
        return questions;
    }
}

// -------------------- TestPaper --------------------
class TestPaper {
    private List<Question> selectedQuestions;
    private int score;

    public TestPaper(List<Question> questionBank, int numQuestions) {
        Collections.shuffle(questionBank);
        selectedQuestions = new ArrayList<>(questionBank.subList(0, Math.min(numQuestions, questionBank.size())));
        score = 0;
    }

    public void takeTest(Scanner scanner) {
        for (Question q : selectedQuestions) {
            q.askQuestion();
            String answer = scanner.nextLine().trim();

            if (q instanceof NumericQuestion) {
                try {
                    int userNum = Integer.parseInt(answer);
                    if (q.checkAnswer(String.valueOf(userNum))) {
                        System.out.println("✅ Correct!\n");
                        score += 10;
                    } else {
                        System.out.println("❌ Incorrect. Correct answer: " + q.correctAnswer + "\n");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input. Correct answer: " + q.correctAnswer + "\n");
                }
            } else {
                if (q.checkAnswer(answer)) {
                    System.out.println("✅ Correct!\n");
                    score += 10;
                } else {
                    System.out.println("❌ Incorrect. Correct answer: " + q.correctAnswer + "\n");
                }
            }
        }

        int total = selectedQuestions.size() * 10;
        System.out.println("You have taken " + selectedQuestions.size() + " questions.");
        System.out.println("You answered " + (score / 10) + " correctly.");
        System.out.println("Your total points are " + score + " out of " + total + ".\n");
    }
}
