package com.sky.aspect;

import com.sky.annotation.AutoFill;
import com.sky.constant.AutoFillConstant;
import com.sky.context.BaseContext;
import com.sky.enumeration.OperationType;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.springframework.stereotype.Component;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;

import static org.apache.ibatis.ognl.OgnlRuntime.setFieldValue;

@Aspect
@Component
@Slf4j
public class AutoFillAspect {
    /**
     * 切入点
     * @param
     */
    @Pointcut("execution(* com.sky.mapper.*.*(..)) &&@annotation(com.sky.annotation.AutoFill) ")
    public void autoFillPoint() {}

    @Before("autoFillPoint()")
    public void autoFill(JoinPoint joinPoint) throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        log.info("开始进行数据填充");
        //获取当前被拦截的方法参数，即实体对象
        MethodSignature signature = (MethodSignature) joinPoint.getSignature(); //获取方法签名
        AutoFill annotation = signature.getMethod().getAnnotation(AutoFill.class); //获取方法上的数据库操作类型
        OperationType value = annotation.value();//获取操作类型

        Object[] args = joinPoint.getArgs();//获取方法参数
        if (args == null || args.length == 0) {
            return;
            //获取方法参数，即实体对象
        }
        Object object = args[0];

        LocalDateTime now = LocalDateTime.now();//获取当前时间
//        Long id = Thread.currentThread().getId();//获取当前线程的id
        Long id = BaseContext.getCurrentId(); // ✅ 从 ThreadLocal 拿到JWT解析的用户ID


        log.info("对对象进行属性填充：{}", object);
        //根据对应的操作类型，为对应的属性赋值
        if (value == OperationType.INSERT) {
            log.info("为{}对象填充创建时间和更新时间", object);
            try {
                Method setCreateTime = object.getClass().getDeclaredMethod(AutoFillConstant.SET_CREATE_TIME, LocalDateTime.class);
                Method setUpdateTime = object.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class);
                Method setCreateUser = object.getClass().getDeclaredMethod(AutoFillConstant.SET_CREATE_USER, Long.class);
                Method setUpdateUser = object.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_USER, Long.class);

                setCreateTime.invoke(object, now);
                setUpdateTime.invoke(object, now);
                setCreateUser.invoke(object, id);
                setUpdateUser.invoke(object, id);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (value == OperationType.UPDATE) {
            log.info("为{}对象填充更新时间", object);
            try {
                Method setUpdateTime = object.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class);
                Method setUpdateUser = object.getClass().getDeclaredMethod(AutoFillConstant.SET_UPDATE_USER, Long.class);

                setUpdateTime.invoke(object, now);
                setUpdateUser.invoke(object, id);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }


    }
}
