package com.enterprise.scaffold.service;

import com.google.common.collect.Lists;
import jakarta.activation.DataHandler;
import jakarta.activation.FileDataSource;
import jakarta.mail.*;
import jakarta.mail.internet.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.text.StringSubstitutor;
import org.eclipse.angus.mail.util.MailSSLSocketFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import java.io.File;
import java.security.GeneralSecurityException;
import java.util.Date;
import java.util.List;
import java.util.Properties;

/**
 * @author hu
 * @version 1.0
 * @description 邮件发送服务
 * @date 2025/10/26 00:00:24
 */
@Component
@Slf4j
public class MailPushService {

    @Value("${spring.mail.host}")
    private String host;

    @Value("${spring.mail.port}")
    private String port;

    @Value("${spring.mail.protocol}")
    private String protocol;

    @Value("${spring.mail.username}")
    private String username;

    @Value("${spring.mail.password}")
    private String password;

    @Value("${spring.mail.fromEmail}")
    private String fromEmail;

    @Value("${spring.mail.fromPersonal}")
    private String fromPersonal;

    @Autowired
    private JavaMailSender mailSender;

    public void sendSimpleMail(String to, String subject, String content) {
        //创建简单的邮件发送对象
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);           // 设置发件人邮箱（若配置默认邮箱则不用再设置）
        message.setTo(to);                     // 设置收件人邮箱
        message.setSubject(subject);                  // 设置邮件主题
        message.setText(content); // 设置邮件文本内容
        message.setSentDate(new Date());                // 设置邮件发送时间
        //发送
        mailSender.send(message);
    }

    private Session buildSession() {
        try {
            final Properties props = getProperties();
            Authenticator authenticator = new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(props.getProperty("mail.user"),
                            props.getProperty("mail.password"));
                }
            };

            Session session = Session.getDefaultInstance(props, authenticator);
            session.setDebug(true);
            return session;
        } catch (Exception e) {
            log.error("构建 session 异常！", e);
        }
        return null;
    }

    private Properties getProperties() throws GeneralSecurityException {
        final Properties props = new Properties();
        //服务器
        props.put("mail.smtp.host", host);
        //端口
        props.put("mail.smtp.port", port);
        //协议
        props.setProperty("mail.transport.protocol", protocol);
        //用户名
        props.put("mail.user", username);
        //密码
        props.put("mail.password", password);
        //使用smtp身份验证
        props.put("mail.smtp.auth", "true");

        //开启安全协议
        MailSSLSocketFactory sf = new MailSSLSocketFactory();
        sf.setTrustAllHosts(true);
        props.put("mail.smtp.ssl.enable", "true");
        props.put("mail.smtp.ssl.socketFactory", sf);
        return props;
    }


    /**
     * 发送邮件
     *
     * @param toEmail 发送目标
     * @param subject 主题
     * @param content 发送内容 支持 html 标签
     */
    public void sendMail(String toEmail, String subject, String content) {
        sendMail(Lists.newArrayList(toEmail), subject, content, null, null, null);
    }

    /**
     * 发送邮件
     *
     * @param toEmail    发送目标
     * @param subject    主题
     * @param content    发送内容 支持 html 标签
     * @param attachment 附件
     */
    public void sendMail(String toEmail, String subject, String content, File attachment) {
        sendMail(Lists.newArrayList(toEmail), subject, content, null, null, Lists.newArrayList(attachment));
    }

    /**
     * 发送邮件
     *
     * @param toEmail     发送目标
     * @param subject     主题
     * @param content     发送内容 支持 html 标签
     * @param attachments 附件
     */
    public void sendMail(String toEmail, String subject, String content, List<File> attachments) {
        sendMail(Lists.newArrayList(toEmail), subject, content, null, null, attachments);
    }

    /**
     * 发送邮件
     *
     * @param toMails     接收邮件方
     * @param subject     主题
     * @param content     内容 支持 html
     * @param ccMails     抄送列表
     * @param bccMails    密送列表
     * @param attachments 附件列表
     */
    public void sendMail(List<String> toMails, String subject, String content, List<String> ccMails, List<String> bccMails, List<File> attachments) {
        try {
            MimeMessage mimeMessage = new MimeMessage(buildSession());
            mimeMessage.setFrom(new InternetAddress(fromEmail, MimeUtility.encodeText(fromPersonal)));
            InternetAddress[] toAddress = new InternetAddress[toMails.size()];
            for (int i = 0; i < toMails.size(); i++) {
                toAddress[i] = new InternetAddress(toMails.get(i));
            }
            mimeMessage.setRecipients(MimeMessage.RecipientType.TO, toAddress);

            if (CollectionUtils.isNotEmpty(ccMails)) {
                InternetAddress[] ccAddress = new InternetAddress[ccMails.size()];
                for (int i = 0; i < ccMails.size(); i++) {
                    ccAddress[i] = new InternetAddress(ccMails.get(i));
                }
                mimeMessage.setRecipients(MimeMessage.RecipientType.CC, ccAddress);
            }

            if (CollectionUtils.isNotEmpty(bccMails)) {
                InternetAddress[] bccAddress = new InternetAddress[bccMails.size()];
                for (int i = 0; i < bccMails.size(); i++) {
                    bccAddress[i] = new InternetAddress(bccMails.get(i));
                }
                mimeMessage.setRecipients(MimeMessage.RecipientType.BCC, bccAddress);
            }
            mimeMessage.setSubject(subject);

            // 定义邮件内容
            Multipart multipart = new MimeMultipart();

            // 添加邮件正文
            BodyPart contentPart = new MimeBodyPart();
            contentPart.setContent(content, "text/html;charset=UTF-8");
            multipart.addBodyPart(contentPart);

            // 添加附件
            if (CollectionUtils.isNotEmpty(attachments)) {
                for (File file : attachments) {
                    BodyPart attachmentBodyPart = new MimeBodyPart();
                    // MimeUtility.encodeWord可以避免文件名乱码
                    FileDataSource fds = new FileDataSource(file);
                    attachmentBodyPart.setDataHandler(new DataHandler(fds));
                    attachmentBodyPart.setFileName(MimeUtility.encodeText(fds.getName()));
                    multipart.addBodyPart(attachmentBodyPart);
                }
            }
            // 将multipart对象放到message中
            mimeMessage.setContent(multipart);
            //保存信息
            mimeMessage.saveChanges();
            //发送消息
            Transport.send(mimeMessage);
            log.info("邮件已发送");
        } catch (Exception e) {
            log.error("发送邮件时发生异常！", e);
        }
    }
}
