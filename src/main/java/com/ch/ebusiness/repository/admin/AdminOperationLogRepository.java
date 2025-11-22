package com.ch.ebusiness.repository.admin;

import org.apache.ibatis.annotations.Mapper;
import com.ch.ebusiness.entity.AdminOperationLog;

@Mapper
public interface AdminOperationLogRepository {
    void insertLog(AdminOperationLog log);
}
