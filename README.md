# 原神祈愿模拟器

codex打造的离线 Android 应用\
第一次使用GitHub不太熟悉(/▽＼)\
使用 Java 和原生 Android Views。支持角色限定、常驻、武器限定祈愿，单抽、十连、自定义卡池、武器定轨、保底进度及本地历史记录。

## 打开项目

在 Android Studio 中选择 Open，打开包含 settings.gradle 的本目录。使用 JDK 17 或更新版本、Gradle 9.6、Android SDK 37 和 Android Gradle Plugin 9.5.3。首次同步需要下载依赖。若提示缺少 SDK，请在 SDK Manager 安装对应平台。随后选择设备运行。

命令行可使用已安装的 Gradle 执行 gradle assembleDebug。

## 模拟范围

默认名单为示例，可在各池的编辑窗口修改。名称用逗号分隔，组内等概率。限定角色池填写一个五星 UP，武器池填写两个五星 UP。常驻池的五星与四星名单可以直接编辑。切换武器定轨会清除命定值。修改武器 UP 名单也会清除命定值。各池独立保存进度，最近 300 次结果保存在本机，界面显示最近 30 次。

官方基础概率及硬保底采用角色和常驻五星 0.6% / 90 抽，武器五星 0.7% / 80 抽，四星或以上最多 10 抽。限定武器五星 UP 75%，定轨需要 1 点命定值。

软保底曲线采用社区常见估算。角色池采用自定义捕获明光模型。连续三次非保底判定歪出后，下一次非保底五星必出 UP；普通保底 UP 不重置连歪计数。示例卡池不随游戏版本自动更新。模拟器不连接游戏账号，不涉及真实支付。

## 参考

- https://genshin.hoyoverse.com/m/en/news/detail/125274
- https://support.hoyoverse.com/hc/en-us/articles/50333940684953-How-does-the-Wish-guarantee-system-work
- https://webstatic-sea.hoyoverse.com/genshin/event/e20190909gacha/index.html?gacha_id=38aa9125d7f6a5c4cdaceff8ac720b22ad9236b3&lang=en&region=os_asia

## 界面更新
采用原生 View 实现 Material 3 风格的色彩、圆角按钮、涟漪反馈和底部导航。页面通过窗口安全区域避让系统栏及屏幕缺口，支持横屏侧边缺口。

## 自定义抽数、仓库与图标
每池可输入 1 至 1000 抽。仓库按名称和星级汇总所有新祈愿结果，重置单池记录不会清空仓库。升级时会导入各池仍保留的历史记录，已被删除或超过历史保留上限的结果无法恢复。
图标使用自适应图标，Android 13 及以上支持启动器的主题图标功能时可随系统配色着色。Android 12 及以上界面使用系统动态色。


仓库页面提供重置入口，清空收藏数量时保留祈愿记录和保底进度。
