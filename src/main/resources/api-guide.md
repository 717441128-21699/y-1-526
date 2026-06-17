# 危险化学品全链条监管系统 API 接口清单

## 目录
- [模块一：生产许可模块](#模块一生产许可模块)
- [模块二：运输申报模块](#模块二运输申报模块)
- [模块三：运输监控模块](#模块三运输监控模块)
- [模块四：领用管理模块](#模块四领用管理模块)
- [模块五：废弃处置模块](#模块五废弃处置模块)
- [模块六：消息推送模块](#模块六消息推送模块)
- [模块七：数据分析模块](#模块七数据分析模块)
- [模块八：企业与人员管理](#模块八企业与人员管理)
- [WebSocket 连接说明](#websocket-连接说明)
- [状态码说明](#状态码说明)
- [数据字典](#数据字典)

---

## 模块一：生产许可模块

| 序号 | 方法 | 路径 | 功能说明 |
|-----|------|------|----------|
| 1 | POST | `/api/permit/apply` | 提交生产许可申请 |
| 2 | GET | `/api/permit/{id}` | 根据ID获取许可详情 |
| 3 | GET | `/api/permit/enterprise/{enterpriseId}` | 获取企业的许可列表 |
| 4 | GET | `/api/permit/status/{status}` | 按状态查询许可列表 |
| 5 | POST | `/api/permit/approve` | 审批许可申请（部门审批） |
| 6 | POST | `/api/permit/urge` | 催办审批 |
| 7 | GET | `/api/permit/approval-records/{permitId}` | 获取许可的审批记录列表 |
| 8 | PUT | `/api/permit/{id}` | 更新许可申请信息 |
| 9 | DELETE | `/api/permit/{id}` | 删除许可申请（草稿状态） |

---

## 模块二：运输申报模块

| 序号 | 方法 | 路径 | 功能说明 |
|-----|------|------|----------|
| 1 | POST | `/api/transport/plan/apply` | 提交运输计划申请 |
| 2 | GET | `/api/transport/plan/{id}` | 根据ID获取运输计划详情 |
| 3 | GET | `/api/transport/plan/enterprise/{enterpriseId}` | 获取企业的运输计划列表 |
| 4 | GET | `/api/transport/plan/status/{status}` | 按状态查询运输计划列表 |
| 5 | POST | `/api/transport/plan/approve` | 审批运输计划 |
| 6 | GET | `/api/transport/waybill/{id}` | 根据ID获取运单详情 |
| 7 | GET | `/api/transport/waybill/status/{status}` | 按状态查询运单列表 |
| 8 | POST | `/api/transport/waybill/create` | 创建运单（计划审批通过后生成） |

---

## 模块三：运输监控模块

| 序号 | 方法 | 路径 | 功能说明 |
|-----|------|------|----------|
| 1 | POST | `/api/monitor/report` | 上报车辆监控数据 |
| 2 | GET | `/api/monitor/history/{waybillId}` | 获取运单的监控历史数据 |
| 3 | GET | `/api/monitor/latest/{waybillId}` | 获取运单最新监控数据 |
| 4 | GET | `/api/monitor/alarm/{id}` | 根据ID获取告警详情 |
| 5 | GET | `/api/monitor/alarm/status/{status}` | 按状态查询告警列表 |
| 6 | GET | `/api/monitor/alarm/waybill/{waybillId}` | 获取运单关联的告警列表 |
| 7 | POST | `/api/monitor/alarm/process` | 处理告警 |
| 8 | POST | `/api/monitor/alarm/upgrade/{alarmId}` | 升级告警级别 |
| 9 | GET | `/api/monitor/alarm/today` | 获取今日告警统计 |

---

## 模块四：领用管理模块

| 序号 | 方法 | 路径 | 功能说明 |
|-----|------|------|----------|
| 1 | POST | `/api/usage/apply` | 提交化学品领用申请 |
| 2 | GET | `/api/usage/{id}` | 根据ID获取领用详情 |
| 3 | GET | `/api/usage/enterprise/{enterpriseId}` | 获取企业的领用记录列表 |
| 4 | GET | `/api/usage/status/{status}` | 按状态查询领用列表 |
| 5 | POST | `/api/usage/approve` | 审批领用申请 |

---

## 模块五：废弃处置模块

| 序号 | 方法 | 路径 | 功能说明 |
|-----|------|------|----------|
| 1 | POST | `/api/disposal/apply` | 提交废弃处置申请 |
| 2 | POST | `/api/disposal/match/{id}` | 匹配合格处置企业 |
| 3 | POST | `/api/disposal/transfer/{id}` | 开始转运 |
| 4 | POST | `/api/disposal/complete/{id}` | 完成处置 |
| 5 | GET | `/api/disposal/{id}` | 根据ID获取处置详情 |
| 6 | GET | `/api/disposal/enterprise/{enterpriseId}` | 获取企业的废弃处置列表 |
| 7 | GET | `/api/disposal/disposal-enterprise/{disposalEnterpriseId}` | 获取处置企业接收的处置列表 |
| 8 | GET | `/api/disposal/status/{status}` | 按状态查询处置列表 |

---

## 模块六：消息推送模块

| 序号 | 方法 | 路径 | 功能说明 |
|-----|------|------|----------|
| 1 | GET | `/api/push/messages/{targetType}/{targetId}` | 获取目标对象的消息列表 |
| 2 | POST | `/api/push/read/{id}` | 标记消息为已读 |
| 3 | GET | `/api/push/unread/{targetType}/{targetId}` | 获取未读消息数量 |
| 4 | POST | `/api/push/read-all/{targetType}/{targetId}` | 一键全部标记已读 |

---

## 模块七：数据分析模块

| 序号 | 方法 | 路径 | 功能说明 |
|-----|------|------|----------|
| 1 | POST | `/api/analysis/report/generate` | 生成日报 |
| 2 | GET | `/api/analysis/report/list` | 查询日报列表（按日期范围） |
| 3 | GET | `/api/analysis/report/{id}` | 根据ID获取日报详情 |
| 4 | GET | `/api/analysis/report/export` | 导出日报Excel |
| 5 | GET | `/api/analysis/statistics` | 获取全链条统计数据 |
| 6 | GET | `/api/analysis/trend` | 获取趋势分析数据 |
| 7 | GET | `/api/analysis/rank` | 获取企业风险排名 |

---

## 模块八：企业与人员管理

### 8.1 企业管理 (7个接口)

| 序号 | 方法 | 路径 | 功能说明 |
|-----|------|------|----------|
| 1 | POST | `/api/enterprise` | 新增企业 |
| 2 | PUT | `/api/enterprise/{id}` | 更新企业信息 |
| 3 | GET | `/api/enterprise/{id}` | 根据ID获取企业详情 |
| 4 | GET | `/api/enterprise` | 获取所有企业列表 |
| 5 | GET | `/api/enterprise/type/{type}` | 按类型查询企业列表 |
| 6 | DELETE | `/api/enterprise/{id}` | 删除企业 |
| 7 | PUT | `/api/enterprise/{id}/certificate` | 更新企业资质证书 |

### 8.2 人员管理 (8个接口)

| 序号 | 方法 | 路径 | 功能说明 |
|-----|------|------|----------|
| 1 | POST | `/api/personnel` | 新增人员 |
| 2 | PUT | `/api/personnel/{id}` | 更新人员信息 |
| 3 | GET | `/api/personnel/{id}` | 根据ID获取人员详情 |
| 4 | GET | `/api/personnel` | 获取所有人员列表 |
| 5 | GET | `/api/personnel/enterprise/{enterpriseId}` | 获取企业的人员列表 |
| 6 | GET | `/api/personnel/type/{type}` | 按类型查询人员列表 |
| 7 | DELETE | `/api/personnel/{id}` | 删除人员 |
| 8 | GET | `/api/personnel/{id}/expire-check` | 检查人员证件是否过期 |
| 9 | GET | `/api/personnel/expiring/{days}` | 获取指定天数内到期的人员列表 |

---

## WebSocket 连接说明

### 连接地址
```
ws://localhost:8080/ws/monitor
```

### 连接参数
| 参数名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| targetType | String | 是 | 目标类型：ENTERPRISE / REGULATOR / EMERGENCY_CENTER |
| targetId | Long | 否 | 目标ID（EMERGENCY_CENTER类型不需要） |

### 连接示例
```
// 企业端连接
ws://localhost:8080/ws/monitor?targetType=ENTERPRISE&targetId=1

// 监管端连接
ws://localhost:8080/ws/monitor?targetType=REGULATOR&targetId=5

// 应急指挥中心连接
ws://localhost:8080/ws/monitor?targetType=EMERGENCY_CENTER
```

### 消息格式
推送消息为 JSON 格式：
```json
{
  "id": 1,
  "messageType": "ALARM",
  "title": "新的告警通知",
  "content": "有新的温度异常告警需要处理",
  "bizId": 1,
  "createTime": "2026-06-17T10:30:00"
}
```

### 心跳检测
- 客户端发送 `ping`，服务端响应 `pong`
- 建议心跳间隔：30秒

---

## 状态码说明

### 通用状态码
| 状态码 | 说明 |
|-------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 401 | 未授权 |
| 403 | 无权限 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

### 业务状态码
| 状态码 | 说明 |
|-------|------|
| 10001 | 企业不存在 |
| 10002 | 人员不存在 |
| 20001 | 许可申请不存在 |
| 20002 | 许可状态不允许此操作 |
| 30001 | 运输计划不存在 |
| 30002 | 运单不存在 |
| 40001 | 告警不存在 |
| 40002 | 告警已处理 |
| 50001 | 领用申请不存在 |
| 60001 | 处置申请不存在 |

---

## 数据字典

### 企业类型 (EnterpriseType)
| 枚举值 | 说明 |
|-------|------|
| PRODUCTION | 生产企业 |
| STORAGE | 储存企业 |
| TRANSPORT | 运输企业 |
| USE | 使用企业 |
| DISPOSAL | 处置企业 |

### 人员类型 (PersonnelType)
| 枚举值 | 说明 |
|-------|------|
| DRIVER | 驾驶员 |
| ESCORT | 押运员 |
| SUPERVISOR | 监管人员 |

### 许可状态 (PermitStatus)
| 枚举值 | 说明 |
|-------|------|
| PENDING | 待审批 |
| APPROVED | 已通过 |
| REJECTED | 已驳回 |
| REVOKED | 已撤销 |

### 风险等级 (RiskLevel)
| 枚举值 | 说明 |
|-------|------|
| LOW | 低风险 |
| MEDIUM | 中风险 |
| HIGH | 高风险 |
| EXTREME | 极高风险 |

### 审批部门 (Department)
| 枚举值 | 说明 |
|-------|------|
| SAFETY_SUPERVISOR | 安监部门 |
| ENVIRONMENTAL | 环保部门 |
| FIRE_FIGHTING | 消防部门 |

### 审批状态 (ApprovalStatus)
| 枚举值 | 说明 |
|-------|------|
| PENDING | 待审批 |
| APPROVED | 已通过 |
| REJECTED | 已驳回 |
| URGED | 已催办 |

### 运输计划状态 (PlanStatus)
| 枚举值 | 说明 |
|-------|------|
| PENDING | 待审批 |
| APPROVED | 已通过 |
| REJECTED | 已驳回 |
| COMPLETED | 已完成 |

### 运单状态 (WaybillStatus)
| 枚举值 | 说明 |
|-------|------|
| IN_TRANSIT | 运输中 |
| DELIVERED | 已送达 |
| ABNORMAL | 异常 |

### 告警类型 (AlarmType)
| 枚举值 | 说明 |
|-------|------|
| ROUTE_DEVIATION | 路线偏离 |
| TEMPERATURE_ABNORMAL | 温度异常 |
| PRESSURE_ABNORMAL | 压力异常 |
| OTHER | 其他 |

### 告警级别 (AlarmLevel)
| 枚举值 | 说明 |
|-------|------|
| GREEN | 绿色（正常） |
| BLUE | 蓝色（一般） |
| YELLOW | 黄色（较重） |
| ORANGE | 橙色（严重） |
| RED | 红色（特别严重） |

### 告警状态 (AlarmStatus)
| 枚举值 | 说明 |
|-------|------|
| PENDING | 待处理 |
| PROCESSING | 处理中 |
| RESOLVED | 已解决 |

### 指派部门 (AssignedDept)
| 枚举值 | 说明 |
|-------|------|
| TRAFFIC_POLICE | 交警部门 |
| EMERGENCY_TEAM | 应急队伍 |
| SAFETY_SUPERVISOR | 安监部门 |

### 领用状态 (UsageStatus)
| 枚举值 | 说明 |
|-------|------|
| PENDING | 待审批 |
| APPROVED | 已通过 |
| REJECTED | 已驳回 |
| EXCESS_WARNING | 超量预警 |

### 处置状态 (DisposalStatus)
| 枚举值 | 说明 |
|-------|------|
| PENDING | 待匹配 |
| MATCHED | 已匹配 |
| IN_TRANSIT | 转运中 |
| DISPOSED | 已处置 |

### 消息目标类型 (TargetType)
| 枚举值 | 说明 |
|-------|------|
| ENTERPRISE | 企业 |
| REGULATOR | 监管人员 |
| EMERGENCY_CENTER | 应急指挥中心 |

### 消息类型 (MessageType)
| 枚举值 | 说明 |
|-------|------|
| PERMIT | 许可相关 |
| ALARM | 告警相关 |
| DISPOSAL | 处置相关 |
| REPORT | 报表相关 |
