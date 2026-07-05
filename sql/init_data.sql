-- ============================================================
-- 高校就业招聘系统 - 初始化数据脚本
-- ============================================================

USE campus_recruitment;

-- ============================================================
-- 1. 系统用户 (密码均为 admin123，BCrypt encoded)
-- ============================================================
INSERT INTO sys_user (username, password, real_name, phone, email, role_type, status, create_time, update_time) VALUES
-- 管理员
('admin', '$2a$10$srN/94cFQmwqkI6Mu/Ao4.a/PO3Jz/QQcvQIb1R9iW89zagWkhcmC', '系统管理员', '13800000001', 'admin@campus.edu.cn', 9, 1, NOW(), NOW()),
('jobcenter', '$2a$10$srN/94cFQmwqkI6Mu/Ao4.a/PO3Jz/QQcvQIb1R9iW89zagWkhcmC', '就业办管理员', '13800000002', 'jobcenter@campus.edu.cn', 3, 1, NOW(), NOW()),

-- 学生 (role_type = 1)
('zhangsan', '$2a$10$srN/94cFQmwqkI6Mu/Ao4.a/PO3Jz/QQcvQIb1R9iW89zagWkhcmC', '张三', '13800138001', 'zhangsan@stu.campus.edu.cn', 1, 1, NOW(), NOW()),
('lisi', '$2a$10$srN/94cFQmwqkI6Mu/Ao4.a/PO3Jz/QQcvQIb1R9iW89zagWkhcmC', '李四', '13800138002', 'lisi@stu.campus.edu.cn', 1, 1, NOW(), NOW()),
('wangwu', '$2a$10$srN/94cFQmwqkI6Mu/Ao4.a/PO3Jz/QQcvQIb1R9iW89zagWkhcmC', '王五', '13800138003', 'wangwu@stu.campus.edu.cn', 1, 1, NOW(), NOW()),
('zhaoliu', '$2a$10$srN/94cFQmwqkI6Mu/Ao4.a/PO3Jz/QQcvQIb1R9iW89zagWkhcmC', '赵六', '13800138004', 'zhaoliu@stu.campus.edu.cn', 1, 1, NOW(), NOW()),
('sunqi', '$2a$10$srN/94cFQmwqkI6Mu/Ao4.a/PO3Jz/QQcvQIb1R9iW89zagWkhcmC', '孙七', '13800138005', 'sunqi@stu.campus.edu.cn', 1, 1, NOW(), NOW()),

-- 企业 (role_type = 2)
('techstar', '$2a$10$srN/94cFQmwqkI6Mu/Ao4.a/PO3Jz/QQcvQIb1R9iW89zagWkhcmC', '张经理', '13900139001', 'hr@techstar.com', 2, 1, NOW(), NOW()),
('cloudwise', '$2a$10$srN/94cFQmwqkI6Mu/Ao4.a/PO3Jz/QQcvQIb1R9iW89zagWkhcmC', '李经理', '13900139002', 'hr@cloudwise.com', 2, 1, NOW(), NOW()),
('futurebank', '$2a$10$srN/94cFQmwqkI6Mu/Ao4.a/PO3Jz/QQcvQIb1R9iW89zagWkhcmC', '王经理', '13900139003', 'hr@futurebank.com', 2, 1, NOW(), NOW()),
('healthcare', '$2a$10$srN/94cFQmwqkI6Mu/Ao4.a/PO3Jz/QQcvQIb1R9iW89zagWkhcmC', '赵经理', '13900139004', 'hr@healthcare.cn', 2, 1, NOW(), NOW()),
('edutech', '$2a$10$srN/94cFQmwqkI6Mu/Ao4.a/PO3Jz/QQcvQIb1R9iW89zagWkhcmC', '陈经理', '13900139005', 'hr@edutech.cn', 2, 1, NOW(), NOW());

-- ============================================================
-- 2. 学院（使用英文名称，与前端的学院选项匹配）
-- ============================================================
INSERT INTO sys_college (name, code) VALUES
('School of Computer Science and Technology', 'CS'),
('School of Electronic and Information Engineering', 'EE'),
('School of Mathematics and Statistics', 'MATH'),
('School of Economics and Management', 'EM'),
('School of Foreign Languages', 'FL'),
('School of Humanities and Law', 'HSS'),
('School of Mechanical Engineering', 'ME'),
('School of Civil Engineering and Architecture', 'CE'),
('School of Materials Science and Engineering', 'MSE'),
('School of Life Sciences', 'LS'),
('School of Chemistry and Chemical Engineering', 'CCE'),
('School of Medicine', 'MED'),
('School of Education', 'EDU'),
('School of Art and Design', 'ART');

-- ============================================================
-- 3. 专业（使用英文名称）
-- ============================================================
INSERT INTO sys_major (college_id, name, code, degree, years) VALUES
-- 计算机学院 (college_id=1)
(1, 'Computer Science and Technology', 'CS001', '本科', 4),
(1, 'Software Engineering', 'CS002', '本科', 4),
(1, 'Artificial Intelligence', 'CS003', '本科', 4),
(1, 'Data Science and Big Data Technology', 'CS004', '本科', 4),
(1, 'Internet of Things Engineering', 'CS005', '本科', 4),
(1, 'Cyberspace Security', 'CS006', '本科', 4),
-- 电子学院 (college_id=2)
(2, 'Electronic Information Engineering', 'EE001', '本科', 4),
(2, 'Communication Engineering', 'EE002', '本科', 4),
(2, 'Microelectronics Science and Engineering', 'EE003', '本科', 4),
(2, 'Biomedical Engineering', 'EE004', '本科', 4),
-- 数学院 (college_id=3)
(3, 'Mathematics and Applied Mathematics', 'MATH001', '本科', 4),
(3, 'Information and Computing Science', 'MATH002', '本科', 4),
(3, 'Statistics', 'MATH003', '本科', 4),
-- 经管学院 (college_id=4)
(4, 'Economics', 'EM001', '本科', 4),
(4, 'Business Administration', 'EM002', '本科', 4),
(4, 'Accounting', 'EM003', '本科', 4),
(4, 'Finance', 'EM004', '本科', 4),
(4, 'Marketing', 'EM005', '本科', 4),
(4, 'Human Resource Management', 'EM006', '本科', 4),
-- 外国语学院 (college_id=5)
(5, 'English', 'FL001', '本科', 4),
(5, 'Japanese', 'FL002', '本科', 4),
(5, 'French', 'FL003', '本科', 4),
(5, 'German', 'FL004', '本科', 4),
(5, 'Translation and Interpreting', 'FL005', '本科', 4),
-- 人文学院 (college_id=6)
(6, 'Chinese Language and Literature', 'HSS001', '本科', 4),
(6, 'Law', 'HSS002', '本科', 4),
(6, 'Journalism', 'HSS003', '本科', 4),
(6, 'Sociology', 'HSS004', '本科', 4),
(6, 'Philosophy', 'HSS005', '本科', 4),
-- 机械学院 (college_id=7)
(7, 'Mechanical Design and Automation', 'ME001', '本科', 4),
(7, 'Vehicle Engineering', 'ME002', '本科', 4),
(7, 'Industrial Design', 'ME003', '本科', 4),
(7, 'Robotics Engineering', 'ME004', '本科', 4),
-- 土木学院 (college_id=8)
(8, 'Civil Engineering', 'CE001', '本科', 4),
(8, 'Architecture', 'CE002', '本科', 4),
(8, 'Urban and Rural Planning', 'CE003', '本科', 4),
(8, 'Building Environment and Energy Engineering', 'CE004', '本科', 4),
-- 材料学院 (college_id=9)
(9, 'Materials Science and Engineering', 'MSE001', '本科', 4),
(9, 'Metallic Materials Engineering', 'MSE002', '本科', 4),
(9, 'Inorganic Non-metallic Materials Engineering', 'MSE003', '本科', 4),
(9, 'Materials Forming and Control Engineering', 'MSE004', '本科', 4),
-- 生命科学学院 (college_id=10)
(10, 'Biological Sciences', 'LS001', '本科', 4),
(10, 'Biotechnology', 'LS002', '本科', 4),
(10, 'Bioengineering', 'LS003', '本科', 4),
(10, 'Bioinformatics', 'LS004', '本科', 4),
-- 化工学院 (college_id=11)
(11, 'Chemistry', 'CCE001', '本科', 4),
(11, 'Applied Chemistry', 'CCE002', '本科', 4),
(11, 'Chemical Engineering and Technology', 'CCE003', '本科', 4),
(11, 'Pharmaceutical Engineering', 'CCE004', '本科', 4),
-- 医学院 (college_id=12)
(12, 'Clinical Medicine', 'MED001', '本科', 5),
(12, 'Nursing', 'MED002', '本科', 4),
(12, 'Pharmacy', 'MED003', '本科', 4),
(12, 'Public Health', 'MED004', '本科', 4),
-- 教育学院 (college_id=13)
(13, 'Education', 'EDU001', '本科', 4),
(13, 'Preschool Education', 'EDU002', '本科', 4),
(13, 'Educational Technology', 'EDU003', '本科', 4),
(13, 'Physical Education', 'EDU004', '本科', 4),
-- 艺术学院 (college_id=14)
(14, 'Visual Communication Design', 'ART001', '本科', 4),
(14, 'Environmental Design', 'ART002', '本科', 4),
(14, 'Industrial Design', 'ART003', '本科', 4),
(14, 'Animation', 'ART004', '本科', 4);

-- ============================================================
-- 4. 学生信息
-- ============================================================
INSERT INTO stu_student (user_id, student_no, college_id, major_id, grade, enrollment_year, gender, birthday, create_time, update_time) VALUES
(3, '202201001', 1, 1, 'Senior', 2022, 1, '2000-03-15', NOW(), NOW()),
(4, '202201002', 1, 2, 'Senior', 2022, 2, '2001-07-22', NOW(), NOW()),
(5, '202201003', 2, 7, 'Senior', 2022, 1, '2000-11-08', NOW(), NOW()),
(6, '202201004', 4, 14, 'Junior', 2023, 2, '2002-05-18', NOW(), NOW()),
(7, '202301005', 1, 3, 'Graduate 2', 2023, 1, '2001-09-25', NOW(), NOW());

-- ============================================================
-- 5. 企业信息
-- ============================================================
INSERT INTO ent_enterprise (user_id, company_name, credit_code, contact_name, contact_phone, license_url, industry, company_size, description, address, website, audit_status, create_time, update_time) VALUES
(8, '星辰科技有限公司', '91110108MA01XXXXX', '张经理', '13900139001', 'https://example.com/license/techstar.jpg', '互联网/IT', '500-1000', '星辰科技是国内领先的云计算和人工智能解决方案提供商，业务覆盖智慧城市、金融科技、智能制造等领域。公司拥有超过500名研发工程师，与全国20余所高校建立了产学研合作。', '北京市海淀区中关村科技园', 'https://www.techstar.com', 1, NOW(), NOW()),
(9, '云智信息技术有限公司', '91110105MA02XXXXX', '李经理', '13900139002', 'https://example.com/license/cloudwise.jpg', '互联网/IT', '200-500', '云智信息专注于企业级SaaS服务和数据智能分析，为超过1000家企业客户提供数字化转型服务。', '上海市浦东新区张江高科技园区', 'https://www.cloudwise.com', 1, NOW(), NOW()),
(10, '未来银行股份有限公司', '91110000MA03XXXXX', '王经理', '13900139003', 'https://example.com/license/futurebank.jpg', '金融/银行', '5000+', '未来银行是一家领先的商业银行，在金融科技领域持续创新，拥有完善的数字化转型战略和人才培养体系。', '深圳市南山区金融科技大厦', 'https://www.futurebank.com', 1, NOW(), NOW()),
(11, '康健医疗科技有限公司', '91110112MA04XXXXX', '赵经理', '13900139004', 'https://example.com/license/healthcare.jpg', '医疗健康', '100-200', '康健医疗专注于医疗信息化和智慧医疗解决方案，产品覆盖医院信息系统、远程医疗、健康管理平台等。', '广州市天河区软件路', 'https://www.healthcare.cn', 1, NOW(), NOW()),
(12, '启智教育科技有限公司', '91110108MA05XXXXX', '陈经理', '13900139005', 'https://example.com/license/edutech.jpg', '教育/培训', '150-300', '启智教育是一家专注于教育科技和在线学习的创新企业，为高校和职业院校提供智慧教育解决方案。', '杭州市西湖区文三路', 'https://www.edutech.cn', 0, NOW(), NOW());

-- ============================================================
-- 6. 公告
-- ============================================================
INSERT INTO sys_announcement (title, content, type, is_top, status, create_by, deleted, create_time, update_time) VALUES
('关于2026届毕业生就业双选会的通知',
 '<h3>关于举办2026届毕业生就业双选会的通知</h3><p>各位毕业生：</p><p>为促进我校2026届毕业生充分就业，学校定于<strong>2026年10月20日</strong>举办秋季大型就业双选会。现将有关事项通知如下：</p><ul><li><b>时间：</b>2026年10月20日 9:00-16:00</li><li><b>地点：</b>校体育馆</li><li><b>参会企业：</b>预计150余家优质用人单位</li><li><b>要求：</b>请携带个人简历、成绩单及相关证书材料</li></ul><p>请各学院做好毕业生参会组织工作。</p><p>特此通知。</p><p style="text-align:right">招生就业处<br>2026年9月15日</p>',
 'notice', TRUE, 1, 1, 0, NOW(), NOW()),

('高校毕业生就业创业政策指南',
 '<h3>高校毕业生就业创业政策指南</h3><p>为帮助毕业生了解和用好各项就业创业政策，现汇总如下：</p><h4>一、基层就业项目</h4><p>鼓励毕业生参加"三支一扶"、"西部计划"、"特岗教师"等基层项目，享受学费补偿和助学贷款代偿政策。</p><h4>二、创业扶持政策</h4><p>高校毕业生自主创业可申请最高<strong>20万元</strong>的创业担保贷款，并享受税收优惠和创业补贴。</p><h4>三、就业见习政策</h4><p>离校2年内未就业高校毕业生可参加就业见习，见习期间每月可获得不低于当地最低工资标准的生活补助。</p><h4>四、灵活就业社保补贴</h4><p>离校2年内灵活就业的高校毕业生，可按规定申请社会保险补贴。</p><p>详情请咨询学校就业指导中心或登录当地人社局官网查询。</p>',
 'policy', TRUE, 1, 1, 0, NOW(), NOW()),

('2026届毕业生秋季校园招聘活动安排',
 '<h3>2026届毕业生秋季校园招聘活动安排</h3><p>各用人单位、各学院：</p><p>我校2026届毕业生秋季校园招聘活动即将全面展开，现将相关安排公布如下：</p><table border="1" cellpadding="8" cellspacing="0" style="border-collapse:collapse;width:100%"><tr style="background:#f0f5ff"><th>时间</th><th>活动</th><th>地点</th></tr><tr><td>10月15日-11月15日</td><td>大型综合招聘会</td><td>校体育馆</td></tr><tr><td>11月1日-12月30日</td><td>专场宣讲会</td><td>各学院报告厅</td></tr><tr><td>2027年3月-4月</td><td>春季招聘会</td><td>校体育馆</td></tr></table><p>用人单位可登录我校就业信息网预约宣讲会时间和场地。</p>',
 'notice', FALSE, 1, 1, 0, NOW(), NOW()),

('关于做好2026届毕业生就业信息核实的通知',
 '<h3>关于做好2026届毕业生就业信息核实的通知</h3><p>各学院：</p><p>为确保2026届毕业生就业数据的准确性和真实性，现启动毕业生就业信息核实工作：</p><ol><li>各学院组织毕业生登录就业系统，核对个人信息和就业去向</li><li>就业信息更新截止日期：<b>2027年6月30日</b></li><li>学院辅导员需对毕业生提交的就业信息进行审核</li><li>对于就业信息有误的，须在系统中提交更正申请</li></ol><p>请各学院高度重视，确保就业核实工作按时完成。</p>',
 'notice', FALSE, 1, 1, 0, NOW(), NOW()),

('简历制作与面试技巧专题讲座',
 '<h3>简历制作与面试技巧专题讲座</h3><p>为帮助毕业生提升求职竞争力，就业指导中心将举办系列专题讲座：</p><h4>第一讲：简历制作</h4><ul><li>时间：10月12日 15:00-17:00</li><li>内容：简历结构设计、亮点挖掘、常见误区</li></ul><h4>第二讲：面试技巧</h4><ul><li>时间：10月19日 15:00-17:00</li><li>内容：结构化面试、无领导小组讨论、行为面试法</li></ul><p>地点：就业指导中心多功能厅</p><p>欢迎广大毕业生积极参加！</p>',
 'activity', FALSE, 1, 1, 0, NOW(), NOW()),

('公务员考试公益培训通知',
 '<h3>公务员考试公益培训通知</h3><p>为帮助有志于从事公务员工作的毕业生备考，学校联合华图教育举办公务员考试公益培训：</p><ul><li><b>培训内容：</b>行测、申论解题技巧，真题解析</li><li><b>培训时间：</b>10月8日-10月30日（每周六、日）</li><li><b>培训地点：</b>教学楼303教室</li><li><b>报名方式：</b>各学院学工办报名</li></ul><p>本次培训为公益性质，不收取任何费用。名额有限，先到先得。</p>',
 'activity', FALSE, 1, 1, 0, NOW(), NOW());

-- ============================================================
-- 7. 职位信息
-- ============================================================
INSERT INTO pos_position (enterprise_id, title, category, type, description, requirement, city, address, salary_min, salary_max, headcount, status, view_count, apply_count, create_time, update_time) VALUES
(1, 'Java后端开发工程师', '技术研发', 1, '负责公司核心产品的后端服务设计和开发，参与系统架构优化，编写高质量代码。', '1. 本科及以上学历，计算机相关专业\n2. 熟悉Java、Spring Boot框架\n3. 掌握MySQL、Redis等数据库\n4. 了解分布式系统原理\n5. 有良好的团队协作能力', '北京市', '海淀区中关村科技园', 15000, 25000, 10, 2, 520, 35, NOW(), NOW()),
(1, '前端开发工程师', '技术研发', 1, '负责Web端和移动端产品的前端开发，优化用户体验，参与前端基础设施建设。', '1. 本科及以上学历\n2. 熟悉HTML5、CSS3、JavaScript/TypeScript\n3. 掌握Vue.js或React框架\n4. 了解前端工程化\n5. 有良好的审美和交互理解', '北京市', '海淀区中关村科技园', 13000, 22000, 8, 2, 380, 28, NOW(), NOW()),
(1, 'AI算法工程师（实习）', '算法研究', 2, '参与机器学习模型的研发和优化，处理和分析大规模数据，推动AI技术落地。', '1. 硕士及以上学历，AI/ML相关方向\n2. 熟悉Python、TensorFlow/PyTorch\n3. 有NLP或CV项目经验者优先\n4. 每周实习不少于3天', '北京市', '海淀区中关村科技园', 4000, 8000, 5, 2, 210, 18, NOW(), NOW()),

(2, '产品经理', '产品运营', 1, '负责产品的需求分析、功能设计和迭代管理，协调研发团队完成产品交付。', '1. 本科及以上学历\n2. 有较强的逻辑分析能力和沟通能力\n3. 熟练使用Axure、Figma等工具\n4. 有互联网产品实习经验者优先', '上海市', '浦东新区张江高科技园区', 12000, 20000, 3, 2, 310, 22, NOW(), NOW()),
(2, '大数据开发工程师', '技术研发', 1, '负责大数据平台的建设和维护，开发和优化数据处理流程。', '1. 本科及以上学历\n2. 熟悉Hadoop、Spark、Flink等框架\n3. 掌握Java或Scala\n4. 有数据仓库建设经验者优先', '上海市', '浦东新区张江高科技园区', 16000, 28000, 6, 2, 280, 15, NOW(), NOW()),
(2, 'UI/UX设计师', '产品运营', 1, '负责产品的视觉设计和用户体验优化，制定设计规范和组件库。', '1. 本科及以上学历，设计相关专业\n2. 熟练使用Figma、Sketch、PS\n3. 有扎实的设计功底\n4. 提交作品集', '上海市', '浦东新区张江高科技园区', 10000, 18000, 4, 2, 190, 12, NOW(), NOW()),

(3, '管培生（金融科技方向）', '金融业务', 1, '在各部门轮岗学习，参与金融科技项目的实施，培养未来业务骨干。', '1. 2026届本科及以上学历\n2. 金融、经济、计算机等相关专业\n3. 有较强的学习能力和抗压能力\n4. 学生干部优先', '深圳市', '南山区金融科技大厦', 12000, 18000, 20, 2, 680, 45, NOW(), NOW()),
(3, '数据分析师', '金融业务', 1, '负责业务数据的分析和建模，为决策提供数据支持，跟踪业务指标变化。', '1. 本科及以上学历，统计/数学/计算机专业\n2. 精通SQL、Python\n3. 熟悉Tableau等可视化工具\n4. 有金融数据分析经验者优先', '深圳市', '南山区金融科技大厦', 14000, 22000, 5, 2, 260, 20, NOW(), NOW()),
(3, '风险管理专员', '金融业务', 1, '参与信用风险、市场风险的识别和评估，完善风险管理体系。', '1. 本科及以上学历\n2. 金融、经济、法律等相关专业\n3. 了解风险管理框架和工具\n4. 持有FRM/CFA证书者优先', '深圳市', '南山区金融科技大厦', 11000, 18000, 4, 2, 175, 14, NOW(), NOW()),

(4, '软件测试工程师', '技术研发', 1, '负责产品的功能测试、性能测试和自动化测试，保障产品质量。', '1. 本科及以上学历\n2. 熟悉测试理论和流程\n3. 掌握至少一种编程语言（Python/Java）\n4. 了解自动化测试框架', '广州市', '天河区软件路', 10000, 16000, 3, 2, 195, 10, NOW(), NOW()),
(4, '医疗信息化实施顾问', '产品运营', 1, '负责医疗信息系统的部署实施和客户培训，提供解决方案咨询。', '1. 本科及以上学历\n2. 医学信息或计算机相关专业\n3. 良好的沟通表达能力\n4. 能适应短期出差', '广州市', '天河区软件路', 9000, 15000, 5, 0, 120, 5, NOW(), NOW()),

(5, 'C++开发工程师', '技术研发', 1, '负责核心引擎的开发和性能优化，参与技术方案评审。', '1. 本科及以上学历，计算机相关专业\n2. 熟练掌握C/C++编程\n3. 了解Linux系统编程\n4. 有多媒体或图形学经验者优先', '杭州市', '西湖区文三路', 14000, 24000, 4, 0, 88, 3, NOW(), NOW());

-- ============================================================
-- 8. 职位技能标签
-- ============================================================
INSERT INTO pos_position_skill (position_id, skill_name) VALUES
(1, 'Java'), (1, 'Spring Boot'), (1, 'MySQL'), (1, 'Redis'), (1, 'MyBatis'),
(2, 'Vue.js'), (2, 'TypeScript'), (2, 'HTML5'), (2, 'CSS3'), (2, 'Webpack'),
(3, 'Python'), (3, 'TensorFlow'), (3, 'PyTorch'), (3, 'NLP'), (3, '深度学习'),
(4, 'Axure'), (4, 'Figma'), (4, '需求分析'), (4, '产品设计'), (4, '数据分析'),
(5, 'Hadoop'), (5, 'Spark'), (5, 'Flink'), (5, 'Java'), (5, '数据仓库'),
(6, 'Figma'), (6, 'Sketch'), (6, 'UI设计'), (6, '交互设计'), (6, '设计系统'),
(7, '金融'), (7, '项目管理'), (7, '数据分析'), (7, '沟通协调'), (7, 'OFFICE'),
(8, 'SQL'), (8, 'Python'), (8, 'Tableau'), (8, '统计学'), (8, '数据可视化'),
(9, '风险管理'), (9, '金融'), (9, 'FRM'), (9, 'CFA'), (9, '合规'),
(10, '测试'), (10, 'Python'), (10, 'Selenium'), (10, 'JMeter'), (10, '自动化'),
(11, '医疗信息化'), (11, 'HIS'), (11, '项目管理'), (11, '沟通'), (11, 'SQL'),
(12, 'C++'), (12, 'Linux'), (12, '多线程'), (12, '性能优化'), (12, '数据结构');

-- ============================================================
-- 9. 简历
-- ============================================================
INSERT INTO stu_resume (student_id, title, self_intro, is_default, completeness, status, create_time, update_time) VALUES
(1, '我的简历', '计算机专业大四学生，熟悉Java、Spring Boot等后端开发技术，有3个实习项目经验。', 1, 85, 1, NOW(), NOW()),
(2, '我的简历', '软件工程专业，擅长前后端开发，有2个课程项目经验。', 1, 70, 1, NOW(), NOW()),
(3, '我的简历', '电子信息工程专业，熟悉嵌入式开发和Python编程，有竞赛获奖经历。', 1, 80, 1, NOW(), NOW()),
(4, '我的简历', '经济管理专业，有数据分析实习经验，熟悉SQL和Excel。', 1, 75, 1, NOW(), NOW()),
(5, '我的简历', '人工智能方向研究生，有NLP项目经验和论文发表。', 1, 90, 1, NOW(), NOW());

-- ============================================================
-- 10. 应聘记录
-- ============================================================
INSERT INTO app_application (position_id, student_id, resume_id, status, create_time, update_time) VALUES
(1, 1, 1, 0, NOW(), NOW()),
(1, 2, 1, 0, NOW(), NOW()),
(2, 1, 1, 1, NOW(), NOW()),
(7, 1, 1, 0, NOW(), NOW()),
(7, 3, 1, 3, NOW(), NOW()),
(8, 4, 1, 0, NOW(), NOW()),
(5, 2, 1, 5, NOW(), NOW()),
(3, 5, 1, 0, NOW(), NOW()),
(9, 4, 1, 1, NOW(), NOW()),
(4, 3, 1, 0, NOW(), NOW());

-- ============================================================
-- 11. 面试记录
-- ============================================================
INSERT INTO int_interview (application_id, position_id, enterprise_id, student_id, type, start_time, status, round, location, create_time, update_time) VALUES
(3, 2, 1, 1, 2, DATE_ADD(NOW(), INTERVAL 3 DAY), 0, 1, '北京市海淀区星辰科技大厦3F', NOW(), NOW()),
(5, 7, 3, 3, 1, DATE_ADD(NOW(), INTERVAL 5 DAY), 0, 1, '深圳市南山区金融科技大厦20F', NOW(), NOW());

-- ============================================================
-- 12. 招聘会
-- ============================================================
INSERT INTO far_job_fair (title, description, type, start_time, end_time, location, status, max_enterprises, create_time, update_time) VALUES
('2026年秋季大型综合招聘会', '本次招聘会拟邀请150家用人单位，涵盖互联网、金融、制造业、教育等多个行业领域，预计参会学生3000余人。', 1, '2026-10-20 09:00:00', '2026-10-20 16:00:00', '校体育馆', 1, 200, NOW(), NOW()),
('IT互联网行业专场招聘会', '聚焦IT互联网行业，邀请50+家知名互联网企业参会，提供技术研发、产品运营、数据分析等岗位。', 1, '2026-11-10 09:00:00', '2026-11-10 14:00:00', '计算机学院报告厅', 0, 80, NOW(), NOW()),
('金融行业专场招聘会', '邀请银行、证券、保险等20余家金融机构参会，面向金融、经济、会计等相关专业毕业生。', 1, '2026-11-25 09:00:00', '2026-11-25 14:00:00', '经济管理学院一楼大厅', 0, 50, NOW(), NOW()),
('2027年春季综合招聘会', '春季综合招聘会，拟邀请120家用人单位，为2027届毕业生提供就业岗位。', 1, '2027-03-25 09:00:00', '2027-03-25 16:00:00', '校体育馆', 0, 150, NOW(), NOW());

-- ============================================================
-- 13. 招聘会参与企业
-- ============================================================
INSERT INTO far_fair_participant (fair_id, enterprise_id, audit_status, create_time) VALUES
(1, 1, 1, NOW()),
(1, 2, 1, NOW()),
(1, 3, 1, NOW());

-- ============================================================
-- 14. 招聘会学生报名
-- ============================================================
INSERT INTO far_fair_registration (fair_id, student_id, create_time) VALUES
(1, 1, NOW()),
(1, 2, NOW()),
(1, 3, NOW()),
(1, 4, NOW());

-- ============================================================
-- 15. 企业合作记录
-- ============================================================
INSERT INTO coop_cooperation (enterprise_id, college_id, coop_type, status, description, create_time, update_time) VALUES
(1, 1, '技术合作', 1, '共建人工智能联合实验室，开展技术合作和人才培养', NOW(), NOW()),
(2, 4, '实习基地', 1, '建立学生实习实训基地，每年接收不少于30名实习生', NOW(), NOW()),
(3, 4, '联合培养', 0, '联合培养金融科技人才，开设校企合作课程', NOW(), NOW());

-- ============================================================
-- 16. 通知
-- ============================================================
INSERT INTO not_notification (user_id, title, content, type, is_read, create_time) VALUES
(3, '面试邀请', '星辰科技邀请您参加Java开发工程师的面试', 'interview', 0, NOW()),
(4, '简历被查看', '星辰科技已查看您的简历', 'interview', 0, NOW()),
(3, '系统通知', '2026年秋季大型综合招聘会报名已开始', 'system', 0, NOW()),
(1, '系统通知', '2026年秋季大型综合招聘会报名已开始', 'system', 0, NOW()),
(2, '系统通知', '2026年秋季大型综合招聘会报名已开始', 'system', 0, NOW());

-- ============================================================
-- 17. 职业测评
-- ============================================================
INSERT INTO asm_assessment (name, type, description, questions, status, create_time, update_time) VALUES
('职业兴趣测评', '职业兴趣', '基于霍兰德职业兴趣理论的测评，帮助你发现适合自己的职业方向', '[]', 1, NOW(), NOW()),
('MBTI性格测评', '性格', '迈尔斯-布里格斯性格类型指标，了解自己的性格特点和适合的工作方式', '[]', 1, NOW(), NOW()),
('职业能力评估', '能力', '综合评估沟通能力、团队协作、问题解决等核心职业能力', '[]', 1, NOW(), NOW());
