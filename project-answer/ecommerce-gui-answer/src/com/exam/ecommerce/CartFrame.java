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
        itemList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(itemList), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton removeButton = new JButton("删除选中");
        totalLabel = new JLabel("总计：0.00 元");
        bottomPanel.add(removeButton);
        bottomPanel.add(totalLabel);
        add(bottomPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> handleAdd());
        removeButton.addActionListener(e -> handleRemove());
    }

    private void handleAdd() {
        String name = nameField.getText().trim();
        String priceText = priceField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入商品名称！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        double price;
        try {
            price = Double.parseDouble(priceText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "请输入有效的商品单价！", "输入错误", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (price <= 0) {
            JOptionPane.showMessageDialog(this, "单价必须大于 0！", "输入错误", JOptionPane.WARNING_MESSAGE);
            return;
        }
        listModel.addElement(new CartItem(name, price));
        nameField.setText("");
        priceField.setText("");
        refreshTotal();
    }

    private void handleRemove() {
        int idx = itemList.getSelectedIndex();
        if (idx == -1) {
            JOptionPane.showMessageDialog(this, "请先选择要删除的商品！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        listModel.remove(idx);
        refreshTotal();
    }

    private void refreshTotal() {
        double sum = 0.0;
        for (int i = 0; i < listModel.size(); i++) {
            sum += listModel.get(i).getPrice();
        }
        totalLabel.setText(String.format("总计：%.2f 元", sum));
    }
}
