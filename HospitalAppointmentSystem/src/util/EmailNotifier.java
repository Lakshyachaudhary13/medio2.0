package util;

/**
 * Email notification utility.
 *
 * NOTE: For actual email sending, add JavaMail to /lib:
 *   jakarta.mail-2.x.x.jar (or javax.mail-1.6.x.jar)
 *   activation-1.1.1.jar (if using javax.mail)
 *
 * This class shows the structure for JavaMail integration.
 * Demonstrates: Java I/O, external API integration pattern.
 */
public class EmailNotifier {

    // SMTP configuration — update with your email provider
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final int    SMTP_PORT = 587;
    private static final String FROM_EMAIL = "noreply@medislot.com";
    private static final String FROM_NAME  = "MediSlot Hospital";

    /**
     * Send appointment confirmation email.
     * Uncomment body after adding JavaMail JAR to /lib.
     */
    public static void sendAppointmentConfirmation(String toEmail, String patientName,
                                                    String doctorName, String date, String time) {
        String subject = "Appointment Confirmation — MediSlot";
        String body = buildConfirmationEmail(patientName, doctorName, date, time);
        sendEmail(toEmail, subject, body);
    }

    public static void sendAppointmentReminder(String toEmail, String patientName,
                                               String doctorName, String time) {
        String subject = "Appointment Reminder — Today at " + time;
        String body = "Dear " + patientName + ",\n\n" +
            "This is a reminder that you have an appointment with " + doctorName +
            " today at " + time + ".\n\nPlease arrive 10 minutes early.\n\nMediSlot Team";
        sendEmail(toEmail, subject, body);
    }

    public static void sendPrescriptionNotification(String toEmail, String patientName) {
        String subject = "Prescription Ready — MediSlot";
        String body = "Dear " + patientName + ",\n\n" +
            "Your doctor has added a new prescription. Please login to MediSlot to view it.\n\nMediSlot Team";
        sendEmail(toEmail, subject, body);
    }

    private static void sendEmail(String to, String subject, String body) {
        // Simulation — log to console
        System.out.println("[EmailNotifier] TO: " + to);
        System.out.println("[EmailNotifier] SUBJECT: " + subject);
        System.out.println("[EmailNotifier] BODY: " + body);
        System.out.println("[EmailNotifier] (Add JavaMail JAR to enable real sending)");

        /*
         * ── JavaMail Integration (requires jakarta.mail JAR in /lib) ──
         *
         * Properties props = new Properties();
         * props.put("mail.smtp.auth", "true");
         * props.put("mail.smtp.starttls.enable", "true");
         * props.put("mail.smtp.host", SMTP_HOST);
         * props.put("mail.smtp.port", String.valueOf(SMTP_PORT));
         *
         * Session session = Session.getInstance(props, new Authenticator() {
         *     protected PasswordAuthentication getPasswordAuthentication() {
         *         return new PasswordAuthentication("your@email.com", "app-password");
         *     }
         * });
         *
         * Message message = new MimeMessage(session);
         * message.setFrom(new InternetAddress(FROM_EMAIL, FROM_NAME));
         * message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
         * message.setSubject(subject);
         * message.setText(body);
         * Transport.send(message);
         */
    }

    private static String buildConfirmationEmail(String patientName, String doctorName,
                                                  String date, String time) {
        return "Dear " + patientName + ",\n\n" +
            "Your appointment has been booked successfully.\n\n" +
            "Details:\n" +
            "  Doctor : " + doctorName + "\n" +
            "  Date   : " + date + "\n" +
            "  Time   : " + time + "\n\n" +
            "Please arrive 10 minutes before your appointment.\n" +
            "If you need to cancel, please do so at least 24 hours in advance.\n\n" +
            "Thank you for choosing MediSlot.\n" +
            "MediSlot Hospital Management System";
    }
}
