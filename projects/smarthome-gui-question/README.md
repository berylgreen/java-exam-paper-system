# GUI 编程：智能家居温控中控台 (智能家居系统)

某智能家居中控面板需要实现空调温度滑块调节、设备开关控制以及防误触关闭窗体确认功能。

请补全 `SmartHomeFrame` 类，要求如下：
(1) 使用 `JSlider(16, 30, 24)` 控制空调目标温度（显示主刻度间隔 2、绘制刻度线与标签），并绑定 `ChangeListener` 实时更新温度显示标签 `tempLabel`。
(2) 使用 `JToggleButton` 实现“客厅灯光”与“空调电源”两个开关按钮，点击切换文字为 `"客厅灯光：开"` / `"客厅灯光：关"` 及 `"空调电源：开"` / `"空调电源：关"`；当空调电源关闭时禁用温度滑块（`tempSlider.setEnabled(false)`），开启时恢复启用。
(3) 将窗体默认关闭操作设为 `JFrame.DO_NOTHING_ON_CLOSE`，并注册 `WindowAdapter` 重写 `windowClosing`：关闭窗口前弹出 `JOptionPane.showConfirmDialog` 确认框，用户选择 `YES_OPTION` 时调用 `dispose()` 退出。

**交互示例：**
- 关闭空调电源开关 → 滑块置灰不可拖动；重新开启并拖至 `20` → 温度标签实时显示 `目标温度：20 °C`
- 点击右上角关闭按钮 → 弹出“确定要退出智能家居中控台吗？”确认框