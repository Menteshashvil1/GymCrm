package ge.epam.gymcrm.dao;

import ge.epam.gymcrm.domain.Training;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class TrainingDAO {

    private static final Logger log = LoggerFactory.getLogger(TrainingDAO.class);

    private Map<Long, Object> storage;

    @Autowired
    public void setStorage(@Qualifier("trainingStorage") Map<Long, Object> storage) {
        this.storage = storage;
    }

    public void save(Training training) {
        storage.put(training.getId(), training);
        log.debug("Saved training: {}", training.getTrainingName());
    }

    public Optional<Training> findById(Long id) {
        return Optional.ofNullable((Training) storage.get(id));
    }

    public List<Training> findAll() {
        return storage.values().stream().map(o -> (Training) o).toList();
    }
}
