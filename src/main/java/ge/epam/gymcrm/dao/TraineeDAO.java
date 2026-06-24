package ge.epam.gymcrm.dao;

import ge.epam.gymcrm.domain.Trainee;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class TraineeDAO {

    private static final Logger log = LoggerFactory.getLogger(TraineeDAO.class);

    private Map<Long, Object> storage;

    @Autowired
    public void setStorage(@Qualifier("traineeStorage") Map<Long, Object> storage) {
        this.storage = storage;
    }

    public void save(Trainee trainee) {
        storage.put(trainee.getUserId(), trainee);
        log.debug("Saved trainee: {}", trainee.getUsername());
    }

    public Optional<Trainee> findById(Long id) {
        return Optional.ofNullable((Trainee) storage.get(id));
    }

    public List<Trainee> findAll() {
        return storage.values().stream().map(o -> (Trainee) o).toList();
    }

    public void update(Trainee trainee) {
        storage.put(trainee.getUserId(), trainee);
        log.debug("Updated trainee: {}", trainee.getUsername());
    }

    public void delete(Long id) {
        storage.remove(id);
        log.debug("Deleted trainee with id: {}", id);
    }
}
