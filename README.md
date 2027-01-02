<p align="center">
  <img src="assets/logo.png" width="108" height="108" alt="Smart Island CN Logo" />
</p>

<h1 align="center">Smart Island CN</h1>

<p align="center">
  <strong>针对 <a href="https://github.com/agupta07505/SmartIsland">SmartIsland</a> 的中文翻译优化版，不含其他语言。</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android%208.0%2B-3DDC84?style=for-the-badge&labelColor=1e1e2e&logo=android&logoColor=white" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/License-GNU%20GPLv3-3b82f6?style=for-the-badge&labelColor=1e1e2e&logo=gnu&logoColor=white" alt="GNU GPLv3" />
  <a href="https://github.com/floruit-ex/SmartIsland_CN/actions/workflows/build.yml">
    <img src="https://img.shields.io/github/actions/workflow/status/floruit-ex/SmartIsland_CN/build.yml?branch=master&style=for-the-badge&labelColor=1e1e2e&label=CI&color=10b981&logo=githubactions&logoColor=white" alt="CI Build Status" />
  </a>
</p>

---

## Smart Island CN

[产品主页](https://floruit-ex.github.io/SmartIsland_CN/) · [使用指南](https://floruit-ex.github.io/SmartIsland_CN/guide/start.html) · [构建记录](https://github.com/floruit-ex/SmartIsland_CN/actions)

中文版主要开发者：**floruit-ex**。基于 Animesh Gupta 的 SmartIsland，提供简体中文界面。

- 紧凑窗口使用 Material 3 底栏，宽屏横向窗口使用侧栏。
- 「设置 → 通知与隐私」内提供 iFLY A9、A12、A12L、A13、A15 的机型选择与原生入口。A12 横屏默认顶部居中；其他型号按系统能力适配，未逐台实测。
- 「设置 → 扩展功能」提供可选 Root 设备工具。调整全局动画前会备份，卸载前请还原。
- 包名：`com.floruitapp.smartislandcn`。

## 功能

- 通知、媒体、通话、充电、计时器、导航等以灵动岛胶囊展示
- 手势操作：轻点展开、上滑清除、下滑小窗、左右切换
- 实时活动：外卖、网约车、下载进度
- 空闲小组件：时钟、天气、网速、下一闹钟
- 通知历史、备份恢复、Shizuku 一键授权等完整设置

## 隐私

不开放第三方卡片调用接口。可选的更新、天气、歌词和 VPN 位置查询会访问相应网络服务。开启通知历史后，记录保存在本机。

## 从源码构建

```bash
git clone https://github.com/floruit-ex/SmartIsland_CN.git
cd SmartIsland_CN
./gradlew assembleDebug
```

## 反馈

问题与建议请到本仓库 [Issues](https://github.com/floruit-ex/SmartIsland_CN/issues) 提交。

## 许可证

基于上游 [GNU GPL v3](LICENSE)。原版权声明 © 2026 Animesh Gupta 依许可证要求保留。
