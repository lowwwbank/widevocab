package com.betgroup.backend.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Locale;

/**
 * Сервис отправки email-сообщений.
 * Обеспечивает асинхронную отправку HTML-писем с кодами верификации и сброса пароля.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final MessageSource messageSource;

    @Value("${spring.mail.username}")
    private String fromAddress;

    private static final String FONT = "'Roboto',-apple-system,BlinkMacSystemFont,'Segoe UI',sans-serif";
    private static final String MONO = "'Roboto Mono','Courier New',Courier,monospace";

    /**
     * Асинхронно отправляет HTML-письмо с кодом верификации email.
     *
     * @param toEmail адрес получателя
     * @param code    код подтверждения
     * @param lang    код языка для локализации письма
     */
    @Async
    public void sendVerificationCode(String toEmail, String code, String lang) {
        Locale locale = resolveLocale(lang);
        String subject = messageSource.getMessage("email.verification.subject", null, locale);
        String heading = messageSource.getMessage("email.verification.heading", null, locale);
        String codeLabel = messageSource.getMessage("email.verification.codeLabel", null, locale);
        String minutes = messageSource.getMessage("email.noteMinutes", null, locale);
        String note = messageSource.getMessage("email.verification.note", new Object[]{minutes}, locale);
        String footer = messageSource.getMessage("email.verification.footer", null, locale);

        String html = buildHtmlBody(heading, codeLabel, formatCode(code), note, footer);
        sendHtmlEmail(toEmail, subject, html);
        log.info("Письмо с кодом верификации отправлено на {}", toEmail);
    }

    /**
     * Асинхронно отправляет HTML-письмо с кодом для сброса пароля.
     *
     * @param toEmail адрес получателя
     * @param code    код сброса пароля
     * @param lang    код языка для локализации письма
     */
    @Async
    public void sendPasswordResetCode(String toEmail, String code, String lang) {
        Locale locale = resolveLocale(lang);
        String subject = messageSource.getMessage("email.password_reset.subject", null, locale);
        String heading = messageSource.getMessage("email.password_reset.heading", null, locale);
        String codeLabel = messageSource.getMessage("email.password_reset.codeLabel", null, locale);
        String minutes = messageSource.getMessage("email.noteMinutes", null, locale);
        String note = messageSource.getMessage("email.password_reset.note", new Object[]{minutes}, locale);
        String footer = messageSource.getMessage("email.password_reset.footer", null, locale);

        String html = buildHtmlBody(heading, codeLabel, formatCode(code), note, footer);
        sendHtmlEmail(toEmail, subject, html);
        log.info("Письмо со сбросом пароля отправлено на {}", toEmail);
    }

    private void sendHtmlEmail(String to, String subject, String html) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");
            helper.setFrom(fromAddress);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true);
            mailSender.send(message);
        } catch (MessagingException e) {
            log.error("Ошибка отправки HTML-письма на {}", to, e);
            throw new RuntimeException("Failed to send email", e);
        }
    }

    private String formatCode(String code) {
        if (code != null && code.length() == 6) {
            return code.substring(0, 3) + " " + code.substring(3);
        }
        return code;
    }

    private Locale resolveLocale(String lang) {
        return Locale.forLanguageTag(lang != null ? lang : "en");
    }

    /**
     * Собирает HTML-тело письма в стиле дизайн-системы WideVocab.
     * Responsive: адаптируется под мобильные экраны через @media-запросы.
     * Совместимость: таблицы + inline-стили для Gmail, Outlook, Apple Mail.
     *
     * @param heading   заголовок письма
     * @param codeLabel подпись над кодом
     * @param code      отформатированный код
     * @param note      примечание о сроке действия
     * @param footer    предупреждение внизу карточки
     * @return HTML-строка
     */
    private String buildHtmlBody(String heading, String codeLabel, String code,
                                 String note, String footer) {
        return "<!DOCTYPE html>"
                + "<html lang=\"ru\" xmlns=\"http://www.w3.org/1999/xhtml\">"
                + "<head>"
                + "<meta charset=\"UTF-8\">"
                + "<meta name=\"viewport\" content=\"width=device-width,initial-scale=1.0\">"
                + "<meta http-equiv=\"X-UA-Compatible\" content=\"IE=edge\">"
                + "<meta name=\"x-apple-disable-message-reformatting\">"
                + "<link rel=\"preconnect\" href=\"https://fonts.googleapis.com\">"
                + "<link rel=\"preconnect\" href=\"https://fonts.gstatic.com\" crossorigin>"
                + "<link href=\"https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;700"
                + "&family=Roboto+Mono:wght@700&display=swap\" rel=\"stylesheet\">"
                + "<!--[if mso]>"
                + "<noscript><xml><o:OfficeDocumentSettings>"
                + "<o:PixelsPerInch>96</o:PixelsPerInch>"
                + "</o:OfficeDocumentSettings></xml></noscript>"
                + "<![endif]-->"
                + "<style>"
                + "*{box-sizing:border-box}"
                + "body{margin:0;padding:0;width:100%;overflow-x:hidden}"
                + "table{border-spacing:0;border-collapse:collapse}"
                + "@media only screen and (max-width:480px){"
                + ".eo{padding:24px 16px 16px!important}"
                + ".ec{width:100%!important;max-width:100%!important}"
                + ".ek{margin:0!important;border-radius:16px!important}"
                + ".eb{padding:24px 16px!important}"
                + ".eh{font-size:20px!important}"
                + ".cd{font-size:28px!important;letter-spacing:4px!important;padding:22px 12px!important}"
                + ".ed{padding:0 16px!important}"
                + ".ef{padding:16px!important}"
                + ".el{font-size:17px!important}"
                + ".et{padding:16px!important}"
                + "}"
                + "</style>"
                + "</head>"
                + "<body style=\"margin:0;padding:0;background-color:#1D1A1A;"
                + "-webkit-text-size-adjust:100%;-ms-text-size-adjust:100%;"
                + "overflow-x:hidden;width:100%\">"

                // Внешняя таблица
                + "<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" "
                + "cellspacing=\"0\" border=\"0\" style=\"background-color:#1D1A1A;"
                + "width:100%;min-width:100%\">"
                + "<tr><td class=\"eo\" align=\"center\" style=\"padding:40px 16px 20px\">"

                // Контейнер
                + "<table role=\"presentation\" class=\"ec\" cellpadding=\"0\" "
                + "cellspacing=\"0\" border=\"0\" style=\"max-width:480px;width:100%\">"

                // Логотип
                + "<tr><td align=\"center\" style=\"padding:0 0 32px\">"
                + "<table role=\"presentation\" cellpadding=\"0\" cellspacing=\"0\" border=\"0\">"
                + "<tr>"
                + "<td style=\"background:#F96443;width:36px;height:36px;border-radius:10px;"
                + "text-align:center;vertical-align:middle;font-size:18px;color:#fff;"
                + "font-weight:700;font-family:" + FONT + "\">W</td>"
                + "<td class=\"el\" style=\"padding-left:12px;font-size:20px;font-weight:500;"
                + "color:#FFFFFF;font-family:" + FONT + "\">WideVocab</td>"
                + "</tr></table>"
                + "</td></tr>"

                // Карточка
                + "<tr><td>"
                + "<table role=\"presentation\" class=\"ek\" width=\"100%\" cellpadding=\"0\" "
                + "cellspacing=\"0\" border=\"0\" style=\"background-color:#292929;"
                + "border-radius:20px;overflow:hidden\">"

                // Градиентная полоска
                + "<tr><td style=\"background:linear-gradient(135deg,#F96443 0%,#d94e30 50%,"
                + "#c23a1a 100%);height:6px;font-size:0;line-height:0\">&nbsp;</td></tr>"

                // Тело
                + "<tr><td class=\"eb\" style=\"padding:36px 32px 32px\">"
                + "<h1 class=\"eh\" style=\"margin:0 0 8px;font-size:24px;font-weight:500;"
                + "color:#FFFFFF;font-family:" + FONT + ";line-height:1.3\">"
                + escapeHtml(heading) + "</h1>"
                + "<p style=\"margin:0 0 20px;font-size:14px;color:#A5A5A5;"
                + "font-family:" + FONT + ";line-height:1.5\">"
                + escapeHtml(codeLabel) + ":</p>"

                // Блок с кодом
                + "<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" "
                + "cellspacing=\"0\" border=\"0\">"
                + "<tr><td class=\"cd\" align=\"center\" style=\"background-color:#1D1A1A;"
                + "border:1px solid #3E3D3D;border-radius:12px;padding:32px 24px;"
                + "font-size:42px;font-weight:700;letter-spacing:8px;color:#F96443;"
                + "font-family:" + MONO + ";text-align:center\">"
                + escapeHtml(code) + "</td></tr></table>"

                // Примечание
                + "<p style=\"margin:24px 0 0;font-size:14px;color:#A5A5A5;"
                + "font-family:" + FONT + ";line-height:1.6\">"
                + escapeHtml(note) + "</p>"
                + "</td></tr>"

                // Разделитель
                + "<tr><td class=\"ed\" style=\"padding:0 32px\">"
                + "<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" "
                + "cellspacing=\"0\" border=\"0\">"
                + "<tr><td style=\"border-top:1px solid #3E3D3D;font-size:0;"
                + "line-height:0;height:1px\">&nbsp;</td></tr></table>"
                + "</td></tr>"

                // Футер карточки
                + "<tr><td class=\"ef\" style=\"padding:20px 32px 28px\">"
                + "<p style=\"margin:0;font-size:13px;color:#606060;"
                + "font-family:" + FONT + ";line-height:1.5\">"
                + escapeHtml(footer) + "</p>"
                + "</td></tr>"

                + "</table></td></tr>"

                // Нижний футер
                + "<tr><td class=\"et\" align=\"center\" style=\"padding:28px 32px 40px\">"
                + "<p style=\"margin:0;font-size:12px;color:#515151;"
                + "font-family:" + FONT + ";line-height:1.5\">"
                + "&copy; " + java.time.Year.now().getValue() + " WideVocab</p>"
                + "</td></tr>"

                + "</table>"
                + "</td></tr></table>"
                + "</body></html>";
    }

    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
