package com.exam.hospital;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class TriageFrame extends JFrame {
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField patientField;
    private JComboBox<String> deptComboBox;
    private int nextNumber = 101;

    public TriageFrame() {
        setTitle("门诊挂号叫号系统");
        setSize(560, 340);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
    }

    /**
     * 请补全新增挂号、叫号更新状态以及删除选中行的事件逻辑
     */
    private void initUI() {
        setLayout(new BorderLayout(8, 8));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        patientField = new JTextField(10);
        deptComboBox = new JComboBox<>(new String[]{"内科", "外科", "儿科"});
        JButton addButton = new JButton("新增挂号");
        topPanel.add(new JLabel("患者姓名："));
        topPanel.add(patientField);
        topPanel.add(new JLabel("科室："));
        topPanel.add(deptComboBox);
        topPanel.add(addButton);
        add(topPanel, BorderLayout.NORTH);

        String[] columns = {"挂号单号", "患者姓名", "科室", "状态"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton callButton = new JButton("叫号就诊");
        JButton deleteButton = new JButton("删除记录");
        bottomPanel.add(callButton);
        bottomPanel.add(deleteButton);
        add(bottomPanel, BorderLayout.SOUTH);

        // 请在此为 addButton、callButton、deleteButton 绑定事件逻辑
    }
}
