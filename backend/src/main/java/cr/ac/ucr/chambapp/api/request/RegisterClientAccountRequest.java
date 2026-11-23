package cr.ac.ucr.chambapp.api.request;

public record RegisterClientAccountRequest(
        String fullName,
        String phone,
        String email,
        String password) {
}
