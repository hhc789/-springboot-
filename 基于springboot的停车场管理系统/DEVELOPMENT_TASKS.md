# 智慧停车场管理系统 - 开发任务清单

按顺序完成，无需中途确认。

## 阶段一：后端基础

- [x] Spring Boot 2.7 项目结构、pom 依赖（MyBatis、MySQL、JWT、Validation、BCrypt）
- [x] application.yml 配置（数据源、MyBatis、JWT）
- [x] 统一响应 Result、ResultCode、BusinessException、GlobalExceptionHandler
- [x] JWT 工具类与拦截器，排除 /auth/login、/auth/register
- [x] CORS、WebMvc 配置

## 阶段二：用户与权限

- [x] 实体：SysUser、SysRole、UserVehicle
- [x] Mapper + XML：SysUserMapper、SysRoleMapper、SysUserRoleMapper、UserVehicleMapper
- [x] AuthService 登录/注册（BCrypt、JWT）、AuthController
- [x] SysUserService CRUD、角色分配、SysUserController、SysRoleController
- [x] UserVehicleController（用户绑定车牌，需登录）

## 阶段三：分区、车位、计费

- [x] 实体：ParkingZone、ParkingSpace、BillingRule
- [x] Mapper + XML：ParkingZoneMapper、ParkingSpaceMapper、BillingRuleMapper
- [x] ParkingZoneController、ParkingSpaceController（含批量生成车位）、BillingRuleController

## 阶段四：进出场与订单

- [x] 实体：ParkingEntryRecord、ParkingOrder
- [x] Mapper + XML：ParkingEntryRecordMapper、ParkingOrderMapper
- [x] ParkingEntryExitService：入场（黑名单校验、分配车位、预约/月卡识别）、出场（计费、生成订单）、支付
- [x] ParkingEntryExitController、ParkingOrderController、ParkingEntryRecordController

## 阶段五：预约、月卡、优惠券、黑名单

- [x] 实体：ParkingReservation、MonthlyCardType、UserMonthlyCard、Coupon、UserCoupon、Blacklist
- [x] 对应 Mapper + XML
- [x] ParkingReservationController、MonthlyCardController、CouponController、BlacklistController

## 阶段六：统计与报表

- [x] DashboardController：overview（今日营收、订单数、在场车辆）、revenue（按日收入）、heat（按小时入场）

## 阶段七：前端基础

- [x] Vue 3 + Vite + Element Plus 项目，package.json、vite.config.js（代理 /api）
- [x] 商业蓝灰主题（无绿色）：SCSS 变量、侧栏深色、卡片边框
- [x] axios 封装、请求/响应拦截（Token、401 跳转登录）
- [x] 路由配置、登录校验、API 模块（auth、user、role、zone、space、billingRule、entryExit、order、record、reservation、monthlyCard、coupon、blacklist、dashboard）

## 阶段八：前端页面

- [x] 登录页（用户名密码、Token 与用户信息存 localStorage）
- [x] 布局：侧栏菜单（运营驾驶舱、停车场、计费规则、系统管理、月卡、优惠券、黑名单、财务报表）、顶栏标题与退出
- [x] 运营驾驶舱：统计卡片、收入趋势图、车位热度图（ECharts）
- [x] 用户管理（分页、关键字、状态、新增/编辑、分配角色）
- [x] 角色管理（列表、新增/编辑）
- [x] 分区管理（列表、新增/编辑/删除、跳转车位）
- [x] 车位管理（按分区、列表、编辑、批量生成）
- [x] 计费规则（列表、新增/编辑/删除）
- [x] 车辆进出（入场/出场 Tab、车牌输入、出场后显示计费与模拟支付）
- [x] 停车订单、进出记录（分页、筛选）
- [x] 预约管理（分页、新增预约、取消）
- [x] 月卡管理（套餐 CRUD、我的月卡）
- [x] 优惠券（分页、CRUD）
- [x] 黑名单（分页、新增/编辑、解除）
- [x] 财务报表（日期范围、收入表格与图表）

## 数据库与初始化

- [x] init_database.sql、schema.sql（所有表）
- [x] data_admin.sql：管理员 admin / 123456（需自行生成 BCrypt 或首次通过注册创建）

---

所有任务已按上述顺序实现，可直接运行后端与前端进行联调。
