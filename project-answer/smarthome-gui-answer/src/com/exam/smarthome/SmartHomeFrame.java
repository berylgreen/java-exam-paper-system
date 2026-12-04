package com.exam.smarthome;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;

public class SmartHomeFrame extends JFrame {
    private JSlider tempSlider;
    private JLabel tempLabel;
    private JToggleButton lightToggle;
    private JToggleButton acToggle;

    public SmartHomeFrame() {
        setTitle("智能家居温控中控台");
        setSize(460, 240);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));

        tempLabel = new JLabel("目标温度：24 °C", SwingConstants.CENTER);
        add(tempLabel, BorderLayout.NORTH);

        tempSlider = new JSlider(16, 30, 24);
        tempSlider.setMajorTickSpacing(2);
        tempSlider.setPaintTicks(true);
        tempSlider.setPaintLabels(true);
        add(tempSlider, BorderLayout.CENTER);

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        lightToggle = new JToggleButton("客厅灯光：关", false);
        acToggle = new JToggleButton("空调电源：开", true);
        controlPanel.add(lightToggle);
        controlPanel.add(acToggle);
        add(controlPanel, BorderLayout.SOUTH);

        tempSlider.addChangeListener(e ->
                tempLabel.setText("目标温度：" + tempSlider.getValue() + " °C"));

        lightToggle.addActionListener(e ->
                lightToggle.setText(lightToggle.isSelected() ? "客厅灯光：开" : "客厅灯光：关"));

        acToggle.addActionListener(e -> {
            boolean on = acToggle.isSelected();
            acToggle.setText(on ? "空调电源：开" : "空调电源：关");
            tempSlider.setEnabled(on);
            tempLabel.setText(on ? ("目标温度：" + tempSlider.getValue() + " °C") : "空调已关闭");
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int option = JOptionPane.showConfirmDialog(
                        SmartHomeFrame.this,
                        "确定要退出智能家居中控台吗？",
                        "退出确认",
                        JOptionPane.YES_NO_OPTION);
                if (option == JOptionPane.YES_OPTION) {
                    dispose();
                }
            }
        });
    }
}
