package com.example.apisessoes.services;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.example.apisessoes.entities.Appointment;
import com.example.apisessoes.entities.Information;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailNotificationService {
     private final JavaMailSender mailSender;

    @Value("${clinicadm.email.from}")
    private String remetente;

     public void notificarProfissional(
            Information information,
            Appointment appointment,
            String meetLink
    ) throws MessagingException, UnsupportedEncodingException {

        String emailProfissional = appointment
                .getEspeciality()
                .getGoogleEmail();

        if (emailProfissional == null || emailProfissional.isBlank()) {
            throw new IllegalStateException(
                    "E-mail do profissional não cadastrado."
            );
        }

        String assunto = "Atendimentos confirmados - Clínica DM";

        String conteudo = """
                <h2>Atendimentos confirmados!</h2>

                <p>O paciente realizou o pagamento e teve seu atendimento confirmado.</p>

                <p><strong>Paciente:</strong> %s</p>
                <p><strong>Data:</strong> %s</p>
                <p><strong>Horário:</strong> %s</p>

                <p><strong>Link do Google Meet:</strong>
                <a href="%s">Acessar reunião</a></p>

                <p>Clínica DM - Psicologia e Neuropsicologia</p>
                """.formatted(
                information.getName(),
                appointment.getDate().getCurrentDate(),
                appointment.getHour().getCurrentHour(),
                meetLink
        );

        enviarEmail(emailProfissional, assunto, conteudo);
    }

    private void enviarEmail(
            String destinatario,
            String assunto,
            String conteudo
    ) throws MessagingException, UnsupportedEncodingException {

        MimeMessage mensagem = mailSender.createMimeMessage();

        MimeMessageHelper helper = new MimeMessageHelper(
                mensagem,
                true,
                StandardCharsets.UTF_8.name()
        );

        helper.setFrom(remetente, "Clínica DM");
        helper.setTo(destinatario);
        helper.setSubject(assunto);
        helper.setText(conteudo, true);

        mailSender.send(mensagem);
    }
}