package dev.danvega.vegacon.schedule;

import java.util.Collection;
import java.util.List;
import org.springframework.data.repository.ListCrudRepository;

public interface CoSpeakerRepository extends ListCrudRepository<CoSpeaker, Long> {
    List<CoSpeaker> findBySubmissionIdInOrderById(Collection<Long> submissionIds);
}
