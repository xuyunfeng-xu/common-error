# error

通用错误处理框架 SDK，提供从 RPC 响应中提取错误码、按可配置规则匹配并转换
错误码/信息的能力。

## 模块结构

```
error-parent (com.xyf.common:error-parent)
│
├── error-core                    纯 Java，零框架依赖。领域模型 + SPI + 默
认实现
├── error-spring                  纯 Spring 集成（@EnableErrorSdk）
├── error-spring-boot-starter     Spring Boot 自动配置，配置文件驱动
└── error-dong-boot-starter       Dong Boot 扩展，DUCC 动态配置驱动
```

依赖方向：`dong-boot-starter → spring-boot-starter → error-spring → error-
core`

## 核心领域模型（error-core）

按职责分为 5 个领域层：

### 1. 错误表示层（code/）

| 类 | 定位 |
|----|------|
| `ErrorDetail` | 核心值对象。承载一次错误的完整语义：code、message、level
、reason、proposal，以及通过 `origin` 字段形成的错误链 |
| `ErrorCode` | 结构化错误码解析器。将 `APP-MODULE-X010203` 格式解析为 app
/module/责任方/分类/序列 |
| `ErrorElement` | 枚举（CODE / MESSAGE），标识错误的可操作元素 |

`ErrorDetail` 是整个系统的核心数据载体，贯穿 extract → convert 全流程。它
提供 `read(element)` / `write(element, value)` 的统一访问接口，使匹配和格
式化逻辑不需要关心具体字段名。

### 2. 配置模型层（config/）

描述"如何提取"和"如何转换"的规则数据：

```
ErrorExtractConfig          一个 RPC 响应类的提取规则
  ├── className             响应类全限定名
  ├── codeField             错误码字段名
  ├── messageField          错误信息字段名
  └── successCode           成功码（默认"0"，非此值即为错误）

ErrorConvertConfig          一条完整的转换规则
  ├── requestWhiteList      请求 URI 白名单（正则）
  ├── requestBlackList      请求 URI 黑名单（正则）
  ├── matchConfigList       匹配条件列表（AND 关系）
  └── formatConfigList      格式化动作列表

ErrorMatchConfig            单个匹配条件
  ├── target                匹配哪个元素（CODE / MESSAGE）
  ├── rule                  匹配规则值
  └── matchType             匹配方式（EQUALS / CONTAINS / REGEX 等）

ErrorFormatConfig           单个格式化动作
  ├── target                格式化哪个元素
  ├── formatType            格式化方式（NO_FORMAT / DEFAULT / BY_SEQUENCE
/ BY_NAME）
  ├── formatTemplate        模板字符串
  └── startPlaceholder/endPlaceholder
```

### 3. SPI 接口层（spi/）

定义三个扩展点，SDK 核心只依赖接口：

| 接口 | 职责 | 实现方 |
|------|------|--------|
| `ConfigSource` | 提供配置数据（拉取契约） | `InMemoryConfigSource`、DUCC
 bridge |
| `RequestContextProvider` | 获取当前请求标识（供白/黑名单匹配） | Spring
Web 实现 / 自定义 |
| `ExceptionTranslator` | 将 ErrorDetail 翻译为业务异常 | 宿主应用实现 |

### 4. 匹配与格式化策略层（match/ + format/）

**匹配器** — 策略模式：

```
IMatcher.match(rule, value) → MatchContext
  ├── EqualsIMatcher            精确匹配
  ├── EqualsIgnoreCaseIMatcher  忽略大小写
  ├── ContainsIMatcher          包含匹配
  └── RegexIMatcher             正则匹配（捕获组存入 MatchContext）
```

`MatchContext` 是匹配结果的上下文，携带：是否匹配、原始值、捕获组列表、命
名捕获组 Map。

**格式化器** — 策略模式：

```
Formatter.format(template, startPlaceholder, endPlaceholder, matchContext)
 → String
  ├── NoFormatter            透传原始值
  ├── DefaultFormatter       String.format 前缀格式化
  ├── SequenceFormatter      MessageFormat 按序号替换
  └── NameFormatter          按名称占位符替换
```

### 5. 服务门面层（impl/）

`ErrorService` — 对外唯一入口，封装两个核心操作：

```
ErrorService
  ├── extract(response)      从 RPC 响应对象提取错误（反射取字段值）
  └── convert(code, message) 按规则匹配并转换错误码/信息
```

`ErrorConverter` — 单条规则的转换引擎，执行流程：

```
输入: ErrorConvertConfig + ErrorDetail
  │
  ├── 1. 匹配阶段：遍历 matchConfigList，全部命中才继续（AND 语义）
  │     └── 每个 match 产生 MatchContext，按 ErrorElement 存入 map
  │
  ├── 2. 格式化阶段：遍历 formatConfigList
  │     └── 取对应 MatchContext + Formatter 生成新值
  │
  └── 3. 输出: copy 原 ErrorDetail，写入格式化后的值，返回新实例
```

## 核心处理流水线

```
RPC 响应对象
    │
    ▼
┌─────────────────────────────────────────┐
│  ErrorService.extract(response)         │  按类名查 ExtractConfig → 反射
取 code/message
└─────────────────────────────────────────┘
    │ ErrorDetail(code, message)
    ▼
┌─────────────────────────────────────────┐
│  ErrorService.convert(code, message)    │  遍历 ConvertConfig 列表
│    ├── 请求白/黑名单过滤               │
│    └── ErrorConverter.convert(...)      │  匹配 → 格式化 → 返回转换后 Er
rorDetail
└─────────────────────────────────────────┘
    │ 转换后的 ErrorDetail（或 null）
    ▼
  宿主应用（可选 ExceptionTranslator 抛异常）
```

## 快速接入

### Spring Boot 项目（配置文件驱动）

```xml
<dependency>
    <groupId>com.xyf.common</groupId>
    <artifactId>error-spring-boot-starter</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

```yaml
error-sdk:
  enabled: true
  extract-configs:
    "com.example.OrderResponse":
      code-field: code
      message-field: msg
      success-code: "0"
  convert-configs:
    - match-config-list:
        - target: CODE
          rule: "5001"
          match-type: EQUALS
      format-config-list:
        - target: MESSAGE
          format-type: BY_NAME
          format-template: "订单服务异常: ${message}"
```

### Dong Boot 项目（DUCC 动态配置）

```xml
<dependency>
    <groupId>com.xyf.common</groupId>
    <artifactId>error-dong-boot-starter</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

引入后自动通过 DUCC `@LafValue` 监听 `errorExtractConfigList` 和 `errorCon
vertConfigList` 配置项变更，实现热更新。

### 纯 Spring 项目

```xml
<dependency>
    <groupId>com.xyf.common</groupId>
    <artifactId>error-spring</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

```java
@Configuration
@EnableErrorSdk
public class AppConfig { }
```

## 设计特点

1. **SPI 解耦** — 核心不依赖任何框架，配置源/请求上下文/异常翻译全部可插拔
2. **拉取契约** — SDK 只读配置，集成方（yml / DUCC / Apollo）各自负责写入
3. **策略模式** — 匹配器和格式化器通过注册表扩展，Builder 暴露 `registerMa
tcher` / `registerFormatter`
4. **不可变输出** — `convert` 操作通过 `copy()` 产生新 ErrorDetail，不修改
输入
5. **错误链** — `ErrorDetail.origin` 支持嵌套，可追踪上游错误来源