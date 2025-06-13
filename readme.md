# 📚 大学图书管理系统

[![Java](https://img.shields.io/badge/Java-17+-orange.svg)](https://www.oracle.com/java/)
[![Maven](https://img.shields.io/badge/Maven-3.6+-blue.svg)](https://maven.apache.org/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0+-blue.svg)](https://www.mysql.com/)
[![JSP](https://img.shields.io/badge/JSP-3.1+-green.svg)](https://jakarta.ee/specifications/pages/)
[![Servlet](https://img.shields.io/badge/Servlet-6.0+-green.svg)](https://jakarta.ee/specifications/servlet/)
[![TailwindCSS](https://img.shields.io/badge/TailwindCSS-3.0+-38B2AC.svg)](https://tailwindcss.com/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

一个基于老Java Web技术栈(JSP)开发的现代化图书管理系统，采用MVC架构模式，支持多角色权限管理，提供完整的图书借阅管理功能。

## 📸 系统截图

<table>
  <tr>
    <td align="center"><img src="assets/index.png" width="400"/><br><sub><b>首页 (PC)</b></sub></td>
<td align="center"><img src="assets/index-mobile.png" width="250"/><br><sub><b>首页 (Mobile)</b></sub></td>
  </tr>
  <tr>
    <td align="center"><img src="assets/book-detail.png" width="400"/><br><sub><b>图书详情</b></sub></td>
    <td align="center"><img src="assets/book-borrow.png" width="400"/><br><sub><b>图书借阅</b></sub></td>
  </tr>
  <tr>
    <td align="center"><img src="assets/dashboard-admin.png" width="400"/><br><sub><b>管理员仪表盘</b></sub></td>
    <td align="center"><img src="assets/book-management.png" width="400"/><br><sub><b>图书管理</b></sub></td>
  </tr>
  <tr>
    <td align="center"><img src="assets/admin-book-detail.png" width="400"/><br><sub><b>管理员图书详情</b></sub></td>
    <td align="center"><img src="assets/change-password.png" width="400"/><br><sub><b>修改密码</b></sub></td>
  </tr>
</table>

## ✨ 功能特性

### 🔐 用户管理
- **多角色权限系统**：学生、管理员、超级管理员三级权限
- **用户注册登录**：手机号注册，密码SHA256加密存储
- **记住登录状态**：支持自动登录功能
- **个人资料管理**：用户信息编辑、密码修改
- **用户状态管理**：账户激活、锁定、过期状态控制

### 📖 图书管理
- **图书信息管理**：ISBN、书名、作者、分类、位置等完整信息
- **图书状态跟踪**：可借阅、已借出、已预约状态管理
- **高级搜索功能**：支持多字段组合搜索和筛选
- **图书详情展示**：完整的图书信息展示页面
- **批量操作支持**：批量添加、编辑、删除图书

### 📋 借阅管理
- **借阅流程管理**：图书借阅、归还、续借、预约
- **逾期管理**：自动逾期检测和提醒
- **借阅历史**：完整的借阅记录查询
- **统计分析**：借阅数据统计和可视化展示
- **权限控制**：基于角色的操作权限管理

### 📊 数据统计
- **实时统计**：用户数量、图书数量、借阅统计
- **可视化展示**：图表展示借阅趋势和数据分析
- **管理员仪表板**：系统运行状态总览
- **学生个人中心**：个人借阅数据统计

## 🛠️ 技术栈

### 后端技术
- **Java 17+**：核心开发语言
- **Jakarta EE**：企业级Java平台
- **JSP 3.1+**：页面展示技术
- **Servlet 6.0+**：Web请求处理
- **JSTL**：JSP标准标签库
- **Maven**：项目构建和依赖管理

### 前端技术
- **TailwindCSS 3.0+**：现代化CSS框架
- **JavaScript ES6+**：前端交互逻辑
- **响应式设计**：支持多设备适配

### 数据库
- **MySQL 8.0+**：关系型数据库
- **JDBC**：数据库连接技术
- **PreparedStatement**：防SQL注入

### 开发工具
- **JUnit 5**：单元测试框架
- **Git**：版本控制系统
- **Maven Wrapper**：Maven版本管理

## 🏗️ 系统架构

```
library-management-system/
├── src/main/java/com/anylostguducat/librarymanagementsystem/
│   ├── controller/          # 控制器层 - 处理HTTP请求
│   │   ├── AuthController.java
│   │   ├── MainController.java
│   │   ├── UserManagementController.java
│   │   ├── BookManagementController.java
│   │   ├── BorrowManagementController.java
│   │   └── ...
│   ├── service/            # 服务层 - 业务逻辑处理
│   │   ├── UserService.java
│   │   ├── BookService.java
│   │   ├── BorrowRecordService.java
│   │   └── StatisticsService.java
│   ├── dao/                # 数据访问层 - 数据库操作
│   │   ├── UserDao.java
│   │   ├── BookDao.java
│   │   └── BorrowRecordDao.java
│   ├── model/              # 实体类 - 数据模型
│   │   ├── User.java
│   │   ├── Book.java
│   │   └── BorrowRecord.java
│   ├── util/               # 工具类
│   │   ├── DatabaseUtil.java
│   │   ├── SessionUtil.java
│   │   └── PasswordUtil.java
│   ├── filter/             # 过滤器
│   └── listener/           # 监听器
├── src/main/webapp/
│   ├── WEB-INF/views/      # JSP页面
│   │   ├── admin/          # 管理员页面
│   │   ├── student/        # 学生页面
│   │   ├── auth/           # 认证页面
│   │   ├── components/     # 可复用组件
│   │   └── ...
│   ├── index.jsp           # 首页
│   └── test.jsp            # 测试页面
├── src/test/java/          # 单元测试
└── src/main/resources/     # 配置文件
    └── database.properties # 数据库配置
```

## 🚀 快速开始

### 环境要求
- Java 17 或更高版本
- Maven 3.6 或更高版本
- MySQL 8.0 或更高版本
- Tomcat 10 或其他支持Jakarta EE的Web服务器

### 安装步骤

1. **克隆项目**
```bash
git clone https://github.com/Guducat/library-management-system.git
cd library-management-system
```

2. **配置数据库**
```bash
# 创建MySQL数据库
mysql -u root -p
CREATE DATABASE library_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

3. **修改数据库配置**
   编辑 `src/main/resources/database.properties`：
```properties
db.url=jdbc:mysql://localhost:3306/library_system?useSSL=false&serverTimezone=UTC&characterEncoding=utf8
db.username=your_username
db.password=your_password
db.driver=com.mysql.cj.jdbc.Driver
```

4. **编译项目**
```bash
# 使用Maven编译
mvn clean compile

# 或使用Maven Wrapper
./mvnw clean compile
```

5. **运行测试**
```bash
mvn test
```

6. **打包部署**
```bash
mvn clean package
```

7. **部署到Tomcat**
   将生成的 `target/library-system.war` 文件部署到Tomcat的webapps目录

### 访问系统

- **系统首页**：http://localhost:8080/library-system/
- **登录页面**：http://localhost:8080/library-system/auth/login
- **测试页面**：http://localhost:8080/library-system/test.jsp

### 默认测试账户

| 角色 | 手机号 | 密码 | 说明 |
|------|--------|------|------|
| 超级管理员 | 13800000000 | admin123 | 拥有所有权限 |
| 图书管理员 | 13800000003 | 123456 | 图书和借阅管理权限 |
| 普通学生 | 13800000001 | 123456 | 基本借阅权限 |

## 📖 使用说明

### 学生用户
1. **注册登录**：使用手机号注册账户并登录
2. **图书搜索**：在图书搜索页面查找需要的图书
3. **借阅图书**：选择可借阅的图书进行借阅申请
4. **查看借阅**：在个人中心查看当前借阅和历史记录
5. **归还图书**：到图书馆归还借阅的图书

### 管理员用户
1. **用户管理**：查看、编辑用户信息，管理用户状态
2. **图书管理**：添加、编辑、删除图书信息
3. **借阅管理**：处理借阅申请，管理归还流程
4. **数据统计**：查看系统运行数据和统计报表

### 超级管理员
- 拥有所有管理员权限
- 可以修改用户角色（提升/降级管理员）
- 系统配置和高级管理功能

### 借阅管理系统
- 借阅流程可视化
- 逾期提醒和管理
- 详细的借阅记录

## 🔧 故障排除

### 常见问题

**Q: 数据库连接失败**
```
A: 检查以下配置：
1. 确认MySQL服务正在运行
2. 验证database.properties中的连接信息
3. 确认数据库用户权限
4. 检查防火墙设置
```

**Q: 页面显示乱码**
```
A: 确保以下设置：
1. 数据库字符集为utf8mb4
2. JSP页面编码为UTF-8
3. Tomcat配置URIEncoding="UTF-8"
```

**Q: 登录后权限不足**
```
A: 检查用户角色设置：
1. 确认用户状态为ACTIVE
2. 验证用户角色配置
3. 检查Session是否正常
```

**Q: Maven编译失败**
```
A: 尝试以下解决方案：
1. 清理Maven缓存：mvn clean
2. 重新下载依赖：mvn dependency:resolve
3. 检查Java版本兼容性
4. 更新Maven到最新版本
```

### 性能优化建议

1. **数据库优化**
    - 为常用查询字段添加索引
    - 定期清理过期数据
    - 使用连接池管理数据库连接

2. **前端优化**
    - 启用Gzip压缩
    - 优化图片资源
    - 使用CDN加速静态资源

3. **服务器配置**
    - 调整JVM内存参数
    - 配置Tomcat连接池
    - 启用缓存机制

## 🧪 开发指南

### 运行测试
```bash
# 运行所有测试
mvn test

# 运行特定测试类
mvn test -Dtest=UserServiceTest

# 运行特定测试方法
mvn test -Dtest=UserServiceTest#testUserLogin

# 生成测试报告
mvn surefire-report:report
```

### 代码规范
- 遵循Java编码规范
- 使用MVC架构模式
- 服务层方法返回ServiceResult<T>格式
- 数据库操作使用PreparedStatement
- 前端使用TailwindCSS样式框架
- 所有公共方法需要添加JavaDoc注释
- 异常处理要完整和规范

### 数据库设计

#### 核心表结构
```sql
-- 用户表
CREATE TABLE USER (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    phone VARCHAR(20) UNIQUE NOT NULL,
    student_id VARCHAR(20) UNIQUE,
    name VARCHAR(50) NOT NULL,
    password_sha256 VARCHAR(64) NOT NULL,
    role ENUM('STUDENT', 'ADMIN', 'SUPER_ADMIN') DEFAULT 'STUDENT',
    status ENUM('ACTIVE', 'LOCKED', 'EXPIRED') DEFAULT 'ACTIVE',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 图书表
CREATE TABLE BOOK (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    isbn VARCHAR(20) UNIQUE,
    title VARCHAR(200) NOT NULL,
    author VARCHAR(100),
    category VARCHAR(50),
    location VARCHAR(50) UNIQUE,
    publisher VARCHAR(100),
    publish_year INT,
    pages INT,
    price DECIMAL(10,2),
    status ENUM('AVAILABLE', 'BORROWED', 'RESERVED') DEFAULT 'AVAILABLE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 借阅记录表
CREATE TABLE BORROW_RECORD (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    book_id BIGINT NOT NULL,
    borrow_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    due_date TIMESTAMP,
    return_date TIMESTAMP NULL,
    status ENUM('BORROWED', 'RETURNED', 'OVERDUE', 'RESERVED') DEFAULT 'BORROWED',
    FOREIGN KEY (user_id) REFERENCES USER(id),
    FOREIGN KEY (book_id) REFERENCES BOOK(id)
);
```

### 添加新功能
1. **创建实体类**：在model包中添加对应的实体类
2. **实现DAO层**：在dao包中添加数据访问接口和实现
3. **编写Service层**：在service包中添加业务逻辑处理
4. **创建Controller**：在controller包中添加请求处理器
5. **设计JSP页面**：在views目录中添加对应的页面
6. **编写单元测试**：在test目录中添加测试用例
7. **更新配置**：在web.xml中添加必要的配置

### 开发环境配置

#### IDE推荐设置
- **IntelliJ IDEA**：推荐使用Ultimate版本
- **VS Code**：安装Java Extension Pack

#### 调试配置
```xml
<!-- 在web.xml中启用调试模式 -->
<context-param>
    <param-name>debug</param-name>
    <param-value>true</param-value>
</context-param>
```

#### 热部署配置
```xml
<!-- Maven插件配置 -->
<plugin>
    <groupId>org.apache.tomcat.maven</groupId>
    <artifactId>tomcat7-maven-plugin</artifactId>
    <version>2.2</version>
    <configuration>
        <port>8080</port>
        <path>/library-system</path>
    </configuration>
</plugin>
```

## 🚀 部署指南

### 生产环境部署

#### 1. 服务器要求
- **操作系统**：Linux (Ubuntu 20.04+ / CentOS 8+) 或 Windows Server
- **Java环境**：OpenJDK 17 或 Oracle JDK 17+
- **Web服务器**：Tomcat 10.1+ 或 Jetty 11+
- **数据库**：MySQL 8.0+ 或 MariaDB 10.6+
- **内存**：最小2GB，推荐4GB+
- **存储**：最小10GB可用空间

#### 2. 部署步骤

**准备环境**
```bash
# 安装Java 17
sudo apt update
sudo apt install openjdk-17-jdk

# 安装MySQL
sudo apt install mysql-server

# 安装Tomcat
wget https://downloads.apache.org/tomcat/tomcat-10/v10.1.15/bin/apache-tomcat-10.1.15.tar.gz
tar -xzf apache-tomcat-10.1.15.tar.gz
sudo mv apache-tomcat-10.1.15 /opt/tomcat
```

**配置数据库**
```sql
-- 创建数据库和用户
CREATE DATABASE library_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'library_user'@'localhost' IDENTIFIED BY 'secure_password';
GRANT ALL PRIVILEGES ON library_system.* TO 'library_user'@'localhost';
FLUSH PRIVILEGES;
```

**部署应用**
```bash
# 编译打包
mvn clean package -Dmaven.test.skip=true

# 部署WAR文件
sudo cp target/library-system.war /opt/tomcat/webapps/

# 启动Tomcat
sudo /opt/tomcat/bin/startup.sh
```

#### 3. 生产环境配置

**数据库连接池配置**
```xml
<!-- 在context.xml中配置数据源 -->
<Resource name="jdbc/LibraryDB"
          auth="Container"
          type="javax.sql.DataSource"
          maxTotal="100"
          maxIdle="30"
          maxWaitMillis="10000"
          username="library_user"
          password="secure_password"
          driverClassName="com.mysql.cj.jdbc.Driver"
          url="jdbc:mysql://localhost:3306/library_system?useSSL=true&amp;serverTimezone=UTC"/>
```

**JVM参数优化**
```bash
# 在setenv.sh中配置JVM参数
export CATALINA_OPTS="-Xms2g -Xmx4g -XX:+UseG1GC -XX:+UseStringDeduplication"
```

#### 4. 安全配置

**HTTPS配置**
```xml
<!-- 在server.xml中配置SSL -->
<Connector port="8443" protocol="org.apache.coyote.http11.Http11NioProtocol"
           maxThreads="150" SSLEnabled="true">
    <SSLHostConfig>
        <Certificate certificateKeystoreFile="conf/localhost-rsa.jks"
                     type="RSA" />
    </SSLHostConfig>
</Connector>
```

**防火墙配置**
```bash
# 开放必要端口
sudo ufw allow 8080/tcp
sudo ufw allow 8443/tcp
sudo ufw enable
```

### Docker部署

#### Dockerfile
```dockerfile
FROM tomcat:10.1-jdk17-openjdk

# 复制WAR文件
COPY target/library-system.war /usr/local/tomcat/webapps/

# 复制配置文件
COPY docker/server.xml /usr/local/tomcat/conf/
COPY docker/context.xml /usr/local/tomcat/conf/

# 暴露端口
EXPOSE 8080

# 启动命令
CMD ["catalina.sh", "run"]
```

#### docker-compose.yml
```yaml
version: '3.8'
services:
  app:
    build: .
    ports:
      - "8080:8080"
    depends_on:
      - db
    environment:
      - DB_HOST=db
      - DB_PORT=3306
      - DB_NAME=library_system
      - DB_USER=library_user
      - DB_PASSWORD=secure_password

  db:
    image: mysql:8.0
    environment:
      - MYSQL_ROOT_PASSWORD=root_password
      - MYSQL_DATABASE=library_system
      - MYSQL_USER=library_user
      - MYSQL_PASSWORD=secure_password
    volumes:
      - mysql_data:/var/lib/mysql
    ports:
      - "3306:3306"

volumes:
  mysql_data:
```

## 🤝 贡献指南

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启 Pull Request

### 贡献规范
- 提交前请运行测试确保代码质量
- 遵循现有的代码风格和架构模式
- 为新功能添加相应的测试用例
- 更新相关文档
- 提交信息使用英文，格式：`type(scope): description`

## �📝 许可证

本项目采用 MIT [LICENSE](LICENSE) 

## 📞 联系方式

- **项目维护者**：[Guducat](https://github.com/Guducat)
- **问题反馈**：[Issues](https://github.com/Guducat/library-management-system/issues)
- **功能建议**：[Feature Requests](https://github.com/Guducat/library-management-system/issues/new?template=feature_request.md)
- **安全问题**：请发送邮件至 security@library-system.com

## 🙏 致谢

感谢以下技术和项目为本系统提供支持：

- [Apache Tomcat](https://tomcat.apache.org/) - Web应用服务器
- [MySQL](https://www.mysql.com/) - 关系型数据库
- [TailwindCSS](https://tailwindcss.com/) - CSS框架
- [JUnit](https://junit.org/) - 单元测试框架
- [Maven](https://maven.apache.org/) - 项目构建工具

特别感谢所有为这个项目做出贡献的开发者们！

## 🌟 Star History

[![Star History Chart](https://api.star-history.com/svg?repos=Guducat/library-management-system&type=Date)](https://star-history.com/#Guducat/library-management-system&Date)

---

<div align="center">

**⭐ 如果这个项目对你有帮助，请给它一个星标！**

**🔔 Watch 本仓库以获取最新更新通知**

**🍴 Fork 本仓库开始你的定制开发**

Made with ❤️ by [Guducat](https://github.com/Guducat)

</div>
