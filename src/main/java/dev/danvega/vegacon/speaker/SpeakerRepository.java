package dev.danvega.vegacon.speaker;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.ListCrudRepository;

public interface SpeakerRepository extends ListCrudRepository<Speaker, Long> {

	Optional<Speaker> findByGithubUsername(String githubUsername);

	List<Speaker> findByIdInOrderByNameAsc(Collection<Long> ids);

}
