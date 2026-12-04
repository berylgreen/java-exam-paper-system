package com.exam.restaurant;

import java.awt.BorderLayout;
import javax.swing.*;

public class OrderMenuFrame extends JFrame {
    private JTextArea orderArea;
    private JLabel totalLabel;
    private int totalAmount = 0;

    public OrderMenuFrame() {
        setTitle("餐厅点单系统");
        setSize(440, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
    }

    /**
     * 请补全 JMenuBar/JMenu/JMenuItem 菜单栏构建及点菜、清空、退出事件逻辑
     */
    private void initUI() {
        setLayout(new BorderLayout(8, 8));

        orderArea = new JTextArea();
        orderArea.setEditable(false);
        add(new JScrollPane(orderArea), BorderLayout.CENTER);

        totalLabel = new JLabel("当前总价：0 元");
        add(totalLabel, BorderLayout.SOUTH);

        // 请在此创建 JMenuBar，添加“点菜”和“订单”两个 JMenu 及对应 JMenuItem 事件
    }
}
