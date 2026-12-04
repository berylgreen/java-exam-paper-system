package com.exam.library;

import java.awt.GridLayout;
import javax.swing.*;

public class BorrowFormFrame extends JFrame {
    private JTextField bookNameField;
    private JComboBox<String> daysComboBox;
    private JCheckBox smsCheckBox;
    private JButton submitButton;
    private JButton resetButton;

    public BorrowFormFrame() {
        setTitle("图书借阅登记");
        setSize(380, 220);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
    }

    /**
     * 请补全表单提交校验与重置按钮事件逻辑
     */
    private void initUI() {
        setLayout(new GridLayout(4, 2, 10, 10));
        bookNameField = new JTextField();
        daysComboBox = new JComboBox<>(new String[]{"7天", "15天", "30天"});
        smsCheckBox = new JCheckBox("开启到期短信提醒");
        submitButton = new JButton("提交借阅");
        resetButton = new JButton("重置");

        add(new JLabel("图书名称："));
        add(bookNameField);
        add(new JLabel("借阅期限："));
        add(daysComboBox);
        add(new JLabel("提醒设置："));
        add(smsCheckBox);
        add(submitButton);
        add(resetButton);
        // 请在此为 submitButton 和 resetButton 添加 ActionListener
    }
}
