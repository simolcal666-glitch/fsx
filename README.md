# 社区团购系统

一个完整的前后端分离的社区团购系统，包含用户端、团长端和管理端。

## 项目结构

```
fsx/
├── group-buying-backend/     # 后端项目 (Spring Boot 3.x)
└── group-buying-frontend/    # 前端项目 (Vue 3 + Element Plus)
```

## 技术栈

### 后端
- Spring Boot 3.2.x
- MyBatis Plus
- MySQL 8.x
- Spring Security + JWT
- Lombok

### 前端
- Vue 3
- Element Plus
- Pinia
- Vue Router
- Axios
- Vite

## 功能模块

- 用户系统：注册、登录、个人信息管理
- 商品系统：商品浏览、分类、搜索
- 拼团系统：发起拼团、参与拼团、成团管理
- 订单系统：下单、支付、物流、评价
- 团长系统：申请团长、订单管理、佣金管理
- 营销系统：优惠券、活动
- 后台管理：商品、订单、用户、数据统计

## 快速开始

### 后端启动

1. 配置数据库连接
2. 执行 `sql/init_complete.sql` 初始化数据库
3. 启动 Spring Boot 应用

```bash
cd group-buying-backend
mvn spring-boot:run
```

### 前端启动

```bash
cd group-buying-frontend
npm install
npm run dev
```

## 默认账号

- 管理员：admin / admin123
- 用户：user1 / 123456

## 数据库配置

- 数据库：group_buying
- 用户：root
- 密码：12345678
- 端口：3306

## License

MIT
