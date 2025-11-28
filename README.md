# HandGo 购物商城系统

## 系统概述
本系统是一个基于Spring Boot和Vue.js的前后端分离购物商城系统，包含商品管理、订单管理、用户管理等功能。

## 新增功能：高并发秒杀系统
本系统新增了高并发秒杀功能，支持万人同时抢购，解决了超卖和性能瓶颈问题。

### 秒杀系统技术栈
- 后端: Spring Boot, Spring Data JPA, Redis, MySQL
- 前端: Vue.js, Axios
- 部署: Docker, Docker Compose

### 秒杀系统功能特点
1. 商品预热：将商品信息提前加载到Redis中，提高系统性能
2. 库存扣减：使用Redis的原子操作扣减库存，防止超卖
3. 订单创建：使用数据库事务确保订单的一致性
4. 限流防刷：使用Redis记录用户的秒杀记录，防止重复秒杀
5. 高并发支持：使用Redis缓存热点数据，减轻数据库压力

### 秒杀系统部署步骤

#### 环境要求
- Docker
- Docker Compose

#### 构建和运行
1. 克隆项目到本地
```bash
git clone https://github.com/your-username/handgo.git
cd handgo
```

2. 构建项目
```bash
mvn clean package -DskipTests
```

3. 启动服务
```bash
docker-compose up -d
```

4. 访问秒杀系统
打开浏览器，访问http://localhost:8080/seckill.html

## 原有系统功能
- 商品管理
- 订单管理
- 用户管理
- 购物车管理
- 支付管理

## 技术栈
- 后端: Spring Boot, Spring Data JPA, MySQL
- 前端: Vue.js, Element UI
- 部署: Docker

## 作者
[Your Name]
