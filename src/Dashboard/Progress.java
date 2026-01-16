package Dashboard;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import database.HabitDAO;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.chart.plot.PiePlot;
import java.awt.print.PrinterJob;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.Graphics2D;
import java.awt.Graphics;

public class Progress extends JPanel {

    private DefaultPieDataset pieDataset;
    private JPanel bottomPanel;
    private JTable table;
    private int userId;

    public Progress(int userId) {
        this.userId = userId;

        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(createChartPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);

        loadHabitProgress();
    }

    // ================= PIE CHART =================
    private JPanel createChartPanel() {
        pieDataset = new DefaultPieDataset();
        pieDataset.setValue("Completed", 0);
        pieDataset.setValue("Pending", 0);

        JFreeChart chart = ChartFactory.createPieChart(
                "Habit Progress",
                pieDataset,
                false,
                true,
                false
        );

        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setLabelGenerator(null);

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(600, 350));

        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.add(chartPanel);

        return panel;
    }


    // ================= TABLE =================
    private JPanel createTablePanel() {
        String[] columns = {"Name", "Completed (day)", "Pending"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        table = new JTable(model);
        table.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(table);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // ================= BOTTOM BUTTON =================
    private JPanel createBottomPanel() {
        JButton btnPrint = new JButton("Print");
        btnPrint.addActionListener(e -> printPanel(this));

        bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(btnPrint);

        return bottomPanel;
    }


    // Method to print any JPanel
    private void printPanel(JPanel panel) {
        // hide button before printing
        if (bottomPanel != null) {
            bottomPanel.setVisible(false);
            panel.revalidate();
            panel.repaint();
        }

        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("Print Habit Progress");

        job.setPrintable((graphics, pageFormat, pageIndex) -> {
            if (pageIndex > 0) return Printable.NO_SUCH_PAGE;

            Graphics2D g2d = (Graphics2D) graphics;
            g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());

            double scaleX = pageFormat.getImageableWidth() / panel.getWidth();
            double scaleY = pageFormat.getImageableHeight() / panel.getHeight();
            double scale = Math.min(scaleX, scaleY);
            g2d.scale(scale, scale);

            panel.printAll(g2d);
            return Printable.PAGE_EXISTS;
        });

        if (job.printDialog()) {
            try {
                job.print();
            } catch (PrinterException ex) {
                ex.printStackTrace();
            }
        }

        // show button again after printing
        if (bottomPanel != null) {
            bottomPanel.setVisible(true);
            panel.revalidate();
            panel.repaint();
        }
    }




    // ================= DATA =================
    private void loadHabitProgress() {
        int completed = HabitDAO.getHabitCount(userId, "Completed");
        int pending = HabitDAO.getHabitCount(userId, "Pending");

        pieDataset.setValue("Completed", completed);
        pieDataset.setValue("Pending", pending);

        loadTableData();
    }

    private void loadTableData() {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);

        HabitDAO.getHabitSummary(userId).forEach(h -> {
            model.addRow(new Object[]{
                    h.getName(),
                    h.getCompletedDays(),
                    h.getPendingDays()
            });
        });
    }


    public void refresh() {
        loadHabitProgress();
    }
}
