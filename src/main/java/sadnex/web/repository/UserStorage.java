package sadnex.web.repository;

import sadnex.web.entity.User;

import java.io.Closeable;

public interface UserStorage extends Closeable {
    public User findByUsername(String username);

    public boolean exists(String username);

    public void addUser(User user);

    public void removeUser(User user);
}
