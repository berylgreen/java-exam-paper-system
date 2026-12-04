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

    /**
     * 请补全所有控件的事件监听绑定与 recalculate() 实时核算逻辑
     */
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

        // 请在此为 4 个控件绑定监听器并调用 recalculate() 初始化显示
    }
}
