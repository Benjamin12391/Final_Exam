package at.fvie.swingapp.gui;

import at.fvie.swingapp.dao.ItemDAO;
import at.fvie.swingapp.entity.Item;
import at.fvie.swingapp.util.DataInitializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import com.lowagie.text.Document;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfTemplate;
import com.lowagie.text.pdf.PdfWriter;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.io.File;
import java.io.FileOutputStream;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class MainFrame extends JFrame {
    private final ItemDAO itemDAO = new ItemDAO();
    private JFreeChart chart;

    public MainFrame() {
        setTitle("Swing Application with Database & Chart");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        try {
            DataInitializer.initializeDataIfNeeded();
        } catch (Exception e) {
            e.printStackTrace();
            // GUI notification for critical init error
            SwingUtilities.invokeLater(() -> 
                JOptionPane.showMessageDialog(null, "Critical error during data initialization: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE)
            );
        }

        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // Create Chart
        chart = createChart();
        ChartPanel chartPanel = new ChartPanel(chart);
        add(chartPanel, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel();
        JButton exportPdfBtn = new JButton("Export as PDF");
        JButton exportJsonBtn = new JButton("Export");
        JButton refreshBtn = new JButton("Refresh Chart");

        exportPdfBtn.addActionListener(e -> exportToPdf());
        exportJsonBtn.addActionListener(e -> exportToJson());
        refreshBtn.addActionListener(e -> refreshChart());

        buttonPanel.add(exportPdfBtn);
        buttonPanel.add(exportJsonBtn);
        buttonPanel.add(refreshBtn);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void refreshChart() {
        getContentPane().removeAll();
        initUI();
        revalidate();
        repaint();
    }

    private JFreeChart createChart() {
        List<Item> items;
        try {
            items = itemDAO.getAllItems();
        } catch (Exception e) {
            items = List.of();
            System.err.println("Failed to fetch items for chart: " + e.getMessage());
        }

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        if (items.isEmpty()) {
            dataset.addValue(0, "Total Value", "No Data Available");
        } else {
            Map<String, Double> aggregatedData = items.stream()
                    .collect(Collectors.groupingBy(item -> item.getCategory() != null ? item.getCategory() : "Uncategorized",
                            Collectors.summingDouble(item -> item.getValue() != null ? item.getValue() : 0.0)));

            aggregatedData.forEach((category, totalValue) -> dataset.addValue(totalValue, "Total Value", category));
        }

        return ChartFactory.createBarChart(
                "Total Value by Category",
                "Category",
                "Value",
                dataset,
                PlotOrientation.VERTICAL,
                true, true, false);
    }

    private void exportToPdf() {
        File outputDir = new File("output");
        if (!outputDir.exists()) outputDir.mkdir();

        File file = new File(outputDir, "chart_export.pdf");
        int width = 500;
        int height = 400;

        try {
            Document document = new Document(new com.lowagie.text.Rectangle(width, height));
            PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(file));
            document.open();
            PdfContentByte cb = writer.getDirectContent();
            PdfTemplate tp = cb.createTemplate(width, height);
            Graphics2D g2d = tp.createGraphics(width, height);
            Rectangle2D r2d = new Rectangle2D.Double(0, 0, width, height);
            chart.draw(g2d, r2d);
            g2d.dispose();
            cb.addTemplate(tp, 0, 0);
            document.close();
            JOptionPane.showMessageDialog(this, "PDF exported to " + file.getAbsolutePath());
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error exporting PDF: " + e.getMessage());
        }
    }

    private void exportToJson() {
        File outputDir = new File("output");
        if (!outputDir.exists()) outputDir.mkdir();

        File file = new File(outputDir, "data_export.json");
        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);

        try {
            List<Item> items = itemDAO.getAllItems();
            mapper.writeValue(file, items);
            JOptionPane.showMessageDialog(this, "JSON exported to " + file.getAbsolutePath());
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error exporting JSON: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame mf = new MainFrame();
            mf.setVisible(true);
        });
    }
}
