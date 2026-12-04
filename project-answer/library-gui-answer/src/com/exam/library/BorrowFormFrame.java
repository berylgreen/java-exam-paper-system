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

        submitButton.addActionListener(e -> handleSubmit());
        resetButton.addActionListener(e -> handleReset());
    }

    private void handleSubmit() {
        String bookName = bookNameField.getText().trim();
        if (bookName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入图书名称！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String days = (String) daysComboBox.getSelectedItem();
        String sms = smsCheckBox.isSelected() ? "是" : "否";
        String msg = String.format("借阅成功：%s | 期限：%s | 短信提醒：%s", bookName, days, sms);
        JOptionPane.showMessageDialog(this, msg, "登记成功", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleReset() {
        bookNameField.setText("");
        daysComboBox.setSelectedIndex(0);
        smsCheckBox.setSelected(false);
    }
}
