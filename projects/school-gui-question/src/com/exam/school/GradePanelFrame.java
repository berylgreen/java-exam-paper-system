package com.exam.school;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.*;

public class GradePanelFrame extends JFrame {
    private JTextField nameField;
    private ButtonGroup gradeGroup;
    private JLabel resultLabel;

    public GradePanelFrame() {
        setTitle("学生成绩评定");
        setSize(420, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
    }

    /**
     * 请补全 BorderLayout 分区布局、ButtonGroup 互斥单选按钮组以及确认按钮事件逻辑
     */
    private void initUI() {
        setLayout(new BorderLayout(8, 8));
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        nameField = new JTextField(15);
        topPanel.add(new JLabel("学生姓名："));
        topPanel.add(nameField);
        add(topPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        gradeGroup = new ButtonGroup();
        // 请在此添加 4 个 JRadioButton（优秀/良好/及格/不及格）并加入 gradeGroup
        add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton confirmButton = new JButton("确认评定");
        resultLabel = new JLabel("等待评定...");
        bottomPanel.add(confirmButton);
        bottomPanel.add(resultLabel);
        add(bottomPanel, BorderLayout.SOUTH);
        // 请在此为 confirmButton 添加 ActionListener
    }
}
