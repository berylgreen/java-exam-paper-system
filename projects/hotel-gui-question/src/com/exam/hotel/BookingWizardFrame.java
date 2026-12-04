package com.exam.hotel;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import javax.swing.*;

public class BookingWizardFrame extends JFrame {
    private static final String[] STEPS = {"STEP1", "STEP2", "STEP3"};
    private int currentStep = 0;
    private CardLayout cardLayout;
    private JPanel cardPanel;
    private JComboBox<String> roomComboBox;
    private JTextField guestField;
    private JLabel summaryLabel;

    public BookingWizardFrame() {
        setTitle("酒店预订向导");
        setSize(440, 240);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
    }

    /**
     * 请补全 CardLayout 三张卡片构建与上一步/下一步切换逻辑
     */
    private void initUI() {
        setLayout(new BorderLayout(8, 8));
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        JPanel step1 = new JPanel(new FlowLayout(FlowLayout.CENTER));
        roomComboBox = new JComboBox<>(new String[]{"标准间 - 280元/晚", "大床房 - 360元/晚", "套房 - 680元/晚"});
        step1.add(new JLabel("步骤1 - 选择房型："));
        step1.add(roomComboBox);

        JPanel step2 = new JPanel(new FlowLayout(FlowLayout.CENTER));
        guestField = new JTextField(14);
        step2.add(new JLabel("步骤2 - 入住人姓名："));
        step2.add(guestField);

        JPanel step3 = new JPanel(new FlowLayout(FlowLayout.CENTER));
        summaryLabel = new JLabel("请确认预订信息");
        step3.add(summaryLabel);

        cardPanel.add(step1, STEPS[0]);
        cardPanel.add(step2, STEPS[1]);
        cardPanel.add(step3, STEPS[2]);
        add(cardPanel, BorderLayout.CENTER);

        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton prevButton = new JButton("上一步");
        JButton nextButton = new JButton("下一步");
        navPanel.add(prevButton);
        navPanel.add(nextButton);
        add(navPanel, BorderLayout.SOUTH);

        // 请在此为 prevButton 和 nextButton 绑定切换卡片与汇总刷新逻辑
    }
}
