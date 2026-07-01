# 物流管理系统

基于 **Spring Boot 2.7 + Vue 3 + Element Plus** 的中等规模物流管理系统,涵盖订单、仓库、车辆、司机四大业务模块,以及工作台数据看板与物流轨迹跟踪。

## 技术栈

### 后端
- Spring Boot 2.7.18
- Spring Data JPA + Hibernate
- Spring Security + JWT
- MySQL 8.x
- Lombok、Bean Validation

### 前端
- Vue 3.3 (Composition API)
- Vite 5
- Element Plus 2.4
- Pinia 2.x (状态管理)
- Vue Router 4
- Axios + ECharts

## 功能模块

| 模块 | 功能 |
| --- | --- |
| 工作台 | 关键指标卡片、订单状态饼图、最近订单 |
| 订单管理 | 新增/编辑/删除、分页查询、状态流转、物流轨迹 |
| 仓库管理 | 仓库信息维护、容量使用率、状态管理 |
| 车辆管理 | 车辆档案、载重容积、司机绑定、状态管理 |
| 司机管理 | 司机档案、驾照信息、状态管理 |

## 目录结构

```
物流/
├── backend/                 # Spring Boot 后端
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/logistics/
│       │   ├── LogisticsApplication.java
│       │   ├── config/      # 安全/CORS 配置
│       │   ├── controller/  # REST 控制器
│       │   ├── service/     # 业务层
│       │   ├── repository/  # JPA 仓储
│       │   ├── entity/      # 实体
│       │   ├── dto/         # 数据传输对象
│       │   ├── common/      # 公共(响应/异常)
│       │   └── security/    # JWT 工具/过滤器
│       └── resources/
│           ├── application.yml
│           └── schema.sql
└── frontend/                # Vue 3 前端
    ├── package.json
    ├── vite.config.js
    └── src/
        ├── main.js / App.vue
        ├── api/             # 接口模块
        ├── stores/          # Pinia
        ├── router/
        ├── layouts/         # 主布局
        ├── views/           # 业务页面
        ├── styles/
        └── utils/
```

## 启动步骤

### 1. 准备数据库

```bash
# 创建数据库与初始数据
mysql -u root -p < backend/src/main/resources/schema.sql
```

> 默认账号:`admin` / `123456`、`user` / `123456`

### 2. 配置数据库连接(支持环境变量)

后端通过环境变量读取敏感配置,**不要**把真实密码直接写入 `application.yml`。启动前请设置:

**Windows PowerShell:**
```powershell
$env:DB_HOST="localhost"
$env:DB_PORT="3306"
$env:DB_NAME="logistics_db"
$env:DB_USER="root"
$env:DB_PASSWORD="你的密码"
$env:JWT_SECRET="随机32位以上字符串"
```

**Linux / macOS:**
```bash
export DB_HOST=localhost
export DB_PORT=3306
export DB_NAME=logistics_db
export DB_USER=root
export DB_PASSWORD=你的密码
export JWT_SECRET=随机32位以上字符串
```

也可在 `backend/src/main/resources/` 下新建 `application-local.yml` 覆盖默认值(已被 `.gitignore` 忽略):

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/logistics_db?...
    username: root
    password: 你的密码
logistics:
  jwt:
    secret: 你的密钥
```

### 3. 启动后端

```bash
cd backend
mvn spring-boot:run
# 或
mvn clean package && java -jar target/logistics-backend-1.0.0.jar
```

后端将运行在 `http://localhost:8080/api`。

### 4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端将运行在 `http://localhost:5173`。

### 5. 访问系统

打开浏览器访问 `http://localhost:5173`,使用 `admin / 123456` 登录。

## API 速查

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/auth/login` | 登录获取 Token |
| GET  | `/auth/me` | 当前用户信息 |
| GET  | `/dashboard/overview` | 工作台数据 |
| GET  | `/orders/page` | 订单分页 |
| POST | `/orders` | 创建订单 |
| PATCH | `/orders/{id}/status` | 更新订单状态 |
| GET  | `/orders/{id}/tracking` | 物流轨迹 |
| GET/POST/PUT/DELETE | `/warehouses/...` | 仓库 CRUD |
| GET/POST/PUT/DELETE | `/vehicles/...` | 车辆 CRUD |
| GET/POST/PUT/DELETE | `/drivers/...` | 司机 CRUD |

## 订单状态说明

- `PENDING` 待处理
- `PICKED_UP` 已揽件
- `IN_TRANSIT` 运输中
- `DELIVERING` 派送中
- `DELIVERED` 已签收
- `CANCELLED` 已取消

## 后续可扩展方向

- 短信/邮件通知
- 真实地图集成(高德/百度地图)展示轨迹
- 财务结算、对账模块
- 客户/承运商门户
- 数据导出(Excel/PDF)
- 操作日志审计
