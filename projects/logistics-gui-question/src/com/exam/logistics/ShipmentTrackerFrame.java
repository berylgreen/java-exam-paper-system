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

    /**
     * 请补全 ItemListener 监听逻辑，根据选中阶段更新进度条与详情标签
     */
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

        // 请在此为 statusComboBox 注册 ItemListener，过滤 ItemEvent.SELECTED 并联动更新
    }
}
