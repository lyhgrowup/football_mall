# Football Mall 足球商城小程序

这是一个基于 Java 后端 + 微信小程序的足球主题商城项目。

## 项目功能

- 足球商城首页
- 世界杯主队专区
- 手机号验证码登录
- 足球商品分类
- 秒杀活动
- 实时积分榜
- 世界杯进程树
- 购物车
- 订单管理
- 用户中心

## 技术栈

- 后端：Java、Spring MVC、MyBatis、MySQL
- 前端：微信小程序
- 数据接口：API-FOOTBALL
- 构建工具：Maven

## 项目特色

- 首页足球绿茵风格
- 支持世界杯国家队数据展示
- 支持真实足球积分数据接口
- 世界杯进程树可折叠展示

## 项目结构
~~~
platform
|--_sql 初始化数据库脚本
|--platform-admin 后台管理（打包发布此项目）
|--platform-api 微信小程序商城api接口
|--platform-common 公共模块
|--platform-gen 代码生成
|--platform-schedule 定时任务
|--uni-mall uniapp版商城
|--wx-mall 微信小程序原生商城
~~~

## 安装教程

* 配置环境（推荐jdk1.8、maven3.3、tomcat8、mysql5.7、redis4.0.1）
* 创建数据库
* 依次初始化sql脚本 
    * /_sql/platform.sql
    * /_sql/sys_region.sql
* 导入项目到IDE中
* 导入支付证书至/platform-admin/src/main/resources/cert/目录下（申请商户号、开通微信支付、下载支付证书）
* 修改配置文件 /platform-admin/src/main/resources/dev/platform.properties
    * jdbc.url
    * jdbc.username
    * jdbc.password
    * wx.appId
    * wx.secret
    * wx.mchId
    * wx.paySignKey
    * wx.notifyUrl
    * sms.validIp
    * mp.appId
    * mp.secret
    * mp.token
    * mp.aesKey
* 修改配置文件 /platform-admin/src/main/resources/j2cache.properties
    * redis.hosts
    * redis.password
* 启动redis服务
* 启动后台项目（参照<a href="https://doc.fly2you.cn/zh-CN/start/02.html#%E6%9C%AC%E5%9C%B0%E9%83%A8%E7%BD%B2">开发文档</a>）
* 打开微信开发者工具
* 导入 /wx-mall填写appId
* 修改 /wx-mall/config/api.js里API_BASE_URL的值
* 使用idea启动项目访问路径
    * [http://localhost:8080/platform-framework](http://localhost:8080/platform-framework)

### 购物车
![](https://platform-wxmall.oss-cn-beijing.aliyuncs.com/upload/20180727/8.png "购物车")
### 优惠券
![](https://platform-wxmall.oss-cn-beijing.aliyuncs.com/upload/20180727/10.png "优惠券")
### 小程序并联手机
![](https://platform-wxmall.oss-cn-beijing.aliyuncs.com/upload/20180727/11.png "并联手机")


