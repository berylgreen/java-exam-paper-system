package com.exam.logistics;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ItemEvent;
import javax.swing.*;

public class ShipmentTrackerFrame extends JFrame {
    private JComboBox<String> statusComboBox;
    private JProgressBar progressBar;
    private JLabel detailLabel;

    public ShipmentTrackerFrame() {
        setTitle("物流包裹进度追踪");
        setSize(440, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusComboBox = new JComboBox<>(new String[]{"已揽收", "运输中", "派送中", "已签收"});
        topPanel.add(new JLabel("物流节点："));
        topPanel.add(statusComboBox);
        add(topPanel, BorderLayout.NORTH);

        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setValue(25);
        add(progressBar, BorderLayout.CENTER);

        detailLabel = new JLabel("当前节点：已揽收（包裹已由网点揽收）");
        add(detailLabel, BorderLayout.SOUTH);

        statusComboBox.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                updateProgress((String) e.getItem());
            }
        });
    }

    private void updateProgress(String status) {
        switch (status) {
            case "已揽收":
                progressBar.setValue(25);
                detailLabel.setText("当前节点：已揽收（包裹已由网点揽收）");
                break;
            case "运输中":
                progressBar.setValue(50);
                detailLabel.setText("当前节点：运输中（正在发往目的地分拨中心）");
                break;
            case "派送中":
                progressBar.setValue(75);
                detailLabel.setText("当前节点：派送中（快递员正在派送）");
                break;
            case "已签收":
                progressBar.setValue(100);
                detailLabel.setText("当前节点：已签收（客户已确认收货）");
                break;
            default:
                break;
        }
    }
}
