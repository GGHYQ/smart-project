package com.enterprise.scaffold.utils;

import com.enterprise.scaffold.service.MailPushService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.io.File;
import java.nio.file.Files;
import java.util.Date;

/**
 * @author hu
 * @version 1.0
 * @description
 * doc： https://www.cnblogs.com/dxflqm/p/18279869
 * @date 2025/10/25 19:18:38
 */
@SpringBootTest
public class EmailTest {

    //注入邮件发送对象
    @Autowired
    private MailPushService mailPushService;

    /***
     * 简单邮件发送
     */
    @Test
    void testMailA() {
//        mailPushService.sendSimpleMail("2865121666@qq.com", "主题：测试简单邮件发送", "这是一条简单邮件发送的内容");
        mailPushService.sendMail("2865121666@qq.com", "主题：测试简单自定义邮件发送", "这是一条简单自定义邮件发送的内容");

        File file = new File("/Users/hu/Downloads/wallhaven-zm76oj.jpg");

        mailPushService.sendMail("2865121666@qq.com","带附件的邮件", "这是一条带附件的邮件",file);
    }
}
