package com.exam.ecommerce;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.*;

public class CartFrame extends JFrame {
    private DefaultListModel<CartItem> listModel;
    private JList<CartItem> itemList;
    private JTextField nameField;
    private JTextField priceField;
    private JLabel totalLabel;

    public CartFrame() {
        setTitle("购物车商品管理");
        setSize(480, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
    }

    /**
     * 请补全添加商品、删除选中商品以及刷新总价的逻辑
     */
    private void initUI() {
        setLayout(new BorderLayout(8, 8));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        nameField = new JTextField(10);
        priceField = new JTextField(6);
        JButton addButton = new JButton("添加商品");
        topPanel.add(new JLabel("商品名："));
        topPanel.add(nameField);
        topPanel.add(new JLabel("单价："));
        topPanel.add(priceField);
        topPanel.add(addButton);
        add(topPanel, BorderLayout.NORTH);

        listModel = new DefaultListModel<>();
        itemList = new JList<>(listModel);
        add(new JScrollPane(itemList), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton removeButton = new JButton("删除选中");
        totalLabel = new JLabel("总计：0.00 元");
        bottomPanel.add(removeButton);
        bottomPanel.add(totalLabel);
        add(bottomPanel, BorderLayout.SOUTH);

        // 请在此绑定 addButton 与 removeButton 的事件监听，并实现 refreshTotal()
    }
}
