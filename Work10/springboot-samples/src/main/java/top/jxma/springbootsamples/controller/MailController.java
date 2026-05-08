package top.jxma.springbootsamples.controller;

import jakarta.mail.MessagingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import top.jxma.springbootsamples.service.MailService;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

@RestController
public class MailController {

    private final MailService mailService;

    @Autowired
    public MailController(MailService mailService) {
        this.mailService = mailService;
    }

    @GetMapping("/send-mail")
    public String sendMail(@RequestParam(defaultValue = "514876877@qq.com") String to,
                          @RequestParam(defaultValue = "Spring Boot 邮件测试") String subject,
                          @RequestParam(defaultValue = "普通文本邮件内容测试") String text) {
        mailService.sendSimpleMail(to, subject, text);
        return "邮件发送成功！";
    }

    @GetMapping("/send-html-mail")
    public String sendHtmlMail(@RequestParam(defaultValue = "514876877@qq.com") String to) throws MessagingException {
        String htmlContent = """
            <!DOCTYPE html>
            <html lang="zh-CN">
            <head>
                <meta charset="UTF-8">
                <title>欢迎加入我们！</title>
                <style>
                    body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { text-align: center; padding: 20px 0; border-bottom: 2px solid #1E90FF; }
                    .header h1 { color: #1E90FF; margin: 0; }
                    .content { padding: 20px; }
                    .btn { display: block; width: 200px; margin: 30px auto; padding: 15px 30px; background: linear-gradient(135deg, #1E90FF, #4169E1); color: white; text-align: center; text-decoration: none; border-radius: 5px; font-weight: bold; font-size: 16px; }
                    .btn:hover { background: linear-gradient(135deg, #4169E1, #1E90FF); }
                    .link { display: block; text-align: center; color: #1E90FF; word-break: break-all; padding: 10px; }
                    .note { color: #666; font-size: 14px; margin-top: 20px; }
                    .footer { text-align: center; padding: 20px; border-top: 1px solid #eee; color: #999; font-size: 12px; margin-top: 30px; }
                </style>
            </head>
            <body>
                <div class="header">
                    <h1>欢迎加入我们！</h1>
                </div>
                <div class="content">
                    <p>尊敬的用户，您好！</p>
                    <p>恭喜您成功注册我们的平台。为了保障您的账号安全，请点击下方按钮激活您的账号：</p>
                    <a href="http://example.com/activate?token=YOUR_ACTIVATION_TOKEN" class="btn">立即激活账号</a>
                    <p class="note">如果按钮无法点击，您可以复制以下链接到浏览器中打开：</p>
                    <a href="http://example.com/activate?token=YOUR_ACTIVATION_TOKEN" class="link">http://example.com/activate?token=YOUR_ACTIVATION_TOKEN</a>
                    <p class="note"><strong>温馨提示：</strong>激活链接有效期为24小时，请尽快完成激活。</p>
                </div>
                <div class="footer">
                    <p>此邮件由系统自动发送，请直接回复</p>
                    <p>&copy; 2026 Your Company. All rights reserved.</p>
                </div>
            </body>
            </html>
            """;
        mailService.sendHtmlMail(to, "恭喜您注册成功！请激活您的账号", htmlContent);
        return "富文本邮件发送成功！";
    }

    @GetMapping("/send-mail-with-attachment")
    public String sendMailWithAttachment(@RequestParam(defaultValue = "514876877@qq.com") String to) throws MessagingException, IOException {
        File attachment1 = new File("user_guide.txt");
        try (FileWriter writer = new FileWriter(attachment1)) {
            writer.write("用户使用指南\n");
            writer.write("============\n\n");
            writer.write("1. 注册账号\n");
            writer.write("2. 登录系统\n");
            writer.write("3. 开始使用\n\n");
            writer.write("如有问题，请联系客服：support@example.com");
        }

        File attachment2 = new File("welcome.html");
        String htmlContent = """
            <!DOCTYPE html>
            <html>
            <head><title>欢迎邮件</title></head>
            <body>
            <h1 style="color: #1E90FF;">欢迎加入我们！</h1>
            <p>感谢您的注册，祝您使用愉快！</p>
            </body>
            </html>
            """;
        try (FileWriter writer = new FileWriter(attachment2)) {
            writer.write(htmlContent);
        }

        mailService.sendMailWithAttachment(to, "测试附件邮件", "这是一封带有附件的测试邮件，请查收附件。", attachment1, attachment2);
        
        attachment1.deleteOnExit();
        attachment2.deleteOnExit();
        
        return "带附件的邮件发送成功！";
    }

    @PostMapping("/send-mail-with-upload")
    public String sendMailWithUploadedFiles(
            @RequestParam(defaultValue = "514876877@qq.com") String to,
            @RequestParam(defaultValue = "带附件的邮件") String subject,
            @RequestParam(defaultValue = "这是一封带有您上传附件的邮件") String text,
            @RequestParam("files") MultipartFile[] files) throws MessagingException {
        mailService.sendMailWithUploadedFiles(to, subject, text, files);
        return "带自定义附件的邮件发送成功！共 " + files.length + " 个附件";
    }
}
