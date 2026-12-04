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

    /**
     * 请补全界面布局与按钮事件监听逻辑：
     * 1. 设置 GridLayout(4, 2, 10, 10)
     * 2. 添加余额标签、金额输入框、存款按钮和取款按钮
     * 3. 绑定存款/取款事件并校验输入与余额
     */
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
        // 请在此补充按钮事件监听逻辑
    }

    private void updateBalanceLabel() {
        balanceLabel.setText(String.format("%.2f 元", balance));
    }
}
