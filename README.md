# NCM 音乐转换桌面版

基于 NCM2MP3 3.2.0 转换入口制作的桌面界面。支持批量处理 NCM 文件，并在一次运行中共用输出目录。

## 使用

从 Releases 下载与你的系统及处理器对应的压缩包。

| 系统 | 文件 |
| --- | --- |
| Windows 64 位 | NCM-windows-x64.zip |
| Windows ARM64 | NCM-windows-aarch64.zip |
| macOS Intel | NCM-mac-x64.tar.gz |
| macOS Apple 芯片 | NCM-mac-aarch64.tar.gz |
| Linux x64 | NCM-linux-x64.tar.gz |
| Linux ARM64 | NCM-linux-aarch64.tar.gz |

Windows 解压整个压缩包后双击 start.bat。macOS 和 Linux 解压后，在终端进入解压目录，执行：

    sh start.sh

macOS 和 Linux 首次启动会在当前目录解压自带运行时。Linux 需要桌面图形环境及系统常规图形库。运行目录需要可写。便携包自带 Eclipse Temurin Java 21，无需另装 Java。

1. 启动时选择本次运行的输出目录。
2. 添加一个或多个 NCM 文件，也可以拖入列表。
3. 点击开始转换。后续批次继续使用该目录。
4. 如需更换目录，点击选择目录。下次启动时重新选择。

已有同名输出会跳过。原始文件不会由新界面删除。输出格式由原转换入口决定。

## 从源码构建

需要 JDK 11 或更新版本及 PowerShell 7。将 JDK 的 javac 和 jar 加入 PATH，在项目根目录运行：

    pwsh -File scripts/build.ps1

生成文件位于 .build。使用本机 Java 启动：

    java -cp ".build/DesktopApp.jar;.build/NCM2MP3-3.2.0.jar" DesktopApp

macOS 和 Linux 的 classpath 分隔符使用冒号。

## 制作便携包

在 Windows 上使用 PowerShell 7、JDK 和系统 tar 命令运行：

    pwsh -File scripts/package.ps1

脚本会从 Eclipse Adoptium 下载各平台 Java 21 运行时，校验下载文件并生成 dist 下的压缩包。下载需要联网和足够的磁盘空间。

## 项目结构

- src：桌面界面源码
- lib：提供的 NCM2MP3 3.2.0 JAR
- packaging：各平台启动脚本和便携版说明
- scripts：构建和打包脚本

## 来源与许可

新界面通过原 JAR 的转换入口工作。原 JAR 的版权和许可归其权利人所有，使用及再分发前请确认获得相应授权。此项目未为原 JAR 授予新的许可。

Java 运行时来自 Eclipse Temurin，许可和第三方声明随运行时提供。项目不附带音乐文件，请仅处理有权使用的文件。

界面署名：lin。
