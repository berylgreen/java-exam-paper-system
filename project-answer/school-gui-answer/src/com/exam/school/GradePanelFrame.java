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

    private void initUI() {
        setLayout(new BorderLayout(8, 8));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        nameField = new JTextField(15);
        topPanel.add(new JLabel("学生姓名："));
        topPanel.add(nameField);
        add(topPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        gradeGroup = new ButtonGroup();
        String[] levels = {"优秀", "良好", "及格", "不及格"};
        for (String level : levels) {
            JRadioButton rb = new JRadioButton(level);
            rb.setActionCommand(level);
            if ("良好".equals(level)) {
                rb.setSelected(true);
            }
            gradeGroup.add(rb);
            centerPanel.add(rb);
        }
        add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton confirmButton = new JButton("确认评定");
        resultLabel = new JLabel("等待评定...");
        bottomPanel.add(confirmButton);
        bottomPanel.add(resultLabel);
        add(bottomPanel, BorderLayout.SOUTH);

        confirmButton.addActionListener(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请输入学生姓名！", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String grade = gradeGroup.getSelection().getActionCommand();
            resultLabel.setText("学生：" + name + " | 评定等级：" + grade);
        });
    }
}
