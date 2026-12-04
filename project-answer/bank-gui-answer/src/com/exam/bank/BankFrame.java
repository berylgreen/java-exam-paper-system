package com.exam.bank;

import java.awt.GridLayout;
import javax.swing.*;

public class BankFrame extends JFrame {
    private double balance;
    private JLabel balanceLabel;
    private JTextField amountField;
    private JButton depositButton;
    private JButton withdrawButton;

    public BankFrame(double initialBalance) {
        this.balance = initialBalance;
        setTitle("银行存取款系统");
        setSize(360, 220);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        setLayout(new GridLayout(4, 2, 10, 10));
        balanceLabel = new JLabel(String.format("%.2f 元", balance));
        amountField = new JTextField();
        depositButton = new JButton("存款");
        withdrawButton = new JButton("取款");

        add(new JLabel("当前余额："));
        add(balanceLabel);
        add(new JLabel("操作金额："));
        add(amountField);
        add(depositButton);
        add(withdrawButton);
        add(new JLabel("提示："));
        add(new JLabel("请输入大于 0 的数字"));

        depositButton.addActionListener(e -> handleTransaction(true));
        withdrawButton.addActionListener(e -> handleTransaction(false));
    }

    private void handleTransaction(boolean isDeposit) {
        String text = amountField.getText().trim();
        double amount;
        try {
            amount = Double.parseDouble(text);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "请输入有效的数字金额！", "输入错误", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (amount <= 0) {
            JOptionPane.showMessageDialog(this, "金额必须大于 0！", "输入错误", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (isDeposit) {
            balance += amount;
        } else {
            if (amount > balance) {
                JOptionPane.showMessageDialog(this, "余额不足，当前余额：" + String.format("%.2f", balance), "操作失败", JOptionPane.ERROR_MESSAGE);
                return;
            }
            balance -= amount;
        }
        updateBalanceLabel();
        amountField.setText("");
    }

    private void updateBalanceLabel() {
        balanceLabel.setText(String.format("%.2f 元", balance));
    }
}
