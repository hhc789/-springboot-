# 智慧停车场管理系统

基于 Spring Boot + MyBatis + MySQL + Vue 3 + Element Plus 的智慧停车场管理后台。

## 技术栈

- **后端**: JDK 1.8、Spring Boot 2.7、MyBatis、MySQL 8、JWT
- **前端**: Vue 3、Vite、Element Plus、ECharts、Axios
- **样式**: 商业蓝灰主题，无绿色配色

## 目录结构

```
├── backend/          # 后端 (Spring Boot)
├── frontend/         # 前端 (Vue 3)
├── sql/              # 数据库脚本
│   ├── init_database.sql
│   ├── schema.sql
│   └── data_admin.sql
├── 功能需求.txt
└── README.md
```

## 快速开始

### 1. 数据库

创建库并执行建表与初始化数据：

```bash
mysql -u root -p < sql/init_database.sql
mysql -u root -p parking_management < sql/schema.sql
mysql -u root -p parking_management < sql/data_admin.sql
```

修改 `backend/src/main/resources/application.yml` 中的数据库连接（用户名、密码等）。

### 2. 后端

```bash
cd backend
mvn spring-boot:run
```

默认端口：`8080`，接口前缀：`/api`。

### 3. 前端

```bash
cd frontend
npm install
npm run dev
```

浏览器访问：`http://localhost:5173`。

### 4. 默认账号

- 用户名：`admin`
- 密码：`123456`

（需先执行 `sql/data_admin.sql` 初始化管理员）

## 功能模块

- **运营驾驶舱**: 今日营收、订单数、在场车辆、收入趋势、车位热度
- **分区/车位**: 分区与车位 CRUD、批量生成车位
- **车辆进出**: 入场、出场、计费、模拟支付
- **计费规则**: 按小时/按次/分段等规则配置
- **预约管理**: 预约列表、新增、取消
- **月卡管理**: 月卡套餐、我的月卡
- **优惠券**: 优惠券 CRUD
- **黑名单**: 车牌黑名单
- **停车订单 / 进出记录**: 分页查询
- **财务报表**: 按日期收入统计与图表
- **系统管理**: 用户、角色、RBAC

## 开发任务说明

开发按以下顺序完成：

1. 后端基础：Spring Boot + MyBatis + MySQL + JWT + 统一响应
2. 后端：用户/角色/登录/RBAC、车牌绑定
3. 后端：分区/车位/计费规则 CRUD
4. 后端：入场/出场/订单/支付模拟、预约/月卡/优惠券/黑名单
5. 后端：驾驶舱统计、财务报表、车位热度 API
6. 前端：Vue3 + Vite + Element Plus + 路由 + 布局 + 商业配色
7. 前端：登录、仪表盘 ECharts、用户/角色/分区/车位页
8. 前端：进出场、订单、计费、预约、月卡、优惠券、黑名单、统计页

## 许可证

仅供学习与毕业设计使用。
