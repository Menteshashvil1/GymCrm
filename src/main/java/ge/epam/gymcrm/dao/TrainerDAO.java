package ge.epam.gymcrm.dao;

import ge.epam.gymcrm.domain.Trainer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class TrainerDAO {

    private static final Logger log = LoggerFactory.getLogger(TrainerDAO.class);

    private Map<Long, Object> storage;

    @Autowired
    public void setStorage(@Qualifier("trainerStorage") Map<Long, Object> storage) {
        this.storage = storage;
    }

    public void save(Trainer trainer) {
        storage.put(trainer.getUserId(), trainer);
        log.debug("Saved trainer: {}", trainer.getUsername());
    }

    public Optional<Trainer> findById(Long id) {
        return Optional.ofNullable((Trainer) storage.get(id));
    }

    public List<Trainer> findAll() {
        return storage.values().stream().map(o -> (Trainer) o).toList();
    }

    public void update(Trainer trainer) {
        storage.put(trainer.getUserId(), trainer);
        log.debug("Updated trainer: {}", trainer.getUsername());
    }
}
