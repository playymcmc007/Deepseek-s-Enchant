**此移植版本及以下原说明文件由[Emberstar1201](https://github.com/Emberstar1201)提供并进行合并。————playymcmc007**

# Deepseek's Enchant — NeoForge 1.21.1 移植版

> **重要声明：我不是原作者。**
>
> 本工程是把 [playymcmc007](https://github.com/playymcmc007) 的《DeepSeek的附魔》(Deepseek's Enchant) 从
> 1.20.1 Forge 移植到 1.21.1 NeoForge 的**第三方版本**，移植行为已获得原作者授权。
> 附魔的创意、设计、命名与原始实现均属于原作者；原始代码由原作者在 DeepSeek 辅助下完成。
> 本移植版只是在新的 Minecraft / NeoForge API 上重新实现同一套玩法，不代表原作者发布或认可其质量。

---

## 当前状态：已停止维护（弃坑）

这个 1.21.1 版本**不保证继续更新，也不保证修复 bug**。

原因很实际：我自己也有模组需要持续更新，精力有限，没有余力把这个移植版长期维护下去。
把它放出来只是希望高版本玩家能继续玩到这些附魔，而不是承诺一个长期项目。

因此请玩家们：

- **自重使用**：可能出现崩溃、数值异常、与其他模组冲突等问题，请自行评估风险；
- 遇到问题可以先看下面的“已知差异”，但**不要期待作者或我会修**；
- 欢迎自行 Fork、修 bug、继续移植到更新的版本，只要遵守下面的许可证与署名要求。

---

## 许可证与署名

- 本移植版采用 **MIT License**，该许可安排是我与原作者沟通后确定的，见 [LICENSE](LICENSE)。
- **请尽量保留原作者姓名与项目名**：`playymcmc007` / *Deepseek's Enchant*，并在修改或再分发时保留本 README 与 LICENSE 中的版权声明。
- 上游原版仓库（1.20.1 Forge）：**https://github.com/playymcmc007/Deepseek-s-Enchant**
- 本移植版不是原版仓库的一部分，请**不要把它当成原版**提交 issue 或冒充上游发布；涉及原版玩法与创意的反馈请提交到上面的正确仓库。
- 原版 README 中的规则（例如投稿附魔需保证 80% 内容由 DeepSeek 制作）仍然适用于它自己的项目，与本移植版无关。

---

## 版本与依赖

| 项目 | 版本 |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.268 |
| Java | 21 |
| 构建工具 | Gradle 9.2.1 + ModDevGradle 2.0.148 |
| 模组 ID | `deepseeksenchant` |

## 构建与运行

```bash
# 开发客户端
./gradlew runClient

# 开发服务端
./gradlew runServer

# 打包（输出 build/libs/deepseeksenchant-1.2.0.jar）
./gradlew build
```

游玩时把打出的 jar 放入 `mods` 文件夹，并安装对应版本的 NeoForge 即可。

---

## 移植说明（给想接手的人）

1.21.1 的 API 变化很大，这次移植的核心改动：

- **附魔改为数据驱动**：1.21 起附魔是数据包注册表，不能再继承 `Enchantment`。
  28 个附魔的能力定义迁移到 `src/main/resources/data/deepseeksenchant/enchantment/*.json`，
  互斥关系用 `exclusive_set` 标签，能否出现在附魔台 / 村民交易 / 战利品由 `in_enchanting_table`、
  `tradeable`、`non_treasure`、`curse` 等标签控制。
- **Java 类只保留事件逻辑**：原附魔类拆分后只保留静态事件处理，统一通过 `ModEnchantments` 读取附魔等级。
- **NBT → 数据组件**：`ItemStack` 的 NBT 已移除，自定义数据统一走 `CUSTOM_DATA` 组件（见 `StackData`）；
  反刍食物的数值改用 `FOOD` 组件，`Unbreakable` 改用 `DataComponents.UNBREAKABLE`。
- **事件 / 渲染 / 网络换代**：`LivingHurtEvent` 拆分为 `LivingIncomingDamageEvent` 与 `LivingDamageEvent`；
  HUD 改为 LayeredDraw 图层；`SimpleChannel` 改为 `CustomPacketPayload` + `PayloadRegistrar`。
- **Mixin**：通过 `neoforge.mods.toml` 的 `[[mixins]]` 声明，客户端专用 Mixin 放入 `client` 数组。

### 已知差异 / 待办

- **伪装附魔名失效**：旧版通过覆写 `getFullname` 随机显示别的附魔名，1.21 名称来自数据文件，无法覆写，该显示伪装已移除。
- **附加伤害时机**：祝福类改为在受击事件中叠加数值；混乱伤害在 `LivingDamageEvent.Post` 追加伤害并把
  `directEntity` 置空以避免递归，总伤害与旧版可能有细微差异。
- **BloodFeeding**：旧版外层类漏了事件订阅注解（砧台逻辑实际未生效），移植时补上，等同顺手修了一个 bug。
- **巨人树**：仍是 `Feature` + 命令/附魔触发，没有加入世界生成的 `configured_feature`。
- 其余功能（命令、配置项、语言键、物品、音效）保持与旧版一致。

---

## English

**I am not the original author.** This is a third-party port of *Deepseek's Enchant* by
[playymcmc007](https://github.com/playymcmc007) from 1.20.1 Forge to 1.21.1 NeoForge, made with the
original author's permission. All enchantment ideas, designs and the original implementation belong to
the original author. Upstream repository: https://github.com/playymcmc007/Deepseek-s-Enchant

**Status: unmaintained.** I have my own mods to keep updating and cannot maintain this port. It is
provided as-is: expect bugs, crashes or balance issues and do not expect fixes. Fork it if you want to
continue it.

**License:** MIT (agreed with the original author). Keep the original author's name and project name
when you modify or redistribute it. See [LICENSE](LICENSE).

Build with JDK 21: `./gradlew runClient`, `./gradlew runServer`, or `./gradlew build`.
