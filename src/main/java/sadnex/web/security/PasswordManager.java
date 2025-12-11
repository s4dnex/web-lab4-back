package sadnex.web.security;

public interface PasswordManager {
    public String hash(String password);

    public boolean check(String password, String hash);
}
