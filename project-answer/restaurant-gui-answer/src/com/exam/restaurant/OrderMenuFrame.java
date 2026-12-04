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

    private void initUI() {
        setLayout(new BorderLayout(8, 8));

        JMenuBar menuBar = new JMenuBar();
        JMenu dishMenu = new JMenu("点菜");
        addDishItem(dishMenu, "宫保鸡丁", 38);
        addDishItem(dishMenu, "鱼香肉丝", 32);
        addDishItem(dishMenu, "紫菜蛋花汤", 16);

        JMenu orderMenu = new JMenu("订单");
        JMenuItem clearItem = new JMenuItem("清空订单");
        clearItem.addActionListener(e -> {
            orderArea.setText("");
            totalAmount = 0;
            totalLabel.setText("当前总价：0 元");
        });
        JMenuItem exitItem = new JMenuItem("退出系统");
        exitItem.addActionListener(e -> dispose());
        orderMenu.add(clearItem);
        orderMenu.addSeparator();
        orderMenu.add(exitItem);

        menuBar.add(dishMenu);
        menuBar.add(orderMenu);
        setJMenuBar(menuBar);

        orderArea = new JTextArea();
        orderArea.setEditable(false);
        add(new JScrollPane(orderArea), BorderLayout.CENTER);

        totalLabel = new JLabel("当前总价：0 元");
        add(totalLabel, BorderLayout.SOUTH);
    }

    private void addDishItem(JMenu menu, String dishName, int price) {
        JMenuItem item = new JMenuItem(dishName + " (" + price + "元)");
        item.addActionListener(e -> {
            orderArea.append(dishName + " - " + price + "元\n");
            totalAmount += price;
            totalLabel.setText("当前总价：" + totalAmount + " 元");
        });
        menu.add(item);
    }
}
