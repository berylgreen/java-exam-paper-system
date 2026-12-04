package com.exam.rental;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.*;

public class RentalCalculatorFrame extends JFrame {
    private static final int[] DAILY_RATES = {180, 320, 480};
    private JComboBox<String> carTypeCombo;
    private JSpinner daysSpinner;
    private JCheckBox insuranceCheck;
    private JCheckBox gpsCheck;
    private JTextArea detailArea;
    private JLabel totalLabel;

    public RentalCalculatorFrame() {
        setTitle("租车费用实时核算器");
        setSize(460, 340);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(4, 2, 8, 8));
        carTypeCombo = new JComboBox<>(new String[]{"经济型 - 180元/天", "SUV - 320元/天", "商务车 - 480元/天"});
        daysSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 30, 1));
        insuranceCheck = new JCheckBox("购买全险 (+50元/天)");
        gpsCheck = new JCheckBox("加配车载导航 (+20元/单)");

        formPanel.add(new JLabel("选择车型："));
        formPanel.add(carTypeCombo);
        formPanel.add(new JLabel("租期天数："));
        formPanel.add(daysSpinner);
        formPanel.add(new JLabel("保险选项："));
        formPanel.add(insuranceCheck);
        formPanel.add(new JLabel("增值设备："));
        formPanel.add(gpsCheck);
        add(formPanel, BorderLayout.NORTH);

        detailArea = new JTextArea();
        detailArea.setEditable(false);
        add(new JScrollPane(detailArea), BorderLayout.CENTER);

        totalLabel = new JLabel("应付总额：0.00 元");
        add(totalLabel, BorderLayout.SOUTH);

        carTypeCombo.addActionListener(e -> recalculate());
        daysSpinner.addChangeListener(e -> recalculate());
        insuranceCheck.addActionListener(e -> recalculate());
        gpsCheck.addActionListener(e -> recalculate());

        recalculate();
    }

    private void recalculate() {
        int idx = carTypeCombo.getSelectedIndex();
        int dailyRate = DAILY_RATES[idx];
        int days = ((Number) daysSpinner.getValue()).intValue();
        int insurancePerDay = insuranceCheck.isSelected() ? 50 : 0;
        int gpsFee = gpsCheck.isSelected() ? 20 : 0;

        double subtotal = (dailyRate + insurancePerDay) * days + gpsFee;
        boolean discounted = days >= 7;
        double finalTotal = discounted ? subtotal * 0.9 : subtotal;

        StringBuilder sb = new StringBuilder();
        sb.append("车型：").append(carTypeCombo.getSelectedItem()).append("\n");
        sb.append("租期：").append(days).append(" 天\n");
        sb.append("基础租金：").append(dailyRate * days).append(" 元\n");
        sb.append("全险费用：").append(insurancePerDay * days).append(" 元\n");
        sb.append("导航费用：").append(gpsFee).append(" 元\n");
        sb.append("折前小计：").append(String.format("%.2f 元", subtotal)).append("\n");
        sb.append("折扣政策：").append(discounted ? "满 7 天享 9 折" : "无折扣").append("\n");

        detailArea.setText(sb.toString());
        totalLabel.setText(String.format("应付总额：%.2f 元", finalTotal));
    }
}
