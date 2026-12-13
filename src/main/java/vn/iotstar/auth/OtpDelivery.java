package vn.iotstar.auth;

public interface OtpDelivery {
    void send(String email, String code, String type);
}
