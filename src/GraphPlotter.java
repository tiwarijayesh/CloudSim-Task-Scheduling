package com.cloudsim.project;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;

import java.io.File;

public class GraphPlotter {

    public static void showGraph() {

        try {
            DefaultCategoryDataset dataset = new DefaultCategoryDataset();

            dataset.addValue(29.99, "High", "C0");
            dataset.addValue(33.99, "High", "C2");
            dataset.addValue(35.99, "High", "C4");

            dataset.addValue(65.99, "Low", "C1");
            dataset.addValue(73.99, "Low", "C3");
            dataset.addValue(77.99, "Low", "C5");

            JFreeChart chart = ChartFactory.createBarChart(
                    "Response Time Comparison",
                    "Cloudlet",
                    "Time",
                    dataset
            );

            File file = new File("graph.png");

            ChartUtils.saveChartAsPNG(file, chart, 800, 600);

            System.out.println("Graph saved as graph.png");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}