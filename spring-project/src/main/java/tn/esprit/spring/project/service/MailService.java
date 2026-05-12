package tn.esprit.spring.project.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import tn.esprit.spring.project.models.Candidature;
import tn.esprit.spring.project.models.User;

import java.io.UnsupportedEncodingException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class MailService {

    @Autowired
    private JavaMailSender mailSender;


    //mail de test 
    public void sendTestInvitation(String toEmail, String testLink, String date) throws MessagingException, UnsupportedEncodingException {
      MimeMessage message = mailSender.createMimeMessage();
      MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
  
      helper.setFrom("recrutement@tunisys.tn", "Tunisys RH");
      helper.setTo(toEmail);
      helper.setCc("rh@tunisys.tn");  // facultatif
      helper.setSubject("Invitation à passer votre test technique - Plateforme Recrutement Tunisys");
  
      String htmlContent = String.format("""
          <html>
            <body style="font-family: Arial, sans-serif; background-color: #f4f4f4; margin: 0; padding: 20px;">
              <table width="100%%" cellspacing="0" cellpadding="0">
                <tr>
                  <td align="center">
                    <table width="600" style="background-color: #ffffff; border-radius: 10px; overflow: hidden;">
                      <tr>
                        <td style="background-color: #c14f4d; padding: 20px; color: white; text-align: center;">
                          <h2>Invitation à un test technique</h2>
                        </td>
                      </tr>
                      <tr>
                        <td style="padding: 30px;">
                          <p>Bonjour,</p>
                          <p>Nous vous remercions pour votre intérêt pour le poste proposé chez <strong>Tunisys</strong>.</p>
                          <p>Dans le cadre de votre candidature, nous vous invitons à passer un test technique afin d’évaluer vos compétences.</p>
                          <p><strong>Date de l'entretien technique :</strong> %s</p>
                          <div style="text-align: center; margin: 30px 0;">
                            <a href="%s" style="background-color: #c14f4d; color: white; padding: 12px 24px; text-decoration: none; border-radius: 5px; font-weight: bold;">Démarrer le test</a>
                          </div>
                          <p>Merci de compléter ce test dans les plus brefs délais.</p>
                          <p>Cordialement,<br><strong>L’équipe RH - Tunisys</strong></p>
                        </td>
                      </tr>
                      <tr style="background-color: #f0f0f0; text-align: center;">
                        <td style="padding: 15px; font-size: 12px; color: #888;">
                          © 2025 PlateformRecrut - Propulsé par Tunisys
                        </td>
                      </tr>
                    </table>
                  </td>
                </tr>
              </table>
            </body>
          </html>
          """, date, testLink);
  
      helper.setText(htmlContent, true);
      mailSender.send(message);
  }
  




    //envoi d'un mail de refus au candidat
    public void sendRefusalEmail(String toEmail) throws MessagingException , UnsupportedEncodingException{
      MimeMessage message = mailSender.createMimeMessage();
      MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
  
      helper.setFrom("recrutement@tunisys.tn", "Tunisys RH");
      helper.setTo(toEmail);
      helper.setSubject("Décision concernant votre candidature - Plateforme Recrutement Tunisys");
  
      String htmlContent = """
          <html>
            <body style="font-family: Arial, sans-serif; background-color: #f4f4f4; margin: 0; padding: 20px;">
              <table width="100%%" cellspacing="0" cellpadding="0">
                <tr>
                  <td align="center">
                    <table width="600" style="background-color: #ffffff; border-radius: 10px; overflow: hidden;">
                      <tr>
                        <td style="background-color: #c14f4d; padding: 20px; color: white; text-align: center;">
                          <h2>Réponse à votre candidature</h2>
                        </td>
                      </tr>
                      <tr>
                        <td style="padding: 30px;">
                          <p>Bonjour,</p>
                          <p>Nous vous remercions pour l’intérêt que vous avez porté à <strong>Tunisys</strong> en déposant votre candidature.</p>
                          <p>Après une étude attentive de votre profil, nous sommes au regret de vous informer que votre candidature n’a pas été retenue pour le poste souhaité.</p>
                          <p>Nous vous encourageons vivement à postuler à nos futures opportunités.</p>
                          <p>Nous vous souhaitons une pleine réussite dans vos projets professionnels.</p>
                          <br>
                          <p>Cordialement,<br><strong>L’équipe RH - Tunisys</strong></p>
                        </td>
                      </tr>
                      <tr style="background-color: #f0f0f0; text-align: center;">
                        <td style="padding: 15px; font-size: 12px; color: #888;">
                          © 2025 PlateformRecrut - Propulsé par Tunisys
                        </td>
                      </tr>
                    </table>
                  </td>
                </tr>
              </table>
            </body>
          </html>
          """;
  
      helper.setText(htmlContent, true);
      mailSender.send(message);
  }
  


  //envoi d'un mail de feedback du manager au candidat
  public void envoyerFeedbackRH(Candidature c) {
    try {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom("recrutement@tunisys.tn", "Tunisys Manager");
        helper.setTo(new String[] { "rh@tunisys.tn", c.getEmail() }); // RH + candidat
        helper.setSubject("Avis du manager pour le candidat : " + c.getNomComplet());

        String htmlContent = String.format("""
            <html>
              <body style="font-family: Arial, sans-serif; background-color: #f4f4f4; margin: 0; padding: 20px;">
                <table width="100%%" cellspacing="0" cellpadding="0">
                  <tr>
                    <td align="center">
                      <table width="600" style="background-color: #ffffff; border-radius: 10px; overflow: hidden;">
                        <tr>
                          <td style="background-color: #c14f4d; padding: 20px; color: white; text-align: center;">
                            <h2>Avis managérial sur la candidature</h2>
                          </td>
                        </tr>
                        <tr>
                          <td style="padding: 30px;">
                            <table width="100%%">
                              <tr>
                                <td style="text-align: left;">
                                  <p><strong>Candidat :</strong> %s</p>
                                  <p><strong>Poste souhaité :</strong> %s</p>
                                  <p><strong>Note du manager :</strong> <span style="color:%s; font-weight:bold;">%.1f / 10</span></p>
                                  <p><strong>Feedback :</strong><br/>%s</p>
                                  <p><strong>Décision finale :</strong> <span style="font-weight: bold;">%s</span></p>
                                </td>
                                <td style="text-align: right; vertical-align: top;">
                                  <img src="https://societelemondeinformatique.com/images/tunisys.png" alt="Logo Tunisys" height="30">
                                </td>
                              </tr>
                            </table>
                          </td>
                        </tr>
                        <tr style="background-color: #f0f0f0; text-align: center;">
                          <td style="padding: 15px; font-size: 12px; color: #888;">
                            © 2025 PlateformRecrut - Propulsé par Tunisys
                          </td>
                        </tr>
                      </table>
                    </td>
                  </tr>
                </table>
              </body>
            </html>
            """,
            c.getNomComplet(),
            c.getPosteSouhaite(),
            c.getNoteManager() >= 7 ? "green" : (c.getNoteManager() < 5 ? "red" : "#333"),
            c.getNoteManager(),
            c.getFeedbackManager(),
            c.getDecisionManager() ? "✅ Validé" : "❌ Refusé"
        );

        helper.setText(htmlContent, true);
        mailSender.send(message);

    } catch (Exception e) {
        e.printStackTrace();
    }
}

//envoi d'un mail d'acceptation au candidat
public void sendAcceptanceEmail(String toEmail) throws MessagingException , UnsupportedEncodingException {
  MimeMessage message = mailSender.createMimeMessage();
  MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

  helper.setFrom("recrutement@tunisys.tn", "Tunisys RH");
  helper.setTo(toEmail);
  helper.setSubject("Félicitations - Proposition de recrutement chez Tunisys");

  String htmlContent = """
      <html>
        <body style="font-family: Arial, sans-serif; background-color: #f4f4f4; margin: 0; padding: 20px;">
          <table width="100%%" cellspacing="0" cellpadding="0">
            <tr>
              <td align="center">
                <table width="600" style="background-color: #ffffff; border-radius: 10px; overflow: hidden;">
                  <tr>
                    <td style="background-color: #c14f4d; padding: 20px; color: white; text-align: center;">
                      <h2>Félicitation !</h2>
                    </td>
                  </tr>
                  <tr>
                    <td style="padding: 30px;">
                      <p>Bonjour,</p>
                      <p>Suite à votre évaluation et aux entretiens passés, nous avons le plaisir de vous informer que votre candidature a été <strong>retenue</strong>.</p>
                      <p>Nous vous adresserons très prochainement une proposition d'embauche détaillée.</p>
                      <p>Nous sommes ravis de la perspective de vous compter parmi les collaborateurs de <strong>Tunisys</strong>.</p>
                      <br>
                      <p>Cordialement,<br><strong>L’équipe RH - Tunisys</strong></p>
                    </td>
                  </tr>
                  <tr style="background-color: #f0f0f0; text-align: center;">
                    <td style="padding: 15px; font-size: 12px; color: #888;">
                      © 2025 PlateformRecrut - Propulsé par Tunisys
                    </td>
                  </tr>
                </table>
              </td>
            </tr>
          </table>
        </body>
      </html>
      """;

  helper.setText(htmlContent, true);
  mailSender.send(message);
}


  //envoi un mail d'affectation d'expert technique au candidat
  public void sendExpertAssignmentEmail(Candidature c) throws MessagingException, UnsupportedEncodingException {
    MimeMessage message = mailSender.createMimeMessage();
    MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

    helper.setFrom("recrutement@tunisys.tn", "Tunisys RH");
    helper.setTo(c.getEmail());
    helper.setSubject("Votre expert technique pour votre candidature");

    // On récupère le nom ou l’email de l’expert
    User expert = c.getExpertAffecte();
    String nomExpert = expert.getUsername(); // ou autre champ de nom
    String mailExpert = expert.getEmail();

    String htmlContent = String.format("""
        <html>
          <body style="font-family: Arial, sans-serif; background-color: #f4f4f4; margin: 0; padding: 20px;">
            <table width="100%%" cellspacing="0" cellpadding="0">
              <tr>
                <td align="center">
                  <table width="600" style="background-color: #ffffff; border-radius: 10px; overflow: hidden;">
                    <tr>
                      <td style="background-color: #c14f4d; padding: 20px; color: white; text-align: center;">
                        <h2>Notification d'affectation à un expert</h2>
                      </td>
                    </tr>
                    <tr>
                      <td style="padding: 30px;">
                        <p>Bonjour %s,</p>
                        <p>Votre candidature pour le poste de <strong>%s</strong> a été sélectionnée par nos services RH.</p>
                        <p>L’expert technique qui vous accompagnera est :</p>
                        <ul>
                          <li><strong>Nom :</strong> %s</li>
                          <li><strong>Contact email :</strong> %s</li>
                        </ul>
                        <p>N’hésitez pas à le contacter directement pour toute question technique.</p>
                        <p>Cordialement,<br/><strong>L’équipe RH - Tunisys</strong></p>
                      </td>
                    </tr>
                    <tr style="background-color: #f0f0f0; text-align: center;">
                      <td style="padding: 15px; font-size: 12px; color: #888;">
                        © 2025 PlateformRecrut - Propulsé par Tunisys
                      </td>
                    </tr>
                  </table>
                </td>
              </tr>
            </table>
          </body>
        </html>
        """,
        c.getNomComplet(),
        c.getPosteSouhaite(),
        nomExpert,
        mailExpert
    );

    helper.setText(htmlContent, true);
    mailSender.send(message);
  }


}
