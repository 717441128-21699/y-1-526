-- ========================================
-- 危险化学品全链条监管系统 - 初始化数据脚本
-- 数据库: hazard_chemical
-- ========================================

-- 创建数据库
-- CREATE DATABASE IF NOT EXISTS hazard_chemical DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- USE hazard_chemical;

-- ========================================
-- 一、企业数据 (5家)
-- ========================================
INSERT INTO enterprise (name, credit_code, type, legal_person, phone, address, longitude, latitude, business_license, status, qualify_certificate, create_time, update_time) VALUES
('安盛化工生产有限公司', '91310000MA1K3ABC12', 'PRODUCTION', '张建国', '13800138001', '上海市浦东新区化工路88号', 121.5447, 31.2282, 'biz_license_001.jpg', 1, 'qualify_cert_001.jpg', NOW(), NOW()),
('捷运危险品运输有限公司', '91310000MA1K3DEF34', 'TRANSPORT', '李运输', '13800138002', '上海市宝山区陆港路66号', 121.4908, 31.3917, 'biz_license_002.jpg', 1, 'qualify_cert_002.jpg', NOW(), NOW()),
('恒信科技使用有限公司', '91310000MA1K3GHI56', 'USE', '王使用', '13800138003', '上海市松江区科技路99号', 121.2266, 31.0315, 'biz_license_003.jpg', 1, 'qualify_cert_003.jpg', NOW(), NOW()),
('绿源废弃处置有限公司', '91310000MA1K3JKL78', 'DISPOSAL', '赵处置', '13800138004', '上海市奉贤区环保路77号', 121.4591, 30.9134, 'biz_license_004.jpg', 1, 'qualify_cert_004.jpg', NOW(), NOW()),
('安储存储物流有限公司', '91310000MA1K3MNO90', 'STORAGE', '孙储存', '13800138005', '上海市金山区仓储路55号', 121.3235, 30.7385, 'biz_license_005.jpg', 1, 'qualify_cert_005.jpg', NOW(), NOW());

-- ========================================
-- 二、人员数据 (7人: 驾驶员2人、押运员2人、安监审批人1人、环保1人、消防1人)
-- ========================================
INSERT INTO personnel (enterprise_id, name, id_card, phone, type, license_number, license_expire_date, create_time) VALUES
(2, '刘师傅', '310101198501011234', '13900139001', 'DRIVER', 'DRV2024001', '2027-12-31 23:59:59', NOW()),
(2, '陈师傅', '310101198602022345', '13900139002', 'DRIVER', 'DRV2024002', '2028-06-30 23:59:59', NOW()),
(2, '周押运', '310101198703033456', '13900139003', 'ESCORT', 'ESC2024001', '2027-09-30 23:59:59', NOW()),
(2, '吴押运', '310101198804044567', '13900139004', 'ESCORT', 'ESC2024002', '2028-03-31 23:59:59', NOW()),
(NULL, '郑安监', '310101197905055678', '13900139005', 'SUPERVISOR', 'SAFE2024001', '2029-12-31 23:59:59', NOW()),
(NULL, '冯环保', '310101198006066789', '13900139006', 'SUPERVISOR', 'ENV2024001', '2029-12-31 23:59:59', NOW()),
(NULL, '褚消防', '310101198107077890', '13900139007', 'SUPERVISOR', 'FIRE2024001', '2029-12-31 23:59:59', NOW());

-- ========================================
-- 三、生产许可申请数据 (2条)
-- ========================================
INSERT INTO license_permit (enterprise_id, apply_no, chemical_name, chemical_type, production_scale, process_desc, storage_capacity, risk_assessment, surrounding_sensitive_points, risk_level, recommend_conditions, permit_conditions, status, permit_no, expire_date, create_time, update_time) VALUES
(1, 'APPLY202606001', '浓硫酸', '腐蚀性液体', '年产5000吨', '采用接触法生产工艺，经过磺化、水解、浓缩等工序', '储罐容量1000立方米', 85, 3, 'HIGH', '建议增加应急喷淋装置，完善应急预案', '需配备专职安全管理人员，定期开展安全培训', 'PENDING', NULL, NULL, NOW(), NOW()),
(1, 'APPLY202605001', '工业酒精', '易燃液体', '年产2000吨', '发酵法生产工艺，经过发酵、蒸馏、提纯等工序', '储罐容量500立方米', 65, 1, 'MEDIUM', '建议加强通风设施，配备防爆设备', '需取得消防验收合格证明，制定防火防爆制度', 'APPROVED', 'XK202605001', '2029-06-16 23:59:59', NOW(), NOW());

-- ========================================
-- 四、审批记录数据
-- ========================================
INSERT INTO approval_record (permit_id, department, approver_id, approver_name, opinion, status, approve_time, urge_count, create_time) VALUES
(1, 'SAFETY_SUPERVISOR', 5, '郑安监', '待审批', 'PENDING', NULL, 0, NOW()),
(1, 'ENVIRONMENTAL', 6, '冯环保', '待审批', 'PENDING', NULL, 0, NOW()),
(1, 'FIRE_FIGHTING', 7, '褚消防', '待审批', 'PENDING', NULL, 0, NOW()),
(2, 'SAFETY_SUPERVISOR', 5, '郑安监', '符合安全生产条件，同意通过', 'APPROVED', '2026-05-20 10:30:00', 0, NOW()),
(2, 'ENVIRONMENTAL', 6, '冯环保', '环保设施达标，同意通过', 'APPROVED', '2026-05-21 14:15:00', 0, NOW()),
(2, 'FIRE_FIGHTING', 7, '褚消防', '消防设施完善，同意通过', 'APPROVED', '2026-05-22 09:45:00', 0, NOW());

-- ========================================
-- 五、运输计划示例 (2条)
-- ========================================
INSERT INTO transport_plan (enterprise_id, plan_no, chemical_name, chemical_type, weight, origin, destination, origin_longitude, origin_latitude, dest_longitude, dest_latitude, departure_time, estimated_arrival_time, vehicle_id, vehicle_plate, driver_id, escort_id, recommended_route, status, reject_reason, create_time) VALUES
(2, 'PLAN202606001', '浓硫酸', '腐蚀性液体', 20.5, '上海市浦东新区化工路88号', '上海市松江区科技路99号', 121.5447, 31.2282, 121.2266, 31.0315, '2026-06-18 08:00:00', '2026-06-18 11:00:00', 1, '沪A12345', 1, 3, '{"route": "外环高速-沪昆高速", "distance": "65km"}', 'APPROVED', NULL, NOW()),
(2, 'PLAN202606002', '工业酒精', '易燃液体', 15.0, '上海市浦东新区化工路88号', '上海市奉贤区环保路77号', 121.5447, 31.2282, 121.4591, 30.9134, '2026-06-20 09:00:00', '2026-06-20 12:30:00', 2, '沪A67890', 2, 4, '{"route": "绕城高速-沪金高速", "distance": "58km"}', 'PENDING', NULL, NOW());

-- ========================================
-- 六、运单示例 (1条)
-- ========================================
INSERT INTO transport_waybill (plan_id, waybill_no, vehicle_plate, driver_name, escort_name, actual_departure_time, actual_arrival_time, status, create_time) VALUES
(1, 'WB202606001', '沪A12345', '刘师傅', '周押运', '2026-06-17 08:15:00', NULL, 'IN_TRANSIT', NOW());

-- ========================================
-- 七、车辆监控数据 (5条)
-- ========================================
INSERT INTO vehicle_monitor (vehicle_plate, waybill_id, longitude, latitude, speed, tank_temperature, tank_pressure, report_time) VALUES
('沪A12345', 1, 121.5400, 31.2250, 45.5, 25.3, 0.12, '2026-06-17 08:20:00'),
('沪A12345', 1, 121.5100, 31.2000, 52.0, 25.8, 0.13, '2026-06-17 08:40:00'),
('沪A12345', 1, 121.4500, 31.1500, 60.5, 26.1, 0.14, '2026-06-17 09:00:00'),
('沪A12345', 1, 121.3500, 31.1000, 55.0, 26.5, 0.15, '2026-06-17 09:20:00'),
('沪A12345', 1, 121.2800, 31.0600, 48.5, 26.8, 0.14, '2026-06-17 09:40:00');

-- ========================================
-- 八、告警示例 (3条)
-- ========================================
INSERT INTO alarm (alarm_no, waybill_id, alarm_type, level, longitude, latitude, description, status, assigned_dept, assigned_person_id, assigned_person_name, process_time, process_result, upgrade_count, create_time) VALUES
('ALM202606001', 1, 'TEMPERATURE_ABNORMAL', 'YELLOW', 121.4500, 31.1500, '罐体温度超过预警阈值，当前温度26.8℃，阈值26℃', 'PENDING', 'SAFETY_SUPERVISOR', 5, '郑安监', NULL, NULL, 0, NOW()),
('ALM202606002', 1, 'ROUTE_DEVIATION', 'BLUE', 121.3500, 31.1000, '车辆偏离推荐路线约1.2公里', 'RESOLVED', 'TRAFFIC_POLICE', NULL, NULL, '2026-06-17 09:25:00', '驾驶员确认绕行施工路段，已返回正常路线', 0, NOW()),
('ALM202606003', 1, 'PRESSURE_ABNORMAL', 'ORANGE', 121.2800, 31.0600, '罐体压力异常升高，当前压力0.15MPa，阈值0.14MPa', 'PROCESSING', 'EMERGENCY_TEAM', NULL, NULL, NULL, NULL, 1, NOW());

-- ========================================
-- 九、领用记录示例 (2条)
-- ========================================
INSERT INTO chemical_usage (enterprise_id, chemical_name, apply_amount, historical_avg_usage, current_stock, risk_reason, status, approver_id, approver_name, approve_time, create_time) VALUES
(3, '浓硫酸', 5.0, 4.2, 10.5, NULL, 'APPROVED', 5, '郑安监', '2026-06-15 14:30:00', NOW()),
(3, '工业酒精', 8.0, 3.5, 2.5, '申请量远超历史平均用量，存在超量风险', 'EXCESS_WARNING', NULL, NULL, NULL, NOW());

-- ========================================
-- 十、废弃处置示例 (2条)
-- ========================================
INSERT INTO waste_disposal (enterprise_id, disposal_no, chemical_name, waste_type, waste_quantity, disposal_enterprise_id, transfer_no, status, matched_time, transfer_time, disposal_time, create_time) VALUES
(3, 'DISP202606001', '废硫酸', '危险废物(HW34)', 3.5, 4, 'TRANS202606001', 'DISPOSED', '2026-06-10 10:00:00', '2026-06-12 09:00:00', '2026-06-14 15:30:00', NOW()),
(3, 'DISP202606002', '废有机溶剂', '危险废物(HW42)', 2.0, NULL, NULL, 'PENDING', NULL, NULL, NULL, NOW());

-- ========================================
-- 十一、日报示例 (2条)
-- ========================================
INSERT INTO daily_report (report_date, region, total_incidents, avg_response_time, compliance_rate, production_permits, transport_plans, transport_abnormals, usage_warnings, disposals, create_time) VALUES
('2026-06-16 00:00:00', '上海市', 3, 25, 96.5, 5, 12, 2, 1, 4, NOW()),
('2026-06-17 00:00:00', '上海市', 2, 18, 98.2, 3, 8, 1, 2, 3, NOW());

-- ========================================
-- 十二、推送消息示例 (可选)
-- ========================================
INSERT INTO push_message (target_type, target_id, message_type, title, content, biz_id, has_read, create_time) VALUES
('ENTERPRISE', 1, 'PERMIT', '许可申请已提交', '您的生产许可申请已提交成功，请等待审批', 1, FALSE, NOW()),
('ENTERPRISE', 1, 'PERMIT', '许可审批通过', '您的工业酒精生产许可已通过审批', 2, TRUE, NOW()),
('REGULATOR', 5, 'ALARM', '新的告警通知', '有新的温度异常告警需要处理', 1, FALSE, NOW()),
('EMERGENCY_CENTER', NULL, 'ALARM', '紧急告警升级', '压力异常告警已升级为橙色，请立即处理', 3, FALSE, NOW());
