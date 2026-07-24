package repo;

import db.Todo;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
@ApplicationScoped
public class TodoRepository implements PanacheRepositoryBase<Todo, Long> {
    public List<Todo> findByUserId(Long userId) {
        return find("userId", userId).list();
    }
}
