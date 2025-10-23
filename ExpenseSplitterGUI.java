import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class ExpenseSplitterGUI extends JFrame {

    private final List<Person> people = new ArrayList<>();
    private final List<Expense> expenses = new ArrayList<>();

    //Pastel Theme Colors
    private final Color PINK_LIGHT = new Color(255, 240, 245);
    private final Color PINK_MID = new Color(255, 182, 193);
    private final Color PINK_DEEP = new Color(255, 105, 180);
    private final Color WHITE_SOFT = new Color(255, 250, 250);
    private final Color TEXT_COLOR = new Color(90, 50, 70);

    public ExpenseSplitterGUI() {
        setTitle("💖 Expense Splitter");
        setSize(680, 480);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        Font uiFont = new Font("Poppins", Font.PLAIN, 16);
        Font titleFont = new Font("Poppins", Font.BOLD, 22);

        //Header Panel
        JPanel header = new GradientPanel(PINK_LIGHT, PINK_MID);
        header.setLayout(new BorderLayout());
        header.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel title = new JLabel("Expense Splitter", SwingConstants.CENTER);
        title.setForeground(new Color(100, 40, 70));
        title.setFont(titleFont);
        header.add(title, BorderLayout.CENTER);

        // Buttons
        JButton addPersonBtn = createPinkButton("➕ Add Person", uiFont);
        JButton addExpenseBtn = createPinkButton("Add Expense", uiFont);
        JButton calcBtn = createPinkButton("Calculate Balances", uiFont);
        JButton clearBtn = createPinkButton("Clear All", uiFont);

        addPersonBtn.addActionListener(e -> addPerson());
        addExpenseBtn.addActionListener(e -> addExpense());
        calcBtn.addActionListener(e -> showBalances());
        clearBtn.addActionListener(e -> clearAll());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(PINK_LIGHT);
        buttonPanel.setBorder(new EmptyBorder(10, 10, 15, 10));
        buttonPanel.add(addPersonBtn);
        buttonPanel.add(addExpenseBtn);
        buttonPanel.add(calcBtn);
        buttonPanel.add(clearBtn);

        // Info Area
        JTextArea infoArea = new JTextArea(12, 50);
        infoArea.setEditable(false);
        infoArea.setFont(uiFont);
        infoArea.setForeground(TEXT_COLOR);
        infoArea.setBackground(WHITE_SOFT);
        infoArea.setBorder(BorderFactory.createLineBorder(PINK_MID, 2, true));

        JScrollPane scrollPane = new JScrollPane(infoArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        scrollPane.getViewport().setBackground(WHITE_SOFT);

        // Main Panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(PINK_LIGHT);
        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(buttonPanel, BorderLayout.CENTER);
        mainPanel.add(scrollPane, BorderLayout.SOUTH);
        add(mainPanel);

        // Global dialog UI theme
        UIManager.put("OptionPane.background", new Color(255, 240, 245));
        UIManager.put("Panel.background", new Color(255, 240, 245));
        UIManager.put("Button.background", new Color(255, 182, 193));
        UIManager.put("Button.foreground", new Color(255, 182, 193));
        UIManager.put("Button.font", new Font("Poppins", Font.PLAIN, 14));
        UIManager.put("OptionPane.messageFont", new Font("Poppins", Font.PLAIN, 16));
        UIManager.put("OptionPane.messageForeground", new Color(90, 50, 70));


        // Auto-update info
        javax.swing.Timer updateTimer = new javax.swing.Timer(1000, e -> {
            StringBuilder sb = new StringBuilder("Participants:\n");
            for (Person p : people) sb.append("• ").append(p.getName()).append("\n");
            sb.append("\n Expenses Added: ").append(expenses.size());
            infoArea.setText(sb.toString());
        });
        updateTimer.start();

        setVisible(true);
    }

    // Create Pink Buttons (i like adding pink things to themes because i'm just a girl :))
    private JButton createPinkButton(String text, Font font) {
        JButton btn = new JButton(text);
        btn.setFont(font);
        btn.setForeground(Color.WHITE);
        btn.setBackground(PINK_MID);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createLineBorder(PINK_DEEP, 1, true));

        // Rounded corners & hover
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(PINK_DEEP);
            }

            public void mouseExited(MouseEvent e) {
                btn.setBackground(PINK_MID);
            }
        });
        return btn;
    }

    // Gradient background panel
    static class GradientPanel extends JPanel {
        private final Color c1, c2;

        GradientPanel(Color c1, Color c2) {
            this.c1 = c1;
            this.c2 = c2;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            GradientPaint gp = new GradientPaint(0, 0, c1, getWidth(), getHeight(), c2);
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    // --- Core Methods ---
    private void addPerson() {
        String name = JOptionPane.showInputDialog(this, "Enter person name:");
        if (name != null && !name.trim().isEmpty()) {
            people.add(new Person(name.trim()));
            JOptionPane.showMessageDialog(this, name + " added!");
        }
    }

    private void addExpense() {
        if (people.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Add people first!");
            return;
        }

        String description = JOptionPane.showInputDialog(this, "Enter expense description:");
        if (description == null || description.isEmpty()) return;

        String amountStr = JOptionPane.showInputDialog(this, "Enter total amount:");
        if (amountStr == null || amountStr.isEmpty()) return;
        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid amount!");
            return;
        }

        String[] names = people.stream().map(Person::getName).toArray(String[]::new);
        String payerName = (String) JOptionPane.showInputDialog(
                this, "Select who paid:", "Payer",
                JOptionPane.PLAIN_MESSAGE, null, names, names[0]);
        if (payerName == null) return;

        Person payer = getPersonByName(payerName);

        // Choose participants
        JList<String> list = new JList<>(names);
        list.setSelectionInterval(0, names.length - 1);
        int result = JOptionPane.showConfirmDialog(
                this, new JScrollPane(list),
                "Select participants sharing this expense:",
                JOptionPane.OK_CANCEL_OPTION);

        if (result != JOptionPane.OK_OPTION) return;

        List<Person> participants = new ArrayList<>();
        for (String selected : list.getSelectedValuesList()) {
            participants.add(getPersonByName(selected));
        }

        Expense exp = new Expense(description, amount, payer, participants);
        expenses.add(exp);
        exp.splitExpense();

        JOptionPane.showMessageDialog(this,
                "Expense added!\n" + description + " ($" + amount + ") paid by " + payerName);
    }

    private void showBalances() {
        if (people.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No participants yet! 💖");
            return;
        }

        StringBuilder sb = new StringBuilder("Final Balances:\n\n");
        for (Person p : people) {
            sb.append(p.getName())
                    .append(": ")
                    .append(String.format("%.2f", p.getBalance()))
                    .append(p.getBalance() >= 0 ? " (gets back)\n" : " (owes)\n");
        }

        JOptionPane.showMessageDialog(this, sb.toString());
    }

    private void clearAll() {
        people.clear();
        expenses.clear();
        JOptionPane.showMessageDialog(this, "All data cleared!");
    }

    private Person getPersonByName(String name) {
        for (Person p : people)
            if (p.getName().equals(name))
                return p;
        return null;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ExpenseSplitterGUI::new);
    }
}

// ----------------- Supporting Classes -----------------
class Person {
    private final String name;
    private double balance;

    public Person(String name) {
        this.name = name;
        this.balance = 0.0;
    }

    public String getName() { return name; }

    public double getBalance() { return balance; }

    public void updateBalance(double amount) {
        this.balance += amount;
    }
}

class Expense {
    private final String description;
    private final double amount;
    private final Person payer;
    private final List<Person> participants;

    public Expense(String description, double amount, Person payer, List<Person> participants) {
        this.description = description;
        this.amount = amount;
        this.payer = payer;
        this.participants = participants;
    }

    public void splitExpense() {
        double share = amount / participants.size();
        for (Person p : participants) {
            if (p == payer) {
                p.updateBalance(amount - share);
            } else {
                p.updateBalance(-share);
            }
        }
    }
}

//testing github integration works
