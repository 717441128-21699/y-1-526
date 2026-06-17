package com.hazard.chemical.repository;

import com.hazard.chemical.entity.Alarm;
import com.hazard.chemical.entity.Alarm.AlarmLevel;
import com.hazard.chemical.entity.Alarm.AlarmStatus;
import com.hazard.chemical.entity.Alarm.AssignedDept;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlarmRepository extends JpaRepository<Alarm, Long> {

    List<Alarm> findByWaybillId(Long waybillId);

    List<Alarm> findByStatus(AlarmStatus status);

    List<Alarm> findByLevel(AlarmLevel level);

    List<Alarm> findByAssignedDeptAndStatus(AssignedDept dept, AlarmStatus status);

    List<Alarm> findByAssignedDeptAndStatusIn(AssignedDept dept, List<AlarmStatus> statuses);

    List<Alarm> findByAssignedDeptOrderByCreateTimeDesc(AssignedDept dept);

    Alarm findByAlarmNo(String alarmNo);

    Long countByStatus(AlarmStatus status);
}
