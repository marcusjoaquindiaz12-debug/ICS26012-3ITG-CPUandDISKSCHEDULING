/*
 * SRTF screen - uses SRTF_Algo.schedule() for the logic
 * Owner: Marcus Diaz
 */
package SRTF;

import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class SRTFPanel extends JPanel {

    // Colors: plain gray look, colors only on the Gantt chart
    static final Color BG = new Color(0xF4F4F4);
    static final Color LINE = new Color(0xDDDDDD);
    static final Color IDLE = new Color(0xE5E5E5);
    static final Color[] PROCESS_COLORS = {
        new Color(0x4E79A7), new Color(0xF28E2B), new Color(0x59A14F), new Color(0xE15759), new Color(0x76B7B2),
        new Color(0xB07AA1), new Color(0x9C755F), new Color(0xEDC948), new Color(0xFF9DA7), new Color(0x86BCB6)
    };

    // P1 gets the 1st color, P2 the 2nd, and so on (repeats after 10)
    static Color colorOf(String name) {
        if (name.equals("Idle")) return IDLE;
        int pid = Integer.parseInt(name.substring(1));
        return PROCESS_COLORS[(pid - 1) % PROCESS_COLORS.length];
    }

    static String hex(Color c) {
        return String.format("#%06X", c.getRGB() & 0xFFFFFF);
    }

    // Sample data (Practice Problem 1 + P8 to P10, 10 processes)
    static final int[][] SAMPLE = { {0, 6}, {1, 3}, {2, 1}, {3, 4}, {3, 2}, {19, 3}, {20, 2}, {6, 7}, {9, 2}, {22, 1} };

    DefaultTableModel input = new DefaultTableModel(new String[] {"PID", "Arrival Time", "Burst Time"}, 0) {
        public boolean isCellEditable(int row, int col) { return col != 0; }   // PID can't be edited
    };
    DefaultTableModel result = new DefaultTableModel(new String[] {"PID", "AT", "BT", "CT", "TAT", "WT", "RT"}, 0);
    JTable inputTable = new JTable(input);
    GanttChart gantt = new GanttChart();
    JLabel order = new JLabel();
    JLabel tat = new JLabel(), wt = new JLabel(), rt = new JLabel(), cpu = new JLabel();

    public SRTFPanel() {
        setLayout(new BorderLayout());
        setBackground(BG);

        // Title
        JLabel title = new JLabel("<html><div style='padding:10px 18px'>"
                + "<font size='6'><b>SRTF CPU Scheduling</b></font><br>"
                + "<font color='#666666'>Shortest Remaining Time First (preemptive) &middot; Owner: Diaz, Marcus</font></div></html>");
        title.setOpaque(true);
        title.setBackground(Color.WHITE);
        title.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, LINE));
        add(title, BorderLayout.NORTH);

        // Buttons
        JPanel buttons = new JPanel(new GridLayout(5, 1, 0, 8));
        buttons.setOpaque(false);
        for (String name : new String[] {"Run SRTF", "Load Sample Data", "Add Process", "Remove Process", "Reset"}) {
            JButton b = new JButton(name);
            if (name.equals("Run SRTF")) b.setFont(b.getFont().deriveFont(Font.BOLD));
            b.addActionListener(e -> clicked(name));
            buttons.add(b);
        }

        // Input box
        JPanel inputBox = new JPanel(new BorderLayout(12, 0));
        inputBox.setOpaque(false);
        inputBox.add(scroll(inputTable), BorderLayout.CENTER);
        JPanel buttonsTop = new JPanel(new BorderLayout());   // keeps buttons at the top
        buttonsTop.setOpaque(false);
        buttonsTop.add(buttons, BorderLayout.NORTH);
        inputBox.add(buttonsTop, BorderLayout.EAST);
        JPanel inputCard = card("Processes (up to 20)", inputBox);
        inputCard.setPreferredSize(new Dimension(540, 370));

        // Gantt box
        order.setVerticalAlignment(JLabel.TOP);
        JPanel ganttBox = new JPanel(new BorderLayout(0, 10));
        ganttBox.setOpaque(false);
        ganttBox.add(gantt, BorderLayout.NORTH);
        ganttBox.add(order, BorderLayout.CENTER);

        // Stat boxes
        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 0));
        stats.setOpaque(false);
        stats.add(stat(tat));
        stats.add(stat(wt));
        stats.add(stat(rt));
        stats.add(stat(cpu));

        // Page layout: [input | gantt], stats, results
        JPanel row1 = new JPanel(new BorderLayout(14, 14));
        row1.setOpaque(false);
        row1.add(inputCard, BorderLayout.WEST);
        row1.add(card("Gantt chart", ganttBox), BorderLayout.CENTER);
        row1.add(stats, BorderLayout.SOUTH);

        JPanel page = new JPanel(new BorderLayout(0, 14));
        page.setOpaque(false);
        page.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        page.add(row1, BorderLayout.NORTH);
        JTable resultTable = new JTable(result);
        resultTable.setDefaultEditor(Object.class, null);   // results can't be edited
        page.add(card("Results per process", scroll(resultTable)), BorderLayout.CENTER);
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
        if (inputTable.isEditing()) inputTable.getCellEditor().stopCellEditing();
        int rows = input.getRowCount();

        if (name.equals("Add Process")) {
            if (rows < 20) input.addRow(new Object[] {"P" + (rows + 1), "", ""});
            else error("You can enter up to 20 processes only.");
        } else if (name.equals("Remove Process")) {
            if (rows > 1) input.removeRow(rows - 1);
        } else if (name.equals("Load Sample Data")) {
            input.setRowCount(0);
            for (int i = 0; i < SAMPLE.length; i++) input.addRow(new Object[] {"P" + (i + 1), SAMPLE[i][0], SAMPLE[i][1]});
            clearOutput();
        } else if (name.equals("Reset")) {
            reset();
        } else {
            run();
        }
    }

    void reset() {
        input.setRowCount(0);
        input.addRow(new Object[] {"P1", "", ""});
        clearOutput();
    }

    void clearOutput() {
        result.setRowCount(0);
        gantt.timeline = null;
        gantt.repaint();
        order.setText("<html><font color='#6B6457'>Press Run SRTF to draw the Gantt chart.</font></html>");
        setStat(tat, "AVERAGE TURNAROUND TIME", "-", " ");
        setStat(wt, "AVERAGE WAITING TIME", "-", " ");
        setStat(rt, "AVERAGE RESPONSE TIME", "-", " ");
        setStat(cpu, "CPU UTILIZATION", "-", " ");
    }

    // Run: read input, schedule, show results
    void run() {
        int n = input.getRowCount();
        SRTF_Algo.Process[] p = new SRTF_Algo.Process[n];
        for (int i = 0; i < n; i++) {
            Integer at = read(i, 1, "Arrival Time", 0);
            Integer bt = (at == null) ? null : read(i, 2, "Burst Time", 1);
            if (bt == null) return;
            p[i] = new SRTF_Algo.Process(i + 1, at, bt);
        }

        ArrayList<String> timeline = SRTF_Algo.schedule(p);
        gantt.timeline = timeline;
        gantt.repaint();

        // Execution order
        String text = "";
        for (int t = 0; t < timeline.size(); t++) {
            if (t > 0 && timeline.get(t).equals(timeline.get(t - 1))) continue;
            String name = timeline.get(t);
            String colors = "background:" + hex(colorOf(name)) + "; color:" + (name.equals("Idle") ? "#555555" : "white");
            text += (t == 0 ? "" : " &rarr; ") + "<span style='" + colors + "'><b>&nbsp;" + name + "&nbsp;</b></span>";
        }
        order.setText("<html><b>Execution order</b><br><br>" + text + "</html>");

        // Results table and totals
        result.setRowCount(0);
        int sumTAT = 0, sumWT = 0, sumRT = 0, busy = 0;
        for (SRTF_Algo.Process x : p) {
            int tatX = x.completion - x.arrival;
            int wtX = tatX - x.burst;
            int rtX = x.firstStart - x.arrival;
            result.addRow(new Object[] {"P" + x.pid, x.arrival, x.burst, x.completion, tatX, wtX, rtX});
            sumTAT += tatX;
            sumWT += wtX;
            sumRT += rtX;
            busy += x.burst;
        }

        int total = timeline.size();
        setStat(tat, "AVERAGE TURNAROUND TIME", String.format("%.2f", (double) sumTAT / n), sumTAT + " &divide; " + n + " processes");
        setStat(wt, "AVERAGE WAITING TIME", String.format("%.2f", (double) sumWT / n), sumWT + " &divide; " + n + " processes");
        setStat(rt, "AVERAGE RESPONSE TIME", String.format("%.2f", (double) sumRT / n), sumRT + " &divide; " + n + " processes");
        setStat(cpu, "CPU UTILIZATION", String.format("%.2f%%", 100.0 * busy / total),
                String.format("busy %d of %d &middot; throughput %.4f", busy, total, (double) n / total));
    }

    // Input check: returns the number, or null after showing an error
    Integer read(int row, int col, String field, int min) {
        String text = String.valueOf(input.getValueAt(row, col)).trim();
        String where = "P" + (row + 1) + " " + field;
        try {
            int value = Integer.parseInt(text);
            if (value >= min && value <= 999) return value;
            error(where + " must be from " + min + " to 999.");
        } catch (NumberFormatException e) {
            error(where + (text.isEmpty() ? " is empty." : " must be a whole number."));
        }
        return null;
    }

    void error(String message) {
        JOptionPane.showMessageDialog(this, message, "Invalid Input", JOptionPane.ERROR_MESSAGE);
    }

    // Gantt chart: time t is drawn at x = 12 + t * width / total, so blocks are to scale
    static class GanttChart extends JPanel {
        ArrayList<String> timeline;

        GanttChart() {
            setPreferredSize(new Dimension(600, 90));
            setBackground(Color.WHITE);
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (timeline == null) return;
            int total = timeline.size(), width = getWidth() - 24, top = 16;

            for (int t = 0; t <= total; t++) {
                int x = 12 + t * width / total;

                // time number under each block edge
                boolean edge = t == 0 || t == total || !timeline.get(t).equals(timeline.get(t - 1));
                if (!edge) continue;
                g.setColor(Color.GRAY);
                g.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                g.drawString("" + t, x - g.getFontMetrics().stringWidth("" + t) / 2, top + 57);
                if (t == total) break;

                // block from t to where this process stops
                int end = t + 1;
                while (end < total && timeline.get(end).equals(timeline.get(t))) end++;
                int x2 = 12 + end * width / total;
                String name = timeline.get(t);
                boolean idle = name.equals("Idle");

                g.setColor(colorOf(name));
                g.fillRect(x + 1, top, x2 - x - 1, 40);

                // name inside the block, or above it if the block is too narrow
                g.setFont(new Font("Segoe UI", Font.BOLD, 12));
                boolean fits = g.getFontMetrics().stringWidth(name) <= x2 - x - 2;
                if (!fits) g.setFont(new Font("Segoe UI", Font.BOLD, 10));
                int w = g.getFontMetrics().stringWidth(name);
                g.setColor(fits ? (idle ? Color.DARK_GRAY : Color.WHITE) : Color.BLACK);
                g.drawString(name, (x + x2 - w) / 2, fits ? top + 25 : top - 4);
            }
        }
    }

    // Test this screen on its own
    public static void main(String[] args) {
        JFrame frame = new JFrame("SRTF");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(new SRTFPanel());
        frame.setSize(1250, 850);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
