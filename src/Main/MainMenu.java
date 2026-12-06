/*
 * Main menu - opens the four scheduling screens
 * Owner: Diaz, Marcus Joaquin S. (Leader)
 */
package Main;

import java.awt.*;
import javax.swing.*;

import CSCAN.CSCANPanel;
import LOOK.LOOKPanel;
import SJF.SJFPanel;
import SRTF.SRTFPanel;

public class MainMenu extends JFrame {

    static final Color BG = new Color(0xF4F4F4);
    static final Color LINE = new Color(0xDDDDDD);

    // About screen info
    static final String SECTION = "3ITG";

    CardLayout cards = new CardLayout();
    JPanel screens = new JPanel(cards);
    JButton back = new JButton("← Main Menu");

    public MainMenu() {
        super("CPU and Disk Scheduling Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Back bar, shown only inside an algorithm screen
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, LINE));
        bar.add(back);
        bar.setVisible(false);
        back.addActionListener(e -> {
            cards.show(screens, "menu");
            bar.setVisible(false);
        });

        screens.add(menu(bar), "menu");
        screens.add(new SJFPanel(), "SJF");
        screens.add(new SRTFPanel(), "SRTF");
        screens.add(new LOOKPanel(), "LOOK");
        screens.add(new CSCANPanel(), "CSCAN");

        add(bar, BorderLayout.NORTH);
        add(screens, BorderLayout.CENTER);
        setSize(1250, 850);
        setLocationRelativeTo(null);
    }

    // The menu page
    JPanel menu(JPanel bar) {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(BG);

        // Title
        JLabel title = new JLabel("<html><div style='padding:10px 18px'>"
                + "<font size='6'><b>CPU and Disk Scheduling Simulator</b></font><br>"
                + "<font color='#666666'>ICS26012 Operating Systems &middot; " + SECTION + "</font></div></html>");
        title.setOpaque(true);
        title.setBackground(Color.WHITE);
        title.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, LINE));
        page.add(title, BorderLayout.NORTH);

        // Two groups side by side
        JPanel groups = new JPanel(new GridLayout(1, 2, 14, 0));
        groups.setOpaque(false);
        groups.add(card("CPU Scheduling",
                button("SJF", "Shortest Job First (non-preemptive)", "SJF", bar),
                button("SRTF", "Shortest Remaining Time First (preemptive)", "SRTF", bar)));
        groups.add(card("Disk Scheduling",
                button("LOOK", "Turns around at the last request", "LOOK", bar),
                button("C-SCAN", "Goes to the disk end, then jumps back", "CSCAN", bar)));

        // About and Exit
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottom.setOpaque(false);
        JButton about = new JButton("About");
        JButton exit = new JButton("Exit");
        about.addActionListener(e -> showAbout());
        exit.addActionListener(e -> System.exit(0));
        bottom.add(about);
        bottom.add(exit);

        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        body.add(groups, BorderLayout.NORTH);
        body.add(bottom, BorderLayout.SOUTH);
        page.add(body, BorderLayout.CENTER);
        return page;
    }

    // White box with a title and two buttons
    JPanel card(String title, JButton first, JButton second) {
        JPanel buttons = new JPanel(new GridLayout(2, 1, 0, 10));
        buttons.setOpaque(false);
        buttons.add(first);
        buttons.add(second);

        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE), BorderFactory.createEmptyBorder(14, 16, 16, 16)));
        card.add(new JLabel("<html><font size='5'><b>" + title + "</b></font></html>"), BorderLayout.NORTH);
        card.add(buttons, BorderLayout.CENTER);
        return card;
    }

    // Algorithm button: name in bold, short description under it
    JButton button(String name, String note, String screen, JPanel bar) {
        JButton b = new JButton("<html><div style='padding:6px'><font size='5'><b>" + name
                + "</b></font><br><font color='#666666'>" + note + "</font></div></html>");
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.addActionListener(e -> {
            cards.show(screens, screen);
            bar.setVisible(true);
        });
        return b;
    }

    void showAbout() {
        String text = "<html><div style='width:360px'>"
                + "<font size='5'><b>CPU and Disk Scheduling Simulator</b></font><br>"
                + "ICS26012 Operating Systems &middot; " + SECTION + "<br><br>"
                + "<b>Members</b><br>"
                + "Diaz, Marcus Joaquin S. &ndash; SRTF (Leader)<br>"
                + "Holganza, Daniel Lewis V. &ndash; SJF (Testing Lead)<br>"
                + "Ibañez, Katherine M. &ndash; LOOK (Documentation Lead)<br>"
                + "Tuggay, Christian Ryly &ndash; C-SCAN (Video Lead)<br><br>"
                + "<font color='#666666'>Submitted to Prof. Eugenia R. Zhuo, DIT</font></div></html>";
        JOptionPane.showMessageDialog(this, text, "About", JOptionPane.PLAIN_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainMenu().setVisible(true));
    }
}
