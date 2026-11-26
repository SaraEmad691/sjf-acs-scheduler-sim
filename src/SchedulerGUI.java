import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class SchedulerGUI {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(SchedulerGUI::show);
    }

    private static void show() {
        JFrame window = new JFrame("CPU Scheduling Simulator");
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Color ink = new Color(26, 42, 59);
        Color muted = new Color(71, 88, 103);
        Color accent = new Color(0, 98, 105);
        Color border = new Color(210, 221, 228);

        JLabel title = new JLabel("CPU Scheduling Simulator");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        title.setForeground(ink);

        JComboBox<String> scheduler = new JComboBox<>(new String[]{"Preemptive SJF", "ACS"});
        scheduler.setSelectedIndex(1);
        JTextField cs = new JTextField("1", 4);
        JTextField quantum = new JTextField("3", 4);
        cs.setHorizontalAlignment(JTextField.CENTER);
        quantum.setHorizontalAlignment(JTextField.CENTER);
        scheduler.addActionListener(event -> quantum.setEnabled(scheduler.getSelectedIndex() == 1));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        controls.setBackground(Color.WHITE);
        controls.setBorder(BorderFactory.createLineBorder(border));
        controls.add(new JLabel("Scheduler"));
        controls.add(scheduler);
        controls.add(new JLabel("Context switch (CS)"));
        controls.add(cs);
        controls.add(new JLabel("Quantum (Q)"));
        controls.add(quantum);
        JButton run = new JButton("Run simulation");
        run.setBackground(accent);
        run.setForeground(Color.WHITE);
        run.setOpaque(true);
        run.setFont(run.getFont().deriveFont(Font.BOLD));
        controls.add(run);

        JTextArea processes = new JTextArea("0 5 4\n1 6 2\n4 4 3", 12, 22);
        processes.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        processes.setForeground(ink);
        processes.setMargin(new java.awt.Insets(8, 10, 8, 10));

        JPanel inputs = section("Processes", new JScrollPane(processes), border);
        JLabel hint = new JLabel("Arrival   Burst   Priority");
        hint.setForeground(muted);
        inputs.add(hint, BorderLayout.SOUTH);

        JTable metrics = resultsTable(ink, border);
        JTable timeline = resultsTable(ink, border);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Process metrics", new JScrollPane(metrics));
        tabs.addTab("Timeline", new JScrollPane(timeline));

        JLabel averages = new JLabel();
        averages.setForeground(accent);
        averages.setFont(averages.getFont().deriveFont(Font.BOLD));
        JPanel results = section("Results", tabs, border);
        results.add(averages, BorderLayout.SOUTH);

        run.addActionListener(event -> {
            try {
                boolean acs = scheduler.getSelectedIndex() == 1;
                int cost = Integer.parseInt(cs.getText().trim());
                int q = acs ? Integer.parseInt(quantum.getText().trim()) : 1;
                SchedulerResult result = simulate(acs, cost, q, processes.getText());
                metrics.setModel(metricsModel(result));
                timeline.setModel(timelineModel(result));
                averages.setText(String.format(Locale.ROOT,
                        "Average waiting: %.2f     Average turnaround: %.2f",
                        Calculate.avgWaiting(result.getTasks()), Calculate.avgTurnaround(result.getTasks())));
            } catch (NumberFormatException error) {
                JOptionPane.showMessageDialog(window, "Enter whole numbers for CS, Q and process values.");
            } catch (IllegalArgumentException error) {
                JOptionPane.showMessageDialog(window, error.getMessage());
            }
        });

        JPanel header = new JPanel(new BorderLayout(0, 12));
        header.setOpaque(false);
        header.add(title, BorderLayout.NORTH);
        header.add(controls, BorderLayout.SOUTH);

        JPanel workspace = new JPanel(new BorderLayout(12, 0));
        workspace.setOpaque(false);
        workspace.add(inputs, BorderLayout.WEST);
        workspace.add(results, BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBackground(new Color(241, 246, 248));
        content.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        content.add(header, BorderLayout.NORTH);
        content.add(workspace, BorderLayout.CENTER);
        window.setContentPane(content);
        window.getRootPane().setDefaultButton(run);
        window.pack();
        window.setMinimumSize(new Dimension(790, 410));
        window.setLocationRelativeTo(null);
        window.setVisible(true);
        run.doClick();
    }

    private static JPanel section(String title, JComponent body, Color border) {
        JPanel panel = new JPanel(new BorderLayout(0, 7));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(border),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));

        JLabel heading = new JLabel(title);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 15f));
        panel.add(heading, BorderLayout.NORTH);
        panel.add(body, BorderLayout.CENTER);
        return panel;
    }

    private static JTable resultsTable(Color ink, Color border) {
        JTable table = new JTable();
        table.setPreferredScrollableViewportSize(new Dimension(565, 280));
        table.setFillsViewportHeight(true);
        table.setRowHeight(24);
        table.setForeground(ink);
        table.setGridColor(border);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(table.getTableHeader().getFont().deriveFont(Font.BOLD));
        return table;
    }

    static SchedulerResult simulate(boolean acs, int cs, int quantum, String input) {
        if (cs < 0 || quantum <= 0) {
            throw new IllegalArgumentException("CS must be nonnegative and Q must be positive.");
        }
        if (input.isBlank()) {
            throw new IllegalArgumentException("Enter at least one process.");
        }
        String[] lines = input.strip().split("\\R");
        Task[] tasks = new Task[lines.length];
        long totalBurst = 0;
        int latestArrival = 0;
        for (int i = 0; i < lines.length; i++) {
            String[] values = lines[i].trim().split("\\s+");
            if (values.length != 3) {
                throw new IllegalArgumentException("Line " + (i + 1) + " needs arrival, burst and priority.");
            }
            int arrival = Integer.parseInt(values[0]);
            int burst = Integer.parseInt(values[1]);
            int priority = Integer.parseInt(values[2]);
            if (arrival < 0 || burst <= 0) {
                throw new IllegalArgumentException("Line " + (i + 1) + " needs a nonnegative arrival and a positive burst.");
            }
            tasks[i] = new Task("P" + (i + 1), arrival, burst, priority);
            latestArrival = Math.max(latestArrival, arrival);
            totalBurst += burst;
        }

        // Keep runs short enough for the window to stay responsive.
        if (latestArrival + totalBurst + 2L * tasks.length * cs > 10_000) {
            throw new IllegalArgumentException("Enter a smaller workload for the GUI.");
        }
        Scheduler scheduler = acs ? new ACSScheduler() : new SJFScheduler();
        return scheduler.start(tasks, cs, quantum);
    }

    static DefaultTableModel metricsModel(SchedulerResult result) {
        DefaultTableModel rows = readOnlyModel("Process", "Arrival", "Burst", "Finish",
                "Waiting", "Turnaround", "Response");
        for (Task task : result.getTasks()) {
            rows.addRow(new Object[]{task.getName(), task.getArrivalTime(), task.getBurstTime(),
                    task.finishTime, task.getWaitingTime(), task.getTurnaroundTime(), task.getResponseTime()});
        }
        return rows;
    }

    static DefaultTableModel timelineModel(SchedulerResult result) {
        DefaultTableModel rows = readOnlyModel("Process", "Start", "End", "Duration");
        for (TimeSegment segment : result.getSegments()) {
            String process = switch (segment.getStatus()) {
                case RUNNING_TASK -> segment.getTask().getName();
                case CONTEXT_SWITCH -> "CS";
                case IDLE -> "Idle";
            };
            int start = segment.getStartTime();
            int end = segment.getEndTime();
            rows.addRow(new Object[]{process, start, end, end - start});
        }
        return rows;
    }

    private static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                return column == 0 ? String.class : Integer.class;
            }
        };
    }
}
