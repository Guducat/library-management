-- 图书管理系统数据库初始化脚本
-- 创建数据库和表结构

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS library_system
CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE library_system;

-- 用户表
CREATE TABLE IF NOT EXISTS user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    phone VARCHAR(11) NOT NULL UNIQUE COMMENT '手机号',
    student_id VARCHAR(20) NOT NULL UNIQUE COMMENT '学号',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    password_sha256 CHAR(64) NOT NULL COMMENT 'SHA256加密密码',
    role ENUM('STUDENT', 'ADMIN', 'SUPER_ADMIN') NOT NULL DEFAULT 'STUDENT' COMMENT '角色',
    status ENUM('ACTIVE', 'LOCKED', 'EXPIRED') NOT NULL DEFAULT 'ACTIVE' COMMENT '状态',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_phone (phone),
    INDEX idx_student_id (student_id),
    INDEX idx_role (role),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 图书表
CREATE TABLE IF NOT EXISTS book (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '图书ID',
    isbn CHAR(13) COMMENT 'ISBN号',
    title VARCHAR(200) NOT NULL COMMENT '书名',
    author VARCHAR(100) COMMENT '作者',
    category VARCHAR(50) COMMENT '分类',
    location VARCHAR(50) COMMENT '书架位置',
    publisher VARCHAR(100) COMMENT '出版社',
    publish_year INT COMMENT '出版年份',
    pages INT COMMENT '页数',
    price DECIMAL(10,2) COMMENT '价格',
    status ENUM('AVAILABLE', 'BORROWED', 'RESERVED', 'DAMAGED') NOT NULL DEFAULT 'AVAILABLE' COMMENT '状态',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_isbn (isbn),
    INDEX idx_title (title),
    INDEX idx_author (author),
    INDEX idx_category (category),
    INDEX idx_location (location),
    INDEX idx_publisher (publisher),
    INDEX idx_publish_year (publish_year),
    INDEX idx_status (status),
    FULLTEXT idx_search (title, author, category),
    UNIQUE KEY uk_isbn (isbn),
    UNIQUE KEY uk_location (location)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书表';

-- 借阅记录表
CREATE TABLE IF NOT EXISTS borrow_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    book_id BIGINT NOT NULL COMMENT '图书ID',
    reserve_time DATETIME COMMENT '预约时间',
    borrow_time DATETIME COMMENT '借出时间',
    return_time DATETIME COMMENT '应还时间',
    actual_return_time DATETIME COMMENT '实际归还时间',
    is_damaged BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否损坏',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    FOREIGN KEY (book_id) REFERENCES book(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_book_id (book_id),
    INDEX idx_borrow_time (borrow_time),
    INDEX idx_return_time (return_time),
    INDEX idx_actual_return_time (actual_return_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='借阅记录表';

-- 购书申请表
CREATE TABLE IF NOT EXISTS book_purchase_request (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '申请ID',
    user_id BIGINT NOT NULL COMMENT '申请用户ID',
    title VARCHAR(200) NOT NULL COMMENT '书名',
    publisher VARCHAR(100) NOT NULL COMMENT '出版社',
    author VARCHAR(100) NOT NULL COMMENT '作者',
    isbn VARCHAR(20) COMMENT 'ISBN号（可选）',
    status ENUM('PENDING', 'APPROVED', 'REJECTED', 'PURCHASED') NOT NULL DEFAULT 'PENDING' COMMENT '申请状态',
    admin_comment TEXT COMMENT '管理员备注',
    request_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    process_time DATETIME COMMENT '处理时间',
    processed_by BIGINT COMMENT '处理人ID',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    FOREIGN KEY (processed_by) REFERENCES user(id) ON DELETE SET NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_request_time (request_time),
    INDEX idx_processed_by (processed_by),
    INDEX idx_title (title),
    INDEX idx_author (author),
    INDEX idx_publisher (publisher)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购书申请表';

-- 插入默认超级管理员账户
-- 密码为 'admin123'，SHA256加密后的值
INSERT INTO user (phone, student_id, name, password_sha256, role, status) 
VALUES ('13800000000', 'ADMIN001', '系统管理员', 
        '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 
        'SUPER_ADMIN', 'ACTIVE')
ON DUPLICATE KEY UPDATE 
    name = VALUES(name),
    password_sha256 = VALUES(password_sha256),
    role = VALUES(role),
    status = VALUES(status);

-- 插入测试数据（可选）
-- 测试用户（密码：123456）
INSERT INTO user (phone, student_id, name, password_sha256, role, status) 
VALUES 
    ('13800000001', '2021001', '张三', 
     '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 
     'STUDENT', 'ACTIVE'),
    ('13800000002', '2021002', '李四', 
     '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 
     'STUDENT', 'ACTIVE'),
    ('13800000003', 'ADMIN002', '图书管理员', 
     '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', 
     'ADMIN', 'ACTIVE')
ON DUPLICATE KEY UPDATE 
    name = VALUES(name);

-- 插入测试图书数据
INSERT INTO book (isbn, title, author, category, location, publisher, publish_year, pages, price, status)
VALUES
    -- =================================================================
    -- 计算机科学
    -- =================================================================
    ('9787111213826', 'Java核心技术', 'Cay S. Horstmann', '计算机科学', 'A-001-01', '机械工业出版社', 2018, 1056, 128.00, 'AVAILABLE'),
    ('9787115428028', 'Spring实战', 'Craig Walls', '计算机科学', 'A-001-02', '人民邮电出版社', 2016, 632, 89.00, 'AVAILABLE'),
    ('9787121212315', 'MySQL必知必会', 'Ben Forta', '数据库', 'A-002-01', '电子工业出版社', 2013, 336, 49.00, 'AVAILABLE'),
    ('9787115335500', 'JavaScript高级程序设计', 'Nicholas C. Zakas', 'Web开发', 'A-003-01', '人民邮电出版社', 2012, 730, 99.00, 'AVAILABLE'),
    ('9787111421900', '算法导论', 'Thomas H. Cormen', '算法', 'B-001-01', '机械工业出版社', 2013, 1312, 128.00, 'AVAILABLE'),
    ('9787115404671', '深入理解计算机系统', 'Randal E. Bryant', '计算机系统', 'B-002-01', '人民邮电出版社', 2016, 736, 139.00, 'AVAILABLE'),
    ('9787111558422', '设计模式', 'Erich Gamma', '软件工程', 'C-001-01', '机械工业出版社', 2017, 254, 65.00, 'AVAILABLE'),
    ('9787115429827', 'Python编程：从入门到实践', 'Eric Matthes', 'Python', 'A-004-01', '人民邮电出版社', 2016, 459, 89.00, 'AVAILABLE'),
    ('9787111633174', '数据结构与算法分析', 'Mark Allen Weiss', '数据结构', 'B-003-01', '机械工业出版社', 2019, 584, 79.00, 'AVAILABLE'),
    ('9787115523006', 'Vue.js实战', '梁灏', 'Web开发', 'A-003-02', '人民邮电出版社', 2020, 368, 79.00, 'AVAILABLE'),

    -- =================================================================
    -- 计算机科学 (补充)
    -- =================================================================
    ('9787115512752', '代码整洁之道', 'Robert C. Martin', '软件工程', 'C-001-02', '人民邮电出版社', 2021, 464, 89.00, 'AVAILABLE'),
    ('9787111603511', '重构：改善既有代码的设计（第2版）', 'Martin Fowler', '软件工程', 'C-001-03', '机械工业出版社', 2019, 432, 128.00, 'AVAILABLE'),
    ('9787563558334', 'C++ Primer Plus（第6版）', 'Stephen Prata', 'C++', 'D-001-01', '人民邮电出版社', 2020, 1088, 148.00, 'AVAILABLE'),
    ('9787115473189', '深度学习入门：基于Python的理论与实现', '斋藤康毅', '人工智能', 'D-002-01', '人民邮电出版社', 2018, 304, 69.00, 'AVAILABLE'),
    ('9787111631705', '计算机网络：自顶向下方法（原书第7版）', 'James F. Kurose, Keith W. Ross', '计算机网络', 'B-004-01', '机械工业出版社', 2019, 680, 119.00, 'AVAILABLE'),
    ('9787121370960', 'Go语言实战', 'William Kennedy, Brian Ketelsen, Erik St. Martin', 'Go语言', 'A-005-01', '电子工业出版社', 2019, 296, 69.00, 'AVAILABLE'),
    ('9787115582844', 'Rust权威指南', 'Steve Klabnik, Carol Nichols', 'Rust', 'D-003-01', '人民邮电出版社', 2022, 608, 129.00, 'AVAILABLE'),
    ('9787111684244', '现代操作系统（原书第4版）', 'Andrew S. Tanenbaum, Herbert Bos', '操作系统', 'B-002-02', '机械工业出版社', 2021, 760, 139.00, 'AVAILABLE'),
    ('9787115591931', 'Flutter实战：从0到1构建大前端应用', '杜文', '移动开发', 'A-006-01', '人民邮电出版社', 2022, 532, 109.00, 'AVAILABLE'),
    ('9787121404109', 'Kubernetes权威指南：从Docker到Kubernetes实践全接触（第5版）', '龚正', '云计算与大数据', 'E-001-01', '电子工业出版社', 2021, 568, 118.00, 'AVAILABLE'),

    -- =================================================================
    -- 法律类
    -- =================================================================
    ('9787521604245', '刑法学讲义', '罗翔', '法律', 'F-001-01', '云南人民出版社', 2020, 752, 89.00, 'AVAILABLE'),
    ('9787562096118', '民法典评注', '梁慧星', '法律', 'F-001-02', '中国政法大学出版社', 2020, 2106, 298.00, 'AVAILABLE'),
    ('9787301306325', '西窗法雨', '刘星', '法律文化', 'F-002-01', '北京大学出版社', 2019, 280, 45.00, 'AVAILABLE'),
    ('9787519749557', '中华人民共和国民法典', '全国人大常委会法制工作委员会', '法律', 'F-001-03', '法律出版社', 2020, 442, 35.00, 'AVAILABLE'),

    -- =================================================================
    -- 医学类
    -- =================================================================
    ('9787117283226', '内科学（第9版）', '葛均波, 徐永健', '临床医学', 'G-001-01', '人民卫生出版社', 2018, 1142, 198.00, 'AVAILABLE'),
    ('9787117284643', '外科学（第9版）', '陈孝平, 汪建平', '临床医学', 'G-001-02', '人民卫生出版社', 2018, 1021, 185.00, 'AVAILABLE'),
    ('9787512431055', '人体解剖学彩色图谱（第4版）', 'Johannes W. Rohen', '基础医学', 'G-002-01', '北京科学技术出版社', 2019, 544, 298.00, 'AVAILABLE'),
    ('9787117305942', '诊断学（第9版）', '万学红, 卢雪峰', '临床医学', 'G-001-03', '人民卫生出版社', 2020, 526, 98.00, 'AVAILABLE'),

    -- =================================================================
    -- 经济管理类
    -- =================================================================
    ('9787508643638', '从0到1：开启商业与未来的秘密', 'Peter Thiel, Blake Masters', '商业', 'H-001-01', '中信出版社', 2015, 230, 49.00, 'AVAILABLE'),
    ('9787521700344', '原则', 'Ray Dalio', '个人管理', 'H-002-01', '中信出版社', 2018, 592, 108.00, 'AVAILABLE'),
    ('9787111571582', '经济学原理（第8版）：微观经济学分册', 'N. Gregory Mankiw', '经济学', 'H-003-01', '机械工业出版社', 2020, 560, 99.00, 'AVAILABLE'),
    ('9787111571599', '经济学原理（第8版）：宏观经济学分册', 'N. Gregory Mankiw', '经济学', 'H-003-02', '机械工业出版社', 2020, 480, 89.00, 'AVAILABLE'),

    -- =================================================================
    -- 文学与社科类
    -- =================================================================
    ('9787544253994', '百年孤独', '加西亚·马尔克斯', '外国文学', 'I-001-01', '南海出版公司', 2011, 400, 39.50, 'AVAILABLE'),
    ('9787532767248', '三体', '刘慈欣', '科幻小说', 'I-002-01', '重庆出版社', 2014, 302, 35.00, 'AVAILABLE'),
    ('9787530216719', '活着', '余华', '中国文学', 'I-001-02', '作家出版社', 2017, 191, 20.00, 'AVAILABLE'),
    ('9787559620187', '人类简史：从动物到上帝', '尤瓦尔·赫拉利', '社会科学', 'J-001-01', '中信出版社', 2017, 495, 68.00, 'AVAILABLE'),

    -- =================================================================
    -- 大学教辅与考试类
    -- =================================================================
    ('9787040523293', '高等数学同步辅导及习题全解-同济7版（上册）', '同济大学数学系', '大学教辅', 'M-001-01', '高等教育出版社', 2019, 451, 49.80, 'AVAILABLE'),
    ('9787040512594', '线性代数辅导及习题全解-同济6版', '同济大学数学系', '大学教辅', 'M-001-02', '高等教育出版社', 2019, 260, 32.00, 'AVAILABLE'),
    ('9787519273873', '2024星火英语：大学英语六级真题试卷', '马德高', '英语考试', 'L-001-01', '世界图书出版公司', 2023, 155, 35.00, 'AVAILABLE'),
    ('9787572242138', '肖秀荣考研政治：知识点精讲精练（2024版）', '肖秀荣', '考研辅导', 'M-002-01', '北京理工大学出版社', 2023, 608, 69.80, 'AVAILABLE')

ON DUPLICATE KEY UPDATE
    title = VALUES(title),
    author = VALUES(author),
    category = VALUES(category),
    location = VALUES(location),
    publisher = VALUES(publisher),
    publish_year = VALUES(publish_year),
    pages = VALUES(pages),
    price = VALUES(price);

-- 创建视图：用户借阅统计
CREATE OR REPLACE VIEW user_borrow_stats AS
SELECT 
    u.id,
    u.name,
    u.student_id,
    COUNT(br.id) as total_borrows,
    COUNT(CASE WHEN br.actual_return_time IS NULL AND br.borrow_time IS NOT NULL THEN 1 END) as current_borrows,
    COUNT(CASE WHEN br.actual_return_time IS NOT NULL THEN 1 END) as returned_borrows,
    COUNT(CASE WHEN br.return_time < NOW() AND br.actual_return_time IS NULL THEN 1 END) as overdue_borrows
FROM user u
LEFT JOIN borrow_record br ON u.id = br.user_id
WHERE u.role = 'STUDENT'
GROUP BY u.id, u.name, u.student_id;

-- 创建视图：图书借阅统计
CREATE OR REPLACE VIEW book_borrow_stats AS
SELECT 
    b.id,
    b.title,
    b.author,
    b.isbn,
    b.category,
    b.status,
    COUNT(br.id) as total_borrows,
    COUNT(CASE WHEN br.actual_return_time IS NULL AND br.borrow_time IS NOT NULL THEN 1 END) as current_borrows
FROM book b
LEFT JOIN borrow_record br ON b.id = br.book_id
GROUP BY b.id, b.title, b.author, b.isbn, b.category, b.status;

-- 创建存储过程：自动处理逾期
DELIMITER //
CREATE PROCEDURE ProcessOverdueBooks()
BEGIN
    -- 标记逾期超过14天宽限期的借阅记录为损坏（总计44天：30天借期+14天宽限期）
    UPDATE borrow_record
    SET is_damaged = TRUE
    WHERE return_time < DATE_SUB(NOW(), INTERVAL 14 DAY)
      AND actual_return_time IS NULL
      AND is_damaged = FALSE;

    -- 锁定有损坏记录的用户账户
    UPDATE user
    SET status = 'LOCKED'
    WHERE id IN (
        SELECT DISTINCT user_id
        FROM borrow_record
        WHERE is_damaged = TRUE
          AND actual_return_time IS NULL
    ) AND status = 'ACTIVE';
END //
DELIMITER ;

-- 创建触发器：借书时自动设置归还时间（30天后）
DELIMITER //
CREATE TRIGGER set_return_time 
BEFORE UPDATE ON borrow_record
FOR EACH ROW
BEGIN
    IF NEW.borrow_time IS NOT NULL AND OLD.borrow_time IS NULL THEN
        SET NEW.return_time = DATE_ADD(NEW.borrow_time, INTERVAL 30 DAY);
    END IF;
END //
DELIMITER ;

-- 创建触发器：更新图书状态
DELIMITER //
CREATE TRIGGER update_book_status_after_borrow
AFTER INSERT ON borrow_record
FOR EACH ROW
BEGIN
    IF NEW.reserve_time IS NOT NULL THEN
        UPDATE book SET status = 'RESERVED' WHERE id = NEW.book_id;
    END IF;
END //

CREATE TRIGGER update_book_status_after_update
AFTER UPDATE ON borrow_record
FOR EACH ROW
BEGIN
    IF NEW.borrow_time IS NOT NULL AND OLD.borrow_time IS NULL THEN
        UPDATE book SET status = 'BORROWED' WHERE id = NEW.book_id;
    ELSEIF NEW.actual_return_time IS NOT NULL AND OLD.actual_return_time IS NULL THEN
        UPDATE book SET status = 'AVAILABLE' WHERE id = NEW.book_id;
    END IF;
END //
DELIMITER ;

-- 显示创建结果
SELECT 'Database initialization completed successfully!' as message;
