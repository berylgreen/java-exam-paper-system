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

    /**
     * 请补全温度滑块监听、开关联动控制及 WindowAdapter 关闭二次确认逻辑
     */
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

        // 请在此补充 tempSlider、lightToggle、acToggle 及 WindowAdapter 监听逻辑
    }
}
