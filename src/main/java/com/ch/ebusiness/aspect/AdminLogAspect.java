package com.ch.ebusiness.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.ch.ebusiness.entity.AdminOperationLog;
import com.ch.ebusiness.entity.AUser;
import com.ch.ebusiness.repository.admin.AdminOperationLogRepository;

import javax.servlet.http.HttpSession;
import java.util.Date;

@Aspect
@Component
public class AdminLogAspect {

    @Autowired
    private AdminOperationLogRepository logRepository;

    @AfterReturning("execution(* com.ch.ebusiness.service.admin.*Service.*(..)) && !execution(* com.ch.ebusiness.service.admin.AdminService.login(..))")
    public void logOperation(JoinPoint joinPoint) {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpSession session = attributes.getRequest().getSession();
        AUser admin = (AUser) session.getAttribute("auser");

        if (admin != null) {
            AdminOperationLog log = new AdminOperationLog();
            log.setAdminId(admin.getId());
            log.setOperationTime(new Date());
            log.setOperationContent(getOperationContent(joinPoint));
            logRepository.insertLog(log);
        }
    }

    private String getOperationContent(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        if (methodName.startsWith("add")) return "添加操作";
        if (methodName.startsWith("delete")) return "删除操作";
        if (methodName.startsWith("update")) return "更新操作";
        return "其他操作：" + methodName;
    }
}