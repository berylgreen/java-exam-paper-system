# GUI 编程：物流包裹进度追踪 (物流系统)

某物流调度系统需要一个包裹流转进度查看窗口，选择不同物流节点时自动联动更新进度条与说明文本。

请补全 `ShipmentTrackerFrame` 类，要求如下：
(1) 提供节点下拉框 `statusComboBox`，包含 4 个阶段：`"已揽收"`（25%）、`"运输中"`（50%）、`"派送中"`（75%）、`"已签收"`（100%）。
(2) 使用 `JProgressBar(0, 100)` 展示物流进度，开启百分比文字显示（`setStringPainted(true)`）。
(3) 为 `statusComboBox` 注册 `ItemListener`：当选项状态变为 `ItemEvent.SELECTED` 时，同步更新 `progressBar` 的进度值与 `detailLabel` 的节点描述。

**交互示例：**
- 切换下拉框至 `派送中` → 进度条更新为 `75%`，详情标签显示：`当前节点：派送中（快递员正在派送）`