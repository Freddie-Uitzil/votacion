package mx.uady.ciudadanovota.model;

/**
 * Representa un mensaje enviado a un ciudadano.
 * Contiene un asunto, un cuerpo descriptivo y una URL opcional a un código QR.
 */
public class Mensaje {

    private final String asunto;
    private final String cuerpo;
    private final String qrUrl;

    /**
     * Crea un mensaje con asunto, contenido y un posible enlace QR.
     *
     * @param asunto Título o encabezado del mensaje
     * @param cuerpo Contenido del msj
     * @param qrUrl Enlace a un código QR (puede ser null)
     */
    public Mensaje(String asunto, String cuerpo, String qrUrl) {
        this.asunto = asunto != null ? asunto : "";
        this.cuerpo = cuerpo != null ? cuerpo : "";
        this.qrUrl = qrUrl; // Puede ser null sin problema
    }

    public String getAsunto() {
        return asunto;
    }

    public String getCuerpo() {
        return cuerpo;
    }

    public String getQrUrl() {
        return qrUrl;
    }

    @Override
    public String toString() {
        return "Mensaje{" +
                "asunto='" + asunto + '\'' +
                ", cuerpo='" + cuerpo + '\'' +
                ", qrUrl='" + qrUrl + '\'' +
                '}';
    }
}
