/*
 * C-SCAN screen - uses CSCAN_Algo.scheduleCSCAN() for the logic
 * Owner: Tuggay, Christian Ryly R.
 */
package CSCAN;

import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class CSCANPanel extends JPanel {

    // Colors: plain gray look, color only on the graph
    static final Color BG = new Color(0xF4F4F4);
    static final Color LINE = new Color(0xDDDDDD);
    static final Color PATH = new Color(0x4E79A7);

    // Sample data (practice problem: head 50, cylinders 0-199, moving up)
    static final String SAMPLE_REQUESTS = "82 170 43 140 24 16 190";
    static final int SAMPLE_HEAD = 50, SAMPLE_SIZE = 200;

    JTextArea requestsBox = new JTextArea(4, 20);
    JTextField headBox = new JTextField();
    JTextField sizeBox = new JTextField();
    JComboBox<String> directionBox = new JComboBox<>(new String[] {"Up (toward higher cylinders)", "Down (toward 0)"});

    DefaultTableModel result = new DefaultTableModel(new String[] {"Step", "From", "To", "Head Movement", "Note"}, 0);
    HeadGraph graph = new HeadGraph();
    JLabel sequence = new JLabel();
    JLabel total = new JLabel(), average = new JLabel(), served = new JLabel(), turn = new JLabel();

    public CSCANPanel() {
        setLayout(new BorderLayout());
        setBackground(BG);

        // Title
        JLabel title = new JLabel("<html><div style='padding:10px 18px'>"
                + "<font size='6'><b>C-SCAN Disk Scheduling</b></font><br>"
                + "<font color='#666666'>Circular SCAN: goes to the disk end, then jumps back to the other end &middot; Owner: Tuggay, Christian Ryly R.</font></div></html>");
        title.setOpaque(true);
        title.setBackground(Color.WHITE);
        title.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, LINE));
        add(title, BorderLayout.NORTH);

        // Buttons
        JPanel buttons = new JPanel(new GridLayout(3, 1, 0, 8));
        buttons.setOpaque(false);
        for (String name : new String[] {"Run C-SCAN", "Load Sample Data", "Reset"}) {
            JButton b = new JButton(name);
            if (name.equals("Run C-SCAN")) b.setFont(b.getFont().deriveFont(Font.BOLD));
            b.addActionListener(e -> clicked(name));
            buttons.add(b);
        }

        // Input fields
        requestsBox.setLineWrap(true);
        requestsBox.setWrapStyleWord(true);
        JPanel fields = new JPanel(new GridLayout(0, 1, 0, 4));
        fields.setOpaque(false);
        fields.add(new JLabel("Request queue (cylinders, separated by spaces or commas)"));
        JScrollPane requestsScroll = new JScrollPane(requestsBox);
        JPanel form = new JPanel(new BorderLayout(0, 8));
        form.setOpaque(false);
        form.add(fields, BorderLayout.NORTH);
        form.add(requestsScroll, BorderLayout.CENTER);
        JPanel more = new JPanel(new GridLayout(0, 1, 0, 4));
        more.setOpaque(false);
        more.add(new JLabel("Initial head position"));
        more.add(headBox);
        more.add(new JLabel("Disk size (number of cylinders)"));
        more.add(sizeBox);
        more.add(new JLabel("Initial direction"));
        more.add(directionBox);
        form.add(more, BorderLayout.SOUTH);

        JPanel inputBox = new JPanel(new BorderLayout(12, 0));
        inputBox.setOpaque(false);
        inputBox.add(form, BorderLayout.CENTER);
        JPanel buttonsTop = new JPanel(new BorderLayout());   // keeps buttons at the top
        buttonsTop.setOpaque(false);
        buttonsTop.add(buttons, BorderLayout.NORTH);
        inputBox.add(buttonsTop, BorderLayout.EAST);
        JPanel inputCard = card("Disk requests (up to 50)", inputBox);
        inputCard.setPreferredSize(new Dimension(540, 370));

        // Graph box
        sequence.setVerticalAlignment(JLabel.TOP);
        JPanel graphBox = new JPanel(new BorderLayout(0, 10));
        graphBox.setOpaque(false);
        graphBox.add(graph, BorderLayout.CENTER);
        graphBox.add(sequence, BorderLayout.SOUTH);

        // Stat boxes
        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 0));
        stats.setOpaque(false);
        stats.add(stat(total));
        stats.add(stat(average));
        stats.add(stat(served));
        stats.add(stat(turn));

        // Page layout: [input | graph], stats, results
        JPanel row1 = new JPanel(new BorderLayout(14, 14));
        row1.setOpaque(false);
        row1.add(inputCard, BorderLayout.WEST);
        row1.add(card("Head movement graph", graphBox), BorderLayout.CENTER);
        row1.add(stats, BorderLayout.SOUTH);

        JPanel page = new JPanel(new BorderLayout(0, 14));
        page.setOpaque(false);
        page.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        page.add(row1, BorderLayout.NORTH);
        JTable resultTable = new JTable(result);
        resultTable.setDefaultEditor(Object.class, null);   // results can't be edited
        page.add(card("Head movement per step", scroll(resultTable)), BorderLayout.CENTER);
        add(page, BorderLayout.CENTER);

        reset();
    }

    // White box with a title
    JPanel card(String title, JComponent content) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE), BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        card.add(new JLabel("<html><b>" + title + "</b></html>"), BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    // Plain white stat box
    JLabel stat(JLabel label) {
        label.setOpaque(true);
        label.setBackground(Color.WHITE);
        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE), BorderFactory.createEmptyBorder(8, 14, 8, 14)));
        return label;
    }

    void setStat(JLabel label, String caption, String value, String note) {
        label.setText("<html><font color='#6B6457' size='2'>" + caption + "</font><br><font size='6'><b>"
                + value + "</b></font><br><font color='#6B6457' size='2'>" + note + "</font></html>");
    }

    // Table look
    JScrollPane scroll(JTable t) {
        t.setRowHeight(26);
        t.setFillsViewportHeight(true);
        t.setGridColor(LINE);
        t.getTableHeader().setFont(t.getTableHeader().getFont().deriveFont(Font.BOLD));
        return new JScrollPane(t);
    }

    // Buttons
    void clicked(String name) {
        if (name.equals("Load Sample Data")) {
            requestsBox.setText(SAMPLE_REQUESTS);
            headBox.setText("" + SAMPLE_HEAD);
            sizeBox.setText("" + SAMPLE_SIZE);
            directionBox.setSelectedIndex(0);
            clearOutput();
        } else if (name.equals("Reset")) {
            reset();
        } else {
            run();
        }
    }

    void reset() {
        requestsBox.setText("");
        headBox.setText("");
        sizeBox.setText("200");
        directionBox.setSelectedIndex(0);
        clearOutput();
    }

    void clearOutput() {
        result.setRowCount(0);
        graph.path = null;
        graph.repaint();
        sequence.setText("<html><font color='#6B6457'>Press Run C-SCAN to draw the head movement graph.</font></html>");
        setStat(total, "TOTAL HEAD MOVEMENT", "-", " ");
        setStat(average, "AVERAGE SEEK DISTANCE", "-", " ");
        setStat(served, "REQUESTS SERVED", "-", " ");
        setStat(turn, "RETURN JUMP", "-", " ");
    }

    // Run: read input, schedule, show results
    void run() {
        Integer size = read(sizeBox.getText(), "Disk size", 1, 10000);
        if (size == null) return;
        Integer head = read(headBox.getText(), "Initial head position", 0, size - 1);
        if (head == null) return;

        String[] parts = requestsBox.getText().trim().split("[\\s,]+");
        if (parts[0].isEmpty()) {
            error("Request queue is empty. Enter at least one cylinder.");
            return;
        }
        if (parts.length > 50) {
            error("You can enter up to 50 requests only.");
            return;
        }
        int[] requests = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            Integer r = read(parts[i], "Request " + (i + 1), 0, size - 1);
            if (r == null) return;
            requests[i] = r;
        }
        boolean up = directionBox.getSelectedIndex() == 0;

        ArrayList<Integer> list = new ArrayList<>();
        for (int r : requests) list.add(r);
        ArrayList<Integer> order = new ArrayList<>(CSCAN_Algo.scheduleCSCAN(list, head, size, up ? "RIGHT" : "LEFT"));

        // which stops are real requests, and which are only disk ends
        boolean[] isRequest = new boolean[order.size()];
        ArrayList<Integer> left = new ArrayList<>(list);
        for (int i = 0; i < order.size(); i++) isRequest[i] = left.remove(order.get(i));

        // the jump is the one step that moves the opposite way
        int jumpStep = -1, prev = head;
        for (int i = 0; i < order.size(); i++) {
            if (up ? order.get(i) < prev : order.get(i) > prev) jumpStep = i;
            prev = order.get(i);
        }
        boolean jumps = jumpStep >= 0;

        // Steps table
        result.setRowCount(0);
        int sum = 0, from = head;
        for (int i = 0; i < order.size(); i++) {
            int to = order.get(i);
            int move = Math.abs(to - from);
            String note = i == jumpStep ? "return jump to cylinder " + to
                    : !isRequest[i] ? "travel to disk end (no request)" : "";
            result.addRow(new Object[] {i + 1, from, to, move, note});
            sum += move;
            from = to;
        }

        // Graph and head path
        ArrayList<Integer> path = new ArrayList<>();
        path.add(head);
        path.addAll(order);
        graph.path = path;
        graph.jumpStep = jumpStep + 1;   // path has the start position in front
        graph.size = size;
        graph.repaint();

        String text = "<b>" + head + "</b> (start)";
        for (int i = 0; i < order.size(); i++) {
            String c = "" + order.get(i);
            if (!isRequest[i]) c = "<font color='#888888'>" + c + "</font>";
            text += (i == jumpStep ? " &rArr; " : " &rarr; ") + c;
        }
        sequence.setText("<html><b>Head path</b> <font color='#888888'>(gray = disk end, not a request)</font><br><br>" + text + "</html>");

        int n = list.size();
        setStat(total, "TOTAL HEAD MOVEMENT", sum + "", "cylinders, return jump included");
        setStat(average, "AVERAGE SEEK DISTANCE", String.format("%.2f", (double) sum / n), sum + " &divide; " + n + " requests");
        setStat(served, "REQUESTS SERVED", n + "", "start at " + head + ", moving " + (up ? "up" : "down"));
        if (jumps) {
            int jumpFrom = jumpStep == 0 ? head : order.get(jumpStep - 1);
            int jump = Math.abs(order.get(jumpStep) - jumpFrom);
            setStat(turn, "RETURN JUMP", jumpFrom + " &rarr; " + order.get(jumpStep), jump + " cylinders (counted)");
        } else {
            setStat(turn, "RETURN JUMP", "-", "no jump needed");
        }
    }

    // Input check: returns the number, or null after showing an error
    Integer read(String text, String field, int min, int max) {
        text = text.trim();
        try {
            int value = Integer.parseInt(text);
            if (value >= min && value <= max) return value;
            error(field + " must be from " + min + " to " + max + ".");
        } catch (NumberFormatException e) {
            error(field + (text.isEmpty() ? " is empty." : " must be a whole number (you typed \"" + text + "\")."));
        }
        return null;
    }

    void error(String message) {
        JOptionPane.showMessageDialog(this, message, "Invalid Input", JOptionPane.ERROR_MESSAGE);
    }

    // Graph: cylinder on the x axis (0 at the left), each step goes one row down
    static class HeadGraph extends JPanel {
        ArrayList<Integer> path;
        int size = 200;
        int jumpStep = -1;   // the step drawn as a dashed line (C-SCAN jump), -1 = none

        HeadGraph() {
            setPreferredSize(new Dimension(600, 230));
            setBackground(Color.WHITE);
        }

        int x(int cylinder) {
            return 20 + cylinder * (getWidth() - 50) / Math.max(1, size - 1);
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (path == null) return;
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int top = 22, rowH = (getHeight() - top - 14) / Math.max(1, path.size() - 1);

            // axis with 0 and the last cylinder
            g2.setColor(Color.GRAY);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g2.drawLine(x(0), top - 8, x(size - 1), top - 8);
            g2.drawString("0", x(0) - 3, top - 12);
            String last = "" + (size - 1);
            g2.drawString(last, x(size - 1) - g2.getFontMetrics().stringWidth(last) / 2, top - 12);

            // light guide line under every visited cylinder
            g2.setColor(new Color(0xEEEEEE));
            for (int c : path) g2.drawLine(x(c), top - 8, x(c), getHeight() - 8);

            // path lines
            for (int i = 1; i < path.size(); i++) {
                int x1 = x(path.get(i - 1)), y1 = top + (i - 1) * rowH;
                int x2 = x(path.get(i)), y2 = top + i * rowH;
                if (i == jumpStep) {
                    g2.setColor(Color.GRAY);
                    g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[] {6, 5}, 0));
                } else {
                    g2.setColor(PATH);
                    g2.setStroke(new BasicStroke(2f));
                }
                g2.drawLine(x1, y1, x2, y2);
            }

            // dots and cylinder numbers
            g2.setStroke(new BasicStroke(1f));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            for (int i = 0; i < path.size(); i++) {
                int cx = x(path.get(i)), cy = top + i * rowH;
                g2.setColor(i == 0 ? Color.DARK_GRAY : PATH);
                g2.fillOval(cx - 4, cy - 4, 8, 8);
                g2.setColor(Color.DARK_GRAY);
                String label = "" + path.get(i);
                int w = g2.getFontMetrics().stringWidth(label);
                boolean right = cx + 8 + w < getWidth();
                g2.drawString(label, right ? cx + 7 : cx - 7 - w, cy + 4);
            }
        }
    }

    // Test this screen on its own
    public static void main(String[] args) {
        JFrame frame = new JFrame("C-SCAN");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(new CSCANPanel());
        frame.setSize(1250, 850);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
