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

## 这是什么

本仓库是 [Animesh Gupta 的 SmartIsland](https://github.com/agupta07505/SmartIsland) 的**中文翻译优化版**：

- 界面与说明文案全部重译为自然的简体中文（直接替换原文案，不是机翻）
- 提取了上游散落在代码里的硬编码英文文案并中文化
- 仅简体中文，不含其他任何语言
- 应用 UI 全量采用标准 Material 3 组件与配色（Material You 动态取色）
- 应用名：Smart Island CN；包名：`com.floruitapp.smartislandcn`

灵动岛悬浮层本身的功能、手势与动画与上游保持一致，未做行为改动。

## 功能

- 通知、媒体、通话、充电、计时器、导航等以灵动岛胶囊展示
- 手势操作：轻点展开、上滑清除、下滑小窗、左右切换
- 实时活动：外卖、网约车、下载进度
- 空闲小组件：时钟、天气、网速、下一闹钟
- 通知历史、备份恢复、Shizuku 一键授权等完整设置

## 隐私

所有数据仅在本机处理，无账号、无统计、无云端。网络请求仅为获取 GitHub 仓库更新的未认证只读查询。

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
