# Routine Companion - 日程安排系统

一个基于 Spring Boot + Vue 3 的前后端分离的日程安排和任务管理系统，帮助用户高效管理日常任务、工作计划和统计分析。

## 📋 项目简介

Routine Companion 是一个综合性的日程安排和任务管理系统，提供用户管理、任务管理、工作计划管理、字典数据管理以及多维度统计分析功能。系统采用前后端分离架构，前端使用 Vue 3 + TypeScript + Element Plus，后端使用 Spring Boot + MyBatis + MySQL。

### 核心特性

- ✅ **用户认证**：支持登录、注册、密码修改、用户信息管理
- ✅ **任务管理**：任务创建、查询、更新、删除，支持多条件筛选和状态跟踪
- ✅ **工作计划**：工作规划与管理，自动计算耗时，支持计划执行状态跟踪
- ✅ **字典数据**：系统字典配置管理，支持下拉选项动态配置
- ✅ **统计分析**：任务和计划的年度/月度统计，实时数据展示
- ✅ **数据可视化**：完成率、良好率等关键指标直观展示

## 🛠️ 技术栈

### 后端技术
- **框架**: Spring Boot 2.7.15
- **持久层**: MyBatis
- **数据库**: MySQL 8.0.33
- **分页插件**: PageHelper
- **工具类**: Lombok 1.18.30
- **JSON 处理**: Jackson（日期格式化）
- **JDK 版本**: Java 1.8
- **全局异常处理**: @RestControllerAdvice

### 前端技术
- **框架**: Vue 3
- **构建工具**: Vite
- **语言**: TypeScript
- **UI 组件库**: Element Plus
- **状态管理**: Pinia
- **HTTP 客户端**: Axios
- **路由**: Vue Router

## 📁 项目结构

```
routine-companion/
├── src/main/java/com/excellent/routinecompanion/
│   ├── bean/                    # 通用 Bean 类
│   │   ├── PageResult.java     # 分页结果封装
│   │   └── Result.java         # 统一响应封装
│   ├── common/                  # 公共常量
│   │   ├── CommonConstants.java
│   │   ├── ResultCode.java
│   │   └── StatusCode.java
│   ├── config/                  # 配置类
│   │   ├── CorsConfig.java     # 跨域配置
│   │   └── GlobalExceptionHandler.java  # 全局异常处理
│   ├── controller/              # 控制器层
│   │   ├── DictDataController.java      # 字典数据控制器
│   │   ├── DictDataTypeController.java  # 字典类型控制器
│   │   ├── StatisticsController.java    # 统计控制器
│   │   ├── TaskController.java          # 任务控制器
│   │   ├── UserController.java          # 用户控制器
│   │   └── WorkPlanController.java      # 工作计划控制器
│   ├── entity/                  # 实体类（包含显示字段）
│   │   ├── DictData.java       # 字典数据实体（typeCode, typeName）
│   │   ├── Task.java           # 任务实体（taskTypeName, strBeginDate等）
│   │   ├── User.java           # 用户实体（strEnrollDate）
│   │   └── WorkPlan.java       # 工作计划实体（taskName, planStateName等）
│   ├── mapper/                  # MyBatis Mapper 接口
│   │   ├── DictDataMapper.java
│   │   ├── TaskMapper.java
│   │   ├── UserMapper.java
│   │   └── WorkPlanMapper.java
│   ├── service/                 # 服务层接口
│   │   ├── impl/               # 服务层实现
│   │   │   ├── DictDataServiceImpl.java  # 字典转换逻辑
│   │   │   ├── TaskServiceImpl.java      # 任务数据转换
│   │   │   ├── UserServiceImpl.java      # 用户日期格式化
│   │   │   └── WorkPlanServiceImpl.java  # 计划数据转换
│   │   ├── DictDataService.java
│   │   ├── TaskService.java
│   │   ├── UserService.java
│   │   └── WorkPlanService.java
│   └── RoutineCompanionApplication.java  # 启动类
├── src/main/resources/
│   ├── mybatis/                 # MyBatis XML 映射文件
│   │   ├── DictDataMapper.xml
│   │   ├── TaskMapper.xml
│   │   ├── UserMapper.xml
│   │   └── WorkPlanMapper.xml
│   └── application.yml          # 应用配置文件（Jackson日期配置）
├── RoutineCompanion/            # 前端项目目录
│   ├── src/
│   │   ├── api/                # API 接口定义
│   │   ├── components/         # 组件
│   │   ├── router/             # 路由配置
│   │   ├── store/              # 状态管理
│   │   ├── types/              # TypeScript 类型定义
│   │   ├── utils/              # 工具函数（request.ts, auth.ts）
│   │   └── views/              # 页面视图
│   │       ├── analysis/       # 统计分析页面
│   │       │   ├── TaskExeMonthStatisticView.vue
│   │       │   ├── TaskExeStatisticView.vue
│   │       │   ├── WorkPlanExeMonthStatisticView.vue
│   │       │   └── WorkPlanExeStatisticView.vue
│   │       ├── basic/          # 基础数据管理页面
│   │       │   └── DictionaryManageView.vue
│   │       ├── task/           # 任务管理页面
│   │       │   ├── TaskManageView.vue
│   │       │   └── WorkPlanManageView.vue
│   │       └── user/           # 用户管理页面
│   │           └── UserListView.vue
│   ├── .env.development        # 开发环境变量
│   ├── .env.production         # 生产环境变量
│   └── vite.config.ts          # Vite 配置
├── sql/                         # 数据库脚本
│   └── init_database.sql       # 数据库初始化脚本
├── pom.xml                      # Maven 配置文件
└── README.md                    # 项目说明文档
```

## 🚀 快速开始

### 环境要求

- JDK 1.8+
- Maven 3.6+
- MySQL 8.0+
- Node.js 16+
- npm 或 yarn

### 数据库初始化

1. 创建数据库并导入初始数据：

```bash
mysql -u root -p < sql/init_database.sql
```

或者在 MySQL 客户端中执行：

```sql
source D:/routine-companion/routine-companion/sql/init_database.sql;
```

2. 修改 `src/main/resources/application.yml` 中的数据库连接配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/routine_db?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: 你的密码
```

### 后端启动

1. 进入项目根目录：

```bash
cd D:\routine-companion\routine-companion
```

2. 使用 Maven 编译并运行：

```bash
mvn spring-boot:run
```

或在 IntelliJ IDEA 中直接运行 `RoutineCompanionApplication.java`

3. 后端服务将在 `http://localhost:8080` 启动

### 前端启动

1. 进入前端目录：

```bash
cd RoutineCompanion
```

2. 安装依赖：

```bash
npm install
```

3. 启动开发服务器：

```bash
npm run dev
```

4. 前端服务将在 `http://localhost:3001` 启动

## 📖 功能模块

### 1. 用户管理
- 用户登录/登出
- 用户注册
- 个人信息查看
- 密码修改
- 用户列表管理（管理员）

### 2. 任务管理
- 任务新增/编辑/删除
- 任务查询（支持多条件筛选）
- 任务状态跟踪
- 任务优先级管理
- 任务类型分类

### 3. 工作计划管理
- 工作计划创建/编辑/删除
- 计划与任务关联
- 计划执行状态跟踪
- 计划时间管理（开始时间、结束时间、实际完成时间）
- 耗时统计

### 4. 字典数据管理
- 字典类型管理（任务类型、任务状态、计划状态、优先级）
- 字典数据维护（增删改查）
- 支持下拉选项配置
- 类型代码与名称自动转换

### 5. 统计分析
- **任务执行情况年度统计**
  - 真实数据库查询（非模拟数据）
  - 按任务状态分组统计
  - 完成率自动计算
  - 支持年份筛选
- **任务执行情况月度统计**
  - 按月展示任务分布
  - 可视化图表展示
- **工作计划执行情况年度统计**
  - 真实数据库查询（非模拟数据）
  - 按计划状态分组统计
  - 良好率自动计算（较好+好）
  - 支持年份筛选
- **工作计划执行情况月度统计**
  - 按月展示计划分布
  - 可视化图表展示

## 🔧 配置说明

### 后端配置 (application.yml)

```yaml
server:
  port: 8080                    # 后端端口

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/routine_db
    username: root
    password: 123456
  jackson:
    date-format: yyyy-MM-dd     # 日期格式配置
    time-zone: GMT+8
    
mybatis:
  mapper-locations: classpath:mybatis/*.xml
  configuration:
    map-underscore-to-camel-case: true  # 驼峰命名转换
```

### 前端配置 (.env.development)

```env
VITE_APP_BASE_API = '/api'     # API 基础路径
```

### Vite 代理配置 (vite.config.ts)

```typescript
server: {
  port: 3001,
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true
    }
  }
}
```

## 📡 API 接口说明

### 用户相关
- `POST /api/user/doLogin` - 用户登录
- `POST /api/user/doLogout` - 用户登出
- `GET /api/user/getUserById` - 获取用户详情
- `GET /api/user/getAllUsers` - 获取用户列表

### 任务相关
- `GET /api/task/getAllRecords` - 获取任务列表（分页，含显示字段转换）
- `GET /api/task/getRecordById` - 获取任务详情
- `GET /api/task/getRecordsByNameAsOptions` - 根据名称搜索任务
- `POST /api/task/add` - 新增任务
- `POST /api/task/update` - 更新任务
- `POST /api/task/delete` - 删除任务
- `GET /api/task/getTaskExeStatInfo` - 年度任务统计（真实数据）
- `GET /api/task/getMonthStatistic` - 月度任务统计

### 工作计划相关
- `GET /api/workPlan/getAllRecords` - 获取工作计划列表（分页，含显示字段转换）
- `GET /api/workPlan/getRecordById` - 获取计划详情
- `POST /api/workPlan/add` - 新增计划（自动计算耗时）
- `POST /api/workPlan/update` - 更新计划（自动重新计算耗时）
- `POST /api/workPlan/delete` - 删除计划
- `GET /api/workPlan/getWorkPlanExeStatInfo` - 年度计划统计（真实数据）
- `GET /api/workPlan/getMonthStatistic` - 月度计划统计

### 字典数据相关
- `GET /api/dictionary/getAllRecords` - 获取字典数据列表
- `GET /api/dictionary/getRecordById` - 获取字典详情
- `GET /api/dictionary/getRecordsAsOptions` - 获取字典选项
- `POST /api/dictionary/add` - 新增字典
- `POST /api/dictionary/update` - 更新字典
- `POST /api/dictionary/delete` - 删除字典
- `GET /api/dictDataType/getAllRecords` - 获取字典类型列表

## ⚠️ 常见问题

### 1. 前端调用 API 返回 404
**原因**: 前端 API 路径包含了 `/api` 前缀，而 axios baseURL 也配置为 `/api`，导致路径重复。

**解决**: 前端 API 调用时不要包含 `/api` 前缀，例如：
```typescript
// ❌ 错误
request.get('/api/user/getUserById')

// ✅ 正确
request.get('/user/getUserById')
```

### 2. MyBatis 参数绑定失败
**原因**: MyBatis XML 中的参数名与 Mapper 接口方法签名的参数名不一致。

**解决**: 确保 XML 中使用的参数名与接口定义完全一致，使用 `@Param` 注解明确参数名。

### 3. 数据库表不存在
**解决**: 执行 `sql/init_database.sql` 初始化数据库。

### 4. Lombok 编译错误
**原因**: Lombok 版本与 JDK 版本不兼容。

**解决**: 确保使用 Lombok 1.18.30+ 版本。

### 5. 统计页面不显示新增数据
**原因**: 统计接口返回的是模拟数据，没有从数据库查询。

**解决**: 已修复！统计接口现在使用真实的数据库查询：
- TaskController.getTaskExeStatInfo() - 从 task 表按状态分组统计
- WorkPlanController.getWorkPlanExeStatInfo() - 从 workplan 表按状态分组统计
- 重启后端服务即可看到最新数据

### 6. 前后端字段名不一致导致数据显示为空
**原因**: 前端期望的字段名与后端返回的字段名不匹配。

**解决**: 已在后端实体类中添加显示字段，并在 Service 层进行数据转换：
- Task: taskTypeName, strBeginDate, strEndDate, taskStateName
- WorkPlan: taskName, strBeginTime, strEndTime, strCompletionTime, planStateName
- User: strEnrollDate
- DictData: typeCode, typeName

## 📝 开发规范

### 后端规范
1. 所有 Controller 返回统一的 `Result` 对象
2. Service 层处理业务逻辑和数据转换
3. Mapper 层负责数据访问
4. 使用 `@Param` 注解明确 MyBatis 参数名
5. 实体类使用 Lombok 简化代码
6. 日期字段使用 `@JsonFormat` 注解格式化
7. 显示字段在 Service 层进行转换（字典代码→名称、Date→String）
8. 统计接口必须使用真实数据库查询，禁止返回模拟数据

### 前端规范
1. 使用 TypeScript 进行类型约束
2. API 调用统一在 `src/api/` 目录定义
3. 组件使用 Composition API (`<script setup>`)
4. 样式使用 scoped 避免污染
5. API 路径不包含 `/api` 前缀（由 baseURL 自动添加）
6. 日期选择器返回的 Date 对象需要格式化为字符串后再提交
7. 小时数根据开始时间和结束时间自动计算

## 🔄 部署说明

### 生产环境部署

1. **后端打包**:
```bash
mvn clean package -DskipTests
```

2. **运行 JAR 包**:
```bash
java -jar target/routine-companion-0.0.1-SNAPSHOT.jar
```

3. **前端打包**:
```bash
cd RoutineCompanion
npm run build
```

4. **部署前端**: 将 `dist/` 目录部署到 Nginx 或其他 Web 服务器

## 👨‍💻 作者

梁家鸿

## 📄 许可证

本项目仅供学习使用。

---

**最后更新时间**: 2026-06-09

## 📝 更新日志

### 2026-06-09
- ✅ 修复前后端字段名不一致问题（Task、WorkPlan、User、DictData）
- ✅ 实现字典数据自动转换（代码→名称）
- ✅ 实现日期格式化显示（Date→String）
- ✅ 实现工作计划耗时自动计算
- ✅ 修复统计接口返回模拟数据问题
- ✅ 添加全局异常处理器
- ✅ 优化 MyBatis 参数绑定
- ✅ 完善 Jackson 日期配置
