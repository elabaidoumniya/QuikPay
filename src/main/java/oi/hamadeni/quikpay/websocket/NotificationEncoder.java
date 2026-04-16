package oi.hamadeni.quikpay.websocket;
import jakarta.websocket.Encoder;
import jakarta.json.bind.JsonbBuilder;


import jakarta.websocket.EndpointConfig;
import oi.hamadeni.quikpay.entity.Notification;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.websocket.EncodeException;
import jakarta.websocket.Encoder;

public class NotificationEncoder implements Encoder.Text<Notification> {

    private Jsonb jsonb;

    @Override
    public void init(EndpointConfig config) {
        jsonb = JsonbBuilder.create();
    }

    @Override
    public String encode(Notification notification) throws EncodeException {
        return jsonb.toJson(notification);
    }

    @Override
    public void destroy() {
        try {
            jsonb.close();
        } catch (Exception e) {
            // log erreur
        }
    }
}